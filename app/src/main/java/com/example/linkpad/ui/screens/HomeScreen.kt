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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkpad.ui.components.InputStatusPanel
import com.example.linkpad.ui.components.ModeCard
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.navigation.LinkPadDestination
import com.example.linkpad.ui.state.ControlMode
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C
import com.example.linkpad.ui.visualizer.Controller3DView

@Composable
fun HomeScreen(
    viewModel: LinkPadViewModel,
    wideLayout: Boolean,
    onNavigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val controllerState by viewModel.controllerUiState.collectAsStateWithLifecycle()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()
    val controlMode by viewModel.controlMode.collectAsStateWithLifecycle()
    val motionState by viewModel.motionUiState.collectAsStateWithLifecycle()

    val modeCards: @Composable (Modifier) -> Unit = { cardsModifier ->
        Row(
            modifier = cardsModifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ModeCard(
                title = "Modo Gamepad",
                subtitle = "(Control físico)",
                icon = Icons.Filled.SportsEsports,
                accent = C.ModeGamepad,
                selected = controlMode == ControlMode.GAMEPAD,
                enabled = true,
                onClick = { viewModel.setControlMode(ControlMode.GAMEPAD) },
                modifier = Modifier.weight(1f),
            )
            ModeCard(
                title = "Modo Motion",
                subtitle = if (motionState.accelerometerAvailable || motionState.gyroscopeAvailable) {
                    "(Inclinación del teléfono)"
                } else {
                    "(Sensores no disponibles)"
                },
                icon = Icons.Filled.ScreenRotation,
                accent = C.ModeMotion,
                selected = controlMode == ControlMode.MOTION,
                enabled = motionState.accelerometerAvailable || motionState.gyroscopeAvailable,
                onClick = {
                    viewModel.setControlMode(ControlMode.MOTION)
                    onNavigate(LinkPadDestination.MOTION)
                },
                modifier = Modifier.weight(1f),
            )
            ModeCard(
                title = "Modo Híbrido",
                subtitle = "(Pendiente de implementación)",
                icon = Icons.Filled.Bluetooth,
                accent = C.ModeHybrid,
                selected = controlMode == ControlMode.HYBRID,
                enabled = false,
                onClick = {},
                modifier = Modifier.weight(1f),
            )
            ModeCard(
                title = "Más Opciones",
                subtitle = "→",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                accent = C.BluePrimary,
                selected = false,
                enabled = true,
                onClick = { onNavigate(LinkPadDestination.SETTINGS) },
                modifier = Modifier.weight(1f),
            )
        }
    }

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
                    VisualizerHeader(
                        title = "Visualizador del Controlador",
                        subtitle = "Modelo 3D interactivo del GameSir X5 Lite",
                    )
                    Spacer(Modifier.height(12.dp))
                    Controller3DView(state = controllerState)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Leyenda: A/B/X/Y muestran pulsaciones reales; sticks y gatillos reflejan los valores recibidos por USB.",
                        style = MaterialTheme.typography.labelMedium,
                        color = C.TextSecondary,
                    )
                }
                InputStatusPanel(
                    state = controllerState,
                    modifier = Modifier.weight(1f),
                )
            }
            modeCards(Modifier)
        } else {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Visualizador 3D", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
                }
                Text("GameSir X5 Lite", style = MaterialTheme.typography.labelMedium, color = C.TextSecondary)
                Spacer(Modifier.height(8.dp))
                Controller3DView(state = controllerState, showUnavailableLabel = true)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) C.BlueBright else C.Border)
                                .width(if (index == 0) 16.dp else 7.dp)
                                .height(7.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "A/B/X/Y, sticks y gatillos reflejan entradas reales del GameSir X5 Lite.",
                    style = MaterialTheme.typography.labelMedium,
                    color = C.TextSecondary,
                )
            }

            InputStatusPanel(state = controllerState)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeCard(
                    title = "Modo Gamepad",
                    subtitle = "(Control físico)",
                    icon = Icons.Filled.SportsEsports,
                    accent = C.ModeGamepad,
                    selected = controlMode == ControlMode.GAMEPAD,
                    enabled = true,
                    onClick = { viewModel.setControlMode(ControlMode.GAMEPAD) },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ModeCard(
                        title = "Modo Motion",
                        subtitle = "(Inclinación del teléfono)",
                        icon = Icons.Filled.ScreenRotation,
                        accent = C.ModeMotion,
                        selected = controlMode == ControlMode.MOTION,
                        enabled = motionState.accelerometerAvailable || motionState.gyroscopeAvailable,
                        onClick = {
                            viewModel.setControlMode(ControlMode.MOTION)
                            onNavigate(LinkPadDestination.MOTION)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    ModeCard(
                        title = "Modo Híbrido",
                        subtitle = "(Pendiente)",
                        icon = Icons.Filled.Bluetooth,
                        accent = C.ModeHybrid,
                        selected = false,
                        enabled = false,
                        onClick = {},
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Button(
                onClick = {
                    if (hidState.registered) viewModel.stopHid() else viewModel.startHid()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (hidState.registered) "Detener HID" else "Iniciar HID")
            }
        }
    }
}

@Composable
private fun VisualizerHeader(title: String, subtitle: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = C.TextSecondary)
    }
}
