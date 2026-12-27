package com.example.linkpad.ui.state

import com.example.linkpad.core.GamepadButton
import com.example.linkpad.core.GamepadState
import com.example.linkpad.sensor.Vector3

enum class ControlMode { GAMEPAD, MOTION, HYBRID }

enum class DiagnosticOutcome {
    OK,
    CHECKING,
    MISSING_PERMISSIONS,
    BLUETOOTH_OFF,
    HID_UNAVAILABLE,
    CONFIG_REQUIRED,
    ERROR,
}

data class BatteryUiState(
    val percentage: Int? = null,
    val isCharging: Boolean = false,
)

data class ControllerUiState(
    val isUsbConnected: Boolean = false,
    val leftStickX: Float = 0f,
    val leftStickY: Float = 0f,
    val rightStickX: Float = 0f,
    val rightStickY: Float = 0f,
    val leftTrigger: Float = 0f,
    val rightTrigger: Float = 0f,
    val dpadUp: Boolean = false,
    val dpadDown: Boolean = false,
    val dpadLeft: Boolean = false,
    val dpadRight: Boolean = false,
    val activeButtons: Set<GamepadButton> = emptySet(),
) {
    companion object {
        fun from(state: GamepadState, connected: Boolean): ControllerUiState = ControllerUiState(
            isUsbConnected = connected,
            leftStickX = state.leftStickX,
            leftStickY = state.leftStickY,
            rightStickX = state.rightStickX,
            rightStickY = state.rightStickY,
            leftTrigger = state.leftTrigger,
            rightTrigger = state.rightTrigger,
            dpadUp = state.dpadUp,
            dpadDown = state.dpadDown,
            dpadLeft = state.dpadLeft,
            dpadRight = state.dpadRight,
            activeButtons = state.buttons,
        )
    }
}

data class MotionUiState(
    val accelerometerAvailable: Boolean = false,
    val gyroscopeAvailable: Boolean = false,
    val currentAccelerometer: Vector3 = Vector3(),
    val currentGyroscope: Vector3 = Vector3(),
    val sensitivity: Float = 0.7f,
    val cameraMode: Boolean = false,
    val invertAxes: Boolean = false,
    val neutral: Vector3 = Vector3(),
    val calibrated: Boolean = false,
)

data class HidUiState(
    val bluetoothGranted: Boolean = false,
    val notificationsGranted: Boolean = false,
    val bluetoothEnabled: Boolean = false,
    val proxyAvailable: Boolean = false,
    val registered: Boolean = false,
    val hostConnected: Boolean = false,
    val hostName: String? = null,
    val message: String = "HID no iniciado",
    val error: String? = null,
    val checking: Boolean = false,
)

data class DiagnosticCheck(
    val label: String,
    val passed: Boolean,
    val detail: String? = null,
)

data class DiagnosticsState(
    val outcome: DiagnosticOutcome = DiagnosticOutcome.CHECKING,
    val headline: String = "Comprobación en curso",
    val description: String = "Consultando el estado de Bluetooth y del perfil HID.",
    val checks: List<DiagnosticCheck> = emptyList(),
)

/** Traduce los estados reales a un diagnóstico comprensible sin atribuir causas no verificadas. */
fun buildDiagnostics(state: HidUiState): DiagnosticsState {
    val checks = listOf(
        DiagnosticCheck(
            "Bluetooth activado",
            state.bluetoothEnabled,
            if (state.bluetoothEnabled) null else "Active Bluetooth en el teléfono",
        ),
        DiagnosticCheck(
            "Permisos Bluetooth concedidos",
            state.bluetoothGranted,
            if (state.bluetoothGranted) null else "Conceda BLUETOOTH_CONNECT",
        ),
        DiagnosticCheck(
            "Servicio Bluetooth HID accesible",
            state.proxyAvailable,
            if (state.proxyAvailable) null else "El stack no ha enlazado el perfil HID Device",
        ),
        DiagnosticCheck(
            "Registro de la aplicación HID",
            state.registered,
            if (state.registered) null else "Pulse «Iniciar HID» para registrar la app",
        ),
        DiagnosticCheck(
            "Conexión con el PC",
            state.hostConnected,
            if (state.hostConnected) state.hostName else "Esperando al host emparejado",
        ),
    )

    val outcome = when {
        state.checking -> DiagnosticOutcome.CHECKING
        !state.bluetoothGranted || !state.notificationsGranted -> DiagnosticOutcome.MISSING_PERMISSIONS
        !state.bluetoothEnabled -> DiagnosticOutcome.BLUETOOTH_OFF
        !state.proxyAvailable -> DiagnosticOutcome.CONFIG_REQUIRED
        state.error != null -> DiagnosticOutcome.ERROR
        state.registered && state.hostConnected -> DiagnosticOutcome.OK
        else -> DiagnosticOutcome.HID_UNAVAILABLE
    }

    val headline = when (outcome) {
        DiagnosticOutcome.OK -> "Bluetooth HID Disponible"
        DiagnosticOutcome.CHECKING -> "Comprobando Bluetooth HID"
        DiagnosticOutcome.MISSING_PERMISSIONS -> "Se requieren permisos"
        DiagnosticOutcome.BLUETOOTH_OFF -> "Bluetooth desactivado"
        DiagnosticOutcome.CONFIG_REQUIRED -> "Perfil HID no accesible"
        DiagnosticOutcome.HID_UNAVAILABLE -> "HID registrado, sin host"
        DiagnosticOutcome.ERROR -> "Error de diagnóstico"
    }

    val description = when (outcome) {
        DiagnosticOutcome.OK -> "Tu dispositivo soporta el perfil Bluetooth HID y está conectado al PC."
        DiagnosticOutcome.CHECKING -> "Consultando el estado real del adaptador y del servicio HID."
        DiagnosticOutcome.MISSING_PERMISSIONS -> "Conceda los permisos solicitados para comprobar el perfil HID."
        DiagnosticOutcome.BLUETOOTH_OFF -> "Active Bluetooth y vuelva a ejecutar el diagnóstico."
        DiagnosticOutcome.CONFIG_REQUIRED ->
            "El adaptador no ha expuesto el rol HID Device. Puede requerir activar «Dispositivo Bluetooth HID» en Opciones de desarrollador o depender del firmware."
        DiagnosticOutcome.HID_UNAVAILABLE -> "La app está registrada; empareje y conecte el PC para enviar reportes."
        DiagnosticOutcome.ERROR -> state.error ?: "Se produjo un error al consultar el estado HID."
    }

    return DiagnosticsState(outcome, headline, description, checks)
}
