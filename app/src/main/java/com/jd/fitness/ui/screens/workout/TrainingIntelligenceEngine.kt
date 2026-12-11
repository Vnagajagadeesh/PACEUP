package com.jd.fitness.ui.screens.workout

import com.jd.fitness.data.local.entity.ExerciseEntity
import com.jd.fitness.data.local.entity.WorkoutSetEntity

enum class ProgressionAction {
    INCREASE_LOAD,
    MAINTAIN_LOAD,
    INSUFFICIENT_DATA
}

data class ExerciseStats(
    val totalSets: Int,
    val totalVolumeKg: Double,
    val maxWeightKg: Double,
    val maxReps: Int
)

data class ProgressionRecommendation(
    val exerciseName: String,
    val action: ProgressionAction,
    val suggestedWeightKg: Double?,
    val reason: String
)

/**
 * Deterministic, evidence-grounded Training Intelligence Engine for PACEUP 3.2.0.
 * Never fabricates workout records or prescribes unsafe loads.
 */
object TrainingIntelligenceEngine {

    fun filterExercises(
        exercises: List<ExerciseEntity>,
        query: String = "",
        muscleGroup: String? = null,
        equipment: String? = null
    ): List<ExerciseEntity> {
        val q = query.trim().lowercase()
        return exercises.filter { ex ->
            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.muscleGroup.lowercase().contains(q) ||
                ex.equipment.lowercase().contains(q)
            val matchesMuscle = muscleGroup.isNullOrBlank() ||
                ex.muscleGroup.equals(muscleGroup, ignoreCase = true)
            val matchesEquipment = equipment.isNullOrBlank() ||
                ex.equipment.equals(equipment, ignoreCase = true)
            matchesQuery && matchesMuscle && matchesEquipment
        }
    }

    fun calculateExerciseStats(sets: List<WorkoutSetEntity>): ExerciseStats {
        if (sets.isEmpty()) {
            return ExerciseStats(totalSets = 0, totalVolumeKg = 0.0, maxWeightKg = 0.0, maxReps = 0)
        }
        val volume = sets.sumOf { it.weightKg * it.reps }
        val maxWeight = sets.maxOf { it.weightKg }
        val maxReps = sets.maxOf { it.reps }
        return ExerciseStats(
            totalSets = sets.size,
            totalVolumeKg = volume,
            maxWeightKg = maxWeight,
            maxReps = maxReps
        )
    }

    fun suggestProgression(
        exerciseName: String,
        recentSets: List<WorkoutSetEntity>,
        experienceLevel: String = "Beginner"
    ): ProgressionRecommendation {
        if (recentSets.size < 2) {
            return ProgressionRecommendation(
                exerciseName = exerciseName,
                action = ProgressionAction.INSUFFICIENT_DATA,
                suggestedWeightKg = null,
                reason = "Log at least 2 sets of $exerciseName to generate a progression suggestion."
            )
        }
        val maxWeight = recentSets.maxOf { it.weightKg }
        val avgReps = recentSets.map { it.reps }.average()
        if (maxWeight <= 0.0) {
            return ProgressionRecommendation(
                exerciseName = exerciseName,
                action = ProgressionAction.MAINTAIN_LOAD,
                suggestedWeightKg = 0.0,
                reason = "Bodyweight/timed movement recorded (avg ${avgReps.toInt()} reps). Focus on form and rep consistency."
            )
        }
        return if (avgReps >= 10.0) {
            val increment = if (experienceLevel.equals("Beginner", ignoreCase = true)) 2.5 else 1.25
            ProgressionRecommendation(
                exerciseName = exerciseName,
                action = ProgressionAction.INCREASE_LOAD,
                suggestedWeightKg = maxWeight + increment,
                reason = "Averaged ${avgReps.toInt()} reps at up to $maxWeight kg; ready for a +$increment kg progression."
            )
        } else {
            ProgressionRecommendation(
                exerciseName = exerciseName,
                action = ProgressionAction.MAINTAIN_LOAD,
                suggestedWeightKg = maxWeight,
                reason = "Averaged ${avgReps.toInt()} reps at $maxWeight kg; maintain load until 10+ reps are consistent."
            )
        }
    }
}
