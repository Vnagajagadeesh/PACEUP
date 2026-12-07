package com.jd.fitness.data.worker

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jd.fitness.FitnessApp
import com.jd.fitness.ui.widget.CadenceSummaryWidgetProvider
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * Periodic background worker that safely syncs Health Connect steps
 * when permissions are granted, without requiring foreground UI.
 */
class DailySyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? FitnessApp ?: return Result.failure()
        val res = executeSync(
            hasPermission = { app.healthConnectManager.hasPermissions() },
            readSteps = { date -> app.healthConnectManager.readStepsForDate(date).toInt() },
            saveSteps = { dateStr, steps, source ->
                app.fitnessRepository.saveStepCount(dateStr, steps, source)
            }
        )
        runCatching { CadenceSummaryWidgetProvider.refreshAllWidgets(applicationContext) }
        return res
    }

    companion object {
        internal const val WORK_NAME = "cadence_daily_health_sync"
        internal const val SYNC_INTERVAL_HOURS = 6L

        internal suspend fun executeSync(
            hasPermission: suspend () -> Boolean,
            readSteps: suspend (LocalDate) -> Int,
            saveSteps: suspend (String, Int, String) -> Unit,
            today: LocalDate = LocalDate.now()
        ): Result {
            return try {
                if (!hasPermission()) {
                    return Result.success()
                }
                val steps = readSteps(today)
                if (steps > 0) {
                    saveSteps(today.toString(), steps, "HEALTH_CONNECT")
                }
                Result.success()
            } catch (_: Exception) {
                Result.retry()
            }
        }

        internal fun buildPeriodicWorkRequest(): PeriodicWorkRequest {
            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(true)
                .build()
            return PeriodicWorkRequestBuilder<DailySyncWorker>(
                SYNC_INTERVAL_HOURS,
                TimeUnit.HOURS
            )
                .setConstraints(constraints)
                .build()
        }

        fun schedulePeriodicSync(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                buildPeriodicWorkRequest()
            )
        }
    }
}
