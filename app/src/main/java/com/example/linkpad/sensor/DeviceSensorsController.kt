package com.example.linkpad.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Captura acelerómetro y giroscopio del teléfono a ritmo de UI (~60 Hz).
 *
 * Se registra/desregistra según el ciclo de vida para no consumir batería en background.
 * Con `SENSOR_DELAY_UI` no se requiere `HIGH_SAMPLING_RATE_SENSORS` (API 31+).
 */
class DeviceSensorsController(context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroscope: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    val accelerometerAvailable: Boolean get() = accelerometer != null
    val gyroscopeAvailable: Boolean get() = gyroscope != null

    private val _snapshot = MutableStateFlow(
        SensorSnapshot(
            accelerometerAvailable = accelerometerAvailable,
            gyroscopeAvailable = gyroscopeAvailable,
        ),
    )
    val snapshot: StateFlow<SensorSnapshot> = _snapshot.asStateFlow()

    private var started = false

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            if (event.values.size < 3) return
            val vector = Vector3(event.values[0], event.values[1], event.values[2])
            _snapshot.update { current ->
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> current.copy(accelerometer = vector)
                    Sensor.TYPE_GYROSCOPE -> current.copy(gyroscope = vector)
                    else -> current
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }

    fun start() {
        if (started) return
        started = true
        accelerometer?.let { sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        gyroscope?.let { sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun stop() {
        if (!started) return
        started = false
        sensorManager?.unregisterListener(listener)
    }
}
