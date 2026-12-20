package com.jd.fitness

import com.jd.fitness.data.local.entity.RecoveryEntity
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp710Test {
    @Test
    fun dashboardUiState_emptyState_reportsNoRecordedActivity() {
        val state = DashboardUiState()
        val snapshot = state.buildEcosystemSnapshot()
        assertFalse(snapshot.hasRecordedActivity)
        assertEquals(0, snapshot.habitConsistencyPct)
        assertEquals("No meals logged", snapshot.dailySummary.nutritionSummary)
        assertEquals("No habits configured", snapshot.dailySummary.habitSummary)
    }

    @Test
    fun dashboardUiState_withStepsAndRecovery_buildsConsistentSnapshot() {
        val state = DashboardUiState(
            todaySteps = 5400,
            todayRecovery = RecoveryEntity(
                date = "2026-12-20",
                sleepHours = 7.5f,
                workoutDone = true
            )
        )
        val snapshot = state.buildEcosystemSnapshot()
        assertTrue(snapshot.hasRecordedActivity)
        assertTrue(snapshot.dailySummary.stepsSummary.contains("5400"))
        assertTrue(snapshot.actionPlan.priorities.isNotEmpty())
        assertTrue(snapshot.weeklyTrainingPlan.isNotBlank())
    }
}
