package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DisplayScaleMode
import com.example.model.DockPosition
import com.example.model.DockSlotId
import com.example.model.KabinThemeStyle
import com.example.model.LauncherPreferences
import com.example.model.SmartTileSlotId
import com.example.model.SpeedUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.kabinDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "kabin_launcher_prefs"
)

data class CachedWeatherSnapshot(
    val temperatureCelsius: Int,
    val weatherCode: Int,
    val locationName: String?,
    val updatedAtMillis: Long
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val DOCK_POSITION = stringPreferencesKey("dock_position")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val SPEED_UNIT = stringPreferencesKey("speed_unit")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val DISPLAY_SCALE_MODE = stringPreferencesKey("display_scale_mode")
        val FAVORITE_PACKAGES = stringSetPreferencesKey("favorite_packages")
        val DEFAULT_MUSIC_PACKAGE = stringPreferencesKey("default_music_package")

        // Weather cache keys
        val WEATHER_TEMP = intPreferencesKey("weather_temp_c")
        val WEATHER_CODE = intPreferencesKey("weather_wmo_code")
        val WEATHER_LOCATION = stringPreferencesKey("weather_location_name")
        val WEATHER_UPDATED_AT = longPreferencesKey("weather_updated_at")

        fun tileOverrideKey(slotId: SmartTileSlotId) = stringPreferencesKey("override_${slotId.key}")
        fun dockOverrideKey(slotId: DockSlotId) = stringPreferencesKey("override_${slotId.key}")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.kabinDataStore.data.map { prefs ->
        val tileOverrides = buildMap {
            SmartTileSlotId.entries.forEach { slot ->
                val pkg = prefs[Keys.tileOverrideKey(slot)]
                if (!pkg.isNullOrBlank()) {
                    put(slot, pkg)
                }
            }
        }
        val dockOverrides = buildMap {
            DockSlotId.entries.forEach { slot ->
                val pkg = prefs[Keys.dockOverrideKey(slot)]
                if (!pkg.isNullOrBlank()) {
                    put(slot, pkg)
                }
            }
        }
        LauncherPreferences(
            themeStyle = KabinThemeStyle.fromKey(prefs[Keys.THEME_STYLE]),
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            dockPosition = DockPosition.fromKey(prefs[Keys.DOCK_POSITION]),
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: true,
            speedUnit = SpeedUnit.fromKey(prefs[Keys.SPEED_UNIT]),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            displayScaleMode = DisplayScaleMode.fromKey(prefs[Keys.DISPLAY_SCALE_MODE]),
            tileOverrides = tileOverrides,
            dockOverrides = dockOverrides,
            favoritePackages = prefs[Keys.FAVORITE_PACKAGES] ?: emptySet(),
            defaultMusicPackage = prefs[Keys.DEFAULT_MUSIC_PACKAGE]?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun setThemeStyle(style: KabinThemeStyle) {
        context.kabinDataStore.edit { it[Keys.THEME_STYLE] = style.storageKey }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.kabinDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setDockPosition(position: DockPosition) {
        context.kabinDataStore.edit { it[Keys.DOCK_POSITION] = position.storageKey }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.kabinDataStore.edit { it[Keys.USE_24H_CLOCK] = use24h }
    }

    suspend fun setSpeedUnit(unit: SpeedUnit) {
        context.kabinDataStore.edit { it[Keys.SPEED_UNIT] = unit.storageKey }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.kabinDataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setDisplayScaleMode(mode: DisplayScaleMode) {
        context.kabinDataStore.edit { it[Keys.DISPLAY_SCALE_MODE] = mode.storageKey }
    }

    suspend fun assignTileOverride(slotId: SmartTileSlotId, packageName: String?) {
        context.kabinDataStore.edit { prefs ->
            val key = Keys.tileOverrideKey(slotId)
            if (packageName.isNullOrBlank()) {
                prefs.remove(key)
            } else {
                prefs[key] = packageName
            }
        }
    }

    suspend fun assignDockOverride(slotId: DockSlotId, packageName: String?) {
        context.kabinDataStore.edit { prefs ->
            val key = Keys.dockOverrideKey(slotId)
            if (packageName.isNullOrBlank()) {
                prefs.remove(key)
            } else {
                prefs[key] = packageName
            }
        }
    }

    suspend fun resetAllTilesAndDock() {
        context.kabinDataStore.edit { prefs ->
            SmartTileSlotId.entries.forEach { prefs.remove(Keys.tileOverrideKey(it)) }
            DockSlotId.entries.forEach { prefs.remove(Keys.dockOverrideKey(it)) }
        }
    }

    suspend fun toggleFavorite(packageName: String): Boolean {
        var added = false
        context.kabinDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_PACKAGES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(packageName)) {
                current.remove(packageName)
                added = false
            } else {
                current.add(packageName)
                added = true
            }
            prefs[Keys.FAVORITE_PACKAGES] = current
        }
        return added
    }

    suspend fun setDefaultMusicPackage(packageName: String?) {
        context.kabinDataStore.edit { prefs ->
            if (packageName.isNullOrBlank()) {
                prefs.remove(Keys.DEFAULT_MUSIC_PACKAGE)
            } else {
                prefs[Keys.DEFAULT_MUSIC_PACKAGE] = packageName
            }
        }
    }

    suspend fun saveWeatherCache(snapshot: CachedWeatherSnapshot) {
        context.kabinDataStore.edit { prefs ->
            prefs[Keys.WEATHER_TEMP] = snapshot.temperatureCelsius
            prefs[Keys.WEATHER_CODE] = snapshot.weatherCode
            if (!snapshot.locationName.isNullOrBlank()) {
                prefs[Keys.WEATHER_LOCATION] = snapshot.locationName
            }
            prefs[Keys.WEATHER_UPDATED_AT] = snapshot.updatedAtMillis
        }
    }

    suspend fun readWeatherCache(): CachedWeatherSnapshot? {
        val prefs = context.kabinDataStore.data.first()
        val temp = prefs[Keys.WEATHER_TEMP] ?: return null
        val code = prefs[Keys.WEATHER_CODE] ?: return null
        val updated = prefs[Keys.WEATHER_UPDATED_AT] ?: return null
        return CachedWeatherSnapshot(
            temperatureCelsius = temp,
            weatherCode = code,
            locationName = prefs[Keys.WEATHER_LOCATION],
            updatedAtMillis = updated
        )
    }
}
