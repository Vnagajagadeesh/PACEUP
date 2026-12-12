package com.jd.fitness

import com.jd.fitness.data.intelligence.PaceUpInsightsEngine
import com.jd.fitness.data.intelligence.PaceUpUserContext
import com.jd.fitness.data.sync.SyncConflictPolicy
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp580Test {

    @Test
    fun `connected summary reflects real momentum, calories, and hydration`() {
        val ctx = PaceUpUserContext(
            todaySteps = 5000,
            stepGoal = 10000,
            caloriesConsumed = 1500,
            calorieGoal = 2000,
            proteinG = 70f,
            waterMl = 1500,
            waterGoalMl = 2500,
            completedHabits = 2,
            totalHabits = 4,
            workoutsLast7Days = 2
        )
        val summary = PaceUpInsightsEngine.buildConnectedSummary(ctx)
        assertTrue(summary.contains("Momentum 50/100"))
        assertTrue(summary.contains("500 kcal left"))
        assertTrue(summary.contains("1000 ml water left"))
    }

    @Test
    fun `shouldUploadLocal prevents redundant uploads of unchanged data`() {
        assertFalse(SyncConflictPolicy.shouldUploadLocal(localUpdatedMs = 1000L, lastSyncedMs = 1000L))
        assertTrue(SyncConflictPolicy.shouldUploadLocal(localUpdatedMs = 2000L, lastSyncedMs = 1000L))
    }
}
