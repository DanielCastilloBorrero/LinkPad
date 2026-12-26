package com.example.linkpad.sensor

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import com.example.linkpad.hid.HidProbeDescriptor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Envía las lecturas de sensores como Report ID 2 al host HID conectado. */
class SensorHidSender(
    private val scope: CoroutineScope,
    private val sensors: DeviceSensorsController,
    private val hidDevice: () -> BluetoothHidDevice?,
    private val host: () -> BluetoothDevice?,
    private val onLog: (String) -> Unit = {},
) {
    private var job: Job? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            sensors.snapshot.collect { snapshot -> send(snapshot) }
        }
        onLog("Envío de sensores iniciado")
    }

    fun stop() {
        if (job == null) return
        job?.cancel()
        job = null
        onLog("Envío de sensores detenido")
    }

    @SuppressLint("MissingPermission")
    private fun send(snapshot: SensorSnapshot) {
        val device = hidDevice() ?: return
        val connectedHost = host() ?: return
        val report = SensorReportEncoder.encode(snapshot)

        try {
            device.sendReport(connectedHost, HidProbeDescriptor.SENSOR_REPORT_ID.toInt(), report)
        } catch (securityException: SecurityException) {
            onLog("Error de permiso al enviar sensores: ${securityException.message}")
        } catch (exception: Exception) {
            onLog("Error al enviar sensores: ${exception.message}")
        }
    }
}
