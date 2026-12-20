package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachingStyle
import com.jd.fitness.data.intelligence.PaceUpExperienceLevel
import com.jd.fitness.data.intelligence.PaceUpIntelligenceEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp760Test {
    @Test
    fun ecosystemSnapshot_formatsTopPriorityWithStyleAndGoal() {
        val ctx = PaceUpUserContext(
            todaySteps = 3000,
            stepGoal = 10000,
            caloriesConsumed = 1200,
            calorieGoal = 2000,
            proteinG = 60f,
            waterMl = 1000,
            waterGoalMl = 2500,
            workoutsLast7Days = 2,
            completedHabits = 1,
            totalHabits = 3
        )
        val snapshot = PaceUpIntelligenceEngine.buildEcosystemSnapshot(
            ctx = ctx,
            level = PaceUpExperienceLevel.INTERMEDIATE,
            recoveryScore = 72,
            coachingStyle = PaceUpCoachingStyle.ENCOURAGING,
            primaryGoal = "Consistency"
        )
        assertTrue(snapshot.formattedTopPriority.startsWith("[Consistency] Keep going"))
    }

    @Test
    fun dashboardUiState_propagatesCoachingStyleAndGoalToSnapshot() {
        val state = DashboardUiState(
            todaySteps = 2500,
            preferences = AppUserPreferences(
                coachingStyle = "DIRECT",
                primaryGoal = "Endurance"
            )
        )
        val snapshot = state.buildEcosystemSnapshot()
        assertTrue(snapshot.formattedTopPriority.startsWith("[Endurance] Focus:"))
    }
}
