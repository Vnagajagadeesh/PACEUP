package com.jd.fitness.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.jd.fitness.FitnessApp
import com.jd.fitness.MainActivity
import com.jd.fitness.R
import com.jd.fitness.data.local.entity.WaterLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class PaceUpWidgetType(val title: String) {
    DAILY_STEPS("PACEUP • Steps"),
    DAILY_CALORIES("PACEUP • Calories"),
    CALORIES_REMAINING("PACEUP • Remaining"),
    HYDRATION("PACEUP • Hydration"),
    DAILY_FITNESS("PACEUP • Fitness"),
    COMBINED_HEALTH("PACEUP • Health"),
    WEEKLY_PROGRESS("PACEUP • Weekly")
}

abstract class PaceUpBaseWidgetProvider(
    private val widgetType: PaceUpWidgetType
) : AppWidgetProvider() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        scope.launch {
            try {
                val snapshot = loadSnapshot(context)
                appWidgetIds.forEach { appWidgetId ->
                    val views = buildRemoteViews(context, snapshot)
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_ADD_WATER && widgetType == PaceUpWidgetType.HYDRATION) {
            val app = context.applicationContext as? FitnessApp ?: return
            val pendingResult = goAsync()
            scope.launch {
                try {
                    app.database.nutritionDao().insertWaterLog(
                        WaterLogEntity(
                            date = LocalDate.now().toString(),
                            amountMl = 250
                        )
                    )
                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(context, this@PaceUpBaseWidgetProvider::class.java)
                    )
                    onUpdate(context, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): WidgetSnapshot {
        val app = context.applicationContext as? FitnessApp
            ?: return WidgetSnapshot(0, 0, 0, 10000, 0, 0, isStale = true)
        return try {
            val today = LocalDate.now().toString()
            val prefs = app.userPreferencesRepository.preferencesFlow.first()
            val summary = app.fitnessRepository.getDaySummary(today).first()
            val steps = app.fitnessRepository.getStepsForDate(today).first()?.stepCount ?: 0
            val waterMl = app.database.nutritionDao().getTotalWaterForDateOnce(today)
            val workoutsToday = app.database.workoutDao().getSessionsForDateOnce(today).size
            val foodEntries = app.database.nutritionDao().getFoodEntriesForDate(today).first()
            val calories = foodEntries.sumOf { it.calories }

            WidgetSnapshot(
                completedHabits = summary.completedHabits,
                totalHabits = summary.totalHabits,
                steps = steps,
                stepGoal = prefs.stepGoal,
                waterMl = waterMl,
                workoutSessionsToday = workoutsToday,
                caloriesConsumed = calories,
                calorieGoal = 2000,
                weeklyWorkouts = workoutsToday,
                unitSystem = prefs.unitSystem,
                themeMode = prefs.themeMode
            )
        } catch (_: Exception) {
            WidgetSnapshot(0, 0, 0, 10000, 0, 0, isStale = true)
        }
    }

    private fun buildRemoteViews(context: Context, snapshot: WidgetSnapshot): RemoteViews {
        val palette = WidgetDataFormatter.resolveThemePalette(snapshot.themeMode)
        val views = RemoteViews(context.packageName, R.layout.cadence_summary_widget)

        views.setTextViewText(R.id.widget_title, widgetType.title)
        views.setTextColor(R.id.widget_title, palette.accentColor)

        val (primaryLine, secondaryLine) = when (widgetType) {
            PaceUpWidgetType.DAILY_STEPS -> WidgetDataFormatter.formatStepsLine(snapshot) to WidgetDataFormatter.formatUpdatedLabel(snapshot)
            PaceUpWidgetType.DAILY_CALORIES -> WidgetDataFormatter.formatCaloriesLine(snapshot) to WidgetDataFormatter.formatCaloriesRemainingLine(snapshot)
            PaceUpWidgetType.CALORIES_REMAINING -> WidgetDataFormatter.formatCaloriesRemainingLine(snapshot) to WidgetDataFormatter.formatCaloriesLine(snapshot)
            PaceUpWidgetType.HYDRATION -> WidgetDataFormatter.formatWaterAndWorkoutLine(snapshot) to "Tap to open Nutrition"
            PaceUpWidgetType.DAILY_FITNESS -> WidgetDataFormatter.formatHabitsLine(snapshot) to WidgetDataFormatter.formatStepsLine(snapshot)
            PaceUpWidgetType.COMBINED_HEALTH -> WidgetDataFormatter.formatStepsLine(snapshot) to WidgetDataFormatter.formatWaterAndWorkoutLine(snapshot)
            PaceUpWidgetType.WEEKLY_PROGRESS -> WidgetDataFormatter.formatWeeklyLine(snapshot) to WidgetDataFormatter.formatHabitsLine(snapshot)
        }

        views.setTextViewText(R.id.widget_habits, primaryLine)
        views.setTextColor(R.id.widget_habits, palette.titleColor)
        views.setTextViewText(R.id.widget_steps, secondaryLine)
        views.setTextColor(R.id.widget_steps, palette.bodyColor)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            widgetType.ordinal + 100,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        return views
    }

    companion object {
        const val ACTION_ADD_WATER = "com.jd.fitness.ACTION_WIDGET_ADD_WATER"
    }
}

class DailyStepsWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.DAILY_STEPS)
class DailyCaloriesWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.DAILY_CALORIES)
class CaloriesRemainingWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.CALORIES_REMAINING)
class HydrationWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.HYDRATION)
class DailyFitnessWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.DAILY_FITNESS)
class CombinedHealthWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.COMBINED_HEALTH)
class WeeklyProgressWidgetProvider : PaceUpBaseWidgetProvider(PaceUpWidgetType.WEEKLY_PROGRESS)
