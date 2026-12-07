package com.jd.fitness

import androidx.work.ListenableWorker
import com.jd.fitness.data.worker.DailySyncWorker
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.concurrent.TimeUnit

class DailySyncWorkerTest {

    @Test
    fun testPermissionDeniedSkipsSyncAndSucceeds() = runTest {
        var readCalled = false
        var saveCalled = false

        val result = DailySyncWorker.executeSync(
            hasPermission = { false },
            readSteps = {
                readCalled = true
                5000
            },
            saveSteps = { _, _, _ ->
                saveCalled = true
            }
        )

        assertEquals(ListenableWorker.Result.success(), result)
        assertFalse(readCalled)
        assertFalse(saveCalled)
    }

    @Test
    fun testSuccessfulSyncSavesHealthConnectSteps() = runTest {
        val targetDate = LocalDate.of(2026, 12, 7)
        var savedDate: String? = null
        var savedSteps: Int? = null
        var savedSource: String? = null

        val result = DailySyncWorker.executeSync(
            hasPermission = { true },
            readSteps = { 8420 },
            saveSteps = { d, s, src ->
                savedDate = d
                savedSteps = s
                savedSource = src
            },
            today = targetDate
        )

        assertEquals(ListenableWorker.Result.success(), result)
        assertEquals("2026-12-07", savedDate)
        assertEquals(8420, savedSteps)
        assertEquals("HEALTH_CONNECT", savedSource)
    }

    @Test
    fun testZeroStepsDoesNotOverwriteExistingRecord() = runTest {
        var saveCalled = false

        val result = DailySyncWorker.executeSync(
            hasPermission = { true },
            readSteps = { 0 },
            saveSteps = { _, _, _ -> saveCalled = true }
        )

        assertEquals(ListenableWorker.Result.success(), result)
        assertFalse(saveCalled)
    }

    @Test
    fun testTransientFailureReturnsRetry() = runTest {
        val result = DailySyncWorker.executeSync(
            hasPermission = { true },
            readSteps = { throw IllegalStateException("Health Connect IPC timeout") },
            saveSteps = { _, _, _ -> }
        )

        assertEquals(ListenableWorker.Result.retry(), result)
    }

    @Test
    fun testPeriodicSchedulingConstraintsAndInterval() {
        val request = DailySyncWorker.buildPeriodicWorkRequest()
        val spec = request.workSpec
        assertTrue(spec.isPeriodic)
        assertEquals(TimeUnit.HOURS.toMillis(6), spec.intervalDuration)
        assertTrue(spec.constraints.requiresBatteryNotLow())
        assertEquals("cadence_daily_health_sync", DailySyncWorker.WORK_NAME)
    }
}
