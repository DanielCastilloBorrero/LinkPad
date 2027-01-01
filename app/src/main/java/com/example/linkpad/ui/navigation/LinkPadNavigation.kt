package com.example.linkpad.ui.navigation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBarItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.example.linkpad.ui.components.ConnectionStatusChip
import com.example.linkpad.ui.components.DiagnosticsCard
import com.example.linkpad.ui.screens.AboutScreen
import com.example.linkpad.ui.screens.DeveloperSettingsScreen
import com.example.linkpad.ui.screens.HomeScreen
import com.example.linkpad.ui.screens.SettingsScreen
import com.example.linkpad.ui.state.ControllerUiState
import com.example.linkpad.ui.state.HidUiState
import com.example.linkpad.ui.state.LinkPadViewModel
import com.example.linkpad.ui.state.MotionUiState
import com.example.linkpad.ui.theme.LocalLinkPadAccents

@Composable private fun topSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
)
@Composable private fun bottomSafeInsets() = WindowInsets.safeDrawing.only(
    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal,
)

private fun currentRotation(context: Context): Int =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        context.display?.rotation ?: Surface.ROTATION_0
    } else {
        @Suppress("DEPRECATION")
        (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation
            ?: Surface.ROTATION_0
    }

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LinkPadRoot(
    viewModel: LinkPadViewModel,
    autoStartHid: Boolean,
) {
    val activity = LocalContext.current as Activity
    val windowSizeClass = calculateWindowSizeClass(activity)
    val navController = rememberNavController()
    val accents = LocalLinkPadAccents.current

    val controllerState by viewModel.controllerUiState.collectAsStateWithLifecycle()
    val hidState by viewModel.hidUiState.collectAsStateWithLifecycle()
    val diagnostics by viewModel.diagnosticsState.collectAsStateWithLifecycle()
    val motionState by viewModel.motionUiState.collectAsStateWithLifecycle()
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

    val content = LayoutContent(
        navController = navController,
        wideLayout = windowSizeClass.widthSizeClass != androidx.compose.material3.windowsizeclass.WindowWidthSizeClass.Compact,
        currentRoute = currentRoute,
        hidConnected = hidState.hostConnected,
        controllerState = controllerState,
        hidRegistered = hidState.registered,
        hidState = hidState,
        motionState = motionState,
        logs = logs,
        navigate = navigate,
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

    val rotation = currentRotation(LocalContext.current)
    val isPhysicalLandscape = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (isPhysicalLandscape) {
            LandscapePhysicalBarLayout(content = content, rotation = rotation)
        } else {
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
                    BottomAppBar(
                        modifier = Modifier
                            .windowInsetsPadding(bottomSafeInsets())
                            .heightIn(min = 64.dp),
                        containerColor = accents.glassSurfaceStrong,
                    ) {
                        LinkPadNavigationItems(
                            content = content,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
            ) { innerPadding ->
                LinkPadNavHost(content, modifier = Modifier.padding(innerPadding))
            }
        }

        if (showDiagnostics) {
            ModalBottomSheet(
                onDismissRequest = { showDiagnostics = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
                scrimColor = Color.Black.copy(alpha = 0.65f),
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

/**
 * En landscape la barra conserva el borde físico que ocupaba abajo en portrait:
 * pasa a ser un raíl vertical en el lateral correspondiente, sin consumir altura.
 */
@Composable
private fun LandscapePhysicalBarLayout(
    content: LayoutContent,
    rotation: Int,
) {
    // ROTATION_270: el borde inferior de portrait queda a la izquierda de la ventana.
    // ROTATION_90: queda a la derecha. Calibrado con capturas en el dispositivo.
    val railOnStart = rotation == Surface.ROTATION_270
    val railRotationZ = if (rotation == Surface.ROTATION_90) -90f else 90f

    Column(modifier = Modifier.fillMaxSize()) {
        LinkPadTopBar(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Top + WindowInsetsSides.Horizontal,
                )),
            hidConnected = content.hidConnected,
            onShowDiagnostics = content.onShowDiagnostics,
        )
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (railOnStart) {
                PhysicalBottomRail(content = content, railAngle = railRotationZ, isStart = true)
            }
            LinkPadNavHost(
                content = content,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            WindowInsetsSides.Bottom +
                                if (railOnStart) WindowInsetsSides.End else WindowInsetsSides.Start,
                        ),
                    ),
            )
            if (!railOnStart) {
                PhysicalBottomRail(content = content, railAngle = railRotationZ, isStart = false)
            }
        }
    }
}

@Composable
private fun PhysicalBottomRail(
    content: LayoutContent,
    railAngle: Float,
    isStart: Boolean,
    modifier: Modifier = Modifier,
) {
    val accents = LocalLinkPadAccents.current
    val sideInsets = WindowInsets.safeDrawing.only(
        WindowInsetsSides.Top + WindowInsetsSides.Bottom +
            if (isStart) WindowInsetsSides.Left else WindowInsetsSides.Right,
    )

    BoxWithConstraints(
        modifier = modifier
            .width(80.dp)
            .fillMaxHeight()
            .windowInsetsPadding(sideInsets)
            .background(accents.glassSurfaceStrong)
            .border(1.dp, accents.glassBorder),
        contentAlignment = Alignment.Center,
    ) {
        val barLength = maxHeight
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LinkPadNavigationItems(
                content = content,
                modifier = Modifier
                    .requiredSize(width = barLength, height = 80.dp)
                    .rotate(railAngle),
            )
        }
    }
}

/** Definición única de la barra: mismo estilo en portrait y en el raíl contra-rotado de landscape. */
@Composable
private fun LinkPadNavigationItems(
    content: LayoutContent,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LinkPadDestination.entries.filter { it.showInNavigation }.forEach { destination ->
            NavigationBarItem(
                modifier = Modifier.weight(1f),
                selected = content.currentRoute == destination.route,
                onClick = { content.navigate(destination) },
                icon = { Icon(destination.icon, contentDescription = null) },
                label = {
                    Text(
                        destination.shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                },
                alwaysShowLabel = true,
            )
        }
    }
}

@Immutable
private data class LayoutContent(
    val navController: NavHostController,
    val wideLayout: Boolean,
    val currentRoute: String?,
    val hidConnected: Boolean,
    val controllerState: ControllerUiState,
    val hidRegistered: Boolean,
    val hidState: HidUiState,
    val motionState: MotionUiState,
    val logs: List<String>,
    val navigate: (LinkPadDestination) -> Unit,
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
private fun LinkPadTopBar(
    hidConnected: Boolean,
    onShowDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalLinkPadAccents.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(accents.glassSurfaceStrong)
            .border(0.5.dp, accents.glassBorder)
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
                hidRegistered = content.hidRegistered,
                wideLayout = content.wideLayout,
                onStartHid = content.onStartHid,
                onStopHid = content.onStopHid,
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
                onClearLogs = content.onClearLogs,
            )
        }
        composable(LinkPadDestination.ABOUT.route) {
            AboutScreen()
        }
        composable(LinkPadDestination.DEVELOPER_SETTINGS.route) {
            DeveloperSettingsScreen(onRetryDiagnostics = content.onRetryDiagnostics)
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
