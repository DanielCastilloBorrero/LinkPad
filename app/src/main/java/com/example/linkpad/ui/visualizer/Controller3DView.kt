package com.example.linkpad.ui.visualizer
import com.example.linkpad.ui.theme.LocalLinkPadAccents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.linkpad.core.GamepadButton
import com.example.linkpad.ui.state.ControllerUiState

/**
 * Composable aislado preparado para recibir un renderizador 3D (.glb/.gltf) en el futuro.
 * Mientras no exista el modelo ni la librería 3D, muestra una ilustración vectorial y
 * el estado explícito «Modelo 3D no disponible», sin simular entradas.
 */
@Composable
fun Controller3DView(
    state: ControllerUiState,
    modifier: Modifier = Modifier,
    showUnavailableLabel: Boolean = true,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.05f)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            // Halo inferior azul, inspirado en la referencia
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(1.dp)
                    .offset(y = 74.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(0.96f)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ControllerGrip(
                    modifier = Modifier.weight(1f),
                    left = true,
                    stickX = state.leftStickX,
                    stickY = state.leftStickY,
                    dpad = listOf(state.dpadUp, state.dpadDown, state.dpadLeft, state.dpadRight),
                    activeButtons = state.activeButtons,
                )
                PhoneClamp(modifier = Modifier.weight(1.05f))
                ControllerGrip(
                    modifier = Modifier.weight(1f),
                    left = false,
                    stickX = state.rightStickX,
                    stickY = state.rightStickY,
                    dpad = emptyList(),
                    activeButtons = state.activeButtons,
                )
            }
        }
        if (showUnavailableLabel) {
            Spacer(Modifier.height(8.dp))
            Text(
                "Modelo 3D no disponible · vista esquemática",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ControllerGrip(
    modifier: Modifier,
    left: Boolean,
    stickX: Float,
    stickY: Float,
    dpad: List<Boolean>,
    activeButtons: Set<GamepadButton>,
) {
    Column(
        modifier = modifier
            .aspectRatio(0.82f)
            .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(28.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        StickVisual(x = stickX, y = stickY, modifier = Modifier.fillMaxWidth(0.62f))
        if (left) {
            DpadVisual(active = dpad, modifier = Modifier.fillMaxWidth(0.48f))
        } else {
            AbxyVisual(activeButtons = activeButtons, modifier = Modifier.fillMaxWidth(0.62f))
        }
    }
}

@Composable
private fun StickVisual(x: Float, y: Float, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background)
            .border(2.dp, MaterialTheme.colorScheme.secondary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.55f)
                .offset(x = (x * 6).dp, y = (y * 6).dp)
                .clip(CircleShape)
                .background(LocalLinkPadAccents.current.surfaceElevated),
        )
    }
}

@Composable
private fun DpadVisual(active: List<Boolean>, modifier: Modifier = Modifier) {
    val pressed = active.any { it }
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed) LocalLinkPadAccents.current.surfaceElevated else MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center,
    ) {
        Text("+", style = MaterialTheme.typography.titleLarge, color = if (pressed) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AbxyVisual(activeButtons: Set<GamepadButton>, modifier: Modifier = Modifier) {
    val buttons = listOf(
        GamepadButton.Y to LocalLinkPadAccents.current.warning,
        GamepadButton.B to MaterialTheme.colorScheme.error,
        GamepadButton.X to MaterialTheme.colorScheme.secondary,
        GamepadButton.A to LocalLinkPadAccents.current.success,
    )
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ButtonDot(GamepadButton.Y, LocalLinkPadAccents.current.warning, activeButtons)
            ButtonDot(GamepadButton.B, MaterialTheme.colorScheme.error, activeButtons)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ButtonDot(GamepadButton.X, MaterialTheme.colorScheme.secondary, activeButtons)
            ButtonDot(GamepadButton.A, LocalLinkPadAccents.current.success, activeButtons)
        }
    }
}

@Composable
private fun ButtonDot(button: GamepadButton, color: Color, active: Set<GamepadButton>) {
    val pressed = button in active
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (pressed) color else MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, if (pressed) color else MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(button.name, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PhoneClamp(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(0.9f)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text("G", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
