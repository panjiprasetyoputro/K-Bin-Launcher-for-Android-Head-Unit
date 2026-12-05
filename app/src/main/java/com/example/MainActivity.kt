package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.DisplayScaleMode
import com.example.model.DockPosition
import com.example.model.LauncherDestination
import com.example.ui.components.KabinBottomSheetHost
import com.example.ui.components.KabinCompactBottomBar
import com.example.ui.components.KabinDriverRail
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.CockpitHomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.KabinTheme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        configureHeadUnitImmersiveMode()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.preferences.keepScreenOn) {
                if (state.preferences.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            KabinTheme(
                themeStyle = state.preferences.themeStyle,
                dynamicColor = state.preferences.useDynamicColor
            ) {
                KabinLauncherApp(viewModel = viewModel)
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            configureHeadUnitImmersiveMode()
        }
    }

    private fun configureHeadUnitImmersiveMode() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.dismissSheet()
        viewModel.navigateTo(LauncherDestination.HOME)
    }
}

@Composable
private fun KabinLauncherApp(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.onLocationPermissionResult(granted)
    }

    val requestLocationPermission: () -> Unit = {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onLifecycleResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val baseDensity = LocalDensity.current
        val scaleFactor = when (state.preferences.displayScaleMode) {
            DisplayScaleMode.AUTO_HEADUNIT -> {
                if (maxWidth > maxHeight && maxHeight < 540.dp) {
                    (maxHeight.value / 540f).coerceIn(0.68f, 1.0f)
                } else {
                    1.0f
                }
            }
            DisplayScaleMode.TABLET_COMPACT -> 0.78f
            DisplayScaleMode.STANDARD -> 1.0f
            DisplayScaleMode.LARGE -> 1.12f
        }
        val effectiveDensity = remember(baseDensity, scaleFactor) {
            Density(
                density = baseDensity.density * scaleFactor,
                fontScale = baseDensity.fontScale
            )
        }

        CompositionLocalProvider(LocalDensity provides effectiveDensity) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useSideDriverRail = maxWidth >= maxHeight || maxWidth >= 560.dp
                val railOuterPadding = if (maxHeight < 480.dp) 10.dp else 14.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useSideDriverRail) {
                            KabinCompactBottomBar(
                                currentDestination = state.currentDestination,
                                onNavigate = viewModel::navigateTo
                            )
                        }
                    }
                ) { innerPadding ->
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)

                    if (useSideDriverRail) {
                        val isRightHandDrive = state.preferences.dockPosition == DockPosition.RIGHT_RHD
                        Row(modifier = contentModifier) {
                            if (!isRightHandDrive) {
                                KabinDriverRail(
                                    currentDestination = state.currentDestination,
                                    dockSlots = state.dockSlots,
                                    onNavigate = viewModel::navigateTo,
                                    onDockSlotClick = viewModel::onDockSlotClick,
                                    onDockSlotLongClick = viewModel::openDockPicker,
                                    modifier = Modifier.padding(
                                        start = railOuterPadding,
                                        top = railOuterPadding,
                                        bottom = railOuterPadding
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                KabinDestinationContent(
                                    viewModel = viewModel,
                                    onRequestLocation = requestLocationPermission
                                )
                            }

                            if (isRightHandDrive) {
                                KabinDriverRail(
                                    currentDestination = state.currentDestination,
                                    dockSlots = state.dockSlots,
                                    onNavigate = viewModel::navigateTo,
                                    onDockSlotClick = viewModel::onDockSlotClick,
                                    onDockSlotLongClick = viewModel::openDockPicker,
                                    modifier = Modifier.padding(
                                        end = railOuterPadding,
                                        top = railOuterPadding,
                                        bottom = railOuterPadding
                                    )
                                )
                            }
                        }
                    } else {
                        Box(modifier = contentModifier) {
                            KabinDestinationContent(
                                viewModel = viewModel,
                                onRequestLocation = requestLocationPermission
                            )
                        }
                    }
                }
            }

            KabinBottomSheetHost(
                state = state,
                onDismiss = viewModel::dismissSheet,
                onSelectThemeStyle = viewModel::setThemeStyle,
                onSelectDockPosition = viewModel::setDockPosition,
                onResetAllTiles = viewModel::resetAllTilesToAuto,
                onAssignTileApp = viewModel::assignTileApp,
                onAssignDockApp = viewModel::assignDockApp,
                onAssignDefaultMusicApp = viewModel::setDefaultMusicApp,
                onLaunchApp = viewModel::launchApp,
                onToggleFavorite = viewModel::toggleFavoriteApp,
                onOpenAppInfo = viewModel::openAppInfo
            )
        }
    }
}

@Composable
private fun KabinDestinationContent(
    viewModel: LauncherViewModel,
    onRequestLocation: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(
        targetState = state.currentDestination,
        animationSpec = tween(durationMillis = 200),
        label = "kabin_destination_crossfade"
    ) { destination ->
        when (destination) {
            LauncherDestination.HOME -> {
                CockpitHomeScreen(
                    state = state,
                    onClockLongClick = viewModel::openClockQuickMenu,
                    onWeatherRefresh = viewModel::refreshWeatherManually,
                    onRequestLocation = onRequestLocation,
                    onCycleSpeedMetric = viewModel::cycleSpeedSecondaryMetric,
                    onResetTrip = viewModel::resetTripStats,
                    onMediaPlayPause = viewModel::onMediaPlayPause,
                    onMediaPrevious = viewModel::onMediaPrevious,
                    onMediaNext = viewModel::onMediaNext,
                    onOpenMusicApp = viewModel::openActiveOrDefaultMusicApp,
                    onConnectMediaAccess = viewModel::openNotificationAccessSettings,
                    onTileClick = viewModel::onSmartTileClick,
                    onTileLongClick = viewModel::openTilePicker
                )
            }

            LauncherDestination.APPS -> {
                AppDrawerScreen(
                    apps = state.installedApps,
                    isLoading = state.isLoadingApps,
                    searchQuery = state.drawerSearchQuery,
                    onlyFavorites = state.drawerOnlyFavorites,
                    onSearchChange = viewModel::updateDrawerSearch,
                    onFilterChange = viewModel::setDrawerOnlyFavorites,
                    onLaunchApp = viewModel::launchApp,
                    onLongClickApp = viewModel::openAppDrawerActions,
                    onBackToHome = { viewModel.navigateTo(LauncherDestination.HOME) }
                )
            }

            LauncherDestination.SETTINGS -> {
                SettingsScreen(
                    state = state,
                    onOpenHomeSettings = viewModel::openHomeLauncherSettings,
                    onSelectThemeStyle = viewModel::setThemeStyle,
                    onToggleDynamicColor = viewModel::setUseDynamicColor,
                    onSelectDockPosition = viewModel::setDockPosition,
                    onToggle24HourClock = viewModel::setUse24HourClock,
                    onSelectSpeedUnit = viewModel::setSpeedUnit,
                    onSelectDisplayScaleMode = viewModel::setDisplayScaleMode,
                    onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                    onRequestLocation = onRequestLocation,
                    onOpenMediaAccessSettings = viewModel::openNotificationAccessSettings,
                    onPickDefaultMusicApp = viewModel::openDefaultMusicPicker,
                    onResetAllTiles = viewModel::resetAllTilesToAuto,
                    onBackToHome = { viewModel.navigateTo(LauncherDestination.HOME) }
                )
            }
        }
    }
}
