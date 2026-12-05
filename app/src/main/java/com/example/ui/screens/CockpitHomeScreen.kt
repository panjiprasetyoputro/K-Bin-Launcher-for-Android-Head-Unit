package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.model.LauncherUiState
import com.example.model.SmartTileSlotId
import com.example.ui.components.ClockWeatherCard
import com.example.ui.components.NowPlayingCard
import com.example.ui.components.SmartTilesSection
import com.example.ui.components.SpeedometerCard

@Composable
fun CockpitHomeScreen(
    state: LauncherUiState,
    onClockLongClick: () -> Unit,
    onWeatherRefresh: () -> Unit,
    onRequestLocation: () -> Unit,
    onCycleSpeedMetric: () -> Unit,
    onResetTrip: () -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaPrevious: () -> Unit,
    onMediaNext: () -> Unit,
    onOpenMusicApp: () -> Unit,
    onConnectMediaAccess: () -> Unit,
    onTileClick: (SmartTileSlotId) -> Unit,
    onTileLongClick: (SmartTileSlotId) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        // Trigger tablet / headunit 2-column landscape cockpit on all landscape aspect ratios
        val isHeadUnitLandscape = maxWidth >= maxHeight || maxWidth >= 480.dp
        val isCompactHeight = maxHeight < 480.dp
        val outerPadding = if (isCompactHeight) 10.dp else 14.dp
        val gap = if (isCompactHeight) 10.dp else 14.dp

        if (isHeadUnitLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(outerPadding),
                horizontalArrangement = Arrangement.spacedBy(gap)
            ) {
                // Left column (42%): Hero Clock + Auto Weather on top, Digital GPS Speedometer below
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    ClockWeatherCard(
                        use24HourClock = state.preferences.use24HourClock,
                        weather = state.weather,
                        hasLocationPermission = state.hasLocationPermission,
                        onClockLongClick = onClockLongClick,
                        onWeatherClick = onWeatherRefresh,
                        onRequestLocation = onRequestLocation,
                        fillHeight = true,
                        compactHeight = isCompactHeight,
                        modifier = Modifier.weight(1.02f)
                    )

                    SpeedometerCard(
                        telemetry = state.gpsTelemetry,
                        speedUnit = state.preferences.speedUnit,
                        onRequestLocation = onRequestLocation,
                        onCycleMetric = onCycleSpeedMetric,
                        onResetTrip = onResetTrip,
                        fillHeight = true,
                        compactHeight = isCompactHeight,
                        modifier = Modifier.weight(0.98f)
                    )
                }

                // Right-center column (58%): Now Playing card on top + full-fit CleanDash Smart Tiles below
                Column(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(gap)
                ) {
                    NowPlayingCard(
                        media = state.mediaPlayback,
                        onPlayPause = onMediaPlayPause,
                        onPrevious = onMediaPrevious,
                        onNext = onMediaNext,
                        onOpenMusicApp = onOpenMusicApp,
                        onConnectMediaAccess = onConnectMediaAccess,
                        compactHeight = isCompactHeight
                    )

                    SmartTilesSection(
                        tiles = state.smartTiles,
                        onTileClick = onTileClick,
                        onTileLongClick = onTileLongClick,
                        fillHeight = true,
                        compactHeight = isCompactHeight,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            // Compact portrait fallback
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ClockWeatherCard(
                    use24HourClock = state.preferences.use24HourClock,
                    weather = state.weather,
                    hasLocationPermission = state.hasLocationPermission,
                    onClockLongClick = onClockLongClick,
                    onWeatherClick = onWeatherRefresh,
                    onRequestLocation = onRequestLocation
                )

                SpeedometerCard(
                    telemetry = state.gpsTelemetry,
                    speedUnit = state.preferences.speedUnit,
                    onRequestLocation = onRequestLocation,
                    onCycleMetric = onCycleSpeedMetric,
                    onResetTrip = onResetTrip
                )

                NowPlayingCard(
                    media = state.mediaPlayback,
                    onPlayPause = onMediaPlayPause,
                    onPrevious = onMediaPrevious,
                    onNext = onMediaNext,
                    onOpenMusicApp = onOpenMusicApp,
                    onConnectMediaAccess = onConnectMediaAccess
                )

                SmartTilesSection(
                    tiles = state.smartTiles,
                    onTileClick = onTileClick,
                    onTileLongClick = onTileLongClick
                )
            }
        }
    }
}
