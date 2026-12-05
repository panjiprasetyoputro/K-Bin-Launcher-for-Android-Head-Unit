package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsNotFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GpsLockStatus
import com.example.model.GpsTelemetryState
import com.example.model.SecondarySpeedMetric
import com.example.model.SpeedUnit
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SpeedometerCard(
    telemetry: GpsTelemetryState,
    speedUnit: SpeedUnit,
    onRequestLocation: () -> Unit,
    onCycleMetric: () -> Unit,
    onResetTrip: () -> Unit,
    fillHeight: Boolean = false,
    compactHeight: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val conversionFactor = if (speedUnit == SpeedUnit.KMH) 1f else 0.621371f
    val displaySpeed = (telemetry.speedKmh * conversionFactor).roundToInt()
    val maxSpeedDisplay = (telemetry.maxSpeedKmh * conversionFactor).roundToInt()
    val unitLabel = if (speedUnit == SpeedUnit.KMH) {
        stringResource(R.string.speed_unit_kmh)
    } else {
        stringResource(R.string.speed_unit_mph)
    }
    val distanceUnit = if (speedUnit == SpeedUnit.KMH) "km" else "mi"
    val tripDisplay = if (speedUnit == SpeedUnit.KMH) {
        telemetry.tripDistanceMeters / 1000f
    } else {
        telemetry.tripDistanceMeters / 1609.344f
    }

    val maxGaugeReference = if (speedUnit == SpeedUnit.KMH) 160f else 100f
    val animatedFraction by animateFloatAsState(
        targetValue = (displaySpeed / maxGaugeReference).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 280f),
        label = "speed_gauge_progress"
    )

    val (gpsIcon, gpsLabel, gpsTint) = when (telemetry.lockStatus) {
        GpsLockStatus.ACTIVE -> Triple(
            Icons.Rounded.GpsFixed,
            stringResource(R.string.gps_status_active),
            colorScheme.primary
        )
        GpsLockStatus.SEARCHING -> Triple(
            Icons.Rounded.GpsNotFixed,
            stringResource(R.string.gps_status_searching),
            colorScheme.tertiary
        )
        GpsLockStatus.GPS_DISABLED -> Triple(
            Icons.Rounded.GpsOff,
            stringResource(R.string.gps_status_disabled),
            colorScheme.error
        )
        GpsLockStatus.NO_PERMISSION -> Triple(
            Icons.Rounded.GpsOff,
            stringResource(R.string.gps_status_no_permission),
            colorScheme.tertiary
        )
    }

    val cardRadius = if (compactHeight) 22.dp else 28.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cardRadius))
            .clickable {
                if (telemetry.lockStatus == GpsLockStatus.NO_PERMISSION) {
                    onRequestLocation()
                } else {
                    onCycleMetric()
                }
            }
            .testTag("speedometer_card"),
        color = colorScheme.surfaceContainer,
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(cardRadius),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = (if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
                .padding(
                    horizontal = if (compactHeight) 16.dp else 22.dp,
                    vertical = if (compactHeight) 10.dp else 16.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        if (telemetry.lockStatus == GpsLockStatus.NO_PERMISSION) {
                            onRequestLocation()
                        } else {
                            onCycleMetric()
                        }
                    },
                    color = colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colorScheme.outlineVariant),
                    modifier = Modifier.testTag("gps_status_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = gpsIcon,
                            contentDescription = gpsLabel,
                            tint = gpsTint,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = gpsLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "Kompas",
                            tint = colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = telemetry.compassLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 2.dp else 6.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = displaySpeed.toString(),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (compactHeight) 48.sp else 64.sp,
                        lineHeight = if (compactHeight) 50.sp else 66.sp
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = unitLabel,
                    style = if (compactHeight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.titleLarge,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = if (compactHeight) 7.dp else 11.dp)
                )
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 6.dp else 10.dp))

            val trackColor = colorScheme.surfaceContainerHighest
            val fillColor = colorScheme.primary
            val highSpeedColor = colorScheme.tertiary
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compactHeight) 6.dp else 8.dp)
            ) {
                val segmentCount = 20
                val gap = 4.dp.toPx()
                val segWidth = (size.width - gap * (segmentCount - 1)) / segmentCount
                val activeSegments = (animatedFraction * segmentCount).roundToInt()
                for (i in 0 until segmentCount) {
                    val left = i * (segWidth + gap)
                    val color = when {
                        i >= activeSegments -> trackColor
                        i >= (segmentCount * 0.72f) -> highSpeedColor
                        else -> fillColor
                    }
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(left, 0f),
                        size = Size(segWidth, size.height),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (compactHeight) 4.dp else 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val metricLabel = if (telemetry.secondaryMetric == SecondarySpeedMetric.MAX_SPEED) {
                    "${stringResource(R.string.gps_metric_max)}: $maxSpeedDisplay $unitLabel"
                } else {
                    val formattedTrip = String.format(Locale("id", "ID"), "%.1f", tripDisplay)
                    "${stringResource(R.string.gps_metric_trip)}: $formattedTrip $distanceUnit"
                }

                Text(
                    text = metricLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.onSurfaceVariant
                )

                IconButton(
                    onClick = onResetTrip,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(44.dp)
                        .testTag("speed_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.gps_reset_trip),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}
