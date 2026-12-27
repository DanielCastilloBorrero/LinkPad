package com.example.linkpad.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

enum class LinkPadDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val showInNavigation: Boolean = true,
) {
    HOME("home", "Inicio", Icons.Filled.Home),
    VISUALIZER("visualizer", "Visualizador 3D", Icons.Filled.SportsEsports),
    DIAGNOSTICS("diagnostics", "Diagnóstico", Icons.Filled.Bluetooth),
    MOTION("motion", "Control por Movimiento", Icons.Filled.ScreenRotation),
    SETTINGS("settings", "Configuración", Icons.Filled.Settings),
    ABOUT("about", "Acerca de", Icons.Filled.Info),
    DEVELOPER_SETTINGS("developer_settings", "Configuración requerida", Icons.Filled.Settings, false),
}
