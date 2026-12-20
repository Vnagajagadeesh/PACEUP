package com.jd.fitness

import com.jd.fitness.data.local.entity.HabitCategory
import com.jd.fitness.data.local.entity.HabitEntity
import com.jd.fitness.ui.screens.dashboard.DashboardUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp720Test {
    @Test
    fun dailyActionCenter_withCompletedHabits_reflectsMomentumAndPriority() {
        val habits = listOf(
            HabitEntity(id = 1, title = "Hydrate", category = HabitCategory.FITNESS) to true,
            HabitEntity(id = 2, title = "Walk", category = HabitCategory.FITNESS) to false
        )
        val state = DashboardUiState(todaySteps = 4000, habits = habits)
        val snapshot = state.buildEcosystemSnapshot()
        assertEquals(50, snapshot.habitConsistencyPct)
        assertTrue(snapshot.dailySummary.momentumScore > 0)
        assertTrue(snapshot.dailySummary.topPriority.isNotBlank())
    }
}
