package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpLifestyleIntelligence
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp680Test {

    @Test
    fun `evaluateGoalByCategory maps real user context metrics accurately`() {
        val ctx = PaceUpUserContext(
            todaySteps = 7500,
            stepGoal = 10000,
            caloriesConsumed = 1500,
            calorieGoal = 2000,
            proteinG = 70f,
            waterMl = 2500,
            waterGoalMl = 2500,
            completedHabits = 3,
            totalHabits = 4,
            workoutsLast7Days = 2
        )
        val steps = PaceUpLifestyleIntelligence.evaluateGoalByCategory("Steps", ctx, 10000)
        assertEquals(75, steps.completionPct)
        assertEquals(75, steps.milestoneReached)

        val water = PaceUpLifestyleIntelligence.evaluateGoalByCategory("Hydration", ctx, 2500)
        assertEquals(100, water.completionPct)
        assertEquals("Completed", water.statusLabel)

        val unknown = PaceUpLifestyleIntelligence.evaluateGoalByCategory("Custom", ctx, 10)
        assertEquals(0, unknown.currentValue)
    }
}
