package com.example.linkpad.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.components.InputStatusPanel
import com.example.linkpad.ui.components.ModeCard
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.navigation.LinkPadDestination
import com.example.linkpad.ui.state.ControlMode
import com.example.linkpad.ui.state.ControllerUiState
import com.example.linkpad.ui.theme.LocalLinkPadAccents

@Composable
fun HomeScreen(
    controllerState: ControllerUiState,
    controlMode: ControlMode,
    motionAvailable: Boolean,
    hidRegistered: Boolean,
    wideLayout: Boolean,
    onSelectMode: (ControlMode) -> Unit,
    onStartHid: () -> Unit,
    onStopHid: () -> Unit,
    onNavigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalLinkPadAccents.current
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (wideLayout) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.weight(1.7f)) {
                    Text("Visualizador del Controlador", style = MaterialTheme.typography.titleLarge, color = onSurface)
                    Text("Modelo 3D interactivo del GameSir X5 Lite", style = MaterialTheme.typography.bodyMedium, color = onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    com.example.linkpad.ui.visualizer.Controller3DView(state = controllerState)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Leyenda: A/B/X/Y muestran pulsaciones reales; sticks y gatillos reflejan los valores recibidos por USB.",
                        style = MaterialTheme.typography.labelMedium,
                        color = onSurfaceVariant,
                    )
                }
                InputStatusPanel(state = controllerState, modifier = Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeCard(
                    title = "Modo Gamepad",
                    subtitle = "(Control físico)",
                    icon = Icons.Filled.SportsEsports,
                    accent = accents.modeGamepad,
                    selected = controlMode == ControlMode.GAMEPAD,
                    enabled = true,
                    onClick = { onSelectMode(ControlMode.GAMEPAD) },
                    modifier = Modifier.weight(1f),
                )
                ModeCard(
                    title = "Modo Motion",
                    subtitle = if (motionAvailable) "(Inclinación del teléfono)" else "(Sensores no disponibles)",
                    icon = Icons.Filled.ScreenRotation,
                    accent = accents.modeMotion,
                    selected = controlMode == ControlMode.MOTION,
                    enabled = motionAvailable,
                    onClick = { onSelectMode(ControlMode.MOTION) },
                    modifier = Modifier.weight(1f),
                )
                ModeCard(
                    title = "Modo Híbrido",
                    subtitle = "(Pendiente de implementación)",
                    icon = Icons.Filled.Bluetooth,
                    accent = accents.modeHybrid,
                    selected = controlMode == ControlMode.HYBRID,
                    enabled = false,
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                ModeCard(
                    title = "Más Opciones",
                    subtitle = "→",
                    icon = Icons.AutoMirrored.Filled.ArrowForward,
                    accent = MaterialTheme.colorScheme.primary,
                    selected = false,
                    enabled = true,
                    onClick = { onNavigate(LinkPadDestination.SETTINGS) },
                    modifier = Modifier.weight(1f),
                )
            }
        } else {
            SectionCard {
                Text("Visualizador 3D", style = MaterialTheme.typography.titleLarge, color = onSurface)
                Text("GameSir X5 Lite", style = MaterialTheme.typography.labelMedium, color = onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                com.example.linkpad.ui.visualizer.Controller3DView(state = controllerState)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                                .width(if (index == 0) 16.dp else 7.dp)
                                .height(7.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "A/B/X/Y, sticks y gatillos reflejan entradas reales del GameSir X5 Lite.",
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurfaceVariant,
                )
            }

            InputStatusPanel(state = controllerState)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeCard(
                    title = "Modo Gamepad",
                    subtitle = "(Control físico)",
                    icon = Icons.Filled.SportsEsports,
                    accent = accents.modeGamepad,
                    selected = controlMode == ControlMode.GAMEPAD,
                    enabled = true,
                    onClick = { onSelectMode(ControlMode.GAMEPAD) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeCard(
                        title = "Modo Motion",
                        subtitle = "(Inclinación del teléfono)",
                        icon = Icons.Filled.ScreenRotation,
                        accent = accents.modeMotion,
                        selected = controlMode == ControlMode.MOTION,
                        enabled = motionAvailable,
                        onClick = { onSelectMode(ControlMode.MOTION) },
                        modifier = Modifier.weight(1f),
                    )
                    ModeCard(
                        title = "Modo Híbrido",
                        subtitle = "(Pendiente)",
                        icon = Icons.Filled.Bluetooth,
                        accent = accents.modeHybrid,
                        selected = false,
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Button(
                onClick = { if (hidRegistered) onStopHid() else onStartHid() },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (hidRegistered) "Detener HID" else "Iniciar HID")
            }
        }
    }
}
