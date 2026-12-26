package com.example.linkpad.sensor

import org.junit.Assert.assertEquals
import org.junit.Test

class SensorReportEncoderTest {

    @Test
    fun `el reporte mide 12 bytes y los sensores ausentes se codifican a cero`() {
        val report = SensorReportEncoder.encode(SensorSnapshot())

        assertEquals(12, report.size)
        assertEquals(List(12) { 0.toByte() }, report.toList())
    }

    @Test
    fun `los valores se escalan por mil en little endian`() {
        val report = SensorReportEncoder.encode(
            SensorSnapshot(
                accelerometer = Vector3(1f, -1f, 0.5f),
                gyroscope = Vector3(0.25f, -0.25f, 2f),
            ),
        )

        assertInt16(report, 0, 1000)
        assertInt16(report, 2, -1000)
        assertInt16(report, 4, 500)
        assertInt16(report, 6, 250)
        assertInt16(report, 8, -250)
        assertInt16(report, 10, 2000)
    }

    @Test
    fun `los valores fuera de rango se limitan a int16`() {
        val report = SensorReportEncoder.encode(
            SensorSnapshot(accelerometer = Vector3(100f, -100f, 0f)),
        )

        assertInt16(report, 0, 32767)
        assertInt16(report, 2, -32768)
    }

    private fun assertInt16(report: ByteArray, offset: Int, expected: Int) {
        val value = (report[offset].toInt() and 0xFF) or ((report[offset + 1].toInt() and 0xFF) shl 8)
        val signed = if (value > 32767) value - 65536 else value
        assertEquals(expected, signed)
    }
}
