package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

enum class SolarWeatherCondition {
    CLEAR_SUNNY,
    PARTLY_CLOUDY,
    CLOUDY,
    FOGGY,
    RAINY,
    THUNDERSTORM,
}

data class SolarWeatherInfo(
    val temperatureCelsius: Int,
    val weatherCode: Int,
    val condition: SolarWeatherCondition,
    val description: String,
    val isUsingDefaultLocation: Boolean,
    val updatedAtMillis: Long,
)

/**
 * Fetches live local weather from the free, keyless Open-Meteo API.
 * Uses coarse GPS/network location when granted and available; seamlessly falls back to
 * Southern Vietnam default coordinates (10.8231, 106.6297) if permission is denied or GPS is off.
 */
object SolarWeatherService {

    private const val DEFAULT_LATITUDE = 10.8231
    private const val DEFAULT_LONGITUDE = 106.6297
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 10_000

    suspend fun fetchCurrentWeather(context: Context): SolarWeatherInfo? =
        withContext(Dispatchers.IO) {
            val (lat, lon, isDefault) = resolveBestCoordinates(context)
            val endpoint = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code&timezone=Asia%%2FBangkok",
                lat,
                lon,
            )

            var connection: HttpURLConnection? = null
            try {
                connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = CONNECT_TIMEOUT_MS
                    readTimeout = READ_TIMEOUT_MS
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "VTSOLAR-App")
                }

                if (connection.responseCode !in 200..299) {
                    return@withContext null
                }

                val payload = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(payload)
                val current = root.optJSONObject("current") ?: return@withContext null

                if (!current.has("temperature_2m") || !current.has("weather_code")) {
                    return@withContext null
                }

                val temp = current.getDouble("temperature_2m").roundToInt()
                val code = current.getInt("weather_code")
                val (condition, description) = mapWmoWeatherCode(code)

                SolarWeatherInfo(
                    temperatureCelsius = temp,
                    weatherCode = code,
                    condition = condition,
                    description = description,
                    isUsingDefaultLocation = isDefault,
                    updatedAtMillis = System.currentTimeMillis(),
                )
            } catch (_: Exception) {
                null
            } finally {
                connection?.disconnect()
            }
        }

    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    private fun resolveBestCoordinates(context: Context): Triple<Double, Double, Boolean> {
        if (!hasCoarseLocationPermission(context)) {
            return Triple(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true)
        }

        return try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return Triple(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true)

            val candidateProviders = buildList {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    add(LocationManager.FUSED_PROVIDER)
                }
                add(LocationManager.NETWORK_PROVIDER)
                add(LocationManager.PASSIVE_PROVIDER)
                add(LocationManager.GPS_PROVIDER)
            }

            var bestLocation: Location? = null
            for (provider in candidateProviders) {
                val loc = runCatching {
                    if (locationManager.allProviders.contains(provider)) {
                        locationManager.getLastKnownLocation(provider)
                    } else {
                        null
                    }
                }.getOrNull() ?: continue

                if (bestLocation == null || loc.time > bestLocation.time) {
                    bestLocation = loc
                }
            }

            val resolved = bestLocation
            if (resolved != null &&
                resolved.latitude in -90.0..90.0 &&
                resolved.longitude in -180.0..180.0 &&
                (resolved.latitude != 0.0 || resolved.longitude != 0.0)
            ) {
                Triple(resolved.latitude, resolved.longitude, false)
            } else {
                Triple(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true)
            }
        } catch (_: Exception) {
            Triple(DEFAULT_LATITUDE, DEFAULT_LONGITUDE, true)
        }
    }

    private fun mapWmoWeatherCode(code: Int): Pair<SolarWeatherCondition, String> = when (code) {
        0 -> SolarWeatherCondition.CLEAR_SUNNY to "Nắng đẹp"
        1 -> SolarWeatherCondition.CLEAR_SUNNY to "Trời quang"
        2 -> SolarWeatherCondition.PARTLY_CLOUDY to "Ít mây"
        3 -> SolarWeatherCondition.CLOUDY to "Nhiều mây"
        45, 48 -> SolarWeatherCondition.FOGGY to "Sương mù"
        51, 53, 55, 56, 57 -> SolarWeatherCondition.RAINY to "Mưa phùn"
        61, 63, 66, 80, 81 -> SolarWeatherCondition.RAINY to "Có mưa"
        65, 67, 82 -> SolarWeatherCondition.RAINY to "Mưa to"
        71, 73, 75, 77, 85, 86 -> SolarWeatherCondition.CLOUDY to "Trời lạnh"
        95, 96, 99 -> SolarWeatherCondition.THUNDERSTORM to "Mưa dông"
        else -> SolarWeatherCondition.PARTLY_CLOUDY to "Có mây"
    }
}
