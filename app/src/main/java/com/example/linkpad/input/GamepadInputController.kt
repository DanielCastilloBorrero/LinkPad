package com.example.linkpad.input

import android.content.Context
import android.hardware.input.InputManager
import android.os.Handler
import android.os.Looper
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import com.example.linkpad.core.GamepadState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Captura el GameSir X5 Lite conectado por USB-C usando el Android Input Framework.
 *
 * - Detecta conexión/desconexión en caliente con `InputManager.InputDeviceListener`.
 * - Traduce `KeyEvent` y `MotionEvent` a [GamepadState], sin depender de Android en las
 *   capas superiores.
 * - Expone `events` para que la fase 5 envíe reportes HID sin acoplarse a la Activity.
 */
class GamepadInputController {

    private val _state = MutableStateFlow(GamepadState.IDLE)
    val state: StateFlow<GamepadState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<GamepadState>(extraBufferCapacity = 32)
    val events: SharedFlow<GamepadState> = _events.asSharedFlow()

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private var inputManager: InputManager? = null
    private var deviceId: Int = -1

    private val deviceListener = object : InputManager.InputDeviceListener {
        override fun onInputDeviceAdded(deviceId: Int) = refreshDevice(deviceId)
        override fun onInputDeviceRemoved(deviceId: Int) {
            if (deviceId == this@GamepadInputController.deviceId) reset()
        }

        override fun onInputDeviceChanged(deviceId: Int) = refreshDevice(deviceId)
    }

    /** Registra el listener de hotplug y detecta un mando ya conectado. */
    fun start(context: Context) {
        val manager = context.getSystemService(Context.INPUT_SERVICE) as? InputManager ?: return
        inputManager = manager
        manager.registerInputDeviceListener(deviceListener, Handler(Looper.getMainLooper()))

        manager.inputDeviceIds.forEach { id ->
            val device = manager.getInputDevice(id)
            if (device != null && isGamepad(device)) {
                deviceId = id
                _connected.value = true
                return
            }
        }
        _connected.value = false
    }

    fun stop() {
        inputManager?.unregisterInputDeviceListener(deviceListener)
        inputManager = null
        reset()
    }

    /** Debe llamarse desde `Activity.dispatchKeyEvent`. Devuelve true si consumió el evento. */
    fun onKeyEvent(event: KeyEvent): Boolean {
        val device = event.device ?: return false
        if (!isGamepad(device)) return false

        deviceId = device.id
        _connected.value = true

        val button = GamepadKeyMapper.fromKeyCode(event.keyCode) ?: return false
        if (event.repeatCount > 0) return true

        val pressed = event.action == KeyEvent.ACTION_DOWN
        _state.update { current ->
            current.copy(
                buttons = if (pressed) current.buttons + button else current.buttons - button,
            )
        }
        publish()
        return true
    }

    /** Debe llamarse desde `Activity.dispatchGenericMotionEvent`. */
    fun onGenericMotionEvent(event: MotionEvent): Boolean {
        val device = event.device ?: return false
        if (!isGamepad(device)) return false
        if (event.actionMasked != MotionEvent.ACTION_MOVE) return false

        deviceId = device.id
        _connected.value = true

        val leftTrigger = maxOf(
            GamepadAxisMapper.trigger(event.getAxisValue(MotionEvent.AXIS_LTRIGGER)),
            GamepadAxisMapper.trigger(event.getAxisValue(MotionEvent.AXIS_BRAKE)),
        )
        val rightTrigger = maxOf(
            GamepadAxisMapper.trigger(event.getAxisValue(MotionEvent.AXIS_RTRIGGER)),
            GamepadAxisMapper.trigger(event.getAxisValue(MotionEvent.AXIS_GAS)),
        )
        val dpad = GamepadAxisMapper.hat(
            event.getAxisValue(MotionEvent.AXIS_HAT_X),
            event.getAxisValue(MotionEvent.AXIS_HAT_Y),
        )

        _state.update { current ->
            current.copy(
                leftStickX = GamepadAxisMapper.deadzone(event.getAxisValue(MotionEvent.AXIS_X)),
                leftStickY = GamepadAxisMapper.deadzone(event.getAxisValue(MotionEvent.AXIS_Y)),
                rightStickX = GamepadAxisMapper.deadzone(event.getAxisValue(MotionEvent.AXIS_Z)),
                rightStickY = GamepadAxisMapper.deadzone(event.getAxisValue(MotionEvent.AXIS_RZ)),
                leftTrigger = leftTrigger,
                rightTrigger = rightTrigger,
                dpadUp = dpad.up,
                dpadDown = dpad.down,
                dpadLeft = dpad.left,
                dpadRight = dpad.right,
            )
        }
        publish()
        return true
    }

    private fun isGamepad(device: InputDevice): Boolean {
        val hasGamepadSource = device.sources and
            (InputDevice.SOURCE_GAMEPAD or InputDevice.SOURCE_JOYSTICK) != 0
        val knownUsbDevice = device.vendorId == GAMESIR_VENDOR_ID &&
            device.productId == GAMESIR_PRODUCT_ID
        return hasGamepadSource &&
            (knownUsbDevice || device.name.contains("GameSir-X5 Lite", ignoreCase = true))
    }

    private fun refreshDevice(id: Int) {
        val device = inputManager?.getInputDevice(id)
        if (device != null && isGamepad(device)) {
            deviceId = id
            _connected.value = true
        } else if (id == deviceId) {
            reset()
        }
    }

    private fun reset() {
        deviceId = -1
        _connected.value = false
        _state.value = GamepadState.IDLE
    }

    private fun publish() {
        _events.tryEmit(_state.value)
    }

    private companion object {
        const val GAMESIR_VENDOR_ID = 0x3537
        const val GAMESIR_PRODUCT_ID = 0x1116
    }
}
