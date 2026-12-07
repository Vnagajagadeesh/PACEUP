package com.jd.fitness

import com.jd.fitness.data.local.entity.FastingEntity
import com.jd.fitness.data.local.entity.FastingState
import com.jd.fitness.ui.screens.fasting.FastingCalculator
import com.jd.fitness.ui.screens.fasting.FastingIntervalValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class FastingCalculationTest {

    @Test
    fun testTimerFormatting() {
        assertEquals("00:00:00", FastingCalculator.formatHms(0))
        assertEquals("00:01:05", FastingCalculator.formatHms(65))
        assertEquals("01:30:15", FastingCalculator.formatHms(5415))
        assertEquals("16:00:00", FastingCalculator.formatHms(16 * 3600L))
        assertEquals("23:45:12", FastingCalculator.formatHms(23 * 3600L + 45 * 60 + 12))
    }

    @Test
    fun testProgressPercentage() {
        val targetHours = 16
        val targetSeconds = targetHours * 3600L

        val halfProgress = ((8 * 3600L).toFloat() / targetSeconds).coerceIn(0f, 1f)
        assertEquals(0.5f, halfProgress, 0.001f)

        val fullProgress = ((16 * 3600L).toFloat() / targetSeconds).coerceIn(0f, 1f)
        assertEquals(1.0f, fullProgress, 0.001f)

        val overProgress = ((20 * 3600L).toFloat() / targetSeconds).coerceIn(0f, 1f)
        assertEquals(1.0f, overProgress, 0.001f)
    }

    @Test
    fun testEducationalFastingStages() {
        assertEquals(1, FastingCalculator.getEducationalStageIndex(0.5))
        assertEquals(1, FastingCalculator.getEducationalStageIndex(3.9))
        assertEquals(2, FastingCalculator.getEducationalStageIndex(4.0))
        assertEquals(2, FastingCalculator.getEducationalStageIndex(7.5))
        assertEquals(3, FastingCalculator.getEducationalStageIndex(8.0))
        assertEquals(3, FastingCalculator.getEducationalStageIndex(11.9))
        assertEquals(4, FastingCalculator.getEducationalStageIndex(12.0))
        assertEquals(4, FastingCalculator.getEducationalStageIndex(15.9))
        assertEquals(5, FastingCalculator.getEducationalStageIndex(16.0))
        assertEquals(5, FastingCalculator.getEducationalStageIndex(23.5))
    }

    @Test
    fun testInvalidIntervalsRejected() {
        val base = 1_700_000_000_000L
        // Negative duration
        val neg = FastingCalculator.validateInterval(base, base - 1000L)
        assertTrue(neg is FastingIntervalValidation.Invalid)

        // Zero duration
        val zero = FastingCalculator.validateInterval(base, base)
        assertTrue(zero is FastingIntervalValidation.Invalid)

        // Exceeds 168h safety bound
        val tooLong = FastingCalculator.validateInterval(base, base + 200L * 3600_000L)
        assertTrue(tooLong is FastingIntervalValidation.Invalid)

        // Valid 16h interval
        val valid = FastingCalculator.validateInterval(base, base + 16L * 3600_000L)
        assertTrue(valid is FastingIntervalValidation.Valid)
    }

    @Test
    fun testOverlappingAndDuplicateSessionDetection() {
        val base = 1_700_000_000_000L
        val existing = listOf(
            FastingEntity(
                id = 1L,
                startTime = base,
                endTime = base + 16L * 3600_000L,
                state = FastingState.COMPLETED
            ),
            FastingEntity(
                id = 2L,
                startTime = base + 24L * 3600_000L,
                endTime = base + 40L * 3600_000L,
                state = FastingState.CANCELLED
            )
        )

        // Overlaps session 1
        assertTrue(
            FastingCalculator.hasOverlap(
                candidateStart = base + 8L * 3600_000L,
                candidateEnd = base + 20L * 3600_000L,
                existingSessions = existing
            )
        )

        // Editing session 1 itself should NOT count as self-overlap
        assertFalse(
            FastingCalculator.hasOverlap(
                candidateStart = base + 1L * 3600_000L,
                candidateEnd = base + 15L * 3600_000L,
                existingSessions = existing,
                excludeSessionId = 1L
            )
        )

        // Cancelled session 2 does NOT block new entry in same slot
        assertFalse(
            FastingCalculator.hasOverlap(
                candidateStart = base + 25L * 3600_000L,
                candidateEnd = base + 38L * 3600_000L,
                existingSessions = existing
            )
        )
    }

    @Test
    fun testDstTransitionDurationAccuracy() {
        // US Eastern Spring Forward: 2026-03-08 01:00 EST -> 2026-03-08 04:00 EDT (2 real hours elapsed, not 3)
        val nyZone = ZoneId.of("America/New_York")
        val start = ZonedDateTime.of(2026, 3, 8, 1, 0, 0, 0, nyZone).toInstant().toEpochMilli()
        val end = ZonedDateTime.of(2026, 3, 8, 4, 0, 0, 0, nyZone).toInstant().toEpochMilli()
        val elapsedMillis = FastingCalculator.calculateDurationMillis(start, end)
        assertEquals(2L * 3600_000L, elapsedMillis)
        assertEquals("2h 0m", FastingCalculator.formatDurationSummary(elapsedMillis))
    }

    @Test
    fun testTimeZonePreservationFormatting() {
        val utcInstant = ZonedDateTime.of(2026, 11, 12, 14, 30, 0, 0, ZoneId.of("UTC")).toInstant().toEpochMilli()
        val formattedUtc = FastingCalculator.formatInZone(utcInstant, "UTC", use24Hour = true)
        val formattedTokyo = FastingCalculator.formatInZone(utcInstant, "Asia/Tokyo", use24Hour = true)
        assertTrue(formattedUtc.contains("14:30"))
        assertTrue(formattedTokyo.contains("23:30"))
    }
}
