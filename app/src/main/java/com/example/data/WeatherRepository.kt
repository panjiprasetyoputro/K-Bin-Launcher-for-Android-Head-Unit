package com.example.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.R
import com.example.model.WeatherConditionType
import com.example.model.WeatherUiState
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.roundToInt

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    @Json(name = "current") val current: OpenMeteoCurrent? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
    @Json(name = "temperature_2m") val temperature2m: Double? = null,
    @Json(name = "weather_code") val weatherCode: Int? = null
)

interface OpenMeteoApi {
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,weather_code",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

class WeatherRepository(
    private val context: Context,
    private val preferencesRepository: LauncherPreferencesRepository
) {
    private val api: OpenMeteoApi by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoApi::class.java)
    }

    suspend fun loadCachedWeather(): WeatherUiState? {
        val cached = preferencesRepository.readWeatherCache() ?: return null
        val mapped = mapWmoCodeToIndonesian(cached.weatherCode)
        return WeatherUiState(
            isLoading = false,
            temperatureCelsius = cached.temperatureCelsius,
            conditionLabel = mapped.first,
            conditionType = mapped.second,
            locationName = cached.locationName ?: context.getString(R.string.weather_local_area),
            lastUpdatedMillis = cached.updatedAtMillis,
            isOfflineOrError = false
        )
    }

    suspend fun fetchWeather(latitude: Double, longitude: Double): Result<WeatherUiState> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.getCurrentWeather(latitude = latitude, longitude = longitude)
                val current = response.current
                    ?: error("Data cuaca tidak tersedia")
                val temp = current.temperature2m?.roundToInt()
                    ?: error("Suhu tidak tersedia")
                val code = current.weatherCode ?: -1
                val mapped = mapWmoCodeToIndonesian(code)
                val locationName = resolveAreaName(latitude, longitude)
                    ?: context.getString(R.string.weather_local_area)
                val now = System.currentTimeMillis()

                preferencesRepository.saveWeatherCache(
                    CachedWeatherSnapshot(
                        temperatureCelsius = temp,
                        weatherCode = code,
                        locationName = locationName,
                        updatedAtMillis = now
                    )
                )

                WeatherUiState(
                    isLoading = false,
                    temperatureCelsius = temp,
                    conditionLabel = mapped.first,
                    conditionType = mapped.second,
                    locationName = locationName,
                    lastUpdatedMillis = now,
                    isOfflineOrError = false,
                    needsLocationPermission = false
                )
            }
        }

    private suspend fun resolveAreaName(latitude: Double, longitude: Double): String? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale("id", "ID"))
        return runCatching {
            val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                        if (cont.isActive) {
                            cont.resume(addresses.firstOrNull())
                        }
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
            }
            address?.subLocality
                ?: address?.locality
                ?: address?.subAdminArea
                ?: address?.adminArea
        }.getOrNull()
    }

    companion object {
        fun mapWmoCodeToIndonesian(code: Int): Pair<String, WeatherConditionType> = when (code) {
            0 -> "Cerah" to WeatherConditionType.CLEAR
            1 -> "Cerah Berawan" to WeatherConditionType.PARTLY_CLOUDY
            2 -> "Berawan Sebagian" to WeatherConditionType.PARTLY_CLOUDY
            3 -> "Berawan" to WeatherConditionType.CLOUDY
            45, 48 -> "Berkabut" to WeatherConditionType.FOG
            51, 53, 55, 56, 57 -> "Gerimis" to WeatherConditionType.DRIZZLE
            61, 63, 66, 80, 81 -> "Hujan Ringan" to WeatherConditionType.RAIN
            65, 67, 82 -> "Hujan Lebat" to WeatherConditionType.HEAVY_RAIN
            95, 96, 99 -> "Hujan Petir" to WeatherConditionType.THUNDERSTORM
            else -> "Cuaca Lokal" to WeatherConditionType.UNKNOWN
        }
    }
}
