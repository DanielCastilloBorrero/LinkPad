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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkpad.ui.components.ConnectionStatusChip
import com.example.linkpad.ui.components.InputStatusPanel
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C
import com.example.linkpad.ui.visualizer.Controller3DView

@Composable
fun VisualizerScreen(
    viewModel: LinkPadViewModel,
    wideLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    val controllerState by viewModel.controllerUiState.collectAsStateWithLifecycle()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()

    val visualizer: @Composable (Modifier) -> Unit = { mod ->
        SectionCard(mod) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            ) {
                Text("Visualizador del Controlador", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
                ConnectionStatusChip(connected = hidState.hostConnected)
            }
            Spacer(Modifier.height(8.dp))
            Controller3DView(state = controllerState)
            Spacer(Modifier.height(8.dp))
            Text(
                "Leyenda: A/B/X/Y muestran pulsaciones reales; los sticks y gatillos reflejan los valores recibidos por USB.",
                style = MaterialTheme.typography.labelMedium,
                color = C.TextSecondary,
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
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                visualizer(Modifier.weight(1.7f))
                InputStatusPanel(state = controllerState, modifier = Modifier.weight(1f))
            }
        } else {
            visualizer(Modifier)
            InputStatusPanel(state = controllerState)
        }
    }
}
