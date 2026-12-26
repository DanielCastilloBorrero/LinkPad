package com.example.linkpad.input

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamepadAxisMapperTest {

    @Test
    fun `la zona muerta elimina la deriva y reescala`() {
        assertEquals(0f, GamepadAxisMapper.deadzone(0.05f))
        assertEquals(0f, GamepadAxisMapper.deadzone(-0.05f))
        assertEquals(1f, GamepadAxisMapper.deadzone(1f))
        assertEquals(-1f, GamepadAxisMapper.deadzone(-1f))
        assertTrue(GamepadAxisMapper.deadzone(0.5f) > 0f)
        assertTrue(GamepadAxisMapper.deadzone(-0.5f) < 0f)
    }

    @Test
    fun `los gatillos se limitan a cero uno`() {
        assertEquals(0f, GamepadAxisMapper.trigger(-1f))
        assertEquals(1f, GamepadAxisMapper.trigger(2f))
        assertEquals(0.5f, GamepadAxisMapper.trigger(0.5f))
    }

    @Test
    fun `la cruceta interpreta los ejes HAT de Android`() {
        val up = GamepadAxisMapper.hat(0f, -1f)
        assertTrue(up.up)
        assertFalse(up.down)
        assertFalse(up.left)
        assertFalse(up.right)

        val downLeft = GamepadAxisMapper.hat(-1f, 1f)
        assertTrue(downLeft.down)
        assertTrue(downLeft.left)
        assertFalse(downLeft.up)
        assertFalse(downLeft.right)

        val center = GamepadAxisMapper.hat(0f, 0f)
        assertFalse(center.up || center.down || center.left || center.right)
    }
}
