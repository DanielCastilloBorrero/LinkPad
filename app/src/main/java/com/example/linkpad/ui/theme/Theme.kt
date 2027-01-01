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
    /** Superficies translúcidas y brillo superior para el estilo glass. */
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassHighlight: Color,
    val glassBorder: Color,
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
        glassSurface = C.SurfaceCard.copy(alpha = 0.62f),
        glassSurfaceStrong = C.BackgroundSecondary.copy(alpha = 0.72f),
        glassHighlight = Color(0x26FFFFFF),
        glassBorder = C.Border.copy(alpha = 0.75f),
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
    CompositionLocalProvider(
        LocalLinkPadAccents provides LinkPadAccents(
            success = C.Success,
            warning = C.Warning,
            error = C.Error,
            surfaceElevated = C.SurfaceElevated,
            modeGamepad = C.ModeGamepad,
            modeMotion = C.ModeMotion,
            modeHybrid = C.ModeHybrid,
            glassSurface = C.SurfaceCard.copy(alpha = 0.62f),
            glassSurfaceStrong = C.BackgroundSecondary.copy(alpha = 0.72f),
            glassHighlight = Color(0x26FFFFFF),
            glassBorder = C.Border.copy(alpha = 0.75f),
        ),
    ) {
        MaterialTheme(
            colorScheme = LinkPadDarkColorScheme,
            typography = Typography,
            content = content,
        )
    }
}
