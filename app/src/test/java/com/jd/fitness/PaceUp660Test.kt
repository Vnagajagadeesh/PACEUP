package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp660Test {

    @Test
    fun `habit consistency percentage handles edge cases safely`() {
        assertEquals(0, PaceUpLifestyleIntelligence.computeHabitConsistencyPct(-1, 5))
        assertEquals(100, PaceUpLifestyleIntelligence.computeHabitConsistencyPct(6, 5))
        assertEquals(0, PaceUpLifestyleIntelligence.computeHabitConsistencyPct(2, 0))
    }

    @Test
    fun `hydration goal is suggested when steps are adequate but water is low`() {
        val ctx = PaceUpUserContext(7000, 10000, 1500, 2000, 60f, 800, 2500, 2, 4, 2)
        val goal = PaceUpLifestyleIntelligence.suggestNextGoal(ctx, PaceUpExperienceLevel.INTERMEDIATE)
        assertEquals("Hydration", goal.category)
        assertEquals(2500, goal.targetValue)
    }
}
