package com.example.linkpad.sensor

/** Vector tridimensional en el sistema de coordenadas del dispositivo. */
data class Vector3(val x: Float = 0f, val y: Float = 0f, val z: Float = 0f)

/**
 * Últimas lecturas de los sensores del teléfono.
 *
 * `accelerometer` está en m/s² y `gyroscope` en rad/s, tal como los entrega
 * `SensorEvent.values`. Los booleanos indican si el hardware existe.
 */
data class SensorSnapshot(
    val accelerometer: Vector3? = null,
    val gyroscope: Vector3? = null,
    val accelerometerAvailable: Boolean = false,
    val gyroscopeAvailable: Boolean = false,
)
