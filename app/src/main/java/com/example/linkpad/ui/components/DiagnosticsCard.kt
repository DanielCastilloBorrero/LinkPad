package com.example.linkpad.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.state.DiagnosticOutcome
import com.example.linkpad.ui.state.DiagnosticsState
import com.example.linkpad.ui.theme.LinkPadColors as C

/** Contenido de la hoja modal de diagnóstico abierta desde el chip de conexión. */
@Composable
fun DiagnosticsCard(
    diagnostics: DiagnosticsState,
    hostName: String?,
    onRetry: () -> Unit,
    onOpenDeveloperSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bannerColor = when (diagnostics.outcome) {
        DiagnosticOutcome.OK -> C.Success
        DiagnosticOutcome.CHECKING -> C.BlueBright
        DiagnosticOutcome.ERROR -> C.Error
        else -> C.Warning
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Diagnóstico Bluetooth", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
        StatusBanner(diagnostics.headline, diagnostics.description, bannerColor)
        Spacer(Modifier.height(4.dp))
        diagnostics.checks.forEach { check -> DiagnosticRow(check) }
        if (hostName != null) {
            Text(
                "PC conectado: $hostName",
                style = MaterialTheme.typography.labelMedium,
                color = C.TextSecondary,
                modifier = Modifier.padding(start = 30.dp),
            )
        }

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
    }
}
