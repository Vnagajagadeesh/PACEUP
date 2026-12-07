package com.jd.fitness

import com.jd.fitness.data.local.entity.WorkoutSetEntity
import com.jd.fitness.data.preferences.UnitSystem
import com.jd.fitness.ui.screens.workout.WorkoutCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutCalculationTest {

    @Test
    fun testVolumeAndPersonalRecordCalculation() {
        val sets = listOf(
            WorkoutSetEntity(id = 1, sessionId = 1, exerciseId = 2, exerciseName = "Bench Press", setNumber = 1, reps = 10, weightKg = 60.0, isCompleted = true),
            WorkoutSetEntity(id = 2, sessionId = 1, exerciseId = 2, exerciseName = "Bench Press", setNumber = 2, reps = 8, weightKg = 70.0, isCompleted = true),
            WorkoutSetEntity(id = 3, sessionId = 1, exerciseId = 2, exerciseName = "Bench Press", setNumber = 3, reps = 6, weightKg = 80.0, isCompleted = false)
        )
        // Completed volume: (10 * 60) + (8 * 70) = 600 + 560 = 1160.0 kg
        assertEquals(1160.0, WorkoutCalculator.calculateTotalVolumeKg(sets), 0.01)
        assertEquals(70.0, WorkoutCalculator.calculatePersonalRecordKg(sets, exerciseId = 2), 0.01)
    }

    @Test
    fun testOneRepMaxEstimateAndUnitConversion() {
        // 100 kg x 5 reps -> 100 * (1 + 5/30) = 116.67 kg
        assertEquals(116.67, WorkoutCalculator.estimateOneRepMaxKg(100.0, 5), 0.05)
        assertEquals(100.0, WorkoutCalculator.estimateOneRepMaxKg(100.0, 1), 0.01)

        val lb = WorkoutCalculator.toDisplayWeight(100.0, UnitSystem.IMPERIAL)
        assertEquals(220.462, lb, 0.01)
        val backToKg = WorkoutCalculator.toCanonicalKg(lb, UnitSystem.IMPERIAL)
        assertEquals(100.0, backToKg, 0.01)
    }

    @Test
    fun testRestTimerFormatting() {
        assertEquals("01:30", WorkoutCalculator.formatRestSeconds(90))
        assertEquals("00:00", WorkoutCalculator.formatRestSeconds(-5))
    }
}
