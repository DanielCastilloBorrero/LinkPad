package com.example.linkpad.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkpad.ui.components.ScreenBackHeader
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.navigation.LinkPadDestination
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C

@Composable
fun SettingsScreen(
    viewModel: LinkPadViewModel,
    onNavigate: (LinkPadDestination) -> Unit,
    onShowDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()
    val motion by viewModel.motionUiState.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenBackHeader("Configuración", onBack = { onNavigate(LinkPadDestination.HOME) })

        SectionCard {
            Text("Conexión", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            Spacer(Modifier.height(8.dp))
            Text(
                "Host: ${hidState.hostName ?: "No conectado"}",
                style = MaterialTheme.typography.bodyMedium,
                color = C.TextSecondary,
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { if (hidState.registered) viewModel.stopHid() else viewModel.startHid() },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (hidState.registered) "Detener conexión HID" else "Iniciar conexión HID")
            }
            PendingSetting("Reconexión automática al iniciar")
        }

        SectionCard {
            Text("Controles", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            PendingSetting("Asignación de botones")
            PendingSetting("Sensibilidad de sticks")
            PendingSetting("Deadzone y curva de gatillos")
        }

        SectionCard {
            Text("Movimiento", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Sensibilidad: ${(motion.sensitivity * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = C.TextPrimary,
            )
            Slider(
                value = motion.sensitivity,
                onValueChange = viewModel::setSensitivity,
                valueRange = 0.1f..1f,
            )
            SettingToggle("Invertir ejes", motion.invertAxes, viewModel::setInvertAxes)
            SettingToggle("Modo cámara", motion.cameraMode, viewModel::setCameraMode)
            OutlinedButton(
                onClick = viewModel::calibrateNeutral,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Calibrar posición neutral")
            }
        }

        SectionCard {
            Text("Visualización", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            Text("Tema: oscuro gaming (fijo)", style = MaterialTheme.typography.bodyMedium, color = C.TextSecondary)
            PendingSetting("Calidad del modelo 3D")
        }

        SectionCard {
            Text("Diagnóstico", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            OutlinedButton(
                onClick = onShowDiagnostics,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Abrir diagnóstico Bluetooth")
            }
            Spacer(Modifier.height(8.dp))
            Text("Últimos eventos (${logs.size})", style = MaterialTheme.typography.labelMedium, color = C.TextSecondary)
            if (logs.isNotEmpty()) {
                Text(
                    logs.takeLast(6).joinToString("\n"),
                    style = MaterialTheme.typography.labelMedium,
                    color = C.TextPrimary,
                )
                OutlinedButton(onClick = viewModel::clearLogs, modifier = Modifier.fillMaxWidth()) {
                    Text("Limpiar registro")
                }
            }
        }

        SectionCard {
            Text("Aplicación", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            Text("Versión 1.0", style = MaterialTheme.typography.bodyMedium, color = C.TextSecondary)
            OutlinedButton(
                onClick = { onNavigate(LinkPadDestination.ABOUT) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Acerca de LinkPad")
            }
        }
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = C.TextPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun PendingSetting(label: String) {
    Spacer(Modifier.height(6.dp))
    Text(
        "$label · Próximamente",
        style = MaterialTheme.typography.bodyMedium,
        color = C.TextSecondary,
    )
}
