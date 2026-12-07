package com.jd.fitness

import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.ui.widget.WidgetDataFormatter
import com.jd.fitness.ui.widget.WidgetSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetDataTest {

    @Test
    fun testWidgetFormattingMetricAndImperial() {
        val metricSnap = WidgetSnapshot(
            completedHabits = 6,
            totalHabits = 10,
            steps = 7500,
            stepGoal = 10000,
            waterMl = 1500,
            workoutSessionsToday = 1,
            unitSystem = UnitSystem.METRIC,
            isStale = false
        )
        assertEquals("Habits: 6/10 (60%)", WidgetDataFormatter.formatHabitsLine(metricSnap))
        assertEquals("Steps: 7,500 / 10,000 (75%)", WidgetDataFormatter.formatStepsLine(metricSnap))
        assertTrue(WidgetDataFormatter.formatWaterAndWorkoutLine(metricSnap).contains("1.50 L"))
        assertTrue(WidgetDataFormatter.formatWaterAndWorkoutLine(metricSnap).contains("1 logged"))
        assertEquals("Synced", WidgetDataFormatter.formatUpdatedLabel(metricSnap))

        val staleImperial = metricSnap.copy(
            totalHabits = 0,
            workoutSessionsToday = 0,
            unitSystem = UnitSystem.IMPERIAL,
            isStale = true
        )
        assertEquals("Habits: No active habits", WidgetDataFormatter.formatHabitsLine(staleImperial))
        assertTrue(WidgetDataFormatter.formatWaterAndWorkoutLine(staleImperial).contains("fl oz"))
        assertTrue(WidgetDataFormatter.formatWaterAndWorkoutLine(staleImperial).contains("None yet"))
        assertEquals("Tap to refresh", WidgetDataFormatter.formatUpdatedLabel(staleImperial))
    }
}
