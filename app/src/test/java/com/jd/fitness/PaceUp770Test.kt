package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpCoachEngine
import com.jd.fitness.data.intelligence.PaceUpCoachingStyle
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp770Test {
    @Test
    fun dashboardUiState_usesSavedHydrationGoalInEcosystemSnapshot() {
        val state = DashboardUiState(
            preferences = AppUserPreferences(hydrationGoalMl = 3200)
        )
        val snapshot = state.buildEcosystemSnapshot()
        assertTrue(snapshot.actionPlan.coachSummary.contains("3200 ml water left"))
    }

    @Test
    fun coachEngine_buildPersonalizedActionPlan_formatsSummary() {
        val ctx = PaceUpUserContext(
            todaySteps = 1000,
            stepGoal = 10000,
            caloriesConsumed = 0,
            calorieGoal = 2000,
            proteinG = 0f,
            waterMl = 500,
            waterGoalMl = 3000,
            workoutsLast7Days = 0,
            completedHabits = 0,
            totalHabits = 0
        )
        val plan = PaceUpCoachEngine.buildPersonalizedActionPlan(
            ctx = ctx,
            style = PaceUpCoachingStyle.DIRECT,
            primaryGoal = "Hydration"
        )
        assertTrue(plan.coachSummary.startsWith("[Hydration] Focus:"))
    }
}
