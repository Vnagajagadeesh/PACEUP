package com.jd.fitness.ui.widget

import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.ui.screens.nutrition.NutritionCalculator
import java.util.Locale

data class WidgetSnapshot(
    val completedHabits: Int,
    val totalHabits: Int,
    val steps: Int,
    val stepGoal: Int,
    val waterMl: Int,
    val workoutSessionsToday: Int,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val isStale: Boolean = false
)

object WidgetDataFormatter {

    fun formatHabitsLine(snapshot: WidgetSnapshot): String {
        if (snapshot.totalHabits <= 0) return "Habits: No active habits"
        val pct = ((snapshot.completedHabits.toFloat() / snapshot.totalHabits) * 100).toInt().coerceIn(0, 100)
        return "Habits: ${snapshot.completedHabits}/${snapshot.totalHabits} ($pct%)"
    }

    fun formatStepsLine(snapshot: WidgetSnapshot): String {
        val goal = snapshot.stepGoal.coerceAtLeast(1)
        val pct = ((snapshot.steps.toFloat() / goal) * 100).toInt().coerceIn(0, 100)
        return String.format(Locale.US, "Steps: %,d / %,d (%d%%)", snapshot.steps.coerceAtLeast(0), goal, pct)
    }

    fun formatWaterAndWorkoutLine(snapshot: WidgetSnapshot): String {
        val waterText = NutritionCalculator.formatWaterDisplay(snapshot.waterMl.coerceAtLeast(0), snapshot.unitSystem == UnitSystem.IMPERIAL)
        val workoutText = if (snapshot.workoutSessionsToday > 0) "${snapshot.workoutSessionsToday} logged" else "None yet"
        return "Water: $waterText  •  Workout: $workoutText"
    }

    fun formatUpdatedLabel(snapshot: WidgetSnapshot): String {
        return if (snapshot.isStale) "Tap to refresh" else "Synced"
    }
}
