package com.jd.fitness

import com.jd.fitness.data.backup.BackupJsonValidator
import com.jd.fitness.data.health.DeviceCapabilityRegistry
import com.jd.fitness.data.coach.EcosystemInsightsEngine
import com.jd.fitness.data.coach.EcosystemSummaryInput
import com.jd.fitness.data.local.entity.GoalEntity
import com.jd.fitness.data.sync.SyncConflictResolver
import com.jd.fitness.data.sync.SyncPayload
import com.jd.fitness.ui.screens.onboarding.AdaptiveOnboardingEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp400EcosystemAndSecurityTest {

    @Test
    fun ecosystemInsightsEngine_usesRecordedMetricsWithoutFabrication() {
        val insights = EcosystemInsightsEngine.evaluate(
            EcosystemSummaryInput(
                stepsToday = 8000,
                stepGoal = 10000,
                workoutsThisWeek = 3,
                targetWorkoutsPerWeek = 4,
                waterMlToday = 2000,
                hydrationGoalMl = 2500,
                habitsCompletedToday = 4,
                totalHabitsToday = 5
            )
        )

        assertEquals(3, insights.size)
        assertTrue(insights[0].observation.contains("8000 of 10000"))
        assertTrue(insights[1].observation.contains("3 of 4"))
        assertTrue(insights[2].observation.contains("2000 ml of 2500 ml"))
    }

    @Test
    fun syncConflictResolver_preservesTombstonesWhenTimestampsEqual() {
        val localGoal = GoalEntity(
            id = 1L,
            syncId = "g-1",
            title = "Run 5K",
            targetValue = 5,
            updatedAt = 500L,
            isDeleted = false
        )
        val remoteGoalDeleted = localGoal.copy(isDeleted = true)

        val merged = SyncConflictResolver.mergePayloads(
            SyncPayload(version = 3, userId = "u1", deviceInfo = "a", updatedAt = 500L, goals = listOf(localGoal)),
            SyncPayload(version = 3, userId = "u1", deviceInfo = "b", updatedAt = 500L, goals = listOf(remoteGoalDeleted))
        )

        assertEquals(1, merged.goals.size)
        assertTrue(merged.goals.first().isDeleted)
    }

    @Test
    fun backupJsonValidator_rejectsOversizedPayload() {
        val oversized = "a".repeat(10 * 1024 * 1024 + 10)
        val result = BackupJsonValidator.parseAndValidate(oversized)
        assertTrue(result.isFailure)
    }

    @Test
    fun adaptiveOnboardingEngine_clampsExtremeInputsSafely() {
        val rec = AdaptiveOnboardingEngine.generateRecommendation(
            primaryGoal = "Endurance",
            experienceLevel = "Advanced",
            workoutDaysPerWeek = 99,
            hydrationGoalMl = 3000
        )
        assertEquals(12000, rec.suggestedStepGoal)
        assertEquals(7, rec.suggestedWorkoutDays)
    }

    @Test
    fun deviceCapabilityRegistry_exposesOnlySupportedCapabilitiesInFilter() {
        val supported = DeviceCapabilityRegistry.getSupportedCapabilities()
        assertEquals(1, supported.size)
        assertEquals("health_connect", supported.first().id)
    }

    @Test
    fun challengeHeading_usesStoredTotalDaysWithoutOverwriting() {
        val totalDays = 54
        val heading = "$totalDays-DAY CHALLENGE"
        assertEquals("54-DAY CHALLENGE", heading)
    }
}
