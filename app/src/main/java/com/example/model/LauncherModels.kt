package com.example.model

import androidx.compose.ui.graphics.ImageBitmap

enum class KabinThemeStyle(val storageKey: String) {
    OBSIDIAN_HALO("obsidian_halo"),
    INSTRUMENT_AMBER("instrument_amber"),
    DRIVER_RAIL("driver_rail"),
    TONAL_CARDS("tonal_cards");

    companion object {
        fun fromKey(key: String?): KabinThemeStyle =
            entries.firstOrNull { it.storageKey == key } ?: OBSIDIAN_HALO
    }
}

enum class DockPosition(val storageKey: String) {
    RIGHT_RHD("right_rhd"),
    LEFT_LHD("left_lhd");

    companion object {
        fun fromKey(key: String?): DockPosition =
            entries.firstOrNull { it.storageKey == key } ?: RIGHT_RHD
    }
}

enum class SpeedUnit(val storageKey: String) {
    KMH("kmh"),
    MPH("mph");

    companion object {
        fun fromKey(key: String?): SpeedUnit =
            entries.firstOrNull { it.storageKey == key } ?: KMH
    }
}

enum class DisplayScaleMode(val storageKey: String) {
    AUTO_HEADUNIT("auto_headunit"),
    TABLET_COMPACT("tablet_compact"),
    STANDARD("standard"),
    LARGE("large");

    companion object {
        fun fromKey(key: String?): DisplayScaleMode =
            entries.firstOrNull { it.storageKey == key } ?: AUTO_HEADUNIT
    }
}

enum class LauncherDestination {
    HOME,
    APPS,
    SETTINGS
}

enum class SmartTileCategory {
    NAVIGATION,
    MUSIC,
    RADIO,
    BLUETOOTH,
    CARLINK,
    DSP,
    CAR_SETTINGS
}

enum class SmartTileSlotId(
    val key: String,
    val category: SmartTileCategory,
    val isHeroWide: Boolean = false
) {
    NAV_HERO("tile_nav_hero", SmartTileCategory.NAVIGATION, isHeroWide = true),
    MUSIC("tile_music", SmartTileCategory.MUSIC),
    RADIO("tile_radio", SmartTileCategory.RADIO),
    BLUETOOTH("tile_bluetooth", SmartTileCategory.BLUETOOTH),
    CARLINK("tile_carlink", SmartTileCategory.CARLINK),
    DSP("tile_dsp", SmartTileCategory.DSP),
    CAR_SETTINGS("tile_car_settings", SmartTileCategory.CAR_SETTINGS);

    companion object {
        fun fromKey(key: String?): SmartTileSlotId? =
            entries.firstOrNull { it.key == key }
    }
}

enum class DockSlotId(val key: String, val index: Int) {
    SLOT_1("dock_slot_1", 0),
    SLOT_2("dock_slot_2", 1),
    SLOT_3("dock_slot_3", 2);

    companion object {
        fun fromKey(key: String?): DockSlotId? =
            entries.firstOrNull { it.key == key }
    }
}

enum class WeatherConditionType {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    DRIZZLE,
    RAIN,
    HEAVY_RAIN,
    THUNDERSTORM,
    UNKNOWN
}

data class LauncherPreferences(
    val themeStyle: KabinThemeStyle = KabinThemeStyle.OBSIDIAN_HALO,
    val useDynamicColor: Boolean = false,
    val dockPosition: DockPosition = DockPosition.RIGHT_RHD,
    val use24HourClock: Boolean = true,
    val speedUnit: SpeedUnit = SpeedUnit.KMH,
    val keepScreenOn: Boolean = true,
    val displayScaleMode: DisplayScaleMode = DisplayScaleMode.AUTO_HEADUNIT,
    val tileOverrides: Map<SmartTileSlotId, String> = emptyMap(),
    val dockOverrides: Map<DockSlotId, String> = emptyMap(),
    val favoritePackages: Set<String> = emptySet(),
    val defaultMusicPackage: String? = null
)

data class InstalledAppInfo(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isFavorite: Boolean = false
)

data class SmartTileUiModel(
    val slotId: SmartTileSlotId,
    val defaultLabel: String,
    val resolvedApp: InstalledAppInfo?,
    val isCustomAssigned: Boolean
) {
    val displayLabel: String
        get() = resolvedApp?.label ?: defaultLabel

    val isInstalled: Boolean
        get() = resolvedApp != null
}

data class DockSlotUiModel(
    val slotId: DockSlotId,
    val fallbackCategory: SmartTileCategory,
    val resolvedApp: InstalledAppInfo?,
    val isCustomAssigned: Boolean
)

enum class GpsLockStatus {
    NO_PERMISSION,
    GPS_DISABLED,
    SEARCHING,
    ACTIVE
}

enum class SecondarySpeedMetric {
    MAX_SPEED,
    TRIP_DISTANCE
}

data class GpsTelemetryState(
    val speedKmh: Float = 0f,
    val maxSpeedKmh: Float = 0f,
    val tripDistanceMeters: Float = 0f,
    val bearingDegrees: Float? = null,
    val compassLabel: String = "—",
    val lockStatus: GpsLockStatus = GpsLockStatus.NO_PERMISSION,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val secondaryMetric: SecondarySpeedMetric = SecondarySpeedMetric.MAX_SPEED
)

data class MediaPlaybackState(
    val isNotificationAccessGranted: Boolean = false,
    val hasActiveSession: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String? = null,
    val artist: String? = null,
    val sourceAppName: String? = null,
    val sourcePackageName: String? = null,
    val albumArt: ImageBitmap? = null
)

data class WeatherUiState(
    val isLoading: Boolean = false,
    val temperatureCelsius: Int? = null,
    val conditionLabel: String? = null,
    val conditionType: WeatherConditionType = WeatherConditionType.UNKNOWN,
    val locationName: String? = null,
    val lastUpdatedMillis: Long? = null,
    val isOfflineOrError: Boolean = false,
    val needsLocationPermission: Boolean = false
)

sealed interface ActiveBottomSheet {
    data object ClockQuickMenu : ActiveBottomSheet
    data class PickAppForTile(val slotId: SmartTileSlotId, val slotTitle: String) : ActiveBottomSheet
    data class PickAppForDock(val slotId: DockSlotId, val slotTitle: String) : ActiveBottomSheet
    data object PickDefaultMusicApp : ActiveBottomSheet
    data class AppDrawerActions(val app: InstalledAppInfo) : ActiveBottomSheet
}

data class LauncherUiState(
    val currentDestination: LauncherDestination = LauncherDestination.HOME,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val installedApps: List<InstalledAppInfo> = emptyList(),
    val isLoadingApps: Boolean = true,
    val smartTiles: List<SmartTileUiModel> = emptyList(),
    val dockSlots: List<DockSlotUiModel> = emptyList(),
    val gpsTelemetry: GpsTelemetryState = GpsTelemetryState(),
    val mediaPlayback: MediaPlaybackState = MediaPlaybackState(),
    val weather: WeatherUiState = WeatherUiState(),
    val hasLocationPermission: Boolean = false,
    val drawerSearchQuery: String = "",
    val drawerOnlyFavorites: Boolean = false,
    val activeSheet: ActiveBottomSheet? = null
)
