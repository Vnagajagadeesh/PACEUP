package com.jd.fitness

import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp730Test {
    @Test
    fun preferences_defaultExperienceLevel_isNonBlank() {
        val prefs = AppUserPreferences()
        assertTrue(prefs.experienceLevel.isNotBlank())
    }

    @Test
    fun dashboardSnapshot_adaptsWeeklyPlanToExperienceLevel() {
        val beginner = DashboardUiState(preferences = AppUserPreferences(experienceLevel = "BEGINNER"))
            .buildEcosystemSnapshot()
        val advanced = DashboardUiState(preferences = AppUserPreferences(experienceLevel = "ADVANCED"))
            .buildEcosystemSnapshot()
        assertTrue(beginner.weeklyTrainingPlan.isNotBlank())
        assertTrue(advanced.weeklyTrainingPlan.isNotBlank())
        assertTrue(beginner.weeklyTrainingPlan != advanced.weeklyTrainingPlan)
    }

    @Test
    fun dashboardSnapshot_unknownExperienceLevel_fallsBackSafelyToBeginner() {
        val fallback = DashboardUiState(preferences = AppUserPreferences(experienceLevel = "UNKNOWN"))
            .buildEcosystemSnapshot()
        val beginner = DashboardUiState(preferences = AppUserPreferences(experienceLevel = "BEGINNER"))
            .buildEcosystemSnapshot()
        assertEquals(beginner.weeklyTrainingPlan, fallback.weeklyTrainingPlan)
    }
}
