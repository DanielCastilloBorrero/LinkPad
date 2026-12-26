package com.example.linkpad.input

import kotlin.math.abs
import kotlin.math.sign

/** Estado de la cruceta derivado de los ejes `AXIS_HAT_X` / `AXIS_HAT_Y`. */
data class DpadState(
    val up: Boolean,
    val down: Boolean,
    val left: Boolean,
    val right: Boolean,
)

/** Normalización de ejes y gatillos previa a la codificación HID. */
object GamepadAxisMapper {

    const val DEFAULT_DEADZONE = 0.08f

    /**
     * Aplica una zona muerta y reescala para que el eje vuelva a cubrir [-1, 1].
     * Android ya aplica el `flat` del descriptor, pero este ajuste evita derivas.
     */
    fun deadzone(value: Float, threshold: Float = DEFAULT_DEADZONE): Float {
        if (value.isNaN()) return 0f
        val magnitude = abs(value)
        if (magnitude <= threshold) return 0f
        return ((value - sign(value) * threshold) / (1f - threshold)).coerceIn(-1f, 1f)
    }

    fun trigger(value: Float): Float =
        if (value.isNaN()) 0f else value.coerceIn(0f, 1f)

    /** En Android, HAT_Y = -1 es arriba y +1 es abajo. */
    fun hat(x: Float, y: Float): DpadState = DpadState(
        up = y < -0.5f,
        down = y > 0.5f,
        left = x < -0.5f,
        right = x > 0.5f,
    )
}
