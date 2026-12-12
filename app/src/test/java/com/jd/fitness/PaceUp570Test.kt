package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Test

class PaceUp570Test {

    @Test
    fun `weekly momentum computes deterministic 0 to 100 score from real data`() {
        val ctx = PaceUpUserContext(
            todaySteps = 10000,
            stepGoal = 10000,
            caloriesConsumed = 1800,
            calorieGoal = 2000,
            proteinG = 80f,
            waterMl = 2000,
            completedHabits = 5,
            totalHabits = 5,
            workoutsLast7Days = 4
        )
        assertEquals(100, PaceUpInsightsEngine.computeWeeklyMomentum(ctx))

        val emptyCtx = PaceUpUserContext(0, 10000, 0, 2000, 0f, 0, 2500, 0, 0, 0)
        assertEquals(0, PaceUpInsightsEngine.computeWeeklyMomentum(emptyCtx))
    }
}
