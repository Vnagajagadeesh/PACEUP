package com.jd.fitness

import androidx.compose.ui.graphics.Color
import com.jd.fitness.data.intelligence.OnnxFoodClassifier
import com.jd.fitness.data.preferences.AppUserPreferences
import com.jd.fitness.ui.components.PaceUpThemePalette
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import com.jd.fitness.ui.theme.colorSchemeForPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp900Test {
    @Test
    fun ecosystem900_themesFoodAiAndDashboardWorkTogether() {
        assertEquals(9, PaceUpThemePalette.entries.size)
        assertEquals(Color.Black, colorSchemeForPalette(PaceUpThemePalette.AMOLED).background)

        val snapshot = DashboardUiState(
            todaySteps = 6000,
            preferences = AppUserPreferences(themePalette = "OCEAN", coachingStyle = "ENCOURAGING")
        ).buildEcosystemSnapshot()
        assertTrue(snapshot.hasRecordedActivity)
        assertTrue(snapshot.formattedTopPriority.startsWith("Keep going"))

        val logits = FloatArray(10) { 0f }.apply { this[7] = 5f } // pavbhaji
        val pred = OnnxFoodClassifier.classifyLogits(logits)
        assertEquals("pavbhaji", pred.label)
        assertEquals("Pav Bhaji", pred.alternatives.first().matchedFoodName)
    }
}
