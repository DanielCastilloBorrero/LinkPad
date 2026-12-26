package com.example.linkpad.haptic

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RumbleMapperTest {

    @Test
    fun `la intensidad es el maximo de ambos motores y se limita a 0-255`() {
        assertEquals(0, RumbleMapper.intensity(0, 0))
        assertEquals(120, RumbleMapper.intensity(40, 120))
        assertEquals(255, RumbleMapper.intensity(300, -5))
    }

    @Test
    fun `el ciclo de trabajo crece con la intensidad y suma 100 ms`() {
        val low = RumbleMapper.pulseOnDurationMs(20)
        val high = RumbleMapper.pulseOnDurationMs(255)

        assertTrue(high > low)
        assertEquals(100L, low + RumbleMapper.pulseOffDurationMs(20))
        assertEquals(100L, high + RumbleMapper.pulseOffDurationMs(255))
    }
}
