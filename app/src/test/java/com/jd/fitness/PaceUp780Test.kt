package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpIntelligenceEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp780Test {
    @Test
    fun readinessLabel_whenNoActivity_reportsNoActivityLoggedYet() {
        val snapshot = PaceUpIntelligenceEngine.buildEcosystemSnapshot(
            PaceUpUserContext(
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
        )
        assertEquals("No activity logged yet", PaceUpInsightsEngine.buildEcosystemReadinessLabel(snapshot))
    }

    @Test
    fun readinessLabel_whenActive_includesMomentumAndHabits() {
        val snapshot = PaceUpIntelligenceEngine.buildEcosystemSnapshot(
            PaceUpUserContext(
                todaySteps = 5000,
                stepGoal = 10000,
                caloriesConsumed = 0,
                calorieGoal = 2000,
                proteinG = 0f,
                waterMl = 0,
                waterGoalMl = 2500,
                workoutsLast7Days = 1,
                completedHabits = 1,
                totalHabits = 2
            )
        )
        val label = PaceUpInsightsEngine.buildEcosystemReadinessLabel(snapshot)
        assertTrue(label.contains("Momentum"))
        assertTrue(label.contains("50% habits"))
    }
}
