package com.jd.fitness

import com.jd.fitness.data.intelligence.OnnxFoodClassifier
import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.components.PaceUpThemePalette
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp1000Test {
    @Test
    fun ecosystem1000_allCoreContractsHold() {
        assertEquals(9, PaceUpThemePalette.entries.size)
        val snapshot = DashboardUiState(
            todaySteps = 7500,
            preferences = AppUserPreferences(themePalette = "FOREST", coachingStyle = "DIRECT")
        ).buildEcosystemSnapshot()
        assertTrue(snapshot.hasRecordedActivity)
        val pred = OnnxFoodClassifier.classifyLogits(FloatArray(10) { 0f }.apply { this[1] = 5f })
        assertEquals("vadapav", pred.label)
        assertTrue(pred.requiresUserConfirmation)
    }
}
