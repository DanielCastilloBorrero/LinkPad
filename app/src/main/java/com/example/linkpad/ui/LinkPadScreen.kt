package com.example.linkpad.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.linkpad.core.GamepadButton
import com.example.linkpad.core.GamepadState
import com.example.linkpad.haptic.HapticController
import com.example.linkpad.hid.GamepadHidSender
import com.example.linkpad.hid.HidProbe
import com.example.linkpad.hid.ProbeStatus
import com.example.linkpad.input.GamepadInputController
import com.example.linkpad.sensor.DeviceSensorsController
import com.example.linkpad.sensor.SensorHidSender
import com.example.linkpad.sensor.Vector3
import com.example.linkpad.service.LinkPadForegroundService

/** Pantalla principal: muestra el estado del mando y del enlace HID. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinkPadScreen(
    autoProbe: Boolean,
    inputController: GamepadInputController,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var status by remember { mutableStateOf(ProbeStatus()) }
    val logs = remember { mutableStateListOf<String>() }
    var showLogs by remember { mutableStateOf(false) }

    var bluetoothGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var notificationsGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val allPermissionsGranted = bluetoothGranted && notificationsGranted

    val gamepadState by inputController.state.collectAsState()
    val gamepadConnected by inputController.connected.collectAsState()

    val sensors = remember { DeviceSensorsController(context) }
    val haptics = remember { HapticController(context) }
    val sensorSnapshot by sensors.snapshot.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    fun addLog(line: String) {
        logs.add(line)
        if (logs.size > MAX_LOG_LINES) logs.removeAt(0)
    }

    DisposableEffect(lifecycleOwner, sensors, haptics) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> sensors.start()
                Lifecycle.Event.ON_STOP -> {
                    sensors.stop()
                    haptics.stop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            sensors.stop()
            haptics.stop()
        }
    }

    val probe = remember {
        HidProbe(
            context = context.applicationContext,
            onStatus = { status = it },
            onLog = { line -> addLog(line) },
            onRumble = { left, right -> haptics.setRumble(left, right) },
        )
    }

    val sender = remember {
        GamepadHidSender(
            scope = scope,
            inputController = inputController,
            hidDevice = { probe.hidDeviceProxy },
            host = { status.host },
            onLog = { line -> addLog(line) },
        )
    }

    val sensorSender = remember {
        SensorHidSender(
            scope = scope,
            sensors = sensors,
            hidDevice = { probe.hidDeviceProxy },
            host = { status.host },
            onLog = { line -> addLog(line) },
        )
    }

    DisposableEffect(probe, sender, sensorSender) {
        onDispose {
            sender.stop()
            sensorSender.stop()
            probe.stop()
            context.stopService(Intent(context, LinkPadForegroundService::class.java))
        }
    }

    LaunchedEffect(sender, sensorSender, status.registered, status.host) {
        if (status.registered && status.host != null) {
            sender.start()
            sensorSender.start()
        } else {
            sender.stop()
            sensorSender.stop()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        bluetoothGranted = results[Manifest.permission.BLUETOOTH_CONNECT] == true ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED
        notificationsGranted = results[Manifest.permission.POST_NOTIFICATIONS] == true ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun requestPermissions() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.POST_NOTIFICATIONS,
            ),
        )
    }

    fun startHid() {
        ContextCompat.startForegroundService(
            context,
            Intent(context, LinkPadForegroundService::class.java),
        )
        probe.start()
    }

    fun stopHid() {
        sender.stop()
        sensorSender.stop()
        haptics.stop()
        probe.stop()
        context.stopService(Intent(context, LinkPadForegroundService::class.java))
    }

    var previousButtons by remember { mutableStateOf(emptySet<GamepadButton>()) }
    var previousDpad by remember { mutableStateOf("") }
    LaunchedEffect(inputController) {
        inputController.events.collect { state ->
            val currentDpad = dpadLabel(state)
            if (state.buttons != previousButtons) {
                previousButtons = state.buttons
                addLog("Botones: ${state.buttons.joinToString { it.name }}")
            }
            if (currentDpad != previousDpad) {
                previousDpad = currentDpad
                addLog("Cruceta: $currentDpad")
            }
        }
    }

    val autoStarted = remember { mutableStateOf(false) }
    LaunchedEffect(autoProbe, allPermissionsGranted) {
        if (autoProbe && allPermissionsGranted && !autoStarted.value) {
            autoStarted.value = true
            startHid()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("LinkPad") }) },
        modifier = Modifier.fillMaxSize(),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = when {
                            status.connected -> "Conectado al PC"
                            status.registered -> "Esperando al PC"
                            else -> "HID no iniciado"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(status.message, style = MaterialTheme.typography.bodyMedium)
                    status.error?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Mando USB", style = MaterialTheme.typography.titleMedium)
                    StatusRow("Estado", if (gamepadConnected) "Conectado" else "Sin conectar")
                    StatusRow("Botones", gamepadState.buttons.joinToString(", ") { it.name }
                        .ifEmpty { "Ninguno" })
                    StatusRow("Cruceta", dpadLabel(gamepadState))
                    StatusRow(
                        "Sticks",
                        "${fmt(gamepadState.leftStickX)}, ${fmt(gamepadState.leftStickY)} · " +
                            "${fmt(gamepadState.rightStickX)}, ${fmt(gamepadState.rightStickY)}",
                    )
                    StatusRow(
                        "Gatillos",
                        "${fmt(gamepadState.leftTrigger)} / ${fmt(gamepadState.rightTrigger)}",
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Sensores del teléfono", style = MaterialTheme.typography.titleMedium)
                    StatusRow(
                        "Acelerómetro (m/s²)",
                        if (sensorSnapshot.accelerometerAvailable) {
                            fmtVector(sensorSnapshot.accelerometer)
                        } else {
                            "No disponible"
                        },
                    )
                    StatusRow(
                        "Giroscopio (rad/s)",
                        if (sensorSnapshot.gyroscopeAvailable) {
                            fmtVector(sensorSnapshot.gyroscope)
                        } else {
                            "No disponible"
                        },
                    )
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text("Bluetooth HID", style = MaterialTheme.typography.titleMedium)
                    StatusRow("Permiso Bluetooth", if (bluetoothGranted) "Concedido" else "Pendiente")
                    StatusRow("Notificaciones", if (notificationsGranted) "Concedidas" else "Pendientes")
                    StatusRow(
                        "Perfil HID",
                        if (status.proxyAvailable) "Disponible" else "No disponible",
                    )
                    StatusRow("Registro", if (status.registered) "Activo" else "Inactivo")
                    StatusRow("Host", if (status.connected) "Conectado" else "Esperando")
                    Text(
                        text = "Requiere activar «Dispositivo Bluetooth HID» en Opciones de desarrollador.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = {
                    if (allPermissionsGranted) startHid() else requestPermissions()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (status.registered) "Reiniciar HID" else "Iniciar HID")
            }
            OutlinedButton(onClick = { stopHid() }, modifier = Modifier.fillMaxWidth()) {
                Text("Detener")
            }

            TextButtonWithLogToggle(showLogs) { showLogs = !showLogs }
            AnimatedVisibility(showLogs) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text("Registro", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.weight(1f))
                            androidx.compose.material3.TextButton(onClick = { logs.clear() }) {
                                Text("Limpiar")
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        SelectionContainer {
                            Text(
                                text = if (logs.isEmpty()) "Sin eventos" else logs.joinToString("\n"),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun TextButtonWithLogToggle(showLogs: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(if (showLogs) "Ocultar registro" else "Mostrar registro")
    }
}

private fun fmt(value: Float): String = String.format(java.util.Locale.US, "%.2f", value)

private fun fmtVector(vector: Vector3?): String =
    vector?.let { "${fmt(it.x)}, ${fmt(it.y)}, ${fmt(it.z)}" } ?: "Sin lectura"

private fun dpadLabel(state: GamepadState): String = buildList {
    if (state.dpadUp) add("arriba")
    if (state.dpadDown) add("abajo")
    if (state.dpadLeft) add("izquierda")
    if (state.dpadRight) add("derecha")
    if (isEmpty()) add("centro")
}.joinToString("+")

private const val MAX_LOG_LINES = 120
