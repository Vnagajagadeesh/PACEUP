package com.jd.fitness.data.coach

/**
 * Deterministic, transparent ecosystem insights engine for PACEUP 4.0.
 * Uses only actual recorded metrics—never fabricates measurements or medical diagnoses.
 */
data class EcosystemSummaryInput(
    val stepsToday: Int,
    val stepGoal: Int,
    val workoutsThisWeek: Int,
    val targetWorkoutsPerWeek: Int,
    val waterMlToday: Int,
    val hydrationGoalMl: Int,
    val habitsCompletedToday: Int,
    val totalHabitsToday: Int
)

data class EcosystemInsight(
    val title: String,
    val observation: String,
    val nextAction: String
)

object EcosystemInsightsEngine {

    fun evaluate(input: EcosystemSummaryInput): List<EcosystemInsight> {
        val insights = mutableListOf<EcosystemInsight>()

        val stepPct = if (input.stepGoal > 0) (input.stepsToday * 100) / input.stepGoal else 0
        insights += EcosystemInsight(
            title = "Daily Movement",
            observation = "Recorded ${input.stepsToday} of ${input.stepGoal} steps ($stepPct%).",
            nextAction = if (stepPct >= 100) {
                "Step target achieved—prioritize recovery and hydration."
            } else {
                val remaining = (input.stepGoal - input.stepsToday).coerceAtLeast(0)
                "A short walk covering ~$remaining steps will close today's movement goal."
            }
        )

        insights += EcosystemInsight(
            title = "Training Consistency",
            observation = "Logged ${input.workoutsThisWeek} of ${input.targetWorkoutsPerWeek} planned workouts this week.",
            nextAction = if (input.workoutsThisWeek >= input.targetWorkoutsPerWeek) {
                "Weekly training target met—maintain form and progressive overload."
            } else {
                "Schedule your next session to stay on pace for ${input.targetWorkoutsPerWeek} weekly workouts."
            }
        )

        val hydrationPct = if (input.hydrationGoalMl > 0) (input.waterMlToday * 100) / input.hydrationGoalMl else 0
        insights += EcosystemInsight(
            title = "Hydration",
            observation = "Logged ${input.waterMlToday} ml of ${input.hydrationGoalMl} ml ($hydrationPct%).",
            nextAction = if (hydrationPct >= 100) {
                "Hydration target reached."
            } else {
                "Drink ${(input.hydrationGoalMl - input.waterMlToday).coerceAtLeast(0)} ml more today."
            }
        )

        return insights
    }
}
