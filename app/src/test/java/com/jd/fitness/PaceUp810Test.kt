package com.jd.fitness

import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp810Test {
    @Test
    fun dashboardMascotState_distinguishesRestingVsActive() {
        val resting = DashboardUiState(todaySteps = 0, preferences = AppUserPreferences())
            .buildEcosystemSnapshot()
        val active = DashboardUiState(todaySteps = 3500, preferences = AppUserPreferences())
            .buildEcosystemSnapshot()
        assertFalse(resting.hasRecordedActivity)
        assertTrue(active.hasRecordedActivity)
    }
}
