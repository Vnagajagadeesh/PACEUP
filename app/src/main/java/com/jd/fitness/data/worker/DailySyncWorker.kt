package com.jd.fitness.data.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.jd.fitness.FitnessApp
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
        return try {
            if (app.healthConnectManager.hasPermissions()) {
                val today = LocalDate.now()
                val steps = app.healthConnectManager.readStepsForDate(today).toInt()
                if (steps > 0) {
                    app.fitnessRepository.saveStepCount(today.toString(), steps, "HEALTH_CONNECT")
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "cadence_daily_health_sync"

        fun schedulePeriodicSync(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailySyncWorker>(6, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
