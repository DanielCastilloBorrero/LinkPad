package com.example.linkpad.sensor

import com.example.linkpad.hid.HidProbeDescriptor
import kotlin.math.roundToInt

/**
 * Codifica [SensorSnapshot] en el Report ID 2 de 12 bytes:
 * acelerómetro X/Y/Z y giroscopio X/Y/Z como int16 little-endian con escala 1/1000.
 *
 * Un sensor ausente se envía como ceros para mantener el tamaño fijo del reporte.
 */
object SensorReportEncoder {

    const val SCALE = 1000f

    fun encode(snapshot: SensorSnapshot): ByteArray {
        val report = ByteArray(HidProbeDescriptor.SENSOR_REPORT_SIZE)
        writeVector(report, 0, snapshot.accelerometer)
        writeVector(report, 6, snapshot.gyroscope)
        return report
    }

    private fun writeVector(report: ByteArray, offset: Int, vector: Vector3?) {
        val values = floatArrayOf(
            vector?.x ?: 0f,
            vector?.y ?: 0f,
            vector?.z ?: 0f,
        )
        values.forEachIndexed { index, value ->
            val scaled = (value * SCALE).roundToInt().coerceIn(-32768, 32767)
            report[offset + index * 2] = (scaled and 0xFF).toByte()
            report[offset + index * 2 + 1] = ((scaled shr 8) and 0xFF).toByte()
        }
    }
}
