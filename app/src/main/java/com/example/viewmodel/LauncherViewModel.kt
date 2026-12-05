package com.example.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.WeatherRepository
import com.example.location.GpsSpeedTracker
import com.example.media.MediaPlaybackBridge
import com.example.model.ActiveBottomSheet
import com.example.model.DisplayScaleMode
import com.example.model.DockPosition
import com.example.model.DockSlotId
import com.example.model.InstalledAppInfo
import com.example.model.KabinThemeStyle
import com.example.model.LauncherDestination
import com.example.model.LauncherPreferences
import com.example.model.LauncherUiState
import com.example.model.SmartTileSlotId
import com.example.model.SpeedUnit
import com.example.model.WeatherUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val preferencesRepository = LauncherPreferencesRepository(appContext)
    private val appCatalogRepository = AppCatalogRepository(appContext)
    private val weatherRepository = WeatherRepository(appContext, preferencesRepository)
    private val gpsSpeedTracker = GpsSpeedTracker(appContext)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private var lastWeatherFetchAtMillis: Long = 0L
    private var packageReceiverRegistered = false

    private val packageChangeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            reloadInstalledApps()
        }
    }

    init {
        registerPackageReceiver()
        observePreferences()
        observeGpsTelemetry()
        observeMediaPlayback()
        loadInitialWeatherCache()
        onLifecycleResumed()
    }

    private fun registerPackageReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.registerReceiver(packageChangeReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                appContext.registerReceiver(packageChangeReceiver, filter)
            }
            packageReceiverRegistered = true
        }
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collectLatest { prefs ->
                _uiState.update { current ->
                    val updatedApps = current.installedApps.map { app ->
                        app.copy(isFavorite = prefs.favoritePackages.contains(app.packageName))
                    }
                    current.copy(
                        preferences = prefs,
                        installedApps = updatedApps,
                        smartTiles = appCatalogRepository.resolveSmartTiles(updatedApps, prefs),
                        dockSlots = appCatalogRepository.resolveDockSlots(updatedApps, prefs)
                    )
                }
                if (_uiState.value.isLoadingApps) {
                    reloadInstalledApps(prefs)
                }
            }
        }
    }

    private fun observeGpsTelemetry() {
        viewModelScope.launch {
            gpsSpeedTracker.telemetry.collectLatest { telemetry ->
                _uiState.update { it.copy(gpsTelemetry = telemetry) }
                val lat = telemetry.latitude
                val lon = telemetry.longitude
                if (lat != null && lon != null) {
                    val elapsed = System.currentTimeMillis() - lastWeatherFetchAtMillis
                    if (elapsed > WEATHER_REFRESH_INTERVAL_MS || _uiState.value.weather.temperatureCelsius == null) {
                        fetchWeatherForCoordinates(lat, lon, showFeedback = false)
                    }
                }
            }
        }
    }

    private fun observeMediaPlayback() {
        viewModelScope.launch {
            MediaPlaybackBridge.state.collectLatest { media ->
                _uiState.update { it.copy(mediaPlayback = media) }
            }
        }
    }

    private fun loadInitialWeatherCache() {
        viewModelScope.launch {
            val cached = weatherRepository.loadCachedWeather()
            if (cached != null) {
                _uiState.update { current ->
                    if (current.weather.temperatureCelsius == null) {
                        current.copy(weather = cached)
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun reloadInstalledApps(overridePrefs: LauncherPreferences? = null) {
        viewModelScope.launch {
            val prefs = overridePrefs ?: _uiState.value.preferences
            val apps = appCatalogRepository.loadLaunchableApps(prefs.favoritePackages)
            _uiState.update { current ->
                val latestPrefs = current.preferences
                val syncedApps = apps.map { app ->
                    app.copy(isFavorite = latestPrefs.favoritePackages.contains(app.packageName))
                }
                current.copy(
                    installedApps = syncedApps,
                    isLoadingApps = false,
                    smartTiles = appCatalogRepository.resolveSmartTiles(syncedApps, latestPrefs),
                    dockSlots = appCatalogRepository.resolveDockSlots(syncedApps, latestPrefs)
                )
            }
        }
    }

    fun onLifecycleResumed() {
        val hasLocation = gpsSpeedTracker.hasLocationPermission()
        _uiState.update { current ->
            current.copy(
                hasLocationPermission = hasLocation,
                weather = current.weather.copy(needsLocationPermission = !hasLocation)
            )
        }
        if (hasLocation) {
            gpsSpeedTracker.startTracking()
        } else {
            gpsSpeedTracker.refreshLockStatus()
        }
        MediaPlaybackBridge.refreshAccessStatus(appContext)
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update { current ->
            current.copy(
                hasLocationPermission = granted,
                weather = current.weather.copy(needsLocationPermission = !granted)
            )
        }
        if (granted) {
            gpsSpeedTracker.startTracking()
        } else {
            gpsSpeedTracker.refreshLockStatus()
        }
    }

    fun navigateTo(destination: LauncherDestination) {
        _uiState.update { it.copy(currentDestination = destination) }
    }

    fun onBackPressed(): Boolean {
        val state = _uiState.value
        if (state.activeSheet != null) {
            dismissSheet()
            return true
        }
        if (state.currentDestination != LauncherDestination.HOME) {
            navigateTo(LauncherDestination.HOME)
            return true
        }
        return false
    }

    // Bottom sheets
    fun openClockQuickMenu() {
        _uiState.update { it.copy(activeSheet = ActiveBottomSheet.ClockQuickMenu) }
    }

    fun openTilePicker(slotId: SmartTileSlotId) {
        val title = appCatalogRepository.defaultLabelForSlot(slotId)
        _uiState.update { it.copy(activeSheet = ActiveBottomSheet.PickAppForTile(slotId, title)) }
    }

    fun openDockPicker(slotId: DockSlotId) {
        val title = "Dock ${slotId.index + 1}"
        _uiState.update { it.copy(activeSheet = ActiveBottomSheet.PickAppForDock(slotId, title)) }
    }

    fun openDefaultMusicPicker() {
        _uiState.update { it.copy(activeSheet = ActiveBottomSheet.PickDefaultMusicApp) }
    }

    fun openAppDrawerActions(app: InstalledAppInfo) {
        _uiState.update { it.copy(activeSheet = ActiveBottomSheet.AppDrawerActions(app)) }
    }

    fun dismissSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    // App launching & smart tile actions
    fun launchApp(app: InstalledAppInfo) {
        val success = appCatalogRepository.launchApp(app.packageName)
        if (!success) {
            emitSnackbar(appContext.getString(R.string.snackbar_app_launch_failed, app.label))
        }
    }

    fun launchPackage(packageName: String, fallbackLabel: String) {
        val success = appCatalogRepository.launchApp(packageName)
        if (!success) {
            emitSnackbar(appContext.getString(R.string.snackbar_app_launch_failed, fallbackLabel))
        }
    }

    fun onSmartTileClick(slotId: SmartTileSlotId) {
        val tile = _uiState.value.smartTiles.firstOrNull { it.slotId == slotId } ?: return
        val app = tile.resolvedApp
        if (app != null) {
            launchApp(app)
        } else {
            // CleanDash behavior: tapping a dimmed/uninstalled tile lets the user bind an app right away
            openTilePicker(slotId)
        }
    }

    fun onDockSlotClick(slotId: DockSlotId) {
        val slot = _uiState.value.dockSlots.firstOrNull { it.slotId == slotId } ?: return
        val app = slot.resolvedApp
        if (app != null) {
            launchApp(app)
        } else {
            openDockPicker(slotId)
        }
    }

    fun assignTileApp(slotId: SmartTileSlotId, app: InstalledAppInfo?) {
        viewModelScope.launch {
            preferencesRepository.assignTileOverride(slotId, app?.packageName)
            dismissSheet()
            val slotTitle = appCatalogRepository.defaultLabelForSlot(slotId)
            val message = if (app != null) {
                appContext.getString(R.string.snackbar_tile_updated, slotTitle, app.label)
            } else {
                appContext.getString(R.string.snackbar_tile_reset, slotTitle)
            }
            emitSnackbar(message)
        }
    }

    fun assignDockApp(slotId: DockSlotId, app: InstalledAppInfo?) {
        viewModelScope.launch {
            preferencesRepository.assignDockOverride(slotId, app?.packageName)
            dismissSheet()
            val slotTitle = "Dock ${slotId.index + 1}"
            val message = if (app != null) {
                appContext.getString(R.string.snackbar_tile_updated, slotTitle, app.label)
            } else {
                appContext.getString(R.string.snackbar_tile_reset, slotTitle)
            }
            emitSnackbar(message)
        }
    }

    fun resetAllTilesToAuto() {
        viewModelScope.launch {
            preferencesRepository.resetAllTilesAndDock()
            dismissSheet()
            emitSnackbar(appContext.getString(R.string.snackbar_all_tiles_reset))
        }
    }

    fun toggleFavoriteApp(app: InstalledAppInfo) {
        viewModelScope.launch {
            val added = preferencesRepository.toggleFavorite(app.packageName)
            val msg = if (added) {
                appContext.getString(R.string.snackbar_favorite_added, app.label)
            } else {
                appContext.getString(R.string.snackbar_favorite_removed, app.label)
            }
            emitSnackbar(msg)
        }
    }

    fun openAppInfo(packageName: String) {
        appCatalogRepository.openAppInfo(packageName)
    }

    // Drawer filters
    fun updateDrawerSearch(query: String) {
        _uiState.update { it.copy(drawerSearchQuery = query) }
    }

    fun setDrawerOnlyFavorites(onlyFavorites: Boolean) {
        _uiState.update { it.copy(drawerOnlyFavorites = onlyFavorites) }
    }

    // Media controls
    fun onMediaPlayPause() {
        MediaPlaybackBridge.togglePlayPause(appContext)
    }

    fun onMediaNext() {
        MediaPlaybackBridge.skipNext(appContext)
    }

    fun onMediaPrevious() {
        MediaPlaybackBridge.skipPrevious(appContext)
    }

    fun openActiveOrDefaultMusicApp() {
        val state = _uiState.value
        val activePkg = state.mediaPlayback.sourcePackageName
        val targetPkg = activePkg ?: appCatalogRepository.resolveDefaultMusicPackage(
            state.installedApps,
            state.preferences.defaultMusicPackage
        )
        if (targetPkg != null) {
            launchPackage(targetPkg, appContext.getString(R.string.tile_music_default))
        } else {
            openDefaultMusicPicker()
        }
    }

    fun openNotificationAccessSettings() {
        MediaPlaybackBridge.openNotificationListenerSettings(appContext)
    }

    fun setDefaultMusicApp(app: InstalledAppInfo?) {
        viewModelScope.launch {
            preferencesRepository.setDefaultMusicPackage(app?.packageName)
            dismissSheet()
        }
    }

    // GPS & Weather controls
    fun cycleSpeedSecondaryMetric() {
        gpsSpeedTracker.cycleSecondaryMetric()
    }

    fun resetTripStats() {
        gpsSpeedTracker.resetTripStats()
        emitSnackbar(appContext.getString(R.string.snackbar_trip_reset))
    }

    fun refreshWeatherManually() {
        val telemetry = _uiState.value.gpsTelemetry
        val lat = telemetry.latitude
        val lon = telemetry.longitude
        if (!_uiState.value.hasLocationPermission) {
            _uiState.update { it.copy(weather = it.weather.copy(needsLocationPermission = true)) }
            return
        }
        if (lat != null && lon != null) {
            emitSnackbar(appContext.getString(R.string.snackbar_weather_refreshed))
            fetchWeatherForCoordinates(lat, lon, showFeedback = true)
        } else {
            gpsSpeedTracker.startTracking()
        }
    }

    private fun fetchWeatherForCoordinates(latitude: Double, longitude: Double, showFeedback: Boolean) {
        if (_uiState.value.weather.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(weather = it.weather.copy(isLoading = true, isOfflineOrError = false)) }
            val result = weatherRepository.fetchWeather(latitude, longitude)
            result.onSuccess { weather ->
                lastWeatherFetchAtMillis = System.currentTimeMillis()
                _uiState.update { it.copy(weather = weather) }
            }.onFailure {
                _uiState.update { current ->
                    current.copy(
                        weather = current.weather.copy(
                            isLoading = false,
                            isOfflineOrError = true
                        )
                    )
                }
                if (showFeedback) {
                    emitSnackbar(appContext.getString(R.string.weather_offline))
                }
            }
        }
    }

    // Settings updates
    fun setThemeStyle(style: KabinThemeStyle) {
        viewModelScope.launch { preferencesRepository.setThemeStyle(style) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setUseDynamicColor(enabled) }
    }

    fun setDockPosition(position: DockPosition) {
        viewModelScope.launch { preferencesRepository.setDockPosition(position) }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch { preferencesRepository.setUse24HourClock(use24h) }
    }

    fun setSpeedUnit(unit: SpeedUnit) {
        viewModelScope.launch { preferencesRepository.setSpeedUnit(unit) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setKeepScreenOn(enabled) }
    }

    fun setDisplayScaleMode(mode: DisplayScaleMode) {
        viewModelScope.launch { preferencesRepository.setDisplayScaleMode(mode) }
    }

    fun openHomeLauncherSettings() {
        appCatalogRepository.openHomeLauncherSettings()
    }

    private fun emitSnackbar(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    override fun onCleared() {
        super.onCleared()
        gpsSpeedTracker.stopTracking()
        if (packageReceiverRegistered) {
            runCatching { appContext.unregisterReceiver(packageChangeReceiver) }
        }
    }

    companion object {
        private const val WEATHER_REFRESH_INTERVAL_MS = 15 * 60 * 1000L
    }
}
