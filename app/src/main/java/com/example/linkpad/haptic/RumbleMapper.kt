package com.example.linkpad.haptic

/** Lógica pura para convertir magnitudes de rumble en parámetros de vibración. */
object RumbleMapper {

    fun intensity(left: Int, right: Int): Int = maxOf(left, right).coerceIn(0, 255)

    /** En vibradores sin control de amplitud, la intensidad se aproxima con el ciclo de trabajo. */
    fun pulseOnDurationMs(intensity: Int): Long =
        20L + (intensity.coerceIn(0, 255).toLong() * 80L / 255L)

    fun pulseOffDurationMs(intensity: Int): Long = 100L - pulseOnDurationMs(intensity)
}
