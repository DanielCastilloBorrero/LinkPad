package com.example.linkpad.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.state.DiagnosticOutcome
import com.example.linkpad.ui.state.DiagnosticsState
import com.example.linkpad.ui.theme.LocalLinkPadAccents

/** Contenido desplazable de la hoja modal de diagnóstico, incluidas las comprobaciones y acciones. */
@Composable
fun DiagnosticsCard(
    diagnostics: DiagnosticsState,
    hostName: String?,
    onRetry: () -> Unit,
    onOpenDeveloperSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalLinkPadAccents.current
    val bannerColor = when (diagnostics.outcome) {
        DiagnosticOutcome.OK -> accents.success
        DiagnosticOutcome.CHECKING -> MaterialTheme.colorScheme.secondary
        DiagnosticOutcome.ERROR -> MaterialTheme.colorScheme.error
        else -> accents.warning
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "header") {
            Text(
                "Diagnóstico Bluetooth",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(8.dp))
            StatusBanner(diagnostics.headline, diagnostics.description, bannerColor)
            Spacer(Modifier.height(8.dp))
        }

        items(diagnostics.checks, key = { it.label }) { check ->
            DiagnosticRow(check)
        }

        if (hostName != null) {
            item(key = "host") {
                Text(
                    "PC conectado: $hostName",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 30.dp, top = 4.dp),
                )
            }
        }

        item(key = "actions") {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Text("Repetir diagnóstico")
            }
            if (diagnostics.outcome == DiagnosticOutcome.CONFIG_REQUIRED) {
                OutlinedButton(onClick = onOpenDeveloperSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Configuración requerida")
                }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cerrar")
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}
