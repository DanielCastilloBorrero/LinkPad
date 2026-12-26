package com.example.linkpad.hid

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import com.example.linkpad.core.GamepadState
import com.example.linkpad.input.GamepadInputController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.launch

/**
 * Envía el estado del mando al host HID conectado mediante `sendReport`.
 *
 * Se mantiene separado de [HidProbe] para que la captura, la codificación y el
 * transporte puedan probarse de forma independiente.
 */
class GamepadHidSender(
    private val scope: CoroutineScope,
    private val inputController: GamepadInputController,
    private val hidDevice: () -> BluetoothHidDevice?,
    private val host: () -> BluetoothDevice?,
    private val onLog: (String) -> Unit = {},
) {
    private var job: Job? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            inputController.events.conflate().collect { state -> send(state) }
        }
        onLog("Envío HID iniciado")
    }

    fun stop() {
        if (job == null) return
        job?.cancel()
        job = null
        onLog("Envío HID detenido")
    }

    @SuppressLint("MissingPermission")
    private fun send(state: GamepadState) {
        val device = hidDevice() ?: return
        val connectedHost = host() ?: return
        val report = GamepadReportEncoder.encode(state)

        try {
            device.sendReport(connectedHost, HidProbeDescriptor.REPORT_ID.toInt(), report)
        } catch (securityException: SecurityException) {
            onLog("Error de permiso al enviar reporte: ${securityException.message}")
        } catch (exception: Exception) {
            onLog("Error al enviar reporte: ${exception.message}")
        }
    }
}
