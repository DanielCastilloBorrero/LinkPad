package com.example.linkpad.hid

import com.example.linkpad.core.GamepadButton
import com.example.linkpad.core.GamepadState
import kotlin.math.roundToInt

/**
 * Codifica un [GamepadState] en el reporte de 9 bytes descrito por
 * [HidProbeDescriptor]. El Report ID se envía por separado a `sendReport`.
 *
 * Distribución:
 * - bytes 0-1: máscara de 16 botones (little endian); bit `ordinal` de cada botón.
 * - byte 2: D-pad como hat switch (0..7, 8 = centro).
 * - bytes 3-6: X, Y, Z, Rz en [0, 255], centro 128.
 * - bytes 7-8: gatillos izquierdo y derecho en [0, 255].
 */
object GamepadReportEncoder {

    fun encode(state: GamepadState): ByteArray {
        val report = ByteArray(HidProbeDescriptor.REPORT_PAYLOAD_SIZE)

        var buttonBits = 0
        state.buttons.forEach { button: GamepadButton ->
            buttonBits = buttonBits or (1 shl button.ordinal)
        }
        report[0] = (buttonBits and 0xFF).toByte()
        report[1] = ((buttonBits shr 8) and 0xFF).toByte()

        report[2] = encodeHat(state).toByte()

        report[3] = encodeAxis(state.leftStickX)
        report[4] = encodeAxis(state.leftStickY)
        report[5] = encodeAxis(state.rightStickX)
        report[6] = encodeAxis(state.rightStickY)

        report[7] = encodeTrigger(state.leftTrigger)
        report[8] = encodeTrigger(state.rightTrigger)

        return report
    }

    private fun encodeAxis(value: Float): Byte =
        (((value.coerceIn(-1f, 1f) + 1f) / 2f) * 255f).roundToInt().coerceIn(0, 255).toByte()

    private fun encodeTrigger(value: Float): Byte =
        (value.coerceIn(0f, 1f) * 255f).roundToInt().coerceIn(0, 255).toByte()

    /** Orden HID estándar: 0=arriba, 1=arriba-derecha, ... 7=arriba-izquierda, 8=centro. */
    private fun encodeHat(state: GamepadState): Int {
        val up = state.dpadUp
        val down = state.dpadDown
        val left = state.dpadLeft
        val right = state.dpadRight

        return when {
            up && right -> 1
            right && down -> 3
            down && left -> 5
            left && up -> 7
            up -> 0
            right -> 2
            down -> 4
            left -> 6
            else -> 8
        }
    }
}
