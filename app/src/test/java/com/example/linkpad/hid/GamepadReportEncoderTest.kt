package com.example.linkpad.hid

import com.example.linkpad.core.GamepadButton
import com.example.linkpad.core.GamepadState
import org.junit.Assert.assertEquals
import org.junit.Test

class GamepadReportEncoderTest {

    @Test
    fun `el estado neutro produce ejes centrados y hat neutro`() {
        val report = GamepadReportEncoder.encode(GamepadState.IDLE)

        assertEquals(9, report.size)
        assertEquals(0, report[0].toInt())
        assertEquals(0, report[1].toInt())
        assertEquals(8, report[2].toInt())
        assertEquals(128, report[3].toInt() and 0xFF)
        assertEquals(128, report[4].toInt() and 0xFF)
        assertEquals(128, report[5].toInt() and 0xFF)
        assertEquals(128, report[6].toInt() and 0xFF)
        assertEquals(0, report[7].toInt() and 0xFF)
        assertEquals(0, report[8].toInt() and 0xFF)
    }

    @Test
    fun `los botones se codifican como mascara little endian`() {
        val report = GamepadReportEncoder.encode(
            GamepadState(buttons = setOf(GamepadButton.A, GamepadButton.SELECT, GamepadButton.THUMBR)),
        )

        // A = bit 0, SELECT = bit 10, THUMBR = bit 14
        assertEquals(0x01, report[0].toInt() and 0xFF)
        assertEquals(0x44, report[1].toInt() and 0xFF)
    }

    @Test
    fun `el D-pad usa los valores del hat switch HID`() {
        fun hatOf(state: GamepadState) = GamepadReportEncoder.encode(state)[2].toInt()

        assertEquals(0, hatOf(GamepadState(dpadUp = true)))
        assertEquals(1, hatOf(GamepadState(dpadUp = true, dpadRight = true)))
        assertEquals(2, hatOf(GamepadState(dpadRight = true)))
        assertEquals(3, hatOf(GamepadState(dpadRight = true, dpadDown = true)))
        assertEquals(4, hatOf(GamepadState(dpadDown = true)))
        assertEquals(5, hatOf(GamepadState(dpadDown = true, dpadLeft = true)))
        assertEquals(6, hatOf(GamepadState(dpadLeft = true)))
        assertEquals(7, hatOf(GamepadState(dpadLeft = true, dpadUp = true)))
        assertEquals(8, hatOf(GamepadState.IDLE))
    }

    @Test
    fun `ejes y gatillos se escalan a bytes`() {
        val report = GamepadReportEncoder.encode(
            GamepadState(
                leftStickX = 1f,
                leftStickY = -1f,
                rightStickX = 0f,
                rightStickY = 1f,
                leftTrigger = 1f,
                rightTrigger = 0.5f,
            ),
        )

        assertEquals(255, report[3].toInt() and 0xFF)
        assertEquals(0, report[4].toInt() and 0xFF)
        assertEquals(128, report[5].toInt() and 0xFF)
        assertEquals(255, report[6].toInt() and 0xFF)
        assertEquals(255, report[7].toInt() and 0xFF)
        assertEquals(128, report[8].toInt() and 0xFF)
    }
}
