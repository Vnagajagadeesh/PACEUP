package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp610Test {

    @Test
    fun `experience levels map to expected weekly session targets`() {
        assertEquals(3, PaceUpExperienceLevel.BEGINNER.targetSessionsPerWeek)
        assertEquals(4, PaceUpExperienceLevel.INTERMEDIATE.targetSessionsPerWeek)
        assertEquals(5, PaceUpExperienceLevel.ADVANCED.targetSessionsPerWeek)
    }

    @Test
    fun `daily action plan handles empty new-user context safely`() {
        val emptyCtx = PaceUpUserContext(0, 10000, 0, 2000, 0f, 0, 2500, 0, 0, 0)
        val plan = PaceUpCoachEngine.buildDailyActionPlan(emptyCtx)
        assertTrue(plan.priorities.isNotEmpty())
        assertTrue(plan.coachSummary.contains("Momentum 0/100"))
    }
}
