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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class CadenceSummaryWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val snapshot = loadSnapshot(context)
                for (widgetId in appWidgetIds) {
                    updateSingleWidget(context, appWidgetManager, widgetId, snapshot)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun loadSnapshot(context: Context): WidgetSnapshot {
            val app = context.applicationContext as? FitnessApp
                ?: return WidgetSnapshot(0, 0, 0, 10000, 0, 0, isStale = true)
            return try {
                val today = LocalDate.now().toString()
                val prefs = app.userPreferencesRepository.preferencesFlow.first()
                val summary = app.fitnessRepository.getDaySummary(today).first()
                val steps = app.fitnessRepository.getStepsForDate(today).first()?.stepCount ?: 0
                val waterMl = app.database.nutritionDao().getTotalWaterForDateOnce(today)
                val workoutsToday = app.database.workoutDao().getSessionsForDateOnce(today).size
                WidgetSnapshot(
                    completedHabits = summary.completedHabits,
                    totalHabits = summary.totalHabits,
                    steps = steps,
                    stepGoal = prefs.stepGoal,
                    waterMl = waterMl,
                    workoutSessionsToday = workoutsToday,
                    unitSystem = prefs.unitSystem,
                    isStale = false
                )
            } catch (_: Exception) {
                WidgetSnapshot(0, 0, 0, 10000, 0, 0, isStale = true)
            }
        }

        fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            widgetId: Int,
            snapshot: WidgetSnapshot
        ) {
            val views = RemoteViews(context.packageName, R.layout.cadence_summary_widget)
            views.setTextViewText(R.id.widget_habits, WidgetDataFormatter.formatHabitsLine(snapshot))
            views.setTextViewText(R.id.widget_steps, WidgetDataFormatter.formatStepsLine(snapshot))
            views.setTextViewText(R.id.widget_water_workout, WidgetDataFormatter.formatWaterAndWorkoutLine(snapshot))
            views.setTextViewText(R.id.widget_updated, WidgetDataFormatter.formatUpdatedLabel(snapshot))

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            appWidgetManager.updateAppWidget(widgetId, views)
        }

        suspend fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, CadenceSummaryWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val snapshot = loadSnapshot(context)
            for (id in ids) {
                updateSingleWidget(context, manager, id, snapshot)
            }
        }
    }
}
