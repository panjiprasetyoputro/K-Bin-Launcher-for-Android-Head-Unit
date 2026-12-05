package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DockSlotId
import com.example.model.DockSlotUiModel
import com.example.model.LauncherDestination

@Composable
fun KabinDriverRail(
    currentDestination: LauncherDestination,
    dockSlots: List<DockSlotUiModel>,
    onNavigate: (LauncherDestination) -> Unit,
    onDockSlotClick: (DockSlotId) -> Unit,
    onDockSlotLongClick: (DockSlotId) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    BoxWithConstraints(modifier = modifier.fillMaxHeight()) {
        val isCompactHeight = maxHeight < 460.dp
        val railWidth = if (isCompactHeight) 84.dp else 92.dp
        val slotSpacing = if (isCompactHeight) 6.dp else 10.dp
        val showNavLabels = !isCompactHeight
        val reservedChromeHeight = if (showNavLabels) 264.dp else 196.dp
        val slotSize = ((maxHeight - reservedChromeHeight - slotSpacing * 2) / 3f)
            .coerceIn(48.dp, 58.dp)

        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .width(railWidth),
            color = colorScheme.surfaceContainerLow,
            tonalElevation = 2.dp,
            shape = RoundedCornerShape(if (isCompactHeight) 22.dp else 28.dp),
            border = BorderStroke(1.dp, colorScheme.outlineVariant)
        ) {
            NavigationRail(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(vertical = if (isCompactHeight) 6.dp else 10.dp),
                containerColor = colorScheme.surfaceContainerLow,
                windowInsets = WindowInsets(0, 0, 0, 0)
            ) {
                val railItemColors = NavigationRailItemDefaults.colors(
                    selectedIconColor = colorScheme.onPrimaryContainer,
                    selectedTextColor = colorScheme.primary,
                    indicatorColor = colorScheme.primaryContainer,
                    unselectedIconColor = colorScheme.onSurfaceVariant,
                    unselectedTextColor = colorScheme.onSurfaceVariant
                )

                NavigationRailItem(
                    selected = currentDestination == LauncherDestination.HOME,
                    onClick = { onNavigate(LauncherDestination.HOME) },
                    icon = {
                        Icon(
                            imageVector = if (currentDestination == LauncherDestination.HOME) {
                                Icons.Rounded.Dashboard
                            } else {
                                Icons.Outlined.Dashboard
                            },
                            contentDescription = stringResource(R.string.nav_home)
                        )
                    },
                    label = if (showNavLabels) {
                        {
                            Text(
                                text = stringResource(R.string.nav_home),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    } else null,
                    alwaysShowLabel = showNavLabels,
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_home_button")
                )

                Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 6.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(slotSpacing, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    dockSlots.forEach { slot ->
                        DriverRailAppSlot(
                            slot = slot,
                            slotSize = slotSize,
                            onClick = { onDockSlotClick(slot.slotId) },
                            onLongClick = { onDockSlotLongClick(slot.slotId) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 4.dp else 8.dp))
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = colorScheme.outlineVariant
                )
                Spacer(modifier = Modifier.height(if (isCompactHeight) 2.dp else 6.dp))

                NavigationRailItem(
                    selected = currentDestination == LauncherDestination.APPS,
                    onClick = { onNavigate(LauncherDestination.APPS) },
                    icon = {
                        Icon(
                            imageVector = if (currentDestination == LauncherDestination.APPS) {
                                Icons.Rounded.Apps
                            } else {
                                Icons.Outlined.Apps
                            },
                            contentDescription = stringResource(R.string.nav_apps)
                        )
                    },
                    label = if (showNavLabels) {
                        {
                            Text(
                                text = stringResource(R.string.nav_apps),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    } else null,
                    alwaysShowLabel = showNavLabels,
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_apps_button")
                )

                NavigationRailItem(
                    selected = currentDestination == LauncherDestination.SETTINGS,
                    onClick = { onNavigate(LauncherDestination.SETTINGS) },
                    icon = {
                        Icon(
                            imageVector = if (currentDestination == LauncherDestination.SETTINGS) {
                                Icons.Rounded.Tune
                            } else {
                                Icons.Outlined.Tune
                            },
                            contentDescription = stringResource(R.string.nav_settings)
                        )
                    },
                    label = if (showNavLabels) {
                        {
                            Text(
                                text = stringResource(R.string.nav_settings),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    } else null,
                    alwaysShowLabel = showNavLabels,
                    colors = railItemColors,
                    modifier = Modifier.testTag("rail_settings_button")
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DriverRailAppSlot(
    slot: DockSlotUiModel,
    slotSize: Dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val app = slot.resolvedApp
    val isAssigned = app != null
    val labelText = app?.label ?: stringResource(R.string.dock_empty_slot)
    val iconSize = if (slotSize <= 50.dp) 30.dp else 36.dp

    Surface(
        modifier = Modifier
            .size(slotSize)
            .clip(RoundedCornerShape(16.dp))
            .alpha(if (isAssigned) 1f else 0.54f)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("dock_slot_${slot.slotId.index + 1}"),
        color = if (isAssigned) colorScheme.surfaceContainerHigh else colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAssigned) colorScheme.outlineVariant else colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(6.dp)
        ) {
            if (app?.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = labelText,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(9.dp))
                )
            } else {
                Icon(
                    imageVector = iconForCategory(slot.fallbackCategory),
                    contentDescription = labelText,
                    tint = if (isAssigned) colorScheme.primary else colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (slotSize <= 50.dp) 22.dp else 26.dp)
                )
            }
        }
    }
}

@Composable
fun KabinCompactBottomBar(
    currentDestination: LauncherDestination,
    onNavigate: (LauncherDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    NavigationBar(
        modifier = modifier.background(colorScheme.surfaceContainerLow),
        containerColor = colorScheme.surfaceContainerLow,
        tonalElevation = 3.dp
    ) {
        val barColors = NavigationBarItemDefaults.colors(
            selectedIconColor = colorScheme.onPrimaryContainer,
            selectedTextColor = colorScheme.primary,
            indicatorColor = colorScheme.primaryContainer,
            unselectedIconColor = colorScheme.onSurfaceVariant,
            unselectedTextColor = colorScheme.onSurfaceVariant
        )

        NavigationBarItem(
            selected = currentDestination == LauncherDestination.HOME,
            onClick = { onNavigate(LauncherDestination.HOME) },
            icon = {
                Icon(
                    imageVector = if (currentDestination == LauncherDestination.HOME) {
                        Icons.Rounded.Dashboard
                    } else {
                        Icons.Outlined.Dashboard
                    },
                    contentDescription = stringResource(R.string.nav_home)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_home),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = barColors,
            modifier = Modifier.testTag("bottom_home_button")
        )

        NavigationBarItem(
            selected = currentDestination == LauncherDestination.APPS,
            onClick = { onNavigate(LauncherDestination.APPS) },
            icon = {
                Icon(
                    imageVector = if (currentDestination == LauncherDestination.APPS) {
                        Icons.Rounded.Apps
                    } else {
                        Icons.Outlined.Apps
                    },
                    contentDescription = stringResource(R.string.nav_apps)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_apps),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = barColors,
            modifier = Modifier.testTag("bottom_apps_button")
        )

        NavigationBarItem(
            selected = currentDestination == LauncherDestination.SETTINGS,
            onClick = { onNavigate(LauncherDestination.SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (currentDestination == LauncherDestination.SETTINGS) {
                        Icons.Rounded.Tune
                    } else {
                        Icons.Outlined.Tune
                    },
                    contentDescription = stringResource(R.string.nav_settings)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_settings),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            colors = barColors,
            modifier = Modifier.testTag("bottom_settings_button")
        )
    }
}
