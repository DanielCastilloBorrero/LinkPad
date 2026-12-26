package com.example.linkpad.hid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifica la estructura del descriptor multi-reporte y que el tamaño de cada reporte
 * coincide con los items Input/Output declarados.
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
    fun `los tres reportes tienen el tamaño declarado`() {
        val bitsByReport = parseReportBits(HidProbeDescriptor.REPORT_DESCRIPTOR)

        assertEquals(
            HidProbeDescriptor.GAMEPAD_REPORT_SIZE * 8,
            bitsByReport[HidProbeDescriptor.GAMEPAD_REPORT_ID]?.input,
        )
        assertEquals(
            HidProbeDescriptor.SENSOR_REPORT_SIZE * 8,
            bitsByReport[HidProbeDescriptor.SENSOR_REPORT_ID]?.input,
        )
        assertEquals(
            HidProbeDescriptor.RUMBLE_REPORT_SIZE * 8,
            bitsByReport[HidProbeDescriptor.RUMBLE_REPORT_ID]?.output,
        )
    }

    private data class ReportBits(var input: Int = 0, var output: Int = 0)

    private fun parseReportBits(descriptor: ByteArray): Map<Byte, ReportBits> {
        val result = mutableMapOf<Byte, ReportBits>()
        var currentId: Byte = 0
        var index = 0
        var reportSize = 0
        var reportCount = 0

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
                TAG_REPORT_ID -> currentId = data[0]
                TAG_REPORT_SIZE -> reportSize = data[0].toInt() and 0xFF
                TAG_REPORT_COUNT -> reportCount = data[0].toInt() and 0xFF
                TAG_INPUT -> result.getOrPut(currentId) { ReportBits() }.input += reportSize * reportCount
                TAG_OUTPUT -> result.getOrPut(currentId) { ReportBits() }.output += reportSize * reportCount
            }

            index += 1 + dataSize
        }
        return result
    }

    private companion object {
        const val TAG_REPORT_ID = 0x84
        const val TAG_REPORT_SIZE = 0x74
        const val TAG_REPORT_COUNT = 0x94
        const val TAG_INPUT = 0x80
        const val TAG_OUTPUT = 0x90
    }
}
