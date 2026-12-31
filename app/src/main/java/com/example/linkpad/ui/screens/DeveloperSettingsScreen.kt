package com.example.linkpad.ui.screens
import com.example.linkpad.ui.theme.LocalLinkPadAccents

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.components.ScreenBackHeader
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.navigation.LinkPadDestination

/** Pantalla contextual: solo se muestra cuando el diagnóstico detecta un paso pendiente real. */
@Composable
fun DeveloperSettingsScreen(
    onRetryDiagnostics: () -> Unit,
    onNavigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var infoExpanded by remember { mutableStateOf(false) }

    val settingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        // Al regresar se reevalúa el estado real; no se asume que el usuario activó la opción.
        onRetryDiagnostics()
    }

    fun openDeveloperSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)
        val resolved = runCatching {
            intent.resolveActivity(context.packageManager) != null
        }.getOrDefault(false)
        val safeIntent = if (resolved) intent else Intent(Settings.ACTION_SETTINGS)
        try {
            settingsLauncher.launch(safeIntent)
        } catch (_: ActivityNotFoundException) {
            settingsLauncher.launch(Intent(Settings.ACTION_SETTINGS))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenBackHeader("Configuración requerida", onBack = { onNavigate(LinkPadDestination.HOME) })

        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DeveloperOptionsIllustration()
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Para usar todas las funciones de LinkPad, activa las Opciones de desarrollador en tu dispositivo.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Busca «Dispositivo Bluetooth HID» y vuelve a LinkPad para repetir la comprobación.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Button(onClick = { openDeveloperSettings() }, modifier = Modifier.fillMaxWidth()) {
            Text("Abrir ajustes de desarrollador")
        }
        OutlinedButton(
            onClick = { infoExpanded = !infoExpanded },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (infoExpanded) "Ocultar información" else "Más información")
        }

        if (infoExpanded) {
            SectionCard {
                Text(
                    "El perfil Bluetooth HID Device depende del fabricante y del firmware. " +
                        "Si después de activar la opción el servicio sigue sin estar accesible, " +
                        "consulta la documentación del fabricante: esa limitación no puede resolverse " +
                        "solo desde la aplicación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        OutlinedButton(
            onClick = onRetryDiagnostics,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Repetir comprobación al volver")
        }
    }
}

@Composable
private fun DeveloperOptionsIllustration() {
    Column(
        modifier = Modifier
            .width(120.dp)
            .height(190.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Opciones de", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("desarrollador", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Dispositivo HID", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.weight(1f))
            Switch(checked = true, onCheckedChange = null, modifier = Modifier.size(32.dp))
        }
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(LocalLinkPadAccents.current.surfaceElevated),
            )
        }
    }
}
