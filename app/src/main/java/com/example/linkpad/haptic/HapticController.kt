package com.example.linkpad.haptic

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Aplica la respuesta háptica solicitada por Windows mediante el Output Report de rumble.
 *
 * Si el vibrador tiene control de amplitud se usa la intensidad recibida; si no (caso del
 * moto g86 power 5G), se modula el ciclo de trabajo de una pulsación repetida.
 */
class HapticController(context: Context) {

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    val available: Boolean get() = vibrator?.hasVibrator() == true
    val hasAmplitudeControl: Boolean get() = available && vibrator?.hasAmplitudeControl() == true

    private var active = false

    @SuppressLint("MissingPermission")
    fun setRumble(left: Int, right: Int) {
        val motor = vibrator ?: return
        if (!available) return

        val intensity = RumbleMapper.intensity(left, right)
        if (intensity == 0) {
            stop()
            return
        }

        val effect = if (hasAmplitudeControl) {
            VibrationEffect.createWaveform(
                longArrayOf(0, 50, 20),
                intArrayOf(0, intensity, 0),
                0,
            )
        } else {
            VibrationEffect.createWaveform(
                longArrayOf(
                    0,
                    RumbleMapper.pulseOnDurationMs(intensity),
                    RumbleMapper.pulseOffDurationMs(intensity),
                ),
                intArrayOf(0, VibrationEffect.DEFAULT_AMPLITUDE, 0),
                0,
            )
        }

        motor.vibrate(effect)
        active = true
    }

    @SuppressLint("MissingPermission")
    fun stop() {
        if (!active) return
        vibrator?.cancel()
        active = false
    }
}
