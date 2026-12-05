package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DisplayScaleMode
import com.example.model.DockPosition
import com.example.model.KabinThemeStyle
import com.example.model.LauncherUiState
import com.example.model.SpeedUnit
import com.example.ui.components.styleDescription
import com.example.ui.components.styleDisplayName
import com.example.ui.theme.colorSchemeForStyle

@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onOpenHomeSettings: () -> Unit,
    onSelectThemeStyle: (KabinThemeStyle) -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onSelectDockPosition: (DockPosition) -> Unit,
    onToggle24HourClock: (Boolean) -> Unit,
    onSelectSpeedUnit: (SpeedUnit) -> Unit,
    onSelectDisplayScaleMode: (DisplayScaleMode) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onRequestLocation: () -> Unit,
    onOpenMediaAccessSettings: () -> Unit,
    onPickDefaultMusicApp: () -> Unit,
    onResetAllTiles: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    val colorScheme = MaterialTheme.colorScheme
    val prefs = state.preferences
    val defaultMusicLabel = prefs.defaultMusicPackage?.let { pkg ->
        state.installedApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
    } ?: stringResource(R.string.settings_music_app_auto)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
            }

            SettingsGroupCard(title = stringResource(R.string.settings_launcher_section)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.settings_set_default_home),
                                style = MaterialTheme.typography.titleMedium,
                                color = colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.settings_set_default_home_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onOpenHomeSettings,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_set_home_button")
                    ) {
                        Text(stringResource(R.string.settings_open_home_btn))
                    }
                }
            }

            SettingsGroupCard(title = stringResource(R.string.settings_theme_section)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KabinThemeStyle.entries.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { style ->
                                val preview = colorSchemeForStyle(style)
                                val selected = prefs.themeStyle == style && !prefs.useDynamicColor
                                Surface(
                                    onClick = {
                                        onToggleDynamicColor(false)
                                        onSelectThemeStyle(style)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_theme_${style.storageKey}"),
                                    color = if (selected) colorScheme.primaryContainer else colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) colorScheme.primary else colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(preview.primary)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = styleDisplayName(style),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = styleDescription(style),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (selected) {
                                                    colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                                } else {
                                                    colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(color = colorScheme.outlineVariant)
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_dynamic_color),
                            subtitle = stringResource(R.string.settings_dynamic_color_desc),
                            checked = prefs.useDynamicColor,
                            onCheckedChange = onToggleDynamicColor,
                            testTag = "settings_dynamic_color_switch"
                        )
                    }
                }
            }

            SettingsGroupCard(title = stringResource(R.string.settings_layout_section)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsSegmentedRow(
                        label = stringResource(R.string.settings_dock_position),
                        option1 = stringResource(R.string.settings_dock_right),
                        option2 = stringResource(R.string.settings_dock_left),
                        selectedIndex = if (prefs.dockPosition == DockPosition.RIGHT_RHD) 0 else 1,
                        onSelectIndex = { idx ->
                            onSelectDockPosition(
                                if (idx == 0) DockPosition.RIGHT_RHD else DockPosition.LEFT_LHD
                            )
                        },
                        testTagPrefix = "settings_dock"
                    )

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    SettingsSegmentedRow(
                        label = stringResource(R.string.settings_clock_format),
                        option1 = stringResource(R.string.settings_clock_24h),
                        option2 = stringResource(R.string.settings_clock_12h),
                        selectedIndex = if (prefs.use24HourClock) 0 else 1,
                        onSelectIndex = { idx -> onToggle24HourClock(idx == 0) },
                        testTagPrefix = "settings_clock"
                    )

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    SettingsSegmentedRow(
                        label = stringResource(R.string.settings_speed_unit),
                        option1 = stringResource(R.string.speed_unit_kmh),
                        option2 = stringResource(R.string.speed_unit_mph),
                        selectedIndex = if (prefs.speedUnit == SpeedUnit.KMH) 0 else 1,
                        onSelectIndex = { idx ->
                            onSelectSpeedUnit(if (idx == 0) SpeedUnit.KMH else SpeedUnit.MPH)
                        },
                        testTagPrefix = "settings_speed"
                    )

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.settings_display_scale),
                            style = MaterialTheme.typography.titleMedium,
                            color = colorScheme.onSurface
                        )
                        val scaleOptions = listOf(
                            DisplayScaleMode.AUTO_HEADUNIT to stringResource(R.string.settings_scale_auto),
                            DisplayScaleMode.TABLET_COMPACT to stringResource(R.string.settings_scale_compact),
                            DisplayScaleMode.STANDARD to stringResource(R.string.settings_scale_standard),
                            DisplayScaleMode.LARGE to stringResource(R.string.settings_scale_large)
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            scaleOptions.forEachIndexed { idx, (mode, label) ->
                                SegmentedButton(
                                    selected = prefs.displayScaleMode == mode,
                                    onClick = { onSelectDisplayScaleMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = idx,
                                        count = scaleOptions.size
                                    ),
                                    modifier = Modifier.testTag("settings_scale_${mode.storageKey}")
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_keep_screen_on),
                        subtitle = stringResource(R.string.settings_keep_screen_on_desc),
                        checked = prefs.keepScreenOn,
                        onCheckedChange = onToggleKeepScreenOn,
                        testTag = "settings_keep_screen_on_switch"
                    )
                }
            }

            SettingsGroupCard(title = stringResource(R.string.settings_permissions_section)) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.LocationOn,
                        title = stringResource(R.string.settings_location_title),
                        subtitle = stringResource(
                            if (state.hasLocationPermission) R.string.settings_location_granted
                            else R.string.settings_location_denied
                        ),
                        isGranted = state.hasLocationPermission,
                        actionLabel = if (state.hasLocationPermission) {
                            stringResource(R.string.settings_granted_badge)
                        } else {
                            stringResource(R.string.settings_enable_btn)
                        },
                        onAction = onRequestLocation,
                        testTag = "settings_location_action"
                    )

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    SettingsActionRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = stringResource(R.string.settings_media_access_title),
                        subtitle = stringResource(
                            if (state.mediaPlayback.isNotificationAccessGranted) {
                                R.string.settings_media_access_granted
                            } else {
                                R.string.settings_media_access_denied
                            }
                        ),
                        isGranted = state.mediaPlayback.isNotificationAccessGranted,
                        actionLabel = if (state.mediaPlayback.isNotificationAccessGranted) {
                            stringResource(R.string.settings_granted_badge)
                        } else {
                            stringResource(R.string.settings_enable_btn)
                        },
                        onAction = onOpenMediaAccessSettings,
                        testTag = "settings_media_access_action"
                    )

                    HorizontalDivider(color = colorScheme.outlineVariant)

                    SettingsActionRow(
                        icon = Icons.Rounded.MusicNote,
                        title = stringResource(R.string.settings_music_app_title),
                        subtitle = defaultMusicLabel,
                        isGranted = false,
                        actionLabel = stringResource(R.string.settings_change_btn),
                        onAction = onPickDefaultMusicApp,
                        testTag = "settings_default_music_button"
                    )
                }
            }

            SettingsGroupCard(title = stringResource(R.string.settings_reset_section)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_reset_tiles_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    )

                    OutlinedButton(
                        onClick = onResetAllTiles,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_reset_all_tiles_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.gps_reset_trip))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingsSegmentedRow(
    label: String,
    option1: String,
    option2: String,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    testTagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )

        SingleChoiceSegmentedButtonRow {
            SegmentedButton(
                selected = selectedIndex == 0,
                onClick = { onSelectIndex(0) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("${testTagPrefix}_opt_0")
            ) {
                Text(option1, maxLines = 1)
            }
            SegmentedButton(
                selected = selectedIndex == 1,
                onClick = { onSelectIndex(1) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("${testTagPrefix}_opt_1")
            ) {
                Text(option2, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isGranted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    testTag: String
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isGranted) colorScheme.primary else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }

        if (isGranted) {
            Surface(
                onClick = onAction,
                color = colorScheme.primaryContainer,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .testTag(testTag)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colorScheme.onPrimaryContainer
                    )
                }
            }
        } else {
            FilledTonalButton(
                onClick = onAction,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(actionLabel)
            }
        }
    }
}
