package com.jd.fitness.data.intelligence

import kotlin.math.roundToInt

data class PaceUpUserContext(
    val todaySteps: Int,
    val stepGoal: Int,
    val caloriesConsumed: Int,
    val calorieGoal: Int,
    val proteinG: Float,
    val waterMl: Int,
    val waterGoalMl: Int = 2500,
    val completedHabits: Int,
    val totalHabits: Int,
    val workoutsLast7Days: Int,
    val recoveryScore: Int? = null // 1..100 if recorded, null if unavailable
)

data class PaceUpRecommendation(
    val id: String,
    val pillar: String,
    val title: String,
    val explanation: String,
    val reasoning: String,
    val priority: Int = 1
)

data class OfflineFoodItem(
    val id: String,
    val name: String,
    val category: String,
    val defaultServingSize: String,
    val caloriesPerServing: Int,
    val proteinG: Float,
    val carbsG: Float,
    val fatG: Float,
    val fiberG: Float,
    val sugarG: Float,
    val dataSource: String = "IFCT / NIN Reference",
    val confidence: Float = 0.9f
) {
    fun scale(servings: Float): OfflineFoodItem {
        val factor = servings.coerceAtLeast(0.1f)
        return copy(
            caloriesPerServing = (caloriesPerServing * factor).roundToInt(),
            proteinG = proteinG * factor,
            carbsG = carbsG * factor,
            fatG = fatG * factor,
            fiberG = fiberG * factor,
            sugarG = sugarG * factor
        )
    }
}

object PaceUpContextEngine {
    fun summarizeReadiness(ctx: PaceUpUserContext): String {
        val stepPct = if (ctx.stepGoal > 0) (ctx.todaySteps * 100 / ctx.stepGoal) else 0
        val habitPct = if (ctx.totalHabits > 0) (ctx.completedHabits * 100 / ctx.totalHabits) else 0
        return "Steps $stepPct% • Habits $habitPct% • Workouts(7d): ${ctx.workoutsLast7Days}"
    }
}

data class PaceUpMealSuggestion(
    val mealType: String,
    val title: String,
    val calories: Int,
    val proteinG: Float,
    val reason: String
)

object PaceUpNutritionIntelligence {
    val indianFoodDatabase: List<OfflineFoodItem> = listOf(
        OfflineFoodItem("idli", "Idli", "South Indian", "2 pieces (120g)", 116, 4.0f, 24.0f, 0.4f, 1.4f, 0.5f),
        OfflineFoodItem("masala_dosa", "Masala Dosa", "South Indian", "1 dosa (180g)", 350, 7.0f, 52.0f, 12.0f, 3.2f, 2.0f),
        OfflineFoodItem("plain_dosa", "Plain Dosa", "South Indian", "1 dosa (120g)", 168, 3.8f, 29.0f, 3.7f, 1.5f, 0.8f),
        OfflineFoodItem("vada", "Medu Vada", "South Indian", "1 piece (60g)", 145, 3.5f, 15.0f, 8.0f, 1.8f, 0.5f),
        OfflineFoodItem("uttapam", "Onion Uttapam", "South Indian", "1 piece (150g)", 240, 6.0f, 40.0f, 5.5f, 2.5f, 2.2f),
        OfflineFoodItem("upma", "Rava Upma", "South Indian", "1 bowl (180g)", 210, 5.0f, 34.0f, 6.0f, 2.2f, 1.0f),
        OfflineFoodItem("pongal", "Ven Pongal", "South Indian", "1 bowl (200g)", 290, 7.5f, 42.0f, 10.0f, 2.0f, 0.8f),
        OfflineFoodItem("sambar", "Sambar", "South Indian", "1 bowl (150ml)", 130, 5.5f, 18.0f, 3.5f, 4.0f, 2.5f),
        OfflineFoodItem("rasam", "Rasam", "South Indian", "1 bowl (150ml)", 45, 1.2f, 7.0f, 1.2f, 1.0f, 1.0f),
        OfflineFoodItem("curd_rice", "Curd Rice", "South Indian", "1 bowl (200g)", 240, 6.5f, 38.0f, 6.5f, 0.8f, 3.5f),
        OfflineFoodItem("lemon_rice", "Lemon Rice", "South Indian", "1 bowl (200g)", 280, 4.5f, 48.0f, 7.5f, 1.5f, 0.6f),
        OfflineFoodItem("chapati", "Whole Wheat Chapati", "North Indian", "1 roti (40g)", 104, 3.1f, 20.0f, 1.2f, 2.7f, 0.4f),
        OfflineFoodItem("dal", "Dal Tadka", "North Indian", "1 bowl (150g)", 180, 8.5f, 24.0f, 5.5f, 4.5f, 1.2f),
        OfflineFoodItem("biryani", "Chicken Biryani", "Main", "1 plate (300g)", 490, 24.0f, 58.0f, 17.0f, 2.5f, 2.0f),
        OfflineFoodItem("paneer", "Paneer Bhurji", "Main", "1 bowl (150g)", 310, 16.0f, 6.0f, 24.0f, 1.2f, 2.0f),
        OfflineFoodItem("egg", "Boiled Egg", "Protein", "1 large (50g)", 78, 6.3f, 0.6f, 5.3f, 0.0f, 0.2f),
        OfflineFoodItem("banana", "Banana", "Fruit", "1 medium (118g)", 105, 1.3f, 27.0f, 0.4f, 3.1f, 14.0f),
        OfflineFoodItem("poha", "Kanda Poha", "Breakfast", "1 plate (180g)", 250, 4.5f, 44.0f, 6.0f, 2.5f, 2.0f),
        OfflineFoodItem("paratha", "Aloo Paratha", "North Indian", "1 piece (120g)", 290, 6.0f, 42.0f, 11.0f, 3.5f, 1.0f),
        OfflineFoodItem("rajma", "Rajma Chawal", "North Indian", "1 bowl (280g)", 360, 12.0f, 62.0f, 6.5f, 8.0f, 2.0f),
        OfflineFoodItem("chaas", "Buttermilk (Chaas)", "Beverage", "1 glass (250ml)", 65, 3.0f, 5.0f, 3.5f, 0.0f, 4.5f)
    )

    fun search(query: String): List<OfflineFoodItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return indianFoodDatabase
        return indianFoodDatabase.filter {
            it.name.lowercase().contains(q) || it.category.lowercase().contains(q)
        }
    }

    fun suggestMeals(
        remainingCalories: Int,
        proteinGapG: Float,
        vegetarianOnly: Boolean = false
    ): List<PaceUpMealSuggestion> {
        if (remainingCalories <= 100) return emptyList()
        val suggestions = mutableListOf(
            PaceUpMealSuggestion("Breakfast", "Idli + Sambar (2 pcs + 1 bowl)", 246, 9.5f, "Light, balanced South Indian breakfast"),
            PaceUpMealSuggestion("Lunch", "Rajma Chawal + Chaas", 425, 15.0f, "High-fiber vegetarian protein & hydration"),
            PaceUpMealSuggestion("Dinner", "Paneer Bhurji + 2 Chapatis", 518, 22.2f, "Protein-rich dinner option"),
            PaceUpMealSuggestion("Snack", "Kanda Poha or Banana", 250, 4.5f, "Quick energy snack")
        )
        if (!vegetarianOnly && proteinGapG >= 15f) {
            suggestions.add(
                0,
                PaceUpMealSuggestion("High-Protein", "2 Boiled Eggs + 2 Chapatis", 364, 18.8f, "Directly closes your ${proteinGapG.roundToInt()}g protein gap")
            )
        }
        return suggestions.filter { it.calories <= remainingCalories + 150 }.take(3)
    }

    fun analyzeDay(ctx: PaceUpUserContext): PaceUpRecommendation? {
        if (ctx.caloriesConsumed <= 0) return null
        val remaining = ctx.calorieGoal - ctx.caloriesConsumed
        return if (remaining > 400 && ctx.proteinG < 50f) {
            PaceUpRecommendation(
                id = "nut_protein_gap",
                pillar = "Nutrition",
                title = "Protein-focused meal opportunity",
                explanation = "You have $remaining kcal remaining and ${ctx.proteinG.roundToInt()}g protein logged today.",
                reasoning = "Based on your ${ctx.calorieGoal} kcal goal and today's confirmed diary entries."
            )
        } else {
            null
        }
    }
}

object PaceUpTrainingIntelligence {
    fun recommend(ctx: PaceUpUserContext): PaceUpRecommendation {
        val rec = ctx.recoveryScore
        return when {
            rec != null && rec < 45 -> PaceUpRecommendation(
                id = "train_active_recovery",
                pillar = "Train",
                title = "Prioritize active recovery today",
                explanation = "Your recorded readiness is $rec/100. Consider light mobility or walking.",
                reasoning = "Informed by your latest recovery check-in."
            )
            ctx.workoutsLast7Days == 0 -> PaceUpRecommendation(
                id = "train_start_session",
                pillar = "Train",
                title = "Start a 20-minute foundational session",
                explanation = "No workouts logged in the last 7 days. A short session builds momentum.",
                reasoning = "Based on your 7-day workout history."
            )
            else -> PaceUpRecommendation(
                id = "train_progressive",
                pillar = "Train",
                title = "Maintain training cadence",
                explanation = "${ctx.workoutsLast7Days} workouts logged this week. Keep progressive overload steady.",
                reasoning = "Based on your 7-day workout history."
            )
        }
    }
}

data class PaceUpProgressSummary(
    val consistencyLabel: String,
    val trendSummary: String,
    val recoveryGuidance: String
)

object PaceUpRecoveryIntelligence {
    fun assess(ctx: PaceUpUserContext): String {
        return ctx.recoveryScore?.let { "Readiness score: $it/100" } ?: "No recovery check-in logged today"
    }

    fun buildProgressAndRecovery(
        ctx: PaceUpUserContext,
        previousWeekWorkouts: Int = 0,
        weightDeltaKg: Float? = null
    ): PaceUpProgressSummary {
        val consistency = when {
            ctx.workoutsLast7Days >= 4 -> "High consistency"
            ctx.workoutsLast7Days >= 2 -> "Steady consistency"
            else -> "Building consistency"
        }
        val trend = when {
            previousWeekWorkouts <= 0 && ctx.workoutsLast7Days == 0 -> "No workouts logged in the last 14 days."
            previousWeekWorkouts <= 0 -> "${ctx.workoutsLast7Days} workout(s) logged this week (first active week)."
            ctx.workoutsLast7Days > previousWeekWorkouts -> "Up +${ctx.workoutsLast7Days - previousWeekWorkouts} session(s) vs. last week."
            ctx.workoutsLast7Days < previousWeekWorkouts -> "Down ${previousWeekWorkouts - ctx.workoutsLast7Days} session(s) vs. last week."
            else -> "Matched last week's ${ctx.workoutsLast7Days} session(s)."
        }
        val weightNote = weightDeltaKg?.let { " Weight change: ${if (it > 0) "+" else ""}${String.format("%.1f", it)} kg." } ?: ""
        val guidance = assess(ctx) + weightNote
        return PaceUpProgressSummary(consistency, trend, guidance)
    }
}

data class PaceUpSmartGoalSuggestion(
    val category: String,
    val title: String,
    val targetValue: Int,
    val unit: String,
    val reason: String
)

enum class PaceUpGoalStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
    OVERDUE
}

data class PaceUpGoalProgress(
    val currentValue: Int,
    val targetValue: Int,
    val remainingValue: Int,
    val completionPct: Int,
    val milestoneReached: Int, // 0, 25, 50, 75, 100
    val statusLabel: String
)

object PaceUpLifestyleIntelligence {
    fun evaluateGoalProgress(currentValue: Int, targetValue: Int, isPaused: Boolean = false): PaceUpGoalProgress {
        if (targetValue <= 0) {
            return PaceUpGoalProgress(0, 0, 0, 0, 0, if (isPaused) "Paused" else "No target")
        }
        val safeCurrent = currentValue.coerceAtLeast(0)
        val pct = ((safeCurrent.toFloat() / targetValue.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        val milestone = when {
            pct >= 100 -> 100
            pct >= 75 -> 75
            pct >= 50 -> 50
            pct >= 25 -> 25
            else -> 0
        }
        val status = when {
            isPaused -> "Paused"
            pct >= 100 -> "Completed"
            else -> "In Progress"
        }
        return PaceUpGoalProgress(
            currentValue = safeCurrent,
            targetValue = targetValue,
            remainingValue = (targetValue - safeCurrent).coerceAtLeast(0),
            completionPct = pct,
            milestoneReached = milestone,
            statusLabel = status
        )
    }

    fun evaluateGoalByCategory(
        category: String,
        ctx: PaceUpUserContext,
        targetValue: Int,
        isPaused: Boolean = false
    ): PaceUpGoalProgress {
        val current = when (category.trim().lowercase()) {
            "steps", "activity" -> ctx.todaySteps
            "hydration", "water" -> ctx.waterMl
            "training", "workouts" -> ctx.workoutsLast7Days
            "nutrition", "calories" -> ctx.caloriesConsumed
            "habits" -> ctx.completedHabits
            else -> 0
        }
        return evaluateGoalProgress(current, targetValue, isPaused)
    }

    fun classifyGoalStatus(
        currentValue: Int,
        targetValue: Int,
        isPaused: Boolean,
        isOverdue: Boolean
    ): PaceUpGoalStatus {
        return when {
            isPaused -> PaceUpGoalStatus.PAUSED
            targetValue > 0 && currentValue >= targetValue -> PaceUpGoalStatus.COMPLETED
            isOverdue -> PaceUpGoalStatus.OVERDUE
            else -> PaceUpGoalStatus.ACTIVE
        }
    }
    fun computeHabitConsistencyPct(completed: Int, total: Int): Int {
        if (total <= 0) return 0
        return ((completed.coerceAtLeast(0).toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    }

    fun suggestNextGoal(ctx: PaceUpUserContext, level: PaceUpExperienceLevel = PaceUpExperienceLevel.BEGINNER): PaceUpSmartGoalSuggestion {
        return when {
            ctx.todaySteps < 5000 -> PaceUpSmartGoalSuggestion(
                category = "Activity",
                title = "Daily Step Foundation",
                targetValue = if (level == PaceUpExperienceLevel.BEGINNER) 6000 else 8000,
                unit = "steps/day",
                reason = "Gradual step increase from your current ${ctx.todaySteps} steps."
            )
            ctx.waterMl < ctx.waterGoalMl -> PaceUpSmartGoalSuggestion(
                category = "Hydration",
                title = "Steady Hydration Target",
                targetValue = ctx.waterGoalMl,
                unit = "ml/day",
                reason = "Supports recovery and daily energy."
            )
            else -> PaceUpSmartGoalSuggestion(
                category = "Training",
                title = "Weekly Workout Consistency",
                targetValue = level.targetSessionsPerWeek,
                unit = "sessions/week",
                reason = "Aligned with your ${level.name.lowercase()} experience level."
            )
        }
    }
    fun analyze(ctx: PaceUpUserContext): List<PaceUpRecommendation> {
        val list = mutableListOf<PaceUpRecommendation>()
        if (ctx.waterMl < ctx.waterGoalMl / 2) {
            list.add(
                PaceUpRecommendation(
                    id = "life_hydration",
                    pillar = "Nutrition",
                    title = "Hydration check-in",
                    explanation = "${ctx.waterMl} ml logged of ${ctx.waterGoalMl} ml target.",
                    reasoning = "Based on today's water logs."
                )
            )
        }
        if (ctx.totalHabits > 0 && ctx.completedHabits < ctx.totalHabits) {
            list.add(
                PaceUpRecommendation(
                    id = "life_habits",
                    pillar = "Lifestyle",
                    title = "${ctx.totalHabits - ctx.completedHabits} habits remaining today",
                    explanation = "${ctx.completedHabits} of ${ctx.totalHabits} daily habits completed.",
                    reasoning = "Based on today's habit completion."
                )
            )
        }
        return list
    }
}

data class PaceUpUnifiedDailySummary(
    val stepsSummary: String,
    val nutritionSummary: String,
    val habitSummary: String,
    val topPriority: String,
    val momentumScore: Int
)

object PaceUpInsightsEngine {
    fun generateSummary(ctx: PaceUpUserContext): String = PaceUpContextEngine.summarizeReadiness(ctx)

    fun computeWeeklyMomentum(ctx: PaceUpUserContext): Int {
        val stepScore = if (ctx.stepGoal > 0) ((ctx.todaySteps.toFloat() / ctx.stepGoal) * 40f).coerceIn(0f, 40f) else 0f
        val habitScore = if (ctx.totalHabits > 0) ((ctx.completedHabits.toFloat() / ctx.totalHabits) * 40f).coerceIn(0f, 40f) else 0f
        val workoutScore = (ctx.workoutsLast7Days * 5f).coerceIn(0f, 20f)
        return (stepScore + habitScore + workoutScore).roundToInt().coerceIn(0, 100)
    }

    fun buildConnectedSummary(ctx: PaceUpUserContext): String {
        val momentum = computeWeeklyMomentum(ctx)
        val calRemaining = (ctx.calorieGoal - ctx.caloriesConsumed).coerceAtLeast(0)
        val waterRemaining = (ctx.waterGoalMl - ctx.waterMl).coerceAtLeast(0)
        return "Momentum $momentum/100 • $calRemaining kcal left • $waterRemaining ml water left"
    }

    fun buildUnifiedDailySummary(ctx: PaceUpUserContext): PaceUpUnifiedDailySummary {
        val stepsTxt = "${ctx.todaySteps}/${ctx.stepGoal} steps"
        val nutTxt = if (ctx.caloriesConsumed > 0) "${ctx.caloriesConsumed}/${ctx.calorieGoal} kcal" else "No meals logged"
        val habitTxt = if (ctx.totalHabits > 0) "${ctx.completedHabits}/${ctx.totalHabits} habits" else "No habits configured"
        val topRec = PaceUpRecommendationEngine.buildRecommendations(ctx).firstOrNull()?.title ?: "Stay consistent today"
        return PaceUpUnifiedDailySummary(
            stepsSummary = stepsTxt,
            nutritionSummary = nutTxt,
            habitSummary = habitTxt,
            topPriority = topRec,
            momentumScore = computeWeeklyMomentum(ctx)
        )
    }

    fun buildEcosystemReadinessLabel(snapshot: PaceUpEcosystemSnapshot): String {
        return if (!snapshot.hasRecordedActivity) {
            "No activity logged yet"
        } else {
            "Momentum ${snapshot.dailySummary.momentumScore}/100 • ${snapshot.habitConsistencyPct}% habits"
        }
    }
}

object PaceUpRecommendationEngine {
    fun buildRecommendations(ctx: PaceUpUserContext): List<PaceUpRecommendation> {
        val recs = mutableListOf<PaceUpRecommendation>()
        recs.add(PaceUpTrainingIntelligence.recommend(ctx))
        PaceUpNutritionIntelligence.analyzeDay(ctx)?.let { recs.add(it) }
        recs.addAll(PaceUpLifestyleIntelligence.analyze(ctx))
        return recs.sortedBy { it.priority }
    }
}

data class PaceUpEcosystemSnapshot(
    val dailySummary: PaceUpUnifiedDailySummary,
    val actionPlan: PaceUpDailyActionPlan,
    val weeklyTrainingPlan: String,
    val habitConsistencyPct: Int,
    val hasRecordedActivity: Boolean,
    val formattedTopPriority: String = dailySummary.topPriority
)

object PaceUpIntelligenceEngine {
    fun evaluate(ctx: PaceUpUserContext): Pair<String, List<PaceUpRecommendation>> {
        return PaceUpInsightsEngine.generateSummary(ctx) to PaceUpRecommendationEngine.buildRecommendations(ctx)
    }

    fun buildEcosystemSnapshot(
        ctx: PaceUpUserContext,
        level: PaceUpExperienceLevel = PaceUpExperienceLevel.BEGINNER,
        recoveryScore: Int? = null,
        coachingStyle: PaceUpCoachingStyle = PaceUpCoachingStyle.BALANCED,
        primaryGoal: String = ""
    ): PaceUpEcosystemSnapshot {
        val dailySummary = PaceUpInsightsEngine.buildUnifiedDailySummary(ctx)
        val actionPlan = PaceUpCoachEngine.buildPersonalizedActionPlan(ctx, coachingStyle, primaryGoal)
        val weeklyPlan = PaceUpCoachEngine.buildWeeklyTrainingPlan(level, ctx.workoutsLast7Days, recoveryScore)
        val habitPct = PaceUpLifestyleIntelligence.computeHabitConsistencyPct(ctx.completedHabits, ctx.totalHabits)
        val hasActivity = ctx.todaySteps > 0 || ctx.caloriesConsumed > 0 || ctx.workoutsLast7Days > 0 || ctx.completedHabits > 0
        val formattedPriority = PaceUpCoachEngine.formatGuidance(
            baseSummary = dailySummary.topPriority,
            style = coachingStyle,
            primaryGoal = primaryGoal
        )
        return PaceUpEcosystemSnapshot(
            dailySummary = dailySummary,
            actionPlan = actionPlan,
            weeklyTrainingPlan = weeklyPlan,
            habitConsistencyPct = habitPct,
            hasRecordedActivity = hasActivity,
            formattedTopPriority = formattedPriority
        )
    }
}

data class PaceUpDailyActionPlan(
    val priorities: List<String>,
    val coachSummary: String
)

enum class PaceUpCoachingStyle {
    BALANCED,
    ENCOURAGING,
    DIRECT
}

enum class PaceUpExperienceLevel(val targetSessionsPerWeek: Int) {
    BEGINNER(3),
    INTERMEDIATE(4),
    ADVANCED(5)
}

object PaceUpCoachEngine {
    fun formatGuidance(
        baseSummary: String,
        style: PaceUpCoachingStyle = PaceUpCoachingStyle.BALANCED,
        primaryGoal: String = ""
    ): String {
        val goalPrefix = if (primaryGoal.isNotBlank()) "[$primaryGoal] " else ""
        return when (style) {
            PaceUpCoachingStyle.BALANCED -> "$goalPrefix$baseSummary"
            PaceUpCoachingStyle.ENCOURAGING -> "${goalPrefix}Keep going — $baseSummary"
            PaceUpCoachingStyle.DIRECT -> "${goalPrefix}Focus: $baseSummary"
        }
    }

    fun buildPersonalizedActionPlan(
        ctx: PaceUpUserContext,
        style: PaceUpCoachingStyle = PaceUpCoachingStyle.BALANCED,
        primaryGoal: String = ""
    ): PaceUpDailyActionPlan {
        val base = buildDailyActionPlan(ctx)
        return base.copy(
            coachSummary = formatGuidance(base.coachSummary, style, primaryGoal)
        )
    }

    fun buildDailyActionPlan(ctx: PaceUpUserContext): PaceUpDailyActionPlan {
        val priorities = mutableListOf<String>()
        val (_, recs) = PaceUpIntelligenceEngine.evaluate(ctx)
        recs.take(3).forEach { priorities.add("${it.title} — ${it.explanation}") }
        if (priorities.isEmpty()) {
            priorities.add("Log your first meal, steps, or workout to unlock personalized priorities.")
        }
        val summary = PaceUpInsightsEngine.buildConnectedSummary(ctx)
        return PaceUpDailyActionPlan(priorities = priorities, coachSummary = summary)
    }

    fun buildWeeklyTrainingPlan(
        level: PaceUpExperienceLevel,
        workoutsLast7Days: Int,
        recoveryScore: Int?
    ): String {
        if (recoveryScore != null && recoveryScore < 45) {
            return "Recovery-first week: prioritize mobility, walking, and sleep before resuming ${level.targetSessionsPerWeek} sessions."
        }
        val remaining = (level.targetSessionsPerWeek - workoutsLast7Days).coerceAtLeast(0)
        return if (remaining == 0) {
            "${level.name.lowercase().replaceFirstChar { it.uppercase() }} weekly target (${level.targetSessionsPerWeek} sessions) achieved."
        } else {
            "$remaining of ${level.targetSessionsPerWeek} ${level.name.lowercase()} sessions remaining this week."
        }
    }
}


enum class PaceUpCompanionMood(val label: String) {
    WELCOMING("Welcoming"),
    RESTING("Resting"),
    ENCOURAGING("Encouraging"),
    CELEBRATING("Celebrating"),
    TRAINING("Training"),
    EXPLORING("Exploring"),
    RECOVERING("Recovering")
}

data class PaceUpAdventureProgress(
    val xp: Int,
    val level: Int,
    val nextLevelXp: Int,
    val mood: PaceUpCompanionMood,
    val worldTitle: String
)

object PaceUpAdventureEngine {
    fun computeProgress(snapshot: PaceUpEcosystemSnapshot): PaceUpAdventureProgress {
        val xp = (snapshot.dailySummary.momentumScore * 2 + snapshot.habitConsistencyPct).coerceAtLeast(0)
        val level = 1 + (xp / 100)
        val nextLevelXp = level * 100
        val mood = when {
            !snapshot.hasRecordedActivity -> PaceUpCompanionMood.WELCOMING
            snapshot.dailySummary.momentumScore >= 80 -> PaceUpCompanionMood.CELEBRATING
            snapshot.dailySummary.momentumScore >= 40 -> PaceUpCompanionMood.TRAINING
            else -> PaceUpCompanionMood.ENCOURAGING
        }
        val worldTitle = when (level) {
            1 -> "Sunlit Meadow"
            2 -> "Whispering Woods"
            else -> "Skyline Summit"
        }
        return PaceUpAdventureProgress(
            xp = xp,
            level = level,
            nextLevelXp = nextLevelXp,
            mood = mood,
            worldTitle = worldTitle
        )
    }
}


enum class PaceUpAdventureWorld(
    val title: String,
    val subtitle: String,
    val primaryHex: Long,
    val accentHex: Long
) {
    ADVENTURE_HOME("Adventure Home", "Sunlit Meadow", 0xFF2563EB, 0xFF38BDF8),
    TRAINING_WORLD("Training World", "Iron Ridge", 0xFFEA580C, 0xFFF59E0B),
    NUTRITION_GARDEN("Nutrition Garden", "Harvest Grove", 0xFF16A34A, 0xFF4ADE80),
    HYDRATION_RIVER("Hydration River", "Crystal Stream", 0xFF0284C7, 0xFF7DD3FC),
    RECOVERY_FOREST("Recovery Forest", "Whispering Pines", 0xFF0D9488, 0xFF5EEAD4),
    HABIT_VILLAGE("Habit Village", "Lantern Square", 0xFF7C3AED, 0xFFA78BFA),
    ACHIEVEMENT_HALL("Achievement Hall", "Starlight Spire", 0xFFD97706, 0xFFFBBF24),
    COMPANION_CAMP("Companion Camp", "Fireside Clearing", 0xFFDB2777, 0xFFF472B6),
    JOURNEY_MAP("Journey Map", "Horizon Trail", 0xFF4F46E5, 0xFF818CF8);

    companion object {
        fun forRoute(route: String): PaceUpAdventureWorld = when {
            route.contains("workout", ignoreCase = true) -> TRAINING_WORLD
            route.contains("nutrition", ignoreCase = true) -> NUTRITION_GARDEN
            route.contains("hydration", ignoreCase = true) -> HYDRATION_RIVER
            route.contains("recovery", ignoreCase = true) -> RECOVERY_FOREST
            route.contains("habit", ignoreCase = true) -> HABIT_VILLAGE
            route.contains("milestone", ignoreCase = true) || route.contains("goal", ignoreCase = true) -> ACHIEVEMENT_HALL
            route.contains("coach", ignoreCase = true) -> COMPANION_CAMP
            route.contains("analytics", ignoreCase = true) || route.contains("report", ignoreCase = true) -> JOURNEY_MAP
            else -> ADVENTURE_HOME
        }
    }
}
