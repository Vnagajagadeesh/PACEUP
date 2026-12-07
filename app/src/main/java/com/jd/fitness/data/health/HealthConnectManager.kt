package com.jd.fitness.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

sealed class HealthConnectStatus {
    object Available : HealthConnectStatus()
    object NotInstalled : HealthConnectStatus()
    object NotSupported : HealthConnectStatus()
}

data class StepInterval(
    val startMillis: Long,
    val endMillis: Long,
    val count: Long
)

data class HealthSummarySnapshot(
    val steps: Long = 0L,
    val sleepHours: Float? = null,
    val exerciseSessionsCount: Int = 0,
    val exerciseMinutes: Long = 0L
)

class HealthConnectManager(private val context: Context) {

    private val healthConnectClient: HealthConnectClient? by lazy {
        if (HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(context)
        } else {
            null
        }
    }

    val permissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class)
    )

    val stepPermissions = setOf(
        HealthPermission.getReadPermission(StepsRecord::class)
    )

    fun getAvailabilityStatus(): HealthConnectStatus {
        return when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectStatus.Available
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectStatus.NotInstalled
            else -> HealthConnectStatus.NotSupported
        }
    }

    suspend fun hasPermissions(): Boolean {
        val client = healthConnectClient ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return granted.containsAll(stepPermissions)
    }

    suspend fun hasAllWellnessPermissions(): Boolean {
        val client = healthConnectClient ?: return false
        val granted = client.permissionController.getGrantedPermissions()
        return granted.containsAll(permissions)
    }

    /**
     * Reads and aggregates steps for the given date (YYYY-MM-DD).
     * Prevents duplicate counting by aggregating through Health Connect metrics,
     * or by inspecting deduplicated interval time slices.
     */
    suspend fun readStepsForDate(date: LocalDate): Long {
        val client = healthConnectClient ?: return 0L
        val zoneId = ZoneId.systemDefault()
        val startOfDay = date.atStartOfDay(zoneId).toInstant()
        val endOfDay = date.plusDays(1).atStartOfDay(zoneId).toInstant()

        return try {
            val aggregateRequest = AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(startOfDay, endOfDay)
            )
            val response = client.aggregate(aggregateRequest)
            val totalSteps = response[StepsRecord.COUNT_TOTAL] ?: 0L
            totalSteps
        } catch (e: Exception) {
            // Fallback to manual slice aggregation if direct aggregate throws
            readStepsByRecordsFallback(client, startOfDay, endOfDay)
        }
    }

    /**
     * Fallback that reads individual StepsRecords and merges overlapping intervals
     * to avoid double-counting if both POCO X7 Pro sensors and Google Play Services log the same window.
     */
    private suspend fun readStepsByRecordsFallback(
        client: HealthConnectClient,
        startTime: Instant,
        endTime: Instant
    ): Long {
        return try {
            val request = ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            val response = client.readRecords(request)
            if (response.records.isEmpty()) return 0L

            val intervals = response.records.map { record ->
                StepInterval(
                    startMillis = record.startTime.toEpochMilli(),
                    endMillis = record.endTime.toEpochMilli(),
                    count = record.count
                )
            }
            deduplicateStepIntervals(intervals)
        } catch (e: Exception) {
            0L
        }
    }

    /**
     * Reads total sleep duration (in hours) overlapping the given date's morning wake window.
     */
    suspend fun readSleepHoursForDate(date: LocalDate): Float? {
        val client = healthConnectClient ?: return null
        val zoneId = ZoneId.systemDefault()
        val windowStart = date.minusDays(1).atTime(18, 0).atZone(zoneId).toInstant()
        val windowEnd = date.atTime(16, 0).atZone(zoneId).toInstant()
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            if (!granted.contains(HealthPermission.getReadPermission(SleepSessionRecord::class))) return null
            val request = ReadRecordsRequest(
                recordType = SleepSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(windowStart, windowEnd)
            )
            val response = client.readRecords(request)
            if (response.records.isEmpty()) return null
            val totalMinutes = response.records.sumOf {
                Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0L)
            }
            (totalMinutes / 60.0f)
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Reads exercise sessions count and total active minutes for the given date.
     */
    suspend fun readExerciseForDate(date: LocalDate): Pair<Int, Long> {
        val client = healthConnectClient ?: return 0 to 0L
        val zoneId = ZoneId.systemDefault()
        val startOfDay = date.atStartOfDay(zoneId).toInstant()
        val endOfDay = date.plusDays(1).atStartOfDay(zoneId).toInstant()
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            if (!granted.contains(HealthPermission.getReadPermission(ExerciseSessionRecord::class))) return 0 to 0L
            val request = ReadRecordsRequest(
                recordType = ExerciseSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startOfDay, endOfDay)
            )
            val response = client.readRecords(request)
            val totalMins = response.records.sumOf {
                Duration.between(it.startTime, it.endTime).toMinutes().coerceAtLeast(0L)
            }
            response.records.size to totalMins
        } catch (_: Exception) {
            0 to 0L
        }
    }

    suspend fun readDailySummary(date: LocalDate): HealthSummarySnapshot {
        val steps = readStepsForDate(date)
        val sleep = readSleepHoursForDate(date)
        val (exCount, exMins) = readExerciseForDate(date)
        return HealthSummarySnapshot(
            steps = steps,
            sleepHours = sleep,
            exerciseSessionsCount = exCount,
            exerciseMinutes = exMins
        )
    }

    companion object {
        /**
         * Deduplicates overlapping step intervals from multiple sources (e.g. phone sensor + watch).
         * When two intervals overlap, merges them and keeps the higher step count rather than summing both.
         */
        fun deduplicateStepIntervals(intervals: List<StepInterval>): Long {
            if (intervals.isEmpty()) return 0L
            val valid = intervals
                .filter { it.count > 0 && it.endMillis >= it.startMillis }
                .sortedBy { it.startMillis }
            if (valid.isEmpty()) return 0L

            var total = 0L
            var curStart = valid[0].startMillis
            var curEnd = valid[0].endMillis
            var curMaxCount = valid[0].count

            for (i in 1 until valid.size) {
                val next = valid[i]
                if (next.startMillis < curEnd) {
                    // Overlapping window: extend end and retain max step count to avoid double-counting
                    curEnd = maxOf(curEnd, next.endMillis)
                    curMaxCount = maxOf(curMaxCount, next.count)
                } else {
                    total += curMaxCount
                    curStart = next.startMillis
                    curEnd = next.endMillis
                    curMaxCount = next.count
                }
            }
            total += curMaxCount
            return total
        }
    }

    /**
     * Reads step history for the past N days.
     */
    suspend fun readPastDaysSteps(days: Int): Map<LocalDate, Long> {
        val result = mutableMapOf<LocalDate, Long>()
        val today = LocalDate.now()
        for (i in 0 until days) {
            val date = today.minusDays(i.toLong())
            result[date] = readStepsForDate(date)
        }
        return result
    }
}

