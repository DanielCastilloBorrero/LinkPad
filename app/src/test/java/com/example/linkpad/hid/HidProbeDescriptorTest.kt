package com.example.linkpad.hid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica que el descriptor del probe es estructuralmente válido y que el tamaño de
 * reporte declarado coincide con los items Input del descriptor.
 */
class HidProbeDescriptorTest {

    @Test
    fun `el descriptor termina en End Collection y respeta el limite de la API`() {
        val descriptor = HidProbeDescriptor.REPORT_DESCRIPTOR

        assertTrue(descriptor.isNotEmpty())
        assertEquals(0xC0.toByte(), descriptor.last())
        assertTrue("El descriptor no puede superar 2048 bytes", descriptor.size <= 2048)
    }

    @Test
    fun `los items Input suman 9 bytes de payload`() {
        val descriptor = HidProbeDescriptor.REPORT_DESCRIPTOR
        var index = 0
        var reportSize = 0
        var reportCount = 0
        var totalBits = 0

        while (index < descriptor.size) {
            val prefix = descriptor[index].toInt() and 0xFF
            val sizeCode = prefix and 0x03
            val dataSize = if (sizeCode == 3) 4 else sizeCode
            val tag = prefix and 0xFC
            val data = descriptor.copyOfRange(
                index + 1,
                (index + 1 + dataSize).coerceAtMost(descriptor.size),
            )

            when (tag) {
                TAG_REPORT_SIZE -> reportSize = data[0].toInt() and 0xFF
                TAG_REPORT_COUNT -> reportCount = data[0].toInt() and 0xFF
                TAG_INPUT -> totalBits += reportSize * reportCount
            }

            index += 1 + dataSize
        }

        assertEquals(HidProbeDescriptor.REPORT_PAYLOAD_SIZE * 8, totalBits)
    }

    private companion object {
        const val TAG_REPORT_SIZE = 0x74
        const val TAG_REPORT_COUNT = 0x94
        const val TAG_INPUT = 0x80
    }
}
