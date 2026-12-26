package com.example.linkpad.core

/**
 * Estado normalizado del mando, ya desacoplado de `KeyEvent` y `MotionEvent`.
 *
 * Los ejes están en [-1, 1] y los gatillos en [0, 1], tal como los entrega el
 * Android Input Framework para este dispositivo (ver `dumpsys input`).
 */
data class GamepadState(
    val buttons: Set<GamepadButton> = emptySet(),
    val dpadUp: Boolean = false,
    val dpadDown: Boolean = false,
    val dpadLeft: Boolean = false,
    val dpadRight: Boolean = false,
    val leftStickX: Float = 0f,
    val leftStickY: Float = 0f,
    val rightStickX: Float = 0f,
    val rightStickY: Float = 0f,
    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f,
) {
    companion object {
        val IDLE = GamepadState()
    }
}
