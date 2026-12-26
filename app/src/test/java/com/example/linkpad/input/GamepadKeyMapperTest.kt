package com.example.linkpad.input

import android.view.KeyEvent
import com.example.linkpad.core.GamepadButton
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GamepadKeyMapperTest {

    @Test
    fun `mapea los botones del mando y descarta otros keycodes`() {
        assertEquals(GamepadButton.A, GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_BUTTON_A))
        assertEquals(GamepadButton.B, GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_BUTTON_B))
        assertEquals(GamepadButton.X, GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_BUTTON_X))
        assertEquals(GamepadButton.L2, GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_BUTTON_L2))
        assertEquals(GamepadButton.START, GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_BUTTON_START))
        assertEquals(GamepadButton.THUMBR, GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_BUTTON_THUMBR))

        assertNull(GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_VOLUME_UP))
        assertNull(GamepadKeyMapper.fromKeyCode(KeyEvent.KEYCODE_UNKNOWN))
    }

    @Test
    fun `los quince botones tienen un mapeo unico`() {
        val keyCodes = listOf(
            KeyEvent.KEYCODE_BUTTON_A,
            KeyEvent.KEYCODE_BUTTON_B,
            KeyEvent.KEYCODE_BUTTON_C,
            KeyEvent.KEYCODE_BUTTON_X,
            KeyEvent.KEYCODE_BUTTON_Y,
            KeyEvent.KEYCODE_BUTTON_Z,
            KeyEvent.KEYCODE_BUTTON_L1,
            KeyEvent.KEYCODE_BUTTON_R1,
            KeyEvent.KEYCODE_BUTTON_L2,
            KeyEvent.KEYCODE_BUTTON_R2,
            KeyEvent.KEYCODE_BUTTON_SELECT,
            KeyEvent.KEYCODE_BUTTON_START,
            KeyEvent.KEYCODE_BUTTON_MODE,
            KeyEvent.KEYCODE_BUTTON_THUMBL,
            KeyEvent.KEYCODE_BUTTON_THUMBR,
        )

        val mapped = keyCodes.mapNotNull(GamepadKeyMapper::fromKeyCode)
        assertEquals(keyCodes.size, mapped.size)
        assertEquals(enumValues<GamepadButton>().toSet(), mapped.toSet())
    }
}
