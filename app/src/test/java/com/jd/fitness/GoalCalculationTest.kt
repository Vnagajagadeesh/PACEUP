package com.jd.fitness

import com.jd.fitness.data.local.entity.GoalEntity
import com.jd.fitness.ui.screens.goals.GoalCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalCalculationTest {

    @Test
    fun testGoalProgressAndMilestoneCalculation() {
        val goal = GoalEntity(
            id = 1,
            title = "Complete 40 Workouts",
            targetValue = 40,
            currentValue = 20,
            milestonesCount = 4
        )
        assertEquals(0.5f, GoalCalculator.calculateProgressFraction(goal), 0.001f)
        assertEquals(2, GoalCalculator.calculateMilestonesReached(goal))
    }

    @Test
    fun testEditingGoalPreservesHistoricalProgress() {
        val original = GoalEntity(
            id = 1,
            title = "Run 50 km",
            targetValue = 50,
            currentValue = 35,
            unitLabel = "km",
            milestonesCount = 5,
            isCompleted = false
        )
        // Raising target from 50 -> 100 must NOT reset currentValue (35)
        val raised = GoalCalculator.applyGoalEdit(
            existing = original,
            title = "Run 100 km",
            description = "Extended target",
            category = "Fitness",
            targetValue = 100,
            unitLabel = "km",
            milestonesCount = 4,
            targetDate = "2027-01-31"
        )
        assertEquals(35, raised.currentValue)
        assertFalse(raised.isCompleted)

        // Lowering target to 30 marks completed while preserving 35
        val lowered = GoalCalculator.applyGoalEdit(
            existing = original,
            title = "Run 30 km",
            description = "",
            category = "Fitness",
            targetValue = 30,
            unitLabel = "km",
            milestonesCount = 3,
            targetDate = ""
        )
        assertEquals(35, lowered.currentValue)
        assertTrue(lowered.isCompleted)
    }
}
