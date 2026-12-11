package com.jd.fitness.ui.screens.onboarding

data class OnboardingRecommendation(
    val suggestedStepGoal: Int,
    val suggestedWorkoutDays: Int,
    val focusSummary: String,
    val nutritionTip: String
)

object AdaptiveOnboardingEngine {

    fun generateRecommendation(
        primaryGoal: String,
        experienceLevel: String,
        workoutDaysPerWeek: Int,
        hydrationGoalMl: Int
    ): OnboardingRecommendation {
        val baseSteps = when (primaryGoal) {
            "Fat loss" -> 10000
            "Endurance" -> 11000
            "Muscle gain" -> 7500
            "Overall wellness" -> 8500
            else -> 8000
        }
        val adjustedSteps = when (experienceLevel) {
            "Beginner" -> (baseSteps - 1000).coerceAtLeast(6000)
            "Advanced" -> baseSteps + 1000
            else -> baseSteps
        }
        val days = workoutDaysPerWeek.coerceIn(1, 7)
        val focus = when (primaryGoal) {
            "Muscle gain" -> "Strength progression ($days days/wk) + protein-focused recovery"
            "Fat loss" -> "Sustainable daily movement ($adjustedSteps steps) + balanced training"
            "Endurance" -> "Gradual cardio progression + $adjustedSteps daily steps"
            "Overall wellness" -> "Consistent steps, sleep, hydration (${hydrationGoalMl} ml) & habits"
            else -> "Balanced $days-day weekly training & daily habit consistency"
        }
        val nutrition = when (primaryGoal) {
            "Muscle gain" -> "Prioritize protein intake and post-workout hydration (${hydrationGoalMl} ml/day)."
            "Fat loss" -> "Focus on whole foods, steady hydration (${hydrationGoalMl} ml/day), and sustainable pacing."
            else -> "Maintain balanced meals and ${hydrationGoalMl} ml daily hydration."
        }
        return OnboardingRecommendation(
            suggestedStepGoal = adjustedSteps,
            suggestedWorkoutDays = days,
            focusSummary = focus,
            nutritionTip = nutrition
        )
    }
}
