package com.example.linkpad.ui.screens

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkpad.ui.components.ScreenBackHeader
import com.example.linkpad.ui.components.SectionCard
import com.example.linkpad.ui.navigation.LinkPadDestination
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C

@Composable
fun MotionControlScreen(
    viewModel: LinkPadViewModel,
    onNavigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion by viewModel.motionUiState.collectAsStateWithLifecycle()
    val sensorsAvailable = motion.accelerometerAvailable || motion.gyroscopeAvailable

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenBackHeader("Control por Movimiento", onBack = { onNavigate(LinkPadDestination.HOME) })

        SectionCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                TiltedPhoneIllustration()
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Inclina tu teléfono para controlar el juego.",
                        style = MaterialTheme.typography.titleMedium,
                        color = C.TextPrimary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Sensibilidad: ${(motion.sensitivity * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = C.TextPrimary,
                    )
                    Slider(
                        value = motion.sensitivity,
                        onValueChange = viewModel::setSensitivity,
                        valueRange = 0.1f..1f,
                        enabled = sensorsAvailable,
                    )
                    ToggleRow("Modo cámara", motion.cameraMode, viewModel::setCameraMode, sensorsAvailable)
                    ToggleRow("Invertir ejes", motion.invertAxes, viewModel::setInvertAxes, sensorsAvailable)
                }
            }
        }

        SectionCard {
            Text("Sensores del teléfono", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                "Acelerómetro: ${if (motion.accelerometerAvailable) "Disponible" else "No disponible"}",
                style = MaterialTheme.typography.bodyMedium,
                color = C.TextSecondary,
            )
            Text(
                "Giroscopio: ${if (motion.gyroscopeAvailable) "Disponible" else "No disponible"}",
                style = MaterialTheme.typography.bodyMedium,
                color = C.TextSecondary,
            )
            if (sensorsAvailable) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Acel (m/s²): ${fmt(motion.currentAccelerometer.x)}, " +
                        "${fmt(motion.currentAccelerometer.y)}, ${fmt(motion.currentAccelerometer.z)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = C.TextPrimary,
                )
                Text(
                    "Giro (rad/s): ${fmt(motion.currentGyroscope.x)}, " +
                        "${fmt(motion.currentGyroscope.y)}, ${fmt(motion.currentGyroscope.z)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = C.TextPrimary,
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = viewModel::calibrateNeutral,
                    enabled = motion.accelerometerAvailable,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (motion.calibrated) "Recalibrar posición neutral" else "Calibrar posición neutral")
                }
            }
        }

        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = C.BlueBright)
                Spacer(Modifier.width(8.dp))
                Text(
                    "También puedes combinar el movimiento con el mando. " +
                        "La combinación y el envío de movimiento al PC están pendientes de implementación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = C.TextSecondary,
                )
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
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = C.TextPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun TiltedPhoneIllustration() {
    Box(
        modifier = Modifier.size(110.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 52.dp, height = 96.dp)
                .graphicsLayer { rotationZ = -24f }
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E2432))
                .border(2.dp, C.BlueBright, RoundedCornerShape(12.dp)),
        )
    }
}

private fun fmt(value: Float): String = String.format(java.util.Locale.US, "%.2f", value)
