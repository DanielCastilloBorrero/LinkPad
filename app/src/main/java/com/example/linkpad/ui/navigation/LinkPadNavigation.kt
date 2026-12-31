package com.example.linkpad.ui.navigation

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.example.linkpad.ui.components.ConnectionStatusChip
import com.example.linkpad.ui.components.DiagnosticsCard
import com.example.linkpad.ui.screens.AboutScreen
import com.example.linkpad.ui.screens.DeveloperSettingsScreen
import com.example.linkpad.ui.screens.HomeScreen
import com.example.linkpad.ui.screens.SettingsScreen
import com.example.linkpad.ui.state.LinkPadViewModel

@Composable private fun topSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
)
@Composable private fun bottomSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
)
@Composable private fun startSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Top + WindowInsetsSides.Left,
)
@Composable private fun rightSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Top + WindowInsetsSides.Right,
)
@Composable private fun contentSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Bottom + WindowInsetsSides.Right,
)

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LinkPadRoot(
    viewModel: LinkPadViewModel,
    autoStartHid: Boolean,
) {
    val activity = LocalContext.current as Activity
    val windowSizeClass = calculateWindowSizeClass(activity)
    val navController = rememberNavController()

    val controllerState by viewModel.controllerUiState.collectAsStateWithLifecycle()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnosticsState.collectAsStateWithLifecycle()
    val motionState by viewModel.motionUiState.collectAsStateWithLifecycle()
    val controlMode by viewModel.controlMode.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    var showDiagnostics by rememberSaveable { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
        showDiagnostics = false
        navController.navigate(destination.route) {
            popUpTo(LinkPadDestination.HOME.route) { inclusive = destination == LinkPadDestination.HOME }
            launchSingleTop = true
        }
    }

    val showDiagnosticsSheet: () -> Unit = {
        viewModel.runDiagnostics()
        showDiagnostics = true
    }

    val layoutContent = LayoutContent(
        navController = navController,
        currentRoute = currentRoute,
        hidConnected = hidState.hostConnected,
        controllerState = controllerState,
        controlMode = controlMode,
        motionAvailable = motionState.accelerometerAvailable || motionState.gyroscopeAvailable,
        hidRegistered = hidState.registered,
        hidState = hidState,
        motionState = motionState,
        logs = logs,
        navigate = navigate,
        onSelectMode = viewModel::setControlMode,
        onStartHid = viewModel::startHid,
        onStopHid = viewModel::stopHid,
        onSensitivityChange = viewModel::setSensitivity,
        onCameraModeChange = viewModel::setCameraMode,
        onInvertAxesChange = viewModel::setInvertAxes,
        onCalibrate = viewModel::calibrateNeutral,
        onShowDiagnostics = showDiagnosticsSheet,
        onClearLogs = viewModel::clearLogs,
        onRetryDiagnostics = viewModel::runDiagnostics,
    )

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (windowSizeClass.widthSizeClass) {
            WindowWidthSizeClass.Expanded -> ExpandedLayout(
                content = layoutContent,
                windowSizeClass = windowSizeClass,
            )

            WindowWidthSizeClass.Medium -> MediumLayout(
                content = layoutContent,
                windowSizeClass = windowSizeClass,
            )

            else -> CompactLayout(content = layoutContent)
        }

        if (showDiagnostics) {
            ModalBottomSheet(
                onDismissRequest = { showDiagnostics = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                DiagnosticsCard(
                    diagnostics = diagnostics,
                    hostName = hidState.hostName,
                    onRetry = viewModel::runDiagnostics,
                    onOpenDeveloperSettings = { navigate(LinkPadDestination.DEVELOPER_SETTINGS) },
                    onDismiss = { showDiagnostics = false },
                )
            }
        }
    }
}

/** Parámetros compartidos por los tres layouts adaptativos. */
@Immutable
private data class LayoutContent(
    val navController: NavHostController,
    val currentRoute: String?,
    val hidConnected: Boolean,
    val controllerState: com.example.linkpad.ui.state.ControllerUiState,
    val controlMode: com.example.linkpad.ui.state.ControlMode,
    val motionAvailable: Boolean,
    val hidRegistered: Boolean,
    val hidState: com.example.linkpad.ui.state.HidUiState,
    val motionState: com.example.linkpad.ui.state.MotionUiState,
    val logs: List<String>,
    val navigate: (LinkPadDestination) -> Unit,
    val onSelectMode: (com.example.linkpad.ui.state.ControlMode) -> Unit,
    val onStartHid: () -> Unit,
    val onStopHid: () -> Unit,
    val onSensitivityChange: (Float) -> Unit,
    val onCameraModeChange: (Boolean) -> Unit,
    val onInvertAxesChange: (Boolean) -> Unit,
    val onCalibrate: () -> Unit,
    val onShowDiagnostics: () -> Unit,
    val onClearLogs: () -> Unit,
    val onRetryDiagnostics: () -> Unit,
)

@Composable
private fun CompactLayout(
    content: LayoutContent,
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            LinkPadTopBar(
                modifier = Modifier.windowInsetsPadding(topSafeInsets()),
                hidConnected = content.hidConnected,
                onShowDiagnostics = content.onShowDiagnostics,
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(bottomSafeInsets()),
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
                    NavigationBarItem(
                        selected = content.currentRoute == destination.route,
                        onClick = { content.navigate(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.shortLabel, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
        },
    ) { innerPadding ->
        LinkPadNavHost(content, wideLayout = false, modifier = Modifier.padding(innerPadding))
    }
}

@Composable
private fun MediumLayout(
    content: LayoutContent,
    windowSizeClass: WindowSizeClass,
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            LinkPadTopBar(
                modifier = Modifier.windowInsetsPadding(topSafeInsets()),
                hidConnected = content.hidConnected,
                onShowDiagnostics = content.onShowDiagnostics,
            )
        },
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                Spacer(Modifier.height(8.dp))
                LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
                    NavigationRailItem(
                        selected = content.currentRoute == destination.route,
                        onClick = { content.navigate(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.shortLabel, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            LinkPadNavHost(
                content = content,
                wideLayout = windowSizeClass.heightSizeClass != WindowHeightSizeClass.Compact,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ExpandedLayout(
    content: LayoutContent,
    windowSizeClass: WindowSizeClass,
) {
    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(startSafeInsets()),
    ) {
        Column(
            modifier = Modifier
                .animateContentSize()
                .width(if (sidebarExpanded) 224.dp else 76.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .padding(vertical = 16.dp, horizontal = if (sidebarExpanded) 12.dp else 8.dp),
            horizontalAlignment = if (sidebarExpanded) Alignment.Start else Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (sidebarExpanded) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    AppLogo()
                    Spacer(Modifier.width(8.dp))
                    Text("LinkPad", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { sidebarExpanded = false }) {
                        Icon(
                            Icons.Filled.ChevronLeft,
                            contentDescription = "Contraer barra lateral",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                IconButton(
                    onClick = { sidebarExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = "Expandir barra lateral",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
                val selected = content.currentRoute == destination.route
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                    .clickable(
                            role = Role.Button,
                            onClickLabel = destination.label,
                            onClick = { content.navigate(destination) },
                        )
                        .heightIn(min = 48.dp)
                        .padding(horizontal = if (sidebarExpanded) 12.dp else 0.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = if (sidebarExpanded) Arrangement.Start else Arrangement.Center,
                ) {
                    Icon(
                        destination.icon,
                        contentDescription = if (sidebarExpanded) null else destination.label,
                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (sidebarExpanded) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            destination.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(contentSafeInsets()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(rightSafeInsets())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                ConnectionStatusChip(
                    connected = content.hidConnected,
                    onClick = content.onShowDiagnostics,
                )
            }
            LinkPadNavHost(
                content = content,
                wideLayout = windowSizeClass.heightSizeClass != WindowHeightSizeClass.Compact,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LinkPadTopBar(
    hidConnected: Boolean,
    onShowDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppLogo()
        Spacer(Modifier.width(8.dp))
        Text("LinkPad", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.weight(1f))
        ConnectionStatusChip(connected = hidConnected, onClick = onShowDiagnostics)
    }
}

@Composable
private fun LinkPadNavHost(
    content: LayoutContent,
    wideLayout: Boolean,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = content.navController,
        startDestination = LinkPadDestination.HOME.route,
        modifier = modifier,
    ) {
        composable(LinkPadDestination.HOME.route) {
            HomeScreen(
                controllerState = content.controllerState,
                controlMode = content.controlMode,
                motionAvailable = content.motionAvailable,
                hidRegistered = content.hidRegistered,
                wideLayout = wideLayout,
                onSelectMode = content.onSelectMode,
                onStartHid = content.onStartHid,
                onStopHid = content.onStopHid,
                onNavigate = content.navigate,
            )
        }
        composable(LinkPadDestination.SETTINGS.route) {
            SettingsScreen(
                hidState = content.hidState,
                motionState = content.motionState,
                logs = content.logs,
                onStartHid = content.onStartHid,
                onStopHid = content.onStopHid,
                onSensitivityChange = content.onSensitivityChange,
                onCameraModeChange = content.onCameraModeChange,
                onInvertAxesChange = content.onInvertAxesChange,
                onCalibrate = content.onCalibrate,
                onShowDiagnostics = content.onShowDiagnostics,
                onClearLogs = content.onClearLogs,
                onNavigate = content.navigate,
            )
        }
        composable(LinkPadDestination.ABOUT.route) {
            AboutScreen(content.navigate)
        }
        composable(LinkPadDestination.DEVELOPER_SETTINGS.route) {
            DeveloperSettingsScreen(
                onRetryDiagnostics = content.onRetryDiagnostics,
                onNavigate = content.navigate,
            )
        }
    }
}

@Composable
private fun AppLogo() {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.SportsEsports, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
    }
}
