package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Launch
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.ActiveBottomSheet
import com.example.model.DockPosition
import com.example.model.DockSlotId
import com.example.model.InstalledAppInfo
import com.example.model.KabinThemeStyle
import com.example.model.LauncherUiState
import com.example.model.SmartTileSlotId
import com.example.ui.theme.colorSchemeForStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KabinBottomSheetHost(
    state: LauncherUiState,
    onDismiss: () -> Unit,
    onSelectThemeStyle: (KabinThemeStyle) -> Unit,
    onSelectDockPosition: (DockPosition) -> Unit,
    onResetAllTiles: () -> Unit,
    onAssignTileApp: (SmartTileSlotId, InstalledAppInfo?) -> Unit,
    onAssignDockApp: (DockSlotId, InstalledAppInfo?) -> Unit,
    onAssignDefaultMusicApp: (InstalledAppInfo?) -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit,
    onToggleFavorite: (InstalledAppInfo) -> Unit,
    onOpenAppInfo: (String) -> Unit
) {
    val activeSheet = state.activeSheet ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 640.dp,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        when (activeSheet) {
            is ActiveBottomSheet.ClockQuickMenu -> {
                ClockQuickMenuSheetContent(
                    selectedStyle = state.preferences.themeStyle,
                    dockPosition = state.preferences.dockPosition,
                    onSelectStyle = onSelectThemeStyle,
                    onSelectDockPosition = onSelectDockPosition,
                    onResetAllTiles = onResetAllTiles,
                    onClose = onDismiss
                )
            }

            is ActiveBottomSheet.PickAppForTile -> {
                AppPickerSheetContent(
                    title = stringResource(R.string.sheet_pick_app_title, activeSheet.slotTitle),
                    apps = state.installedApps,
                    onPickApp = { app -> onAssignTileApp(activeSheet.slotId, app) },
                    onResetAuto = { onAssignTileApp(activeSheet.slotId, null) }
                )
            }

            is ActiveBottomSheet.PickAppForDock -> {
                AppPickerSheetContent(
                    title = stringResource(R.string.sheet_pick_app_title, activeSheet.slotTitle),
                    apps = state.installedApps,
                    onPickApp = { app -> onAssignDockApp(activeSheet.slotId, app) },
                    onResetAuto = { onAssignDockApp(activeSheet.slotId, null) }
                )
            }

            is ActiveBottomSheet.PickDefaultMusicApp -> {
                AppPickerSheetContent(
                    title = stringResource(R.string.settings_music_app_title),
                    apps = state.installedApps,
                    onPickApp = { app -> onAssignDefaultMusicApp(app) },
                    onResetAuto = { onAssignDefaultMusicApp(null) }
                )
            }

            is ActiveBottomSheet.AppDrawerActions -> {
                AppDrawerActionsSheetContent(
                    app = activeSheet.app,
                    smartTiles = state.smartTiles.map { it.slotId to it.defaultLabel },
                    onLaunch = {
                        onDismiss()
                        onLaunchApp(activeSheet.app)
                    },
                    onToggleFavorite = {
                        onToggleFavorite(activeSheet.app)
                        onDismiss()
                    },
                    onAssignToTile = { slotId -> onAssignTileApp(slotId, activeSheet.app) },
                    onAssignToDock = { slotId -> onAssignDockApp(slotId, activeSheet.app) },
                    onOpenAppInfo = {
                        onDismiss()
                        onOpenAppInfo(activeSheet.app.packageName)
                    }
                )
            }
        }
    }
}

@Composable
private fun ClockQuickMenuSheetContent(
    selectedStyle: KabinThemeStyle,
    dockPosition: DockPosition,
    onSelectStyle: (KabinThemeStyle) -> Unit,
    onSelectDockPosition: (DockPosition) -> Unit,
    onResetAllTiles: () -> Unit,
    onClose: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column {
            Text(
                text = stringResource(R.string.sheet_clock_title),
                style = MaterialTheme.typography.headlineSmall,
                color = colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.sheet_clock_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KabinThemeStyle.entries.forEach { style ->
                val previewScheme = colorSchemeForStyle(style)
                val isSelected = style == selectedStyle
                Surface(
                    onClick = { onSelectStyle(style) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_theme_${style.storageKey}"),
                    color = if (isSelected) colorScheme.primaryContainer else colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) colorScheme.primary else colorScheme.outlineVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(previewScheme.primary)
                        )
                        Text(
                            text = styleDisplayName(style),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.settings_dock_position),
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            )

            SingleChoiceSegmentedButtonRow {
                SegmentedButton(
                    selected = dockPosition == DockPosition.RIGHT_RHD,
                    onClick = { onSelectDockPosition(DockPosition.RIGHT_RHD) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text(stringResource(R.string.settings_dock_right))
                }
                SegmentedButton(
                    selected = dockPosition == DockPosition.LEFT_LHD,
                    onClick = { onSelectDockPosition(DockPosition.LEFT_LHD) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text(stringResource(R.string.settings_dock_left))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onResetAllTiles,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("quick_reset_all_tiles_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.sheet_reset_all_tiles),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            FilledTonalButton(
                onClick = onClose,
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.sheet_close))
            }
        }
    }
}

@Composable
private fun AppPickerSheetContent(
    title: String,
    apps: List<InstalledAppInfo>,
    onPickApp: (InstalledAppInfo) -> Unit,
    onResetAuto: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    var search by remember { mutableStateOf("") }
    val filtered = remember(apps, search) {
        if (search.isBlank()) apps
        else apps.filter {
            it.label.contains(search, ignoreCase = true) ||
                it.packageName.contains(search, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = colorScheme.onSurface
        )

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(stringResource(R.string.drawer_search_placeholder)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (search.isNotEmpty()) {
                    IconButton(onClick = { search = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = null)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("picker_search_input")
        )

        OutlinedButton(
            onClick = onResetAuto,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("picker_reset_auto_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.sheet_reset_auto))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 140.dp, max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                ListItem(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onPickApp(app) },
                    colors = ListItemDefaults.colors(containerColor = colorScheme.surfaceContainer),
                    leadingContent = {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = app.label,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = app.label,
                                    tint = colorScheme.primary
                                )
                            }
                        }
                    },
                    headlineContent = {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    supportingContent = {
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppDrawerActionsSheetContent(
    app: InstalledAppInfo,
    smartTiles: List<Pair<SmartTileSlotId, String>>,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAssignToTile: (SmartTileSlotId) -> Unit,
    onAssignToDock: (DockSlotId) -> Unit,
    onOpenAppInfo: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                if (app.icon != null) {
                    Image(
                        bitmap = app.icon,
                        contentDescription = app.label,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Icon(Icons.Rounded.Apps, contentDescription = app.label, tint = colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onLaunch,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Rounded.Launch, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.drawer_action_launch))
            }

            OutlinedButton(
                onClick = onToggleFavorite,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = if (app.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(
                        if (app.isFavorite) R.string.drawer_action_unpin_favorite
                        else R.string.drawer_action_pin_favorite
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        HorizontalDivider(color = colorScheme.outlineVariant)

        Text(
            text = stringResource(R.string.drawer_action_assign_tile),
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            smartTiles.forEach { (slotId, label) ->
                AssistChip(
                    onClick = { onAssignToTile(slotId) },
                    label = { Text(label) }
                )
            }
        }

        Text(
            text = stringResource(R.string.drawer_action_assign_dock),
            style = MaterialTheme.typography.labelLarge,
            color = colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DockSlotId.entries.forEach { slotId ->
                AssistChip(
                    onClick = { onAssignToDock(slotId) },
                    label = { Text("Dock ${slotId.index + 1}") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        OutlinedButton(
            onClick = onOpenAppInfo,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.drawer_action_app_info))
        }
    }
}

@Composable
fun styleDisplayName(style: KabinThemeStyle): String = when (style) {
    KabinThemeStyle.OBSIDIAN_HALO -> stringResource(R.string.style_obsidian_halo)
    KabinThemeStyle.INSTRUMENT_AMBER -> stringResource(R.string.style_instrument_amber)
    KabinThemeStyle.DRIVER_RAIL -> stringResource(R.string.style_driver_rail)
    KabinThemeStyle.TONAL_CARDS -> stringResource(R.string.style_tonal_cards)
}

@Composable
fun styleDescription(style: KabinThemeStyle): String = when (style) {
    KabinThemeStyle.OBSIDIAN_HALO -> stringResource(R.string.style_obsidian_halo_desc)
    KabinThemeStyle.INSTRUMENT_AMBER -> stringResource(R.string.style_instrument_amber_desc)
    KabinThemeStyle.DRIVER_RAIL -> stringResource(R.string.style_driver_rail_desc)
    KabinThemeStyle.TONAL_CARDS -> stringResource(R.string.style_tonal_cards_desc)
}
