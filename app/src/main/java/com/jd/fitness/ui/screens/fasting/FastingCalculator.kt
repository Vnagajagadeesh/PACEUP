package com.jd.fitness.ui.screens.fasting

import com.jd.fitness.data.local.entity.FastingEntity
import com.jd.fitness.data.local.entity.FastingState
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

sealed class FastingIntervalValidation {
    object Valid : FastingIntervalValidation()
    data class Invalid(val reason: String) : FastingIntervalValidation()
}

object FastingCalculator {

    private const val MAX_FAST_HOURS = 168L // 7 days safety bound

    fun validateInterval(startMillis: Long, endMillis: Long?): FastingIntervalValidation {
        if (startMillis <= 0L) {
            return FastingIntervalValidation.Invalid("Start time must be a valid date and time.")
        }
        if (endMillis != null) {
            if (endMillis <= startMillis) {
                return FastingIntervalValidation.Invalid("End time must be after start time.")
            }
            val durationHours = Duration.ofMillis(endMillis - startMillis).toHours()
            if (durationHours > MAX_FAST_HOURS) {
                return FastingIntervalValidation.Invalid("Duration cannot exceed $MAX_FAST_HOURS hours in a single entry.")
            }
        }
        return FastingIntervalValidation.Valid
    }

    fun hasOverlap(
        candidateStart: Long,
        candidateEnd: Long?,
        existingSessions: List<FastingEntity>,
        excludeSessionId: Long? = null
    ): Boolean {
        val effEnd = candidateEnd ?: Long.MAX_VALUE
        return existingSessions
            .filter { it.id != excludeSessionId && it.state != FastingState.CANCELLED }
            .any { other ->
                val otherEnd = other.endTime ?: Long.MAX_VALUE
                candidateStart < otherEnd && effEnd > other.startTime
            }
    }

    fun calculateDurationMillis(startMillis: Long, endMillis: Long): Long {
        return (endMillis - startMillis).coerceAtLeast(0L)
    }

    fun formatHms(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun formatDurationSummary(millis: Long): String {
        val totalMinutes = (millis / 60_000L).coerceAtLeast(0L)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return "${hours}h ${minutes}m"
    }

    fun formatInZone(
        epochMillis: Long,
        timeZoneId: String,
        use24Hour: Boolean = true
    ): String {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrDefault(ZoneId.systemDefault())
        val pattern = if (use24Hour) "MMM d, HH:mm" else "MMM d, h:mm a"
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault()).withZone(zone)
        return formatter.format(Instant.ofEpochMilli(epochMillis))
    }

    fun getZoneShortName(timeZoneId: String): String {
        val zone = runCatching { ZoneId.of(timeZoneId) }.getOrDefault(ZoneId.systemDefault())
        return zone.id
    }

    fun getEducationalStageIndex(elapsedHours: Double): Int = when {
        elapsedHours < 4.0 -> 1
        elapsedHours < 8.0 -> 2
        elapsedHours < 12.0 -> 3
        elapsedHours < 16.0 -> 4
        else -> 5
    }
}
