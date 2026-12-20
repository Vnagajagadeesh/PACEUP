package com.jd.fitness

import com.jd.fitness.data.intelligence.OnnxFoodClassifier
import com.jd.fitness.data.intelligence.PaceUpNutritionIntelligence
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp1010Test {
    @Test
    fun dashboardUiState_liveNutritionAndHydrationFlowIntoSnapshot() {
        val state = DashboardUiState(
            todaySteps = 4500,
            todayCalories = 1350,
            todayProteinG = 72f,
            todayWaterMl = 1800,
            workoutsLast7Days = 3
        )
        val snapshot = state.buildEcosystemSnapshot()
        assertEquals("1350/2000 kcal", snapshot.dailySummary.nutritionSummary)
        assertTrue(snapshot.hasRecordedActivity)
    }

    @Test
    fun onnxFoodLabels_mapToIndianFoodDatabaseEntries() {
        val mapped = OnnxFoodClassifier.mapLabelToIndianFood("vadapav")
        assertNotNull(mapped)
        val dbEntry = PaceUpNutritionIntelligence.indianFoodDatabase.find { it.name.contains("Vada", ignoreCase = true) }
        assertNotNull(dbEntry)
    }
}
