package com.example.linkpad.ui.state

import android.Manifest
import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkpad.haptic.HapticController
import com.example.linkpad.hid.GamepadHidSender
import com.example.linkpad.hid.HidProbe
import com.example.linkpad.hid.ProbeStatus
import com.example.linkpad.input.GamepadInputController
import com.example.linkpad.sensor.DeviceSensorsController
import com.example.linkpad.sensor.SensorHidSender
import com.example.linkpad.sensor.SensorSnapshot
import com.example.linkpad.sensor.Vector3
import com.example.linkpad.service.LinkPadForegroundService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Posee los controladores de dominio para que sobrevivan a cambios de configuración
 * (rotación, tamaño de ventana) y expone estados inmutables a la UI.
 */
class LinkPadViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application.applicationContext

    val inputController = GamepadInputController()
    val sensors = DeviceSensorsController(app)
    private val haptics = HapticController(app)
    private val batteryMonitor = PhoneBatteryMonitor(app)

    @Volatile
    private var probeHost: BluetoothDevice? = null

    private val probe = HidProbe(
        context = app,
        onStatus = { status -> applyProbeStatus(status) },
        onLog = { line -> addLog(line) },
        onRumble = { left, right -> haptics.setRumble(left, right) },
    )

    private val gamepadSender = GamepadHidSender(
        scope = viewModelScope,
        inputController = inputController,
        hidDevice = { probe.hidDeviceProxy },
        host = { probeHost },
        onLog = { line -> addLog(line) },
    )

    private val sensorSender = SensorHidSender(
        scope = viewModelScope,
        sensors = sensors,
        hidDevice = { probe.hidDeviceProxy },
        host = { probeHost },
        onLog = { line -> addLog(line) },
    )

    private val _controllerUiState = MutableStateFlow(ControllerUiState())
    val controllerUiState: StateFlow<ControllerUiState> = _controllerUiState.asStateFlow()

    val batteryUiState: StateFlow<BatteryUiState> = batteryMonitor.state

    private val _motionUiState = MutableStateFlow(MotionUiState())
    val motionUiState: StateFlow<MotionUiState> = _motionUiState.asStateFlow()

    private val _hidUiState = MutableStateFlow(HidUiState())
    val hidUiState: StateFlow<HidUiState> = _hidUiState.asStateFlow()

    private val _diagnosticsState = MutableStateFlow(buildDiagnostics(HidUiState()))
    val diagnosticsState: StateFlow<DiagnosticsState> = _diagnosticsState.asStateFlow()

    private val _controlMode = MutableStateFlow(ControlMode.GAMEPAD)
    val controlMode: StateFlow<ControlMode> = _controlMode.asStateFlow()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    private val bluetoothReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                refreshBluetoothState()
            }
        }
    }

    init {
        inputController.start(app)
        sensors.start()

        if (hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
            runCatching {
                app.registerReceiver(
                    bluetoothReceiver,
                    IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED),
                )
            }
        }

        refreshBluetoothState()
        _hidUiState.update {
            it.copy(
                bluetoothGranted = hasPermission(Manifest.permission.BLUETOOTH_CONNECT),
                notificationsGranted = hasPermission(Manifest.permission.POST_NOTIFICATIONS),
            )
        }
        _motionUiState.update {
            it.copy(
                accelerometerAvailable = sensors.accelerometerAvailable,
                gyroscopeAvailable = sensors.gyroscopeAvailable,
            )
        }

        viewModelScope.launch {
            combine(inputController.state, inputController.connected) { state, connected ->
                ControllerUiState.from(state, connected)
            }.collect { _controllerUiState.value = it }
        }

        viewModelScope.launch {
            sensors.snapshot.collect { snapshot -> applySensorSnapshot(snapshot) }
        }
    }

    fun onKeyEvent(event: KeyEvent): Boolean = inputController.onKeyEvent(event)

    fun onGenericMotionEvent(event: MotionEvent): Boolean = inputController.onGenericMotionEvent(event)

    fun setPermissions(bluetoothGranted: Boolean, notificationsGranted: Boolean) {
        _hidUiState.update {
            it.copy(
                bluetoothGranted = bluetoothGranted,
                notificationsGranted = notificationsGranted,
                checking = false,
            )
        }
        refreshBluetoothState()
        publishDiagnostics()
    }

    fun startHid() {
        if (_hidUiState.value.registered) {
            addLog("HID ya registrado; se omite inicio duplicado")
            return
        }
        if (!hasPermission(Manifest.permission.POST_NOTIFICATIONS) ||
            !hasPermission(Manifest.permission.BLUETOOTH_CONNECT)
        ) {
            addLog("Faltan permisos para iniciar HID")
            return
        }
        ContextCompat.startForegroundService(
            app,
            Intent(app, LinkPadForegroundService::class.java),
        )
        probe.start()
        publishDiagnostics()
    }

    fun stopHid() {
        gamepadSender.stop()
        sensorSender.stop()
        haptics.stop()
        probe.stop()
        probeHost = null
        app.stopService(Intent(app, LinkPadForegroundService::class.java))
        publishDiagnostics()
    }

    /** Reevalúa el estado real; solo vuelve a solicitar el proxy si aún no está disponible. */
    fun runDiagnostics() {
        refreshBluetoothState()
        _hidUiState.update {
            it.copy(
                bluetoothGranted = hasPermission(Manifest.permission.BLUETOOTH_CONNECT),
                notificationsGranted = hasPermission(Manifest.permission.POST_NOTIFICATIONS),
                checking = true,
            )
        }
        publishDiagnostics()
        if (!_hidUiState.value.proxyAvailable &&
            _hidUiState.value.bluetoothGranted &&
            _hidUiState.value.bluetoothEnabled
        ) {
            probe.start()
        } else {
            _hidUiState.update { it.copy(checking = false) }
            publishDiagnostics()
        }
    }

    fun setControlMode(mode: ControlMode) {
        _controlMode.value = mode
    }

    fun setSensitivity(value: Float) {
        _motionUiState.update { it.copy(sensitivity = value.coerceIn(0.1f, 1f)) }
    }

    fun setCameraMode(enabled: Boolean) {
        _motionUiState.update { it.copy(cameraMode = enabled) }
    }

    fun setInvertAxes(enabled: Boolean) {
        _motionUiState.update { it.copy(invertAxes = enabled) }
    }

    fun calibrateNeutral() {
        _motionUiState.update { current ->
            current.copy(neutral = current.currentAccelerometer, calibrated = true)
        }
        addLog("Neutral de movimiento calibrado")
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    override fun onCleared() {
        gamepadSender.stop()
        sensorSender.stop()
        haptics.stop()
        probe.stop()
        sensors.stop()
        inputController.stop()
        batteryMonitor.close()
        runCatching { app.unregisterReceiver(bluetoothReceiver) }
        app.stopService(Intent(app, LinkPadForegroundService::class.java))
        super.onCleared()
    }

    private fun applyProbeStatus(status: ProbeStatus) {
        probeHost = status.host
        val name = status.host?.let(::hostNameSafe)
        _hidUiState.update {
            it.copy(
                proxyAvailable = status.proxyAvailable,
                registered = status.registered,
                hostConnected = status.connected,
                hostName = name,
                message = status.message,
                error = status.error,
                checking = false,
            )
        }
        if (status.registered && status.host != null) {
            gamepadSender.start()
            sensorSender.start()
        } else {
            gamepadSender.stop()
            sensorSender.stop()
        }
        publishDiagnostics()
    }

    private fun applySensorSnapshot(snapshot: SensorSnapshot) {
        _motionUiState.update {
            it.copy(
                accelerometerAvailable = snapshot.accelerometerAvailable,
                gyroscopeAvailable = snapshot.gyroscopeAvailable,
                currentAccelerometer = snapshot.accelerometer ?: Vector3(),
                currentGyroscope = snapshot.gyroscope ?: Vector3(),
            )
        }
    }

    private fun refreshBluetoothState() {
        val enabled = if (hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
            val manager = app.getSystemService(BluetoothManager::class.java)
            runCatching { manager?.adapter?.isEnabled == true }.getOrDefault(false)
        } else {
            false
        }
        _hidUiState.update { it.copy(bluetoothEnabled = enabled) }
        publishDiagnostics()
    }

    private fun publishDiagnostics() {
        _diagnosticsState.value = buildDiagnostics(_hidUiState.value)
    }

    private fun hasPermission(permission: String): Boolean =
        ContextCompat.checkSelfPermission(app, permission) == PackageManager.PERMISSION_GRANTED

    private fun hostNameSafe(device: BluetoothDevice): String? =
        try {
            if (hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) device.name else null
        } catch (_: SecurityException) {
            null
        }

    private fun addLog(line: String) {
        _logs.update { current -> (current + line).takeLast(MAX_LOG_LINES) }
    }

    private companion object {
        const val MAX_LOG_LINES = 120
    }
}
