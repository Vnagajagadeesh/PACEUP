package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpIntelligenceEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp700Test {
    @Test
    fun ecosystemSnapshot_withRecordedActivity_unifiesSummaryAndPlan() {
        val ctx = PaceUpUserContext(
            todaySteps = 6500,
            stepGoal = 10000,
            caloriesConsumed = 1400,
            calorieGoal = 2000,
            proteinG = 90f,
            waterMl = 1500,
            waterGoalMl = 2500,
            workoutsLast7Days = 3,
            completedHabits = 2,
            totalHabits = 4
        )
        val snapshot = PaceUpIntelligenceEngine.buildEcosystemSnapshot(
            ctx = ctx,
            level = PaceUpExperienceLevel.INTERMEDIATE,
            recoveryScore = 80
        )
        assertTrue(snapshot.hasRecordedActivity)
        assertEquals(50, snapshot.habitConsistencyPct)
        assertTrue(snapshot.dailySummary.stepsSummary.contains("6500"))
        assertTrue(snapshot.actionPlan.priorities.isNotEmpty())
        assertTrue(snapshot.weeklyTrainingPlan.isNotBlank())
    }

    @Test
    fun ecosystemSnapshot_withZeroActivity_marksNoRecordedActivity() {
        val ctx = PaceUpUserContext(
            todaySteps = 0,
            stepGoal = 10000,
            caloriesConsumed = 0,
            calorieGoal = 2000,
            proteinG = 0f,
            waterMl = 0,
            waterGoalMl = 2500,
            workoutsLast7Days = 0,
            completedHabits = 0,
            totalHabits = 0
        )
        val snapshot = PaceUpIntelligenceEngine.buildEcosystemSnapshot(ctx)
        assertFalse(snapshot.hasRecordedActivity)
        assertEquals(0, snapshot.habitConsistencyPct)
        assertEquals("No meals logged", snapshot.dailySummary.nutritionSummary)
        assertEquals("No habits configured", snapshot.dailySummary.habitSummary)
    }
}
