package com.example.linkpad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import com.example.linkpad.ui.theme.LinkPadColors as C

private val LinkPadDarkColorScheme = darkColorScheme(
    primary = C.BluePrimary,
    onPrimary = C.TextPrimary,
    primaryContainer = C.SurfaceElevated,
    onPrimaryContainer = C.TextPrimary,
    secondary = C.BlueBright,
    onSecondary = C.TextPrimary,
    tertiary = C.ModeHybrid,
    onTertiary = C.TextPrimary,
    background = C.Background,
    onBackground = C.TextPrimary,
    surface = C.BackgroundSecondary,
    onSurface = C.TextPrimary,
    surfaceVariant = C.SurfaceCard,
    onSurfaceVariant = C.TextSecondary,
    surfaceTint = C.BluePrimary,
    outline = C.Border,
    outlineVariant = C.Border,
    error = C.Error,
    onError = C.TextPrimary,
)

@Composable
fun LinkPadTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LinkPadDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
