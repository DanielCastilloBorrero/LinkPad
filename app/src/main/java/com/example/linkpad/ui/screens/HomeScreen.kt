package com.example.linkpad.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.components.InputStatusPanel
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.state.ControllerUiState
import com.example.linkpad.ui.visualizer.Controller3DView

@Composable
fun HomeScreen(
    controllerState: ControllerUiState,
    hidRegistered: Boolean,
    wideLayout: Boolean,
    onStartHid: () -> Unit,
    onStopHid: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val hidButton: @Composable (Modifier) -> Unit = { buttonModifier ->
        Button(onClick = { if (hidRegistered) onStopHid() else onStartHid() }, modifier = buttonModifier) {
            Text(if (hidRegistered) "Detener HID" else "Iniciar HID")
        }
    }

    if (wideLayout) {
        // Vista única sin scroll: el visualizador y el panel de entradas comparten el alto disponible.
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1.6f).fillMaxHeight()) {
                    Text("Visualizador del Controlador", style = MaterialTheme.typography.titleMedium, color = onSurface)
                    Text("Modelo 3D interactivo del GameSir X5 Lite", style = MaterialTheme.typography.labelMedium, color = onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Controller3DView(
                        state = controllerState,
                        modifier = Modifier.weight(1f),
                        showUnavailableLabel = false,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "A/B/X/Y, sticks y gatillos reflejan entradas reales del GameSir X5 Lite.",
                        style = MaterialTheme.typography.labelMedium,
                        color = onSurfaceVariant,
                    )
                }
                InputStatusPanel(
                    state = controllerState,
                    compact = true,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionCard {
                Text("Visualizador 3D", style = MaterialTheme.typography.titleLarge, color = onSurface)
                Text("GameSir X5 Lite", style = MaterialTheme.typography.labelMedium, color = onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                Controller3DView(state = controllerState, showUnavailableLabel = true)
                Spacer(Modifier.height(8.dp))
                Text(
                    "A/B/X/Y, sticks y gatillos reflejan entradas reales del GameSir X5 Lite.",
                    style = MaterialTheme.typography.labelMedium,
                    color = onSurfaceVariant,
                )
            }
            InputStatusPanel(state = controllerState)
            hidButton(Modifier.fillMaxWidth())
        }
    }
}
