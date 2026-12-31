package com.example.linkpad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.linkpad.ui.theme.LinkPadColors as C

/** Acentos semánticos propios de LinkPad que no tienen rol directo en Material 3. */
data class LinkPadAccents(
    val success: Color,
    val warning: Color,
    val error: Color,
    val surfaceElevated: Color,
    val modeGamepad: Color,
    val modeMotion: Color,
    val modeHybrid: Color,
)

val LocalLinkPadAccents = staticCompositionLocalOf {
    LinkPadAccents(
        success = C.Success,
        warning = C.Warning,
        error = C.Error,
        surfaceElevated = C.SurfaceElevated,
        modeGamepad = C.ModeGamepad,
        modeMotion = C.ModeMotion,
        modeHybrid = C.ModeHybrid,
    )
}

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
    CompositionLocalProvider(LocalLinkPadAccents provides LinkPadAccents(C.Success, C.Warning, C.Error, C.SurfaceElevated, C.ModeGamepad, C.ModeMotion, C.ModeHybrid)) {
        MaterialTheme(
            colorScheme = LinkPadDarkColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
