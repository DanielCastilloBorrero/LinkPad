package com.example.linkpad.input

import android.view.KeyEvent
import com.example.linkpad.core.GamepadButton

/** Traduce los `KEYCODE_BUTTON_*` de Android a botones lógicos de LinkPad. */
object GamepadKeyMapper {

    fun fromKeyCode(keyCode: Int): GamepadButton? = when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_A -> GamepadButton.A
        KeyEvent.KEYCODE_BUTTON_B -> GamepadButton.B
        KeyEvent.KEYCODE_BUTTON_C -> GamepadButton.C
        KeyEvent.KEYCODE_BUTTON_X -> GamepadButton.X
        KeyEvent.KEYCODE_BUTTON_Y -> GamepadButton.Y
        KeyEvent.KEYCODE_BUTTON_Z -> GamepadButton.Z
        KeyEvent.KEYCODE_BUTTON_L1 -> GamepadButton.L1
        KeyEvent.KEYCODE_BUTTON_R1 -> GamepadButton.R1
        KeyEvent.KEYCODE_BUTTON_L2 -> GamepadButton.L2
        KeyEvent.KEYCODE_BUTTON_R2 -> GamepadButton.R2
        KeyEvent.KEYCODE_BUTTON_SELECT -> GamepadButton.SELECT
        KeyEvent.KEYCODE_BUTTON_START -> GamepadButton.START
        KeyEvent.KEYCODE_BUTTON_MODE -> GamepadButton.MODE
        KeyEvent.KEYCODE_BUTTON_THUMBL -> GamepadButton.THUMBL
        KeyEvent.KEYCODE_BUTTON_THUMBR -> GamepadButton.THUMBR
        else -> null
    }
}
