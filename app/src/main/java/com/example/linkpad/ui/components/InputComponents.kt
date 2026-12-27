package com.example.linkpad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.linkpad.core.GamepadButton
import com.example.linkpad.ui.state.ControllerUiState
import com.example.linkpad.ui.theme.LinkPadColors as C

@Composable
fun JoystickIndicator(
    x: Float,
    y: Float,
    label: String,
    modifier: Modifier = Modifier,
) {
    val dotOffset = 18.dp
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(C.BackgroundSecondary)
                .border(2.dp, C.BluePrimary.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .offset(x = (x * dotOffset.value).dp, y = (y * dotOffset.value).dp)
                    .clip(CircleShape)
                    .background(C.BlueBright),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
            Text(
                "X: ${fmt(x)}   Y: ${fmt(y)}",
                style = MaterialTheme.typography.bodyMedium,
                color = C.TextSecondary,
            )
        }
    }
}

@Composable
fun TriggerIndicator(
    label: String,
    value: Float,
    modifier: Modifier = Modifier,
) {
    val percent = (value * 100).toInt().coerceIn(0, 100)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(C.SurfaceElevated),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = value.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(C.BlueBright),
            )
        }
        Text(
            "$label: $percent%",
            style = MaterialTheme.typography.labelMedium,
            color = C.TextPrimary,
        )
    }
}

@Composable
fun ActiveButtonsRow(
    activeButtons: Set<GamepadButton>,
    modifier: Modifier = Modifier,
) {
    val buttons = listOf(
        GamepadButton.A to C.Success,
        GamepadButton.B to C.Error,
        GamepadButton.X to C.BlueBright,
        GamepadButton.Y to C.Warning,
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Botones Activos",
            style = MaterialTheme.typography.titleMedium,
            color = C.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        buttons.forEach { (button, color) ->
            val pressed = button in activeButtons
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (pressed) color else C.SurfaceElevated)
                    .border(1.dp, if (pressed) color else C.Border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    button.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (pressed) C.Background else C.TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun InputStatusPanel(
    state: ControllerUiState,
    modifier: Modifier = Modifier,
) {
    SectionCard(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Filled.MonitorHeart,
                contentDescription = null,
                tint = C.BlueBright,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Estado de Entradas", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
        }
        Spacer(Modifier.height(16.dp))
        JoystickIndicator(state.leftStickX, state.leftStickY, "Joystick Izquierdo")
        Spacer(Modifier.height(14.dp))
        JoystickIndicator(state.rightStickX, state.rightStickY, "Joystick Derecho")
        Spacer(Modifier.height(14.dp))
        Text("Gatillos", style = MaterialTheme.typography.titleMedium, color = C.TextPrimary)
        Spacer(Modifier.height(6.dp))
        TriggerIndicator("L", state.leftTrigger)
        Spacer(Modifier.height(6.dp))
        TriggerIndicator("R", state.rightTrigger)
        Spacer(Modifier.height(16.dp))
        ActiveButtonsRow(state.activeButtons)
    }
}

private fun fmt(value: Float): String = String.format(java.util.Locale.US, "%.2f", value)
