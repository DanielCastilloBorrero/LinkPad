package com.example.linkpad.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.state.BatteryUiState
import com.example.linkpad.ui.state.DiagnosticCheck
import com.example.linkpad.ui.theme.LinkPadColors as C

@Composable
fun ConnectionStatusChip(
    connected: Boolean,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val color = if (connected) C.Success else C.TextSecondary
    val text = label ?: if (connected) "Conectado" else "Sin conectar"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(C.SurfaceCard)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .semantics { contentDescription = "Estado Bluetooth: $text" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = C.TextPrimary)
    }
}

@Composable
fun BatteryStatusCard(
    state: BatteryUiState,
    modifier: Modifier = Modifier,
) {
    val icon: ImageVector = when {
        state.isCharging -> Icons.Filled.BatteryChargingFull
        (state.percentage ?: 0) > 75 -> Icons.Filled.BatteryFull
        else -> Icons.Filled.BatteryStd
    }
    val label = state.percentage?.let { "$it%" } ?: "N/D"
    val description = "Batería del teléfono: $label" +
        if (state.isCharging) ", cargando" else ""

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(C.SurfaceCard)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (state.isCharging) C.Success else C.TextSecondary)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = C.TextPrimary)
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(C.SurfaceCard)
            .border(1.dp, C.Border.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun DiagnosticRow(
    check: DiagnosticCheck,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .semantics {
                contentDescription = "${check.label}: " +
                    if (check.passed) "correcto" else (check.detail ?: "pendiente")
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = if (check.passed) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked
        val tint = if (check.passed) C.Success else C.Warning
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(check.label, style = MaterialTheme.typography.bodyMedium, color = C.TextPrimary)
            if (!check.passed && check.detail != null) {
                Text(
                    check.detail,
                    style = MaterialTheme.typography.labelMedium,
                    color = C.TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun StatusBanner(
    headline: String,
    description: String,
    outcomeColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = if (outcomeColor == C.Success) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = outcomeColor,
            modifier = Modifier.size(56.dp),
        )
        Text(headline, style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = C.TextSecondary,
        )
        Spacer(Modifier.height(4.dp))
    }
}
