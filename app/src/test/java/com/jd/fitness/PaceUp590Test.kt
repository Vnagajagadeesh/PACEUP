package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp590Test {

    @Test
    fun `personal coach builds deterministic daily action plan`() {
        val ctx = PaceUpUserContext(
            todaySteps = 3000,
            stepGoal = 10000,
            caloriesConsumed = 1100,
            calorieGoal = 2000,
            proteinG = 30f,
            waterMl = 500,
            completedHabits = 1,
            totalHabits = 4,
            workoutsLast7Days = 0,
            recoveryScore = 40
        )
        val plan = PaceUpCoachEngine.buildDailyActionPlan(ctx)
        assertTrue(plan.priorities.isNotEmpty())
        assertTrue(plan.coachSummary.contains("Momentum"))
    }
}
