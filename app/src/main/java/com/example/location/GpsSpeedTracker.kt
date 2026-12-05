package com.example.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.model.GpsLockStatus
import com.example.model.GpsTelemetryState
import com.example.model.SecondarySpeedMetric
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

class GpsSpeedTracker(private val context: Context) {

    private val locationManager: LocationManager? =
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    private val _telemetry = MutableStateFlow(GpsTelemetryState())
    val telemetry: StateFlow<GpsTelemetryState> = _telemetry.asStateFlow()

    private var isTracking = false
    private var lastGpsLocation: Location? = null
    private var smoothedSpeedKmh: Float = 0f

    private val gpsListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            handleLocationUpdate(location, fromGps = true)
        }

        override fun onProviderEnabled(provider: String) {
            refreshLockStatus()
        }

        override fun onProviderDisabled(provider: String) {
            refreshLockStatus()
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
            // Kept for Android API < 29 compatibility on older Topway head units
        }
    }

    private val networkListener = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            // Use network provider solely to seed coordinates for weather when GPS hasn't locked yet
            _telemetry.update { current ->
                if (current.latitude == null || current.longitude == null) {
                    current.copy(
                        latitude = location.latitude,
                        longitude = location.longitude
                    )
                } else {
                    current
                }
            }
        }

        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    }

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun startTracking() {
        if (!hasLocationPermission()) {
            _telemetry.update { it.copy(lockStatus = GpsLockStatus.NO_PERMISSION) }
            return
        }
        val manager = locationManager ?: return
        if (isTracking) {
            refreshLockStatus()
            return
        }

        isTracking = true
        refreshLockStatus()

        // Seed coordinates immediately from last known location for fast weather fetch
        val lastKnown = runCatching {
            manager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: manager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        }.getOrNull()

        if (lastKnown != null) {
            _telemetry.update {
                it.copy(
                    latitude = lastKnown.latitude,
                    longitude = lastKnown.longitude
                )
            }
        }

        runCatching {
            if (manager.allProviders.contains(LocationManager.GPS_PROVIDER)) {
                manager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    500L,
                    0f,
                    gpsListener,
                    Looper.getMainLooper()
                )
            }
        }
        runCatching {
            if (manager.allProviders.contains(LocationManager.NETWORK_PROVIDER)) {
                manager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    60_000L,
                    250f,
                    networkListener,
                    Looper.getMainLooper()
                )
            }
        }
    }

    fun stopTracking() {
        if (!isTracking) return
        isTracking = false
        runCatching { locationManager?.removeUpdates(gpsListener) }
        runCatching { locationManager?.removeUpdates(networkListener) }
    }

    fun refreshLockStatus() {
        if (!hasLocationPermission()) {
            _telemetry.update { it.copy(lockStatus = GpsLockStatus.NO_PERMISSION) }
            return
        }
        val gpsEnabled = runCatching {
            locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        }.getOrDefault(false)

        _telemetry.update { current ->
            val nextStatus = when {
                !gpsEnabled -> GpsLockStatus.GPS_DISABLED
                current.lockStatus == GpsLockStatus.ACTIVE -> GpsLockStatus.ACTIVE
                else -> GpsLockStatus.SEARCHING
            }
            current.copy(lockStatus = nextStatus)
        }
    }

    fun cycleSecondaryMetric() {
        _telemetry.update { current ->
            val next = if (current.secondaryMetric == SecondarySpeedMetric.MAX_SPEED) {
                SecondarySpeedMetric.TRIP_DISTANCE
            } else {
                SecondarySpeedMetric.MAX_SPEED
            }
            current.copy(secondaryMetric = next)
        }
    }

    fun resetTripStats() {
        _telemetry.update {
            it.copy(
                maxSpeedKmh = it.speedKmh,
                tripDistanceMeters = 0f
            )
        }
    }

    private fun handleLocationUpdate(location: Location, fromGps: Boolean) {
        val rawKmh = if (location.hasSpeed()) {
            (location.speed * 3.6f).coerceAtLeast(0f)
        } else {
            0f
        }
        // Filter stationary GPS jitter under 1.5 km/h
        val cleanKmh = if (rawKmh < 1.5f) 0f else rawKmh
        smoothedSpeedKmh = if (cleanKmh == 0f) {
            0f
        } else {
            smoothedSpeedKmh * 0.35f + cleanKmh * 0.65f
        }

        val addedDistance = lastGpsLocation?.let { prev ->
            val delta = prev.distanceTo(location)
            // Ignore unrealistic jumps or stationary drift
            if (cleanKmh >= 2f && delta in 1f..500f) delta else 0f
        } ?: 0f

        if (fromGps) {
            lastGpsLocation = location
        }

        val bearing = if (location.hasBearing() && cleanKmh >= 2f) {
            location.bearing
        } else {
            _telemetry.value.bearingDegrees
        }

        _telemetry.update { current ->
            current.copy(
                speedKmh = smoothedSpeedKmh,
                maxSpeedKmh = max(current.maxSpeedKmh, smoothedSpeedKmh),
                tripDistanceMeters = current.tripDistanceMeters + addedDistance,
                bearingDegrees = bearing,
                compassLabel = bearing?.let { bearingToIndonesianCompass(it) } ?: current.compassLabel,
                lockStatus = GpsLockStatus.ACTIVE,
                latitude = location.latitude,
                longitude = location.longitude
            )
        }
    }

    companion object {
        fun bearingToIndonesianCompass(degrees: Float): String {
            val normalized = ((degrees % 360f) + 360f) % 360f
            return when {
                normalized < 22.5f || normalized >= 337.5f -> "U"
                normalized < 67.5f -> "TL"
                normalized < 112.5f -> "T"
                normalized < 157.5f -> "TG"
                normalized < 202.5f -> "S"
                normalized < 247.5f -> "BD"
                normalized < 292.5f -> "B"
                else -> "BL"
            }
        }
    }
}
