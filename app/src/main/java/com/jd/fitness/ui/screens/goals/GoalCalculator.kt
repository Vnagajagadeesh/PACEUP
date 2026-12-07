package com.jd.fitness.ui.screens.goals

import com.jd.fitness.data.local.entity.GoalEntity

object GoalCalculator {

    fun calculateProgressFraction(goal: GoalEntity): Float {
        if (goal.targetValue <= 0) return 0f
        return (goal.currentValue.toFloat() / goal.targetValue.toFloat()).coerceIn(0f, 1f)
    }

    fun calculateMilestonesReached(goal: GoalEntity): Int {
        val count = goal.milestonesCount.coerceAtLeast(1)
        val fraction = calculateProgressFraction(goal)
        return (fraction * count).toInt().coerceIn(0, count)
    }

    /**
     * Updates goal metadata/target without resetting historical progress (`currentValue`).
     */
    fun applyGoalEdit(
        existing: GoalEntity,
        title: String,
        description: String,
        category: String,
        targetValue: Int,
        unitLabel: String,
        milestonesCount: Int,
        targetDate: String,
        nowMillis: Long = System.currentTimeMillis()
    ): GoalEntity {
        val safeTarget = targetValue.coerceAtLeast(1)
        val nowCompleted = existing.currentValue >= safeTarget
        return existing.copy(
            title = title.trim(),
            description = description.trim(),
            category = category.ifBlank { existing.category },
            targetValue = safeTarget,
            unitLabel = unitLabel.ifBlank { existing.unitLabel },
            milestonesCount = milestonesCount.coerceIn(1, 20),
            targetDate = targetDate.trim(),
            isCompleted = nowCompleted,
            completedAt = if (nowCompleted) (existing.completedAt ?: nowMillis) else null,
            updatedAt = nowMillis
        )
    }
}
