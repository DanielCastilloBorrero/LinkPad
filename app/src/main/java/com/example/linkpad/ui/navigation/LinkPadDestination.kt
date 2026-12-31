package com.example.linkpad.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class LinkPadDestination(
    val route: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector,
    val showInNavigation: Boolean = true,
) {
    HOME("home", "Inicio", "Inicio", Icons.Filled.Home),
    SETTINGS("settings", "Configuración", "Configuración", Icons.Filled.Settings),
    ABOUT("about", "Acerca de", "Acerca de", Icons.Filled.Info),
    DEVELOPER_SETTINGS("developer_settings", "Configuración requerida", "Ajustes HID", Icons.Filled.Settings, false),
}
