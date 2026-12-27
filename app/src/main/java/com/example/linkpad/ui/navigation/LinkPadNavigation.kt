package com.example.linkpad.ui.navigation

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.linkpad.ui.components.BatteryStatusCard
import com.example.linkpad.ui.components.ConnectionStatusChip
import com.example.linkpad.ui.screens.AboutScreen
import com.example.linkpad.ui.screens.DeveloperSettingsScreen
import com.example.linkpad.ui.screens.DiagnosticsScreen
import com.example.linkpad.ui.screens.HomeScreen
import com.example.linkpad.ui.screens.MotionControlScreen
import com.example.linkpad.ui.screens.SettingsScreen
import com.example.linkpad.ui.screens.VisualizerScreen
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun LinkPadRoot(
    viewModel: LinkPadViewModel,
    autoStartHid: Boolean,
) {
    val activity = LocalContext.current as Activity
    val windowSizeClass = calculateWindowSizeClass(activity)
    val navController = rememberNavController()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()
    val battery by viewModel.batteryUiState.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        viewModel.setPermissions(
            bluetoothGranted = results[Manifest.permission.BLUETOOTH_CONNECT] == true ||
                ContextCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED,
            notificationsGranted = results[Manifest.permission.POST_NOTIFICATIONS] == true ||
                ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED,
        )
    }

    LaunchedEffect(Unit) {
        val missing = listOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.POST_NOTIFICATIONS,
        ).filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        } else {
            viewModel.runDiagnostics()
            if (autoStartHid && !viewModel.hidUiState.value.registered) {
                viewModel.startHid()
            }
        }
    }

    val navigate: (LinkPadDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(LinkPadDestination.HOME.route) { inclusive = destination == LinkPadDestination.HOME }
            launchSingleTop = true
        }
    }

    when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Expanded -> ExpandedLayout(
            viewModel = viewModel,
            navController = navController,
            currentRoute = currentRoute,
            windowSizeClass = windowSizeClass,
            hidConnected = hidState.hostConnected,
            hidRegistered = hidState.registered,
            battery = battery,
            navigate = navigate,
        )

        WindowWidthSizeClass.Medium -> MediumLayout(
            viewModel = viewModel,
            navController = navController,
            currentRoute = currentRoute,
            windowSizeClass = windowSizeClass,
            hidConnected = hidState.hostConnected,
            battery = battery,
            navigate = navigate,
        )

        else -> CompactLayout(
            viewModel = viewModel,
            navController = navController,
            currentRoute = currentRoute,
            hidConnected = hidState.hostConnected,
            battery = battery,
            navigate = navigate,
        )
    }
}

@Composable
private fun CompactLayout(
    viewModel: LinkPadViewModel,
    navController: NavHostController,
    currentRoute: String?,
    hidConnected: Boolean,
    battery: com.example.linkpad.ui.state.BatteryUiState,
    navigate: (LinkPadDestination) -> Unit,
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.BackgroundSecondary)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLogo()
                Spacer(Modifier.width(8.dp))
                Text("LinkPad", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
                Spacer(Modifier.weight(1f))
                ConnectionStatusChip(connected = hidConnected)
                Spacer(Modifier.width(6.dp))
                BatteryStatusCard(battery)
                IconButton(onClick = { navigate(LinkPadDestination.SETTINGS) }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Configuración", tint = C.TextPrimary)
                }
            }
        },
        bottomBar = {
            var moreExpanded by remember { mutableStateOf(false) }
            Box {
                BottomAppBar(containerColor = C.BackgroundSecondary) {
                    val items = listOf(
                        LinkPadDestination.HOME,
                        LinkPadDestination.VISUALIZER,
                        LinkPadDestination.DIAGNOSTICS,
                    )
                    items.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = { navigate(destination) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = {
                                Text(
                                    when (destination) {
                                        LinkPadDestination.HOME -> "Inicio"
                                        LinkPadDestination.VISUALIZER -> "Visualizador"
                                        else -> "Diagnóstico"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                        )
                    }
                    NavigationBarItem(
                        selected = currentRoute in setOf(
                            LinkPadDestination.MOTION.route,
                            LinkPadDestination.SETTINGS.route,
                            LinkPadDestination.ABOUT.route,
                        ),
                        onClick = { moreExpanded = true },
                        icon = { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) },
                        label = { Text("Más", style = MaterialTheme.typography.labelMedium) },
                    )
                }
                DropdownMenu(
                    expanded = moreExpanded,
                    onDismissRequest = { moreExpanded = false },
                    modifier = Modifier.align(Alignment.BottomEnd),
                ) {
                    listOf(
                        LinkPadDestination.MOTION,
                        LinkPadDestination.SETTINGS,
                        LinkPadDestination.ABOUT,
                    ).forEach { destination ->
                        DropdownMenuItem(
                            text = { Text(destination.label) },
                            onClick = {
                                moreExpanded = false
                                navigate(destination)
                            },
                        )
                    }
                }
            }
        },
    ) { padding ->
        LinkPadNavHost(
            viewModel = viewModel,
            navController = navController,
            wideLayout = false,
            navigate = navigate,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
private fun MediumLayout(
    viewModel: LinkPadViewModel,
    navController: NavHostController,
    currentRoute: String?,
    windowSizeClass: WindowSizeClass,
    hidConnected: Boolean,
    battery: com.example.linkpad.ui.state.BatteryUiState,
    navigate: (LinkPadDestination) -> Unit,
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(C.BackgroundSecondary)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLogo()
                Spacer(Modifier.width(8.dp))
                Text("LinkPad", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
                Spacer(Modifier.weight(1f))
                ConnectionStatusChip(connected = hidConnected)
                Spacer(Modifier.width(8.dp))
                BatteryStatusCard(battery)
            }
        },
    ) { padding ->
        Row(modifier = Modifier.padding(padding).fillMaxSize()) {
            NavigationRail(containerColor = C.BackgroundSecondary) {
                Spacer(Modifier.height(8.dp))
                LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
                    NavigationRailItem(
                        selected = currentRoute == destination.route,
                        onClick = { navigate(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            LinkPadNavHost(
                viewModel = viewModel,
                navController = navController,
                wideLayout = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact &&
                    windowSizeClass.heightSizeClass != WindowHeightSizeClass.Compact,
                navigate = navigate,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ExpandedLayout(
    viewModel: LinkPadViewModel,
    navController: NavHostController,
    currentRoute: String?,
    windowSizeClass: WindowSizeClass,
    hidConnected: Boolean,
    hidRegistered: Boolean,
    battery: com.example.linkpad.ui.state.BatteryUiState,
    navigate: (LinkPadDestination) -> Unit,
) {
    Row(modifier = Modifier.fillMaxSize().background(C.Background)) {
        Column(
            modifier = Modifier
                .width(224.dp)
                .fillMaxHeight()
                .background(C.BackgroundSecondary)
                .border(1.dp, C.Border.copy(alpha = 0.5f))
                .padding(vertical = 20.dp, horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogo()
                Spacer(Modifier.width(8.dp))
                Text("LinkPad", style = MaterialTheme.typography.headlineMedium, color = C.TextPrimary)
            }
            Spacer(Modifier.height(16.dp))
            LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
                val selected = currentRoute == destination.route
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) C.BluePrimary else C.BackgroundSecondary)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .clickableNavigate { navigate(destination) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        destination.icon,
                        contentDescription = null,
                        tint = if (selected) C.TextPrimary else C.TextSecondary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        destination.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) C.TextPrimary else C.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            BatteryStatusCard(battery)
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                ConnectionStatusChip(connected = hidConnected)
                Spacer(Modifier.width(8.dp))
                BatteryStatusCard(battery)
                IconButton(onClick = { navigate(LinkPadDestination.SETTINGS) }) {
                    Icon(Icons.Filled.Settings, contentDescription = "Configuración", tint = C.TextPrimary)
                }
            }
            LinkPadNavHost(
                viewModel = viewModel,
                navController = navController,
                wideLayout = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded &&
                    windowSizeClass.heightSizeClass != WindowHeightSizeClass.Compact,
                navigate = navigate,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LinkPadNavHost(
    viewModel: LinkPadViewModel,
    navController: NavHostController,
    wideLayout: Boolean,
    navigate: (LinkPadDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = LinkPadDestination.HOME.route,
        modifier = modifier,
    ) {
        composable(LinkPadDestination.HOME.route) {
            HomeScreen(viewModel, wideLayout, navigate)
        }
        composable(LinkPadDestination.VISUALIZER.route) {
            VisualizerScreen(viewModel, wideLayout)
        }
        composable(LinkPadDestination.DIAGNOSTICS.route) {
            DiagnosticsScreen(viewModel, navigate)
        }
        composable(LinkPadDestination.DEVELOPER_SETTINGS.route) {
            DeveloperSettingsScreen(viewModel, navigate)
        }
        composable(LinkPadDestination.MOTION.route) {
            MotionControlScreen(viewModel, navigate)
        }
        composable(LinkPadDestination.SETTINGS.route) {
            SettingsScreen(viewModel, navigate)
        }
        composable(LinkPadDestination.ABOUT.route) {
            AboutScreen(navigate)
        }
    }
}

@Composable
private fun AppLogo() {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(C.BluePrimary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = C.TextPrimary)
    }
}

private fun Modifier.clickableNavigate(onClick: () -> Unit): Modifier =
    clickable(onClick = onClick)
