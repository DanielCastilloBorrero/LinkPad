package com.example.linkpad.hid

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.os.Handler
import android.os.Looper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor

/** Estado que se muestra en la pantalla del prototipo. */
data class ProbeStatus(
    val message: String = "Listo",
    val proxyAvailable: Boolean = false,
    val registered: Boolean = false,
    val connected: Boolean = false,
    val host: BluetoothDevice? = null,
    val error: String? = null,
)

/**
 * Prueba mínima de compatibilidad del perfil Bluetooth HID Device (fase 2).
 *
 * Comprueba, en este orden:
 * 1. Que exista un adaptador Bluetooth.
 * 2. Que `getProfileProxy(HID_DEVICE)` entregue un [BluetoothHidDevice].
 * 3. Que `registerApp` acepte el descriptor de [HidProbeDescriptor].
 *
 * No envía reportes: eso se implementa en la fase 5.
 */
class HidProbe(
    private val context: Context,
    private val onStatus: (ProbeStatus) -> Unit,
    private val onLog: (String) -> Unit,
    private val onRumble: (Int, Int) -> Unit = { _, _ -> },
) {
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executor { command -> handler.post(command) }
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    private var adapter: BluetoothAdapter? = null
    private var hidDevice: BluetoothHidDevice? = null
    private var proxyAvailable = false
    private var registered = false
    private var connected = false
    private var host: BluetoothDevice? = null

    /** Proxy activo, necesario para que la fase 5 envíe reportes. */
    val hidDeviceProxy: BluetoothHidDevice?
        get() = hidDevice

    private val serviceListener = object : BluetoothProfile.ServiceListener {
        @SuppressLint("MissingPermission")
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile?) {
            log("onServiceConnected(profile=$profile)")
            if (profile != BluetoothProfile.HID_DEVICE) return

            hidDevice = proxy as? BluetoothHidDevice
            proxyAvailable = hidDevice != null
            if (hidDevice == null) {
                publish("El proxy no es BluetoothHidDevice", "Proxy nulo o tipo inesperado")
                return
            }

            publish("Proxy HID disponible; registrando aplicación")
            register()
        }

        override fun onServiceDisconnected(profile: Int) {
            log("onServiceDisconnected(profile=$profile)")
            hidDevice = null
            proxyAvailable = false
            registered = false
            connected = false
            host = null
            publish("Servicio HID desconectado")
        }
    }

    private val hidCallback = object : BluetoothHidDevice.Callback() {
        override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, isRegistered: Boolean) {
            log("onAppStatusChanged(registered=$isRegistered, plugged=${pluggedDevice?.address})")
            registered = isRegistered
            host = if (isRegistered) pluggedDevice else null
            publish(
                if (isRegistered) "APLICACIÓN HID REGISTRADA" else "Aplicación HID desregistrada",
                if (isRegistered) null else "El sistema desregistró la app (¿Bluetooth apagado o app en background?)",
            )
        }

        override fun onConnectionStateChanged(device: BluetoothDevice?, state: Int) {
            log("onConnectionStateChanged(state=$state, device=${device?.address})")
            connected = state == BluetoothProfile.STATE_CONNECTED
            host = if (connected) device else null
            publish(if (connected) "Host HID conectado" else "Host HID desconectado")
        }

        override fun onGetReport(device: BluetoothDevice?, type: Byte, id: Byte, bufferSize: Int) {
            log("onGetReport(type=$type, id=$id, bufferSize=$bufferSize)")
            val host = device ?: return
            val size = maxOf(bufferSize, HidProbeDescriptor.REPORT_PAYLOAD_SIZE)
            val response = hidDevice?.replyReport(host, type, id, ByteArray(size))
            log("replyReport -> $response")
        }

        override fun onSetReport(device: BluetoothDevice?, type: Byte, id: Byte, data: ByteArray?) {
            log("onSetReport(type=$type, id=$id, size=${data?.size})")
            handleRumble(id, data)
        }

        override fun onSetProtocol(device: BluetoothDevice?, protocol: Byte) {
            log("onSetProtocol(protocol=$protocol)")
        }

        override fun onInterruptData(device: BluetoothDevice?, reportId: Byte, data: ByteArray?) {
            log("onInterruptData(id=$reportId, size=${data?.size})")
            handleRumble(reportId, data)
        }

        override fun onVirtualCableUnplug(device: BluetoothDevice?) {
            log("onVirtualCableUnplug(device=${device?.address})")
            connected = false
            host = null
            publish("Virtual Cable desconectado")
        }
    }

    /** Inicia la comprobación. Requiere BLUETOOTH_CONNECT concedido. */
    @SuppressLint("MissingPermission")
    fun start() {
        log("start()")
        if (hidDevice != null) {
            if (registered) {
                log("Ya hay una aplicación HID registrada; se omite un segundo registro")
                return
            }
            log("Proxy ya disponible; reintentando solo registerApp")
            register()
            return
        }
        try {
            val manager = context.getSystemService(BluetoothManager::class.java)
            val btAdapter = manager?.adapter
            if (btAdapter == null) {
                publish("Adaptador Bluetooth no disponible", "BluetoothManager devolvió null")
                return
            }
            adapter = btAdapter
            if (!btAdapter.isEnabled) {
                publish("Bluetooth desactivado", "Active Bluetooth en el teléfono y vuelva a probar")
                return
            }

            publish("Solicitando proxy HID_DEVICE...")
            val requested = btAdapter.getProfileProxy(context, serviceListener, BluetoothProfile.HID_DEVICE)
            log("getProfileProxy(HID_DEVICE) -> $requested")
            if (!requested) {
                publish("getProfileProxy devolvió false", "El stack quizá no soporte el rol HID Device")
            }
        } catch (securityException: SecurityException) {
            publish("Permiso denegado", securityException.message ?: "SecurityException")
        } catch (exception: Exception) {
            publish("Error inesperado", exception.message ?: exception.toString())
        }
    }

    @SuppressLint("MissingPermission")
    private fun register() {
        val hid = hidDevice ?: return
        try {
            val sdp = BluetoothHidDeviceAppSdpSettings(
                "LinkPad Probe",
                "LinkPad HID Device probe",
                "LinkPad",
                BluetoothHidDevice.SUBCLASS2_GAMEPAD,
                HidProbeDescriptor.REPORT_DESCRIPTOR,
            )
            val accepted = hid.registerApp(sdp, null, null, executor, hidCallback)
            log("registerApp -> $accepted")
            if (!accepted) {
                publish("registerApp devolvió false", "El stack rechazó el registro HID")
            }
        } catch (securityException: SecurityException) {
            publish("Permiso denegado al registrar", securityException.message ?: "SecurityException")
        } catch (exception: Exception) {
            publish("Error al registrar", exception.message ?: exception.toString())
        }
    }

    /** Libera el perfil y desregistra la aplicación. */
    @SuppressLint("MissingPermission")
    fun stop() {
        log("stop()")
        try {
            hidDevice?.let { hid ->
                if (registered) {
                    log("unregisterApp -> ${hid.unregisterApp()}")
                }
                adapter?.closeProfileProxy(BluetoothProfile.HID_DEVICE, hid)
            }
        } catch (securityException: SecurityException) {
            log("SecurityException al liberar: ${securityException.message}")
        } finally {
            hidDevice = null
            adapter = null
            proxyAvailable = false
            registered = false
            connected = false
            host = null
            publish("Probe detenido")
        }
    }

    private fun handleRumble(reportId: Byte, data: ByteArray?) {
        if (reportId != HidProbeDescriptor.RUMBLE_REPORT_ID) return
        if (data == null || data.size < HidProbeDescriptor.RUMBLE_REPORT_SIZE) return
        val left = data[0].toInt() and 0xFF
        val right = data[1].toInt() and 0xFF
        log("Rumble recibido (izq=$left, der=$right)")
        onRumble(left, right)
    }

    private fun publish(message: String, error: String? = null) {
        onStatus(
            ProbeStatus(
                message = message,
                proxyAvailable = proxyAvailable,
                registered = registered,
                connected = connected,
                host = host,
                error = error,
            ),
        )
    }

    private fun log(message: String) {
        onLog("${timeFormat.format(Date())}  $message")
    }
}
