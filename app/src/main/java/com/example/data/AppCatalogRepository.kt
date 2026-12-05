package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import com.example.model.DockSlotId
import com.example.model.DockSlotUiModel
import com.example.model.InstalledAppInfo
import com.example.model.LauncherPreferences
import com.example.model.SmartTileCategory
import com.example.model.SmartTileSlotId
import com.example.model.SmartTileUiModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppCatalogRepository(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager
    private val iconCache = mutableMapOf<String, ImageBitmap>()

    // Curated package candidates covering standard Android + Topway TS10S / TS18 / FYT head units
    private val autoCandidates: Map<SmartTileCategory, List<String>> = mapOf(
        SmartTileCategory.NAVIGATION to listOf(
            "com.google.android.apps.maps",
            "com.waze",
            "com.here.app.maps",
            "net.osmand.plus",
            "net.osmand",
            "com.sygic.aura"
        ),
        SmartTileCategory.MUSIC to listOf(
            "com.spotify.music",
            "com.google.android.apps.youtube.music",
            "com.maxmpz.audioplayer",
            "com.apple.android.music",
            "com.ts.music",
            "com.tw.music",
            "com.android.music"
        ),
        SmartTileCategory.RADIO to listOf(
            "com.ts.MainUI",
            "com.tw.radio",
            "com.ts.radio",
            "com.syu.radio",
            "com.navradio.free",
            "com.navradio.plus",
            "tunein.player"
        ),
        SmartTileCategory.BLUETOOTH to listOf(
            "com.ts.bt",
            "com.tw.bt",
            "com.syu.bt",
            "com.google.android.dialer",
            "com.android.dialer",
            "com.android.contacts"
        ),
        SmartTileCategory.CARLINK to listOf(
            "com.zjinnova.zlink",
            "com.carlink.tlink",
            "com.suding.speedplay",
            "com.ts.carplay",
            "com.google.android.projection.gearhead",
            "gb.xxy.hr"
        ),
        SmartTileCategory.DSP to listOf(
            "com.ts.dsp",
            "com.tw.dsp",
            "com.syu.eq",
            "com.ts.eq",
            "com.pittvandewitt.wavelet",
            "com.android.musicfx"
        ),
        SmartTileCategory.CAR_SETTINGS to listOf(
            "com.ts.carinfo",
            "com.tw.carsettings",
            "com.ts.settings",
            "com.android.settings"
        )
    )

    private val keywordFallbacks: Map<SmartTileCategory, List<String>> = mapOf(
        SmartTileCategory.NAVIGATION to listOf("maps", "waze", "navi", "gps"),
        SmartTileCategory.MUSIC to listOf("spotify", "music", "musik", "audio", "player", "youtube music"),
        SmartTileCategory.RADIO to listOf("radio", "fm", "tuner"),
        SmartTileCategory.BLUETOOTH to listOf("bluetooth", "bt", "phone", "telepon", "dialer"),
        SmartTileCategory.CARLINK to listOf("zlink", "tlink", "carlink", "carplay", "android auto", "autokit"),
        SmartTileCategory.DSP to listOf("dsp", "equalizer", "eq", "sound", "audiofx"),
        SmartTileCategory.CAR_SETTINGS to listOf("car setting", "vehicle", "setelan", "settings")
    )

    suspend fun loadLaunchableApps(favorites: Set<String>): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.queryIntentActivities(
                    mainIntent,
                    PackageManager.ResolveInfoFlags.of(0L)
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.queryIntentActivities(mainIntent, 0)
            }

            val ownPackage = context.packageName
            val seenPackages = HashSet<String>()
            val apps = mutableListOf<InstalledAppInfo>()

            for (info in resolved) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == ownPackage || !seenPackages.add(pkg)) continue
                val label = info.loadLabel(packageManager)?.toString()?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: pkg
                val icon = iconCache[pkg] ?: runCatching {
                    info.loadIcon(packageManager)?.toBoundedImageBitmap(96)
                }.getOrNull()?.also { iconCache[pkg] = it }

                apps.add(
                    InstalledAppInfo(
                        packageName = pkg,
                        label = label,
                        icon = icon,
                        isFavorite = favorites.contains(pkg)
                    )
                )
            }

            apps.sortedBy { it.label.lowercase() }
        }

    fun resolveSmartTiles(
        installedApps: List<InstalledAppInfo>,
        prefs: LauncherPreferences
    ): List<SmartTileUiModel> {
        val byPackage = installedApps.associateBy { it.packageName }
        return SmartTileSlotId.entries.map { slot ->
            val customPkg = prefs.tileOverrides[slot]
            val resolvedApp = if (!customPkg.isNullOrBlank()) {
                byPackage[customPkg]
            } else {
                autoDetectApp(slot.category, installedApps, byPackage)
            }
            SmartTileUiModel(
                slotId = slot,
                defaultLabel = defaultLabelForSlot(slot),
                resolvedApp = resolvedApp,
                isCustomAssigned = !customPkg.isNullOrBlank()
            )
        }
    }

    fun resolveDockSlots(
        installedApps: List<InstalledAppInfo>,
        prefs: LauncherPreferences
    ): List<DockSlotUiModel> {
        val byPackage = installedApps.associateBy { it.packageName }
        val defaults = listOf(
            DockSlotId.SLOT_1 to SmartTileCategory.NAVIGATION,
            DockSlotId.SLOT_2 to SmartTileCategory.MUSIC,
            DockSlotId.SLOT_3 to SmartTileCategory.BLUETOOTH
        )
        return defaults.map { (slotId, fallbackCategory) ->
            val customPkg = prefs.dockOverrides[slotId]
            val resolvedApp = if (!customPkg.isNullOrBlank()) {
                byPackage[customPkg]
            } else {
                autoDetectApp(fallbackCategory, installedApps, byPackage)
            }
            DockSlotUiModel(
                slotId = slotId,
                fallbackCategory = fallbackCategory,
                resolvedApp = resolvedApp,
                isCustomAssigned = !customPkg.isNullOrBlank()
            )
        }
    }

    fun resolveDefaultMusicPackage(
        installedApps: List<InstalledAppInfo>,
        preferredPackage: String?
    ): String? {
        val byPackage = installedApps.associateBy { it.packageName }
        if (!preferredPackage.isNullOrBlank() && byPackage.containsKey(preferredPackage)) {
            return preferredPackage
        }
        return autoDetectApp(SmartTileCategory.MUSIC, installedApps, byPackage)?.packageName
    }

    private fun autoDetectApp(
        category: SmartTileCategory,
        installedApps: List<InstalledAppInfo>,
        byPackage: Map<String, InstalledAppInfo>
    ): InstalledAppInfo? {
        val candidates = autoCandidates[category].orEmpty()
        for (pkg in candidates) {
            val match = byPackage[pkg]
            if (match != null) return match
        }
        val keywords = keywordFallbacks[category].orEmpty()
        return installedApps.firstOrNull { app ->
            val lowerLabel = app.label.lowercase()
            val lowerPkg = app.packageName.lowercase()
            keywords.any { kw -> lowerLabel.contains(kw) || lowerPkg.contains(kw) }
        }
    }

    fun defaultLabelForSlot(slot: SmartTileSlotId): String = when (slot) {
        SmartTileSlotId.NAV_HERO -> context.getString(R.string.tile_nav_default)
        SmartTileSlotId.MUSIC -> context.getString(R.string.tile_music_default)
        SmartTileSlotId.RADIO -> context.getString(R.string.tile_radio_default)
        SmartTileSlotId.BLUETOOTH -> context.getString(R.string.tile_bluetooth_default)
        SmartTileSlotId.CARLINK -> context.getString(R.string.tile_carlink_default)
        SmartTileSlotId.DSP -> context.getString(R.string.tile_dsp_default)
        SmartTileSlotId.CAR_SETTINGS -> context.getString(R.string.tile_car_settings_default)
    }

    fun launchApp(packageName: String): Boolean {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openHomeLauncherSettings() {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!launched) {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    private fun Drawable.toBoundedImageBitmap(maxSizePx: Int): ImageBitmap {
        if (this is BitmapDrawable && bitmap != null && !bitmap.isRecycled) {
            val scaled = if (bitmap.width > maxSizePx || bitmap.height > maxSizePx) {
                Bitmap.createScaledBitmap(bitmap, maxSizePx, maxSizePx, true)
            } else {
                bitmap
            }
            return scaled.asImageBitmap()
        }
        val width = intrinsicWidth.coerceIn(48, maxSizePx)
        val height = intrinsicHeight.coerceIn(48, maxSizePx)
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bmp.asImageBitmap()
    }
}
