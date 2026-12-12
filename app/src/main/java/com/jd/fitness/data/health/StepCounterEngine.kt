package com.jd.fitness.data.health

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

enum class StepDataSource(val label: String) {
    DEVICE_SENSOR("Device Step Sensor"),
    HEALTH_CONNECT("Health Connect"),
    MANUAL("Manual Entry"),
    UNAVAILABLE("Sensor Unavailable")
}

data class StepCounterState(
    val date: String,
    val baselineCumulative: Float? = null,
    val lastCumulative: Float? = null,
    val accumulatedSteps: Int = 0
)

/**
 * Pure, testable step-counter calculation engine handling:
 * - Cumulative hardware sensor readings (TYPE_STEP_COUNTER)
 * - Daily boundary resets
 * - Device reboot / sensor counter resets (current < lastCumulative)
 * - Duplicate-safe reconciliation with Health Connect
 */
object StepCounterEngine {

    fun processCumulativeReading(
        state: StepCounterState,
        currentCumulative: Float,
        currentDate: String
    ): StepCounterState {
        if (currentCumulative < 0f || currentCumulative.isNaN()) return state

        // Daily boundary reset
        if (state.date != currentDate) {
            return StepCounterState(
                date = currentDate,
                baselineCumulative = currentCumulative,
                lastCumulative = currentCumulative,
                accumulatedSteps = 0
            )
        }

        val last = state.lastCumulative
        val baseline = state.baselineCumulative

        // First reading of the day
        if (baseline == null || last == null) {
            return state.copy(
                baselineCumulative = currentCumulative,
                lastCumulative = currentCumulative
            )
        }

        // Reboot or sensor reset detected
        if (currentCumulative < last) {
            val newStepsAfterReboot = currentCumulative.toInt().coerceAtLeast(0)
            return state.copy(
                baselineCumulative = 0f,
                lastCumulative = currentCumulative,
                accumulatedSteps = (state.accumulatedSteps + newStepsAfterReboot).coerceAtLeast(0)
            )
        }

        // Normal monotonic increment
        val delta = (currentCumulative - last).toInt().coerceAtLeast(0)
        return state.copy(
            lastCumulative = currentCumulative,
            accumulatedSteps = state.accumulatedSteps + delta
        )
    }

    /**
     * Reconciles device sensor steps and Health Connect steps without double-counting.
     */
    fun reconcileStepSources(
        sensorSteps: Int,
        healthConnectSteps: Int,
        sensorAvailable: Boolean
    ): Pair<Int, StepDataSource> {
        val safeSensor = sensorSteps.coerceAtLeast(0)
        val safeHc = healthConnectSteps.coerceAtLeast(0)

        return when {
            safeHc > 0 && safeHc >= safeSensor -> safeHc to StepDataSource.HEALTH_CONNECT
            safeSensor > 0 -> safeSensor to StepDataSource.DEVICE_SENSOR
            sensorAvailable -> 0 to StepDataSource.DEVICE_SENSOR
            safeHc > 0 -> safeHc to StepDataSource.HEALTH_CONNECT
            else -> 0 to StepDataSource.UNAVAILABLE
        }
    }
}

/**
 * Lifecycle-aware wrapper around Android's TYPE_STEP_COUNTER hardware sensor.
 */
class DeviceStepSensorTracker(context: Context) {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val stepCounterSensor: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
    private var listener: SensorEventListener? = null

    fun isSensorAvailable(): Boolean = stepCounterSensor != null

    fun startListening(onCumulativeSteps: (Float) -> Unit) {
        val sensor = stepCounterSensor ?: return
        stopListening()
        val newListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val value = event?.values?.firstOrNull() ?: return
                onCumulativeSteps(value)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        listener = newListener
        sensorManager?.registerListener(newListener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
    }

    fun stopListening() {
        listener?.let { sensorManager?.unregisterListener(it) }
        listener = null
    }
}
