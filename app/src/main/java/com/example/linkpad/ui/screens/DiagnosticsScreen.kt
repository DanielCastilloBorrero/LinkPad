package com.example.linkpad.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkpad.ui.components.DiagnosticRow
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.components.StatusBanner
import com.example.linkpad.ui.navigation.LinkPadDestination
import com.example.linkpad.ui.state.DiagnosticOutcome
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C

@Composable
fun DiagnosticsScreen(
    viewModel: LinkPadViewModel,
    onNavigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val diagnostics by viewModel.diagnosticsState.collectAsStateWithLifecycle()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()

    val bannerColor = when (diagnostics.outcome) {
        DiagnosticOutcome.OK -> C.Success
        DiagnosticOutcome.CHECKING -> C.BlueBright
        DiagnosticOutcome.ERROR -> C.Error
        else -> C.Warning
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        RowWithBack("Diagnóstico Bluetooth", onBack = { onNavigate(LinkPadDestination.HOME) })

        SectionCard {
            StatusBanner(diagnostics.headline, diagnostics.description, bannerColor)
            Spacer(Modifier.height(16.dp))
            diagnostics.checks.forEach { check -> DiagnosticRow(check) }
            if (hidState.hostName != null) {
                Text(
                    "PC conectado: ${hidState.hostName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = C.TextSecondary,
                    modifier = Modifier.padding(start = 30.dp, top = 4.dp),
                )
            }
        }

        Button(
            onClick = { viewModel.runDiagnostics() },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Repetir diagnóstico")
        }

        if (diagnostics.outcome == DiagnosticOutcome.CONFIG_REQUIRED) {
            OutlinedButton(
                onClick = { onNavigate(LinkPadDestination.DEVELOPER_SETTINGS) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Configuración requerida")
            }
        }

        OutlinedButton(
            onClick = { onNavigate(LinkPadDestination.HOME) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Volver al Inicio")
        }
    }
}

@Composable
internal fun RowWithBack(title: String, onBack: () -> Unit) {
    androidx.compose.foundation.layout.Row(
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
    }
}
