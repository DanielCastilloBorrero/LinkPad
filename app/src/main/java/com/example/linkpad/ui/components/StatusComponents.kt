package com.example.linkpad.ui.components
import com.example.linkpad.ui.theme.LocalLinkPadAccents

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.linkpad.ui.state.DiagnosticCheck

@Composable
fun ConnectionStatusChip(
    connected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val accents = LocalLinkPadAccents.current
    val color = if (connected) accents.success else MaterialTheme.colorScheme.onSurfaceVariant
    val text = label ?: if (connected) "Conectado" else "Sin conectar"
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(accents.glassSurfaceStrong)
            .border(1.dp, accents.glassBorder, RoundedCornerShape(20.dp))
            .clickable(onClickLabel = "Ver diagnóstico Bluetooth", onClick = onClick, role = Role.Button)
            .heightIn(min = 48.dp)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { contentDescription = "Estado Bluetooth: $text. Pulse para ver el diagnóstico" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val accents = LocalLinkPadAccents.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(accents.glassSurface)
            .drawBehind {
                // Brillo superior sutil para dar profundidad de vidrio sin blur de fondo.
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(accents.glassHighlight, Color.Transparent),
                    ),
                    size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.35f),
                )
            }
            .border(1.dp, accents.glassBorder, shape)
            .padding(contentPadding),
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
        val tint = if (check.passed) LocalLinkPadAccents.current.success else LocalLinkPadAccents.current.warning
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(check.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            if (!check.passed && check.detail != null) {
                Text(
                    check.detail,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            imageVector = if (outcomeColor == LocalLinkPadAccents.current.success) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = outcomeColor,
            modifier = Modifier.size(56.dp),
        )
        Text(headline, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(
            description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
    }
}
