package com.jd.fitness.ui.widget

import com.jd.fitness.data.preferences.ThemeMode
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
    val caloriesConsumed: Int = 0,
    val calorieGoal: Int = 2000,
    val weeklyWorkouts: Int = 0,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val themeMode: ThemeMode = ThemeMode.DARK_PREMIUM,
    val isStale: Boolean = false
)

data class WidgetThemePalette(
    val backgroundColor: Int,
    val titleColor: Int,
    val bodyColor: Int,
    val accentColor: Int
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

    fun formatCaloriesLine(snapshot: WidgetSnapshot): String {
        val goal = snapshot.calorieGoal.coerceAtLeast(1)
        return String.format(Locale.US, "Calories: %,d / %,d kcal", snapshot.caloriesConsumed.coerceAtLeast(0), goal)
    }

    fun formatCaloriesRemainingLine(snapshot: WidgetSnapshot): String {
        val remaining = (snapshot.calorieGoal - snapshot.caloriesConsumed).coerceAtLeast(0)
        return String.format(Locale.US, "Remaining: %,d kcal", remaining)
    }

    fun formatWaterAndWorkoutLine(snapshot: WidgetSnapshot): String {
        val waterText = NutritionCalculator.formatWaterDisplay(snapshot.waterMl.coerceAtLeast(0), snapshot.unitSystem == UnitSystem.IMPERIAL)
        val workoutText = if (snapshot.workoutSessionsToday > 0) "${snapshot.workoutSessionsToday} logged" else "None yet"
        return "Water: $waterText  •  Workout: $workoutText"
    }

    fun formatWeeklyLine(snapshot: WidgetSnapshot): String {
        return "Weekly Workouts: ${snapshot.weeklyWorkouts.coerceAtLeast(0)} sessions"
    }

    fun formatUpdatedLabel(snapshot: WidgetSnapshot): String {
        return if (snapshot.isStale) "Tap to refresh" else "Synced"
    }

    fun resolveThemePalette(themeMode: ThemeMode): WidgetThemePalette {
        return when (themeMode) {
            ThemeMode.MINIMALISTIC -> WidgetThemePalette(0xFFFAFAFA.toInt(), 0xFF111827.toInt(), 0xFF4B5563.toInt(), 0xFF111827.toInt())
            ThemeMode.LIGHT_MODERN, ThemeMode.LIGHT -> WidgetThemePalette(0xFFF8FAFC.toInt(), 0xFF0F172A.toInt(), 0xFF475569.toInt(), 0xFF2563EB.toInt())
            ThemeMode.AMOLED_BLACK, ThemeMode.AMOLED -> WidgetThemePalette(0xFF000000.toInt(), 0xFFF8FAFC.toInt(), 0xFF94A3B8.toInt(), 0xFF3B82F6.toInt())
            ThemeMode.NATURE_WELLNESS -> WidgetThemePalette(0xFFF4F7F4.toInt(), 0xFF142419.toInt(), 0xFF4B6352.toInt(), 0xFF15803D.toInt())
            ThemeMode.VIBRANT_FITNESS -> WidgetThemePalette(0xFF0F1117.toInt(), 0xFFF8FAFC.toInt(), 0xFF9CA3AF.toInt(), 0xFFF43F5E.toInt())
            ThemeMode.ELEGANT_PREMIUM -> WidgetThemePalette(0xFF0C0A14.toInt(), 0xFFF5F3FF.toInt(), 0xFFA79EC2.toInt(), 0xFFD4AF37.toInt())
            else -> WidgetThemePalette(0xFF0B1120.toInt(), 0xFFF8FAFC.toInt(), 0xFF94A3B8.toInt(), 0xFF22D3EE.toInt())
        }
    }
}
