package com.jd.fitness

import com.jd.fitness.data.local.entity.ExerciseEntity
import com.jd.fitness.data.local.entity.WorkoutSetEntity
import com.jd.fitness.ui.screens.workout.ProgressionAction
import com.jd.fitness.ui.screens.workout.TrainingIntelligenceEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaceUp320TrainingIntelligenceTest {

    @Test
    fun filterExercises_filtersByQueryMuscleAndEquipment() {
        val exercises = listOf(
            ExerciseEntity(id = 1L, name = "Bench Press", muscleGroup = "Chest", equipment = "Barbell"),
            ExerciseEntity(id = 2L, name = "Push-Up", muscleGroup = "Chest", equipment = "Bodyweight"),
            ExerciseEntity(id = 3L, name = "Barbell Squat", muscleGroup = "Legs", equipment = "Barbell")
        )

        val chestBarbell = TrainingIntelligenceEngine.filterExercises(
            exercises = exercises,
            query = "press",
            muscleGroup = "Chest",
            equipment = "Barbell"
        )
        assertEquals(1, chestBarbell.size)
        assertEquals("Bench Press", chestBarbell.first().name)
    }

    @Test
    fun calculateExerciseStats_computesVolumeAndPersonalRecords() {
        val sets = listOf(
            WorkoutSetEntity(id = 1L, sessionId = 10L, exerciseId = 1L, exerciseName = "Bench Press", setNumber = 1, weightKg = 60.0, reps = 10),
            WorkoutSetEntity(id = 2L, sessionId = 10L, exerciseId = 1L, exerciseName = "Bench Press", setNumber = 2, weightKg = 65.0, reps = 8)
        )

        val stats = TrainingIntelligenceEngine.calculateExerciseStats(sets)
        assertEquals(2, stats.totalSets)
        assertEquals(1120.0, stats.totalVolumeKg, 0.01)
        assertEquals(65.0, stats.maxWeightKg, 0.01)
        assertEquals(10, stats.maxReps)
    }

    @Test
    fun suggestProgression_handlesInsufficientDataAndOverload() {
        val insufficient = TrainingIntelligenceEngine.suggestProgression(
            exerciseName = "Bench Press",
            recentSets = listOf(WorkoutSetEntity(id = 1L, sessionId = 1L, exerciseId = 1L, exerciseName = "Bench Press", setNumber = 1, weightKg = 60.0, reps = 10))
        )
        assertEquals(ProgressionAction.INSUFFICIENT_DATA, insufficient.action)
        assertNull(insufficient.suggestedWeightKg)

        val overload = TrainingIntelligenceEngine.suggestProgression(
            exerciseName = "Bench Press",
            recentSets = listOf(
                WorkoutSetEntity(id = 1L, sessionId = 1L, exerciseId = 1L, exerciseName = "Bench Press", setNumber = 1, weightKg = 60.0, reps = 10),
                WorkoutSetEntity(id = 2L, sessionId = 1L, exerciseId = 1L, exerciseName = "Bench Press", setNumber = 2, weightKg = 60.0, reps = 12)
            ),
            experienceLevel = "Beginner"
        )
        assertEquals(ProgressionAction.INCREASE_LOAD, overload.action)
        assertEquals(62.5, overload.suggestedWeightKg ?: 0.0, 0.01)
        assertTrue(overload.reason.contains("60.0 kg"))
    }
}
