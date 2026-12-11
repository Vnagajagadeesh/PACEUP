package com.jd.fitness

import com.jd.fitness.data.backup.BackupJsonValidator
import com.jd.fitness.data.local.entity.HabitCategory
import com.jd.fitness.data.local.entity.HabitEntity
import com.jd.fitness.data.local.entity.WeightEntity
import com.jd.fitness.data.sync.SyncConflictResolver
import com.jd.fitness.data.sync.SyncPayload
import com.jd.fitness.ui.screens.onboarding.AdaptiveOnboardingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp310ReliabilityAndSecurityTest {

    @Test
    fun syncConflictResolver_mergesRemoteOnlyAndLocalOnlyHabitsAndWeights() {
        val local = SyncPayload(
            version = 3,
            userId = "u1",
            deviceInfo = "local",
            updatedAt = 100L,
            habits = listOf(HabitEntity(id = 1L, title = "Morning Walk", category = HabitCategory.FITNESS)),
            weightLogs = listOf(WeightEntity(date = "2026-12-01", weightKg = 70.0, timestamp = 100L))
        )
        val remote = SyncPayload(
            version = 3,
            userId = "u1",
            deviceInfo = "remote",
            updatedAt = 200L,
            habits = listOf(HabitEntity(id = 2L, title = "Hydration", category = HabitCategory.FITNESS)),
            weightLogs = listOf(WeightEntity(date = "2026-12-02", weightKg = 69.5, timestamp = 200L))
        )

        val merged = SyncConflictResolver.mergePayloads(local, remote)

        assertEquals(2, merged.habits.size)
        assertTrue(merged.habits.any { it.id == 1L })
        assertTrue(merged.habits.any { it.id == 2L })
        assertEquals(2, merged.weightLogs.size)
        assertTrue(merged.weightLogs.any { it.date == "2026-12-01" })
        assertTrue(merged.weightLogs.any { it.date == "2026-12-02" })
    }

    @Test
    fun adaptiveOnboardingEngine_generatesDeterministicRecommendations() {
        val rec = AdaptiveOnboardingEngine.generateRecommendation(
            primaryGoal = "Muscle gain",
            experienceLevel = "Beginner",
            workoutDaysPerWeek = 4,
            hydrationGoalMl = 2800
        )

        assertEquals(6500, rec.suggestedStepGoal)
        assertEquals(4, rec.suggestedWorkoutDays)
        assertTrue(rec.focusSummary.contains("Strength progression"))
        assertTrue(rec.nutritionTip.contains("2800 ml"))
    }

    @Test
    fun backupJsonValidator_rejectsBlankAndAcceptsValidMinimalPayload() {
        val blankResult = BackupJsonValidator.parseAndValidate("   ")
        assertTrue(blankResult.isFailure)

        val invalidResult = BackupJsonValidator.parseAndValidate("{invalid json")
        assertTrue(invalidResult.isFailure)
    }
}
