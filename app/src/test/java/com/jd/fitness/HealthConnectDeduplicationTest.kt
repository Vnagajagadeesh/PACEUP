package com.jd.fitness

import com.jd.fitness.data.backup.FitnessExportBackup
import com.jd.fitness.data.health.HealthConnectManager
import com.jd.fitness.data.health.StepInterval
import com.jd.fitness.data.local.entity.WeightEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthConnectDeduplicationTest {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    @Test
    fun testOverlappingStepIntervalsDeduplicated() {
        val intervals = listOf(
            // Phone sensor: 08:00 - 09:00 = 1200 steps
            StepInterval(startMillis = 1000L, endMillis = 5000L, count = 1200L),
            // Watch sensor overlapping 08:15 - 08:45 = 1350 steps (higher count kept, not summed!)
            StepInterval(startMillis = 2000L, endMillis = 4000L, count = 1350L),
            // Separate afternoon walk: 17:00 - 18:00 = 2500 steps
            StepInterval(startMillis = 10000L, endMillis = 15000L, count = 2500L)
        )
        val total = HealthConnectManager.deduplicateStepIntervals(intervals)
        assertEquals(3850L, total)
    }

    @Test
    fun testEmptyAndInvalidStepIntervals() {
        assertEquals(0L, HealthConnectManager.deduplicateStepIntervals(emptyList()))
        val invalid = listOf(
            StepInterval(startMillis = 5000L, endMillis = 2000L, count = 500L), // end < start
            StepInterval(startMillis = 1000L, endMillis = 2000L, count = 0L)
        )
        assertEquals(0L, HealthConnectManager.deduplicateStepIntervals(invalid))
    }

    @Test
    fun testBackupRoundTripSerialization() {
        val original = FitnessExportBackup(
            app = "Cadence",
            exportVersion = 2,
            userName = "Alex",
            weightLogs = listOf(WeightEntity(id = 1, weightKg = 72.5, date = "2026-12-07"))
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<FitnessExportBackup>(encoded)
        assertEquals("Cadence", decoded.app)
        assertEquals("Alex", decoded.userName)
        assertEquals(1, decoded.weightLogs.size)
        assertEquals(72.5, decoded.weightLogs.first().weightKg, 0.001)
    }
}
