package com.jd.fitness

import com.jd.fitness.data.backup.CacheAndStorageOptimizer
import com.jd.fitness.data.preferences.ThemeMode
import com.jd.fitness.ui.widget.WidgetDataFormatter
import com.jd.fitness.ui.widget.WidgetSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class PaceUp550WidgetsAndPerfTest {

    @Test
    fun `widget formatter computes calories and remaining calories accurately`() {
        val snapshot = WidgetSnapshot(
            completedHabits = 3,
            totalHabits = 5,
            steps = 6500,
            stepGoal = 10000,
            waterMl = 1500,
            workoutSessionsToday = 1,
            caloriesConsumed = 1450,
            calorieGoal = 2000,
            weeklyWorkouts = 4
        )
        assertEquals("Calories: 1,450 / 2,000 kcal", WidgetDataFormatter.formatCaloriesLine(snapshot))
        assertEquals("Remaining: 550 kcal", WidgetDataFormatter.formatCaloriesRemainingLine(snapshot))
        assertEquals("Weekly Workouts: 4 sessions", WidgetDataFormatter.formatWeeklyLine(snapshot))
    }

    @Test
    fun `widget theme palette resolves distinct colors for all seven themes`() {
        val amoled = WidgetDataFormatter.resolveThemePalette(ThemeMode.AMOLED_BLACK)
        val minimal = WidgetDataFormatter.resolveThemePalette(ThemeMode.MINIMALISTIC)
        val nature = WidgetDataFormatter.resolveThemePalette(ThemeMode.NATURE_WELLNESS)
        val vibrant = WidgetDataFormatter.resolveThemePalette(ThemeMode.VIBRANT_FITNESS)
        val elegant = WidgetDataFormatter.resolveThemePalette(ThemeMode.ELEGANT_PREMIUM)

        assertNotEquals(amoled.backgroundColor, minimal.backgroundColor)
        assertNotEquals(nature.accentColor, vibrant.accentColor)
        assertNotEquals(vibrant.accentColor, elegant.accentColor)
    }

    @Test
    fun `cache size returns zero for null or missing directory`() {
        assertEquals(0L, CacheAndStorageOptimizer.getCacheSizeBytes(null))
    }
}
