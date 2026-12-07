package com.jd.fitness.ui.screens.workout

import com.jd.fitness.data.local.entity.WorkoutSetEntity
import com.jd.fitness.data.preferences.UnitSystem
import java.util.Locale

object WorkoutCalculator {

    private const val KG_TO_LB = 2.20462

    fun calculateTotalVolumeKg(sets: List<WorkoutSetEntity>): Double {
        return sets.filter { it.isCompleted }.sumOf { it.weightKg.coerceAtLeast(0.0) * it.reps.coerceAtLeast(0) }
    }

    fun calculatePersonalRecordKg(sets: List<WorkoutSetEntity>, exerciseId: Long): Double {
        return sets.filter { it.exerciseId == exerciseId && it.isCompleted }
            .maxOfOrNull { it.weightKg } ?: 0.0
    }

    fun estimateOneRepMaxKg(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }

    fun toDisplayWeight(kg: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.IMPERIAL) kg * KG_TO_LB else kg
    }

    fun toCanonicalKg(displayWeight: Double, unitSystem: UnitSystem): Double {
        return if (unitSystem == UnitSystem.IMPERIAL) displayWeight / KG_TO_LB else displayWeight
    }

    fun formatRestSeconds(seconds: Int): String {
        val safe = seconds.coerceAtLeast(0)
        val m = safe / 60
        val s = safe % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }
}
