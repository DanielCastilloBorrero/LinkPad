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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.linkpad.ui.components.ConnectionStatusChip
import com.example.linkpad.ui.components.DiagnosticsCard
import com.example.linkpad.ui.screens.AboutScreen
import com.example.linkpad.ui.screens.DeveloperSettingsScreen
import com.example.linkpad.ui.screens.HomeScreen
import com.example.linkpad.ui.screens.MotionControlScreen
import com.example.linkpad.ui.screens.SettingsScreen
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.theme.LinkPadColors as C
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.systemBars

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LinkPadRoot(
    viewModel: LinkPadViewModel,
    autoStartHid: Boolean,
) {
    val activity = LocalContext.current as Activity
    val windowSizeClass = calculateWindowSizeClass(activity)
    val navController = rememberNavController()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnosticsState.collectAsStateWithLifecycle()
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

    // safeDrawingPadding incluye barra de estado, recorte de cámara y gestos del sistema.
    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        when (windowSizeClass.widthSizeClass) {
            WindowWidthSizeClass.Expanded -> ExpandedLayout(
                viewModel = viewModel,
                navController = navController,
                currentRoute = currentRoute,
                windowSizeClass = windowSizeClass,
                hidConnected = hidState.hostConnected,
                navigate = navigate,
                onShowDiagnostics = showDiagnosticsSheet,
            )

            WindowWidthSizeClass.Medium -> MediumLayout(
                viewModel = viewModel,
                navController = navController,
                currentRoute = currentRoute,
                windowSizeClass = windowSizeClass,
                hidConnected = hidState.hostConnected,
                navigate = navigate,
                onShowDiagnostics = showDiagnosticsSheet,
            )

            else -> CompactLayout(
                viewModel = viewModel,
                navController = navController,
                currentRoute = currentRoute,
                hidConnected = hidState.hostConnected,
                navigate = navigate,
                onShowDiagnostics = showDiagnosticsSheet,
            )
        }

        if (showDiagnostics) {
            ModalBottomSheet(
                onDismissRequest = { showDiagnostics = false },
                sheetState = sheetState,
                containerColor = C.BackgroundSecondary,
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

@Composable
private fun CompactLayout(
    viewModel: LinkPadViewModel,
    navController: NavHostController,
    currentRoute: String?,
    hidConnected: Boolean,
    navigate: (LinkPadDestination) -> Unit,
    onShowDiagnostics: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                ConnectionStatusChip(connected = hidConnected, onClick = onShowDiagnostics)
            }
        },
        bottomBar = {
            BottomAppBar(containerColor = C.BackgroundSecondary) {
                val items = LinkPadDestination.entries.filter { it.showInNavigation }
                items.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = { navigate(destination) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = {
                            Text(destination.shortLabel, style = MaterialTheme.typography.labelMedium)
                        },
                    )
                }
            }
        },
    ) { padding ->
        LinkPadNavHost(
            viewModel = viewModel,
            navController = navController,
            wideLayout = false,
            navigate = navigate,
            onShowDiagnostics = onShowDiagnostics,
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
    navigate: (LinkPadDestination) -> Unit,
    onShowDiagnostics: () -> Unit,
) {
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                ConnectionStatusChip(connected = hidConnected, onClick = onShowDiagnostics)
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
                        label = { Text(destination.shortLabel, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
            LinkPadNavHost(
                viewModel = viewModel,
                navController = navController,
                wideLayout = windowSizeClass.heightSizeClass != WindowHeightSizeClass.Compact,
                navigate = navigate,
                onShowDiagnostics = onShowDiagnostics,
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
    navigate: (LinkPadDestination) -> Unit,
    onShowDiagnostics: () -> Unit,
) {
    var sidebarExpanded by rememberSaveable { mutableStateOf(true) }

    Row(modifier = Modifier.fillMaxSize().background(C.Background)) {
        Column(
            modifier = Modifier
                .animateContentSize()
                .width(if (sidebarExpanded) 224.dp else 76.dp)
                .fillMaxHeight()
                .background(C.BackgroundSecondary)
                .border(1.dp, C.Border.copy(alpha = 0.5f))
                .padding(vertical = 20.dp, horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppLogo()
                if (sidebarExpanded) {
                    Spacer(Modifier.width(8.dp))
                    Text("LinkPad", style = MaterialTheme.typography.titleLarge, color = C.TextPrimary)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { sidebarExpanded = !sidebarExpanded }) {
                    Icon(
                        if (sidebarExpanded) Icons.Filled.ChevronLeft else Icons.Filled.ChevronRight,
                        contentDescription = if (sidebarExpanded) "Contraer barra lateral" else "Expandir barra lateral",
                        tint = C.TextSecondary,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
                val selected = currentRoute == destination.route
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) C.BluePrimary else C.BackgroundSecondary)
                        .clickableNavigate { navigate(destination) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        destination.icon,
                        contentDescription = if (sidebarExpanded) null else destination.label,
                        tint = if (selected) C.TextPrimary else C.TextSecondary,
                    )
                    if (sidebarExpanded) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            destination.label,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) C.TextPrimary else C.TextSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.weight(1f))
                ConnectionStatusChip(connected = hidConnected, onClick = onShowDiagnostics)
            }
            LinkPadNavHost(
                viewModel = viewModel,
                navController = navController,
                wideLayout = windowSizeClass.heightSizeClass != WindowHeightSizeClass.Compact,
                navigate = navigate,
                onShowDiagnostics = onShowDiagnostics,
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
    onShowDiagnostics: () -> Unit,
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
        composable(LinkPadDestination.MOTION.route) {
            MotionControlScreen(viewModel, navigate)
        }
        composable(LinkPadDestination.SETTINGS.route) {
            SettingsScreen(viewModel, navigate, onShowDiagnostics)
        }
        composable(LinkPadDestination.ABOUT.route) {
            AboutScreen(navigate)
        }
        composable(LinkPadDestination.DEVELOPER_SETTINGS.route) {
            DeveloperSettingsScreen(viewModel, navigate)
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
