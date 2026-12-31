package com.example.linkpad.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.components.ScreenBackHeader
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.navigation.LinkPadDestination
import com.example.linkpad.ui.state.HidUiState
import com.example.linkpad.ui.state.MotionUiState

@Composable
fun SettingsScreen(
    hidState: HidUiState,
    motionState: MotionUiState,
    logs: List<String>,
    onStartHid: () -> Unit,
    onStopHid: () -> Unit,
    onSensitivityChange: (Float) -> Unit,
    onCameraModeChange: (Boolean) -> Unit,
    onInvertAxesChange: (Boolean) -> Unit,
    onCalibrate: () -> Unit,
    onShowDiagnostics: () -> Unit,
    onClearLogs: () -> Unit,
    onNavigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sensorsAvailable = motionState.accelerometerAvailable || motionState.gyroscopeAvailable

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenBackHeader("Configuración", onBack = { onNavigate(LinkPadDestination.HOME) })

        SectionCard {
            Text("Conexión", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(8.dp))
            Text(
                "Host: ${hidState.hostName ?: "No conectado"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { if (hidState.registered) onStopHid() else onStartHid() },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (hidState.registered) "Detener conexión HID" else "Iniciar conexión HID")
            }
            PendingSetting("Reconexión automática al iniciar")
        }

        SectionCard {
            Text("Controles", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            PendingSetting("Asignación de botones")
            PendingSetting("Sensibilidad de sticks")
            PendingSetting("Deadzone y curva de gatillos")
        }

        SectionCard {
            Text("Movimiento", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(6.dp))
            Text(
                "Acelerómetro: ${if (motionState.accelerometerAvailable) "Disponible" else "No disponible"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Giroscopio: ${if (motionState.gyroscopeAvailable) "Disponible" else "No disponible"}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (sensorsAvailable) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Inclina tu teléfono para controlar el juego.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Sensibilidad: ${(motionState.sensitivity * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Slider(
                    value = motionState.sensitivity,
                    onValueChange = onSensitivityChange,
                    valueRange = 0.1f..1f,
                )
                SettingToggle("Modo cámara", motionState.cameraMode, onCameraModeChange, sensorsAvailable)
                SettingToggle("Invertir ejes", motionState.invertAxes, onInvertAxesChange, sensorsAvailable)
                Text(
                    "Acel (m/s²): ${fmt(motionState.currentAccelerometer.x)}, " +
                        "${fmt(motionState.currentAccelerometer.y)}, ${fmt(motionState.currentAccelerometer.z)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "Giro (rad/s): ${fmt(motionState.currentGyroscope.x)}, " +
                        "${fmt(motionState.currentGyroscope.y)}, ${fmt(motionState.currentGyroscope.z)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = onCalibrate, modifier = Modifier.fillMaxWidth()) {
                    Text(if (motionState.calibrated) "Recalibrar posición neutral" else "Calibrar posición neutral")
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    "La combinación con el mando y el envío de movimiento al PC están pendientes de implementación.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionCard {
            Text("Visualización", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("Tema: oscuro gaming (fijo)", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PendingSetting("Calidad del modelo 3D")
        }

        SectionCard {
            Text("Diagnóstico", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            OutlinedButton(onClick = onShowDiagnostics, modifier = Modifier.fillMaxWidth()) {
                Text("Abrir diagnóstico Bluetooth")
            }
            Spacer(Modifier.height(8.dp))
            Text("Últimos eventos (${logs.size})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (logs.isNotEmpty()) {
                Text(
                    logs.takeLast(6).joinToString("\n"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedButton(onClick = onClearLogs, modifier = Modifier.fillMaxWidth()) {
                    Text("Limpiar registro")
                }
            }
        }

        SectionCard {
            Text("Aplicación", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text("Versión 1.0", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = { onNavigate(LinkPadDestination.ABOUT) }, modifier = Modifier.fillMaxWidth()) {
                Text("Acerca de LinkPad")
            }
        }
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit, enabled: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun PendingSetting(label: String) {
    Spacer(Modifier.height(6.dp))
    Text("$label · Próximamente", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun fmt(value: Float): String {
    val rounded = (value * 100).toInt() / 100f
    return rounded.toString()
}
