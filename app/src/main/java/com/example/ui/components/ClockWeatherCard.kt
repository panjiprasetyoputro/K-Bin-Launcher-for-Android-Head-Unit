package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.KabinThemeStyle
import com.example.model.WeatherUiState
import com.example.ui.theme.LocalKabinThemeStyle
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClockWeatherCard(
    use24HourClock: Boolean,
    weather: WeatherUiState,
    hasLocationPermission: Boolean,
    onClockLongClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onRequestLocation: () -> Unit,
    fillHeight: Boolean = false,
    compactHeight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val themeStyle = LocalKabinThemeStyle.current

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            val delayToNextSecond = 1000L - (nowMillis % 1000L)
            delay(delayToNextSecond.coerceIn(250L, 1000L))
        }
    }

    val indonesianLocale = remember { Locale("id", "ID") }
    val timeFormatter = remember(use24HourClock) {
        SimpleDateFormat(if (use24HourClock) "HH:mm" else "hh:mm", indonesianLocale)
    }
    val amPmFormatter = remember { SimpleDateFormat("a", Locale.ENGLISH) }
    val dateFormatter = remember { SimpleDateFormat("EEEE, d MMM yyyy", indonesianLocale) }

    val dateObj = remember(nowMillis / 1000L) { Date(nowMillis) }
    val formattedTime = timeFormatter.format(dateObj)
    val amPmLabel = if (use24HourClock) null else amPmFormatter.format(dateObj)
    val formattedDate = dateFormatter.format(dateObj).replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(indonesianLocale) else it.toString()
    }

    val haloColor = when (themeStyle) {
        KabinThemeStyle.OBSIDIAN_HALO -> colorScheme.primary.copy(alpha = 0.14f)
        KabinThemeStyle.INSTRUMENT_AMBER -> colorScheme.primary.copy(alpha = 0.12f)
        KabinThemeStyle.DRIVER_RAIL -> colorScheme.primary.copy(alpha = 0.08f)
        KabinThemeStyle.TONAL_CARDS -> colorScheme.primary.copy(alpha = 0.12f)
    }

    val cardRadius = if (compactHeight) 22.dp else 28.dp
    val clockFontSize = if (compactHeight) 44.sp else 60.sp
    val clockLineHeight = if (compactHeight) 46.sp else 62.sp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cardRadius))
            .combinedClickable(
                onClick = { /* Clock tap stays distraction-free while driving */ },
                onLongClick = onClockLongClick
            )
            .testTag("clock_weather_card"),
        color = colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(cardRadius),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        val innerFillMod = if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
        Box(
            modifier = innerFillMod
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(haloColor, Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.25f),
                            radius = size.maxDimension * 0.65f
                        ),
                        radius = size.maxDimension * 0.65f,
                        center = Offset(size.width * 0.18f, size.height * 0.25f)
                    )
                }
                .padding(
                    horizontal = if (compactHeight) 16.dp else 22.dp,
                    vertical = if (compactHeight) 12.dp else 18.dp
                )
        ) {
            Column(
                modifier = innerFillMod,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = clockFontSize,
                                    lineHeight = clockLineHeight
                                ),
                                color = colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (amPmLabel != null) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = amPmLabel,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colorScheme.primary,
                                    modifier = Modifier.padding(bottom = if (compactHeight) 6.dp else 10.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = formattedDate,
                            style = if (compactHeight) {
                                MaterialTheme.typography.bodyMedium
                            } else {
                                MaterialTheme.typography.titleMedium
                            },
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        onClick = onClockLongClick,
                        color = colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colorScheme.outlineVariant),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(if (compactHeight) 42.dp else 46.dp)
                            .testTag("clock_style_quick_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = stringResource(R.string.clock_long_press_hint),
                                tint = colorScheme.primary,
                                modifier = Modifier.size(if (compactHeight) 19.dp else 21.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (compactHeight) 8.dp else 14.dp))

                WeatherInlineStrip(
                    weather = weather,
                    hasLocationPermission = hasLocationPermission,
                    onWeatherClick = onWeatherClick,
                    onRequestLocation = onRequestLocation,
                    compactHeight = compactHeight
                )
            }
        }
    }
}

@Composable
private fun WeatherInlineStrip(
    weather: WeatherUiState,
    hasLocationPermission: Boolean,
    onWeatherClick: () -> Unit,
    onRequestLocation: () -> Unit,
    compactHeight: Boolean
) {
    val colorScheme = MaterialTheme.colorScheme
    val clickAction = if (!hasLocationPermission && weather.temperatureCelsius == null) {
        onRequestLocation
    } else {
        onWeatherClick
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = clickAction)
            .testTag("weather_strip"),
        color = colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compactHeight) 10.dp else 14.dp,
                    vertical = if (compactHeight) 7.dp else 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                when {
                    !hasLocationPermission && weather.temperatureCelsius == null -> {
                        Icon(
                            imageVector = Icons.Rounded.LocationOff,
                            contentDescription = stringResource(R.string.weather_need_location),
                            tint = colorScheme.tertiary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.weather_need_location),
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.gps_enable_location_cta),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }

                    weather.temperatureCelsius != null -> {
                        Icon(
                            imageVector = iconForWeatherCondition(weather.conditionType),
                            contentDescription = weather.conditionLabel,
                            tint = colorScheme.tertiary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${weather.temperatureCelsius}°",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontSize = 26.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = weather.conditionLabel ?: stringResource(R.string.weather_local_area),
                                style = MaterialTheme.typography.titleSmall,
                                color = colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = weather.locationName ?: stringResource(R.string.weather_local_area),
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    weather.isLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.weather_loading),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant
                        )
                    }

                    else -> {
                        Icon(
                            imageVector = iconForWeatherCondition(weather.conditionType),
                            contentDescription = stringResource(R.string.weather_offline),
                            tint = colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (weather.isOfflineOrError) {
                                stringResource(R.string.weather_offline)
                            } else {
                                stringResource(R.string.weather_loading)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            if (hasLocationPermission) {
                Spacer(modifier = Modifier.width(8.dp))
                if (weather.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.weather_tap_refresh),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
