package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpRecoveryIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp620Test {

    @Test
    fun `progress and recovery handles zero baseline and trends safely`() {
        val zeroCtx = PaceUpUserContext(0, 10000, 0, 2000, 0f, 0, 2500, 0, 0, 0)
        val zeroSummary = PaceUpRecoveryIntelligence.buildProgressAndRecovery(zeroCtx, previousWeekWorkouts = 0)
        assertEquals("Building consistency", zeroSummary.consistencyLabel)
        assertTrue(zeroSummary.trendSummary.contains("No workouts"))
        assertTrue(zeroSummary.recoveryGuidance.contains("No recovery check-in"))

        val upCtx = zeroCtx.copy(workoutsLast7Days = 4, recoveryScore = 82)
        val upSummary = PaceUpRecoveryIntelligence.buildProgressAndRecovery(upCtx, previousWeekWorkouts = 2, weightDeltaKg = -0.6f)
        assertEquals("High consistency", upSummary.consistencyLabel)
        assertTrue(upSummary.trendSummary.contains("+2 session(s)"))
        assertTrue(upSummary.recoveryGuidance.contains("-0.6 kg"))
    }
}
