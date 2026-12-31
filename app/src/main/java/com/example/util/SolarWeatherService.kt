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

data class DailyWeatherForecast(
    val isoDate: String,
    val solarDayLabel: String,
    val lunarDateLabel: String,
    val weatherCode: Int,
    val condition: SolarWeatherCondition,
    val description: String,
    val tempMinCelsius: Int,
    val tempMaxCelsius: Int,
    val precipitationProbabilityMax: Int,
    val shortwaveRadiationMj: Double,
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

    /**
     * Fetches the 10-day solar & weather forecast from Open-Meteo (free, no API key),
     * including daily min/max temperature, precipitation probability, and total daily
     * shortwave solar radiation (MJ/m²), paired with offline Vietnamese Lunar dates.
     */
    suspend fun fetchTenDayForecast(context: Context): Result<List<DailyWeatherForecast>> =
        withContext(Dispatchers.IO) {
            val (lat, lon, _) = resolveBestCoordinates(context)
            val endpoint = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,shortwave_radiation_sum&forecast_days=10&timezone=Asia%%2FBangkok",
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

                val code = connection.responseCode
                if (code !in 200..299) {
                    return@withContext Result.failure(
                        IllegalStateException("Máy chủ thời tiết phản hồi lỗi (HTTP $code)."),
                    )
                }

                val payload = connection.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(payload)
                val daily = root.optJSONObject("daily")
                    ?: return@withContext Result.failure(
                        IllegalStateException("Không có dữ liệu dự báo hàng ngày."),
                    )

                val times = daily.optJSONArray("time")
                val codes = daily.optJSONArray("weather_code")
                val maxTemps = daily.optJSONArray("temperature_2m_max")
                val minTemps = daily.optJSONArray("temperature_2m_min")
                val rainProbs = daily.optJSONArray("precipitation_probability_max")
                val radiations = daily.optJSONArray("shortwave_radiation_sum")

                val count = times?.length() ?: 0
                if (count == 0) {
                    return@withContext Result.failure(
                        IllegalStateException("Danh sách dự báo 10 ngày đang trống."),
                    )
                }

                val items = buildList(count) {
                    for (i in 0 until count) {
                        val isoDate = times?.optString(i).orEmpty()
                        if (isoDate.isBlank()) continue

                        val weatherCode = codes?.optInt(i, 0) ?: 0
                        val (condition, desc) = mapWmoWeatherCode(weatherCode)
                        val maxTemp = maxTemps?.optDouble(i, Double.NaN)
                            ?.takeIf { !it.isNaN() }?.roundToInt() ?: 0
                        val minTemp = minTemps?.optDouble(i, Double.NaN)
                            ?.takeIf { !it.isNaN() }?.roundToInt() ?: 0
                        val rainProb = rainProbs?.optInt(i, 0)?.coerceIn(0, 100) ?: 0
                        val radiation = radiations?.optDouble(i, 0.0)
                            ?.takeIf { !it.isNaN() && it >= 0.0 } ?: 0.0

                        val (solarLabel, lunarLabel) = VietnameseLunarCalendar
                            .formatForecastDayLabels(isoDate, i)

                        add(
                            DailyWeatherForecast(
                                isoDate = isoDate,
                                solarDayLabel = solarLabel,
                                lunarDateLabel = lunarLabel,
                                weatherCode = weatherCode,
                                condition = condition,
                                description = desc,
                                tempMinCelsius = minTemp,
                                tempMaxCelsius = maxTemp,
                                precipitationProbabilityMax = rainProb,
                                shortwaveRadiationMj = radiation,
                            ),
                        )
                    }
                }

                Result.success(items)
            } catch (e: Exception) {
                Result.failure(
                    IllegalStateException(
                        e.localizedMessage?.takeIf { it.isNotBlank() }
                            ?: "Không thể kết nối máy chủ dự báo thời tiết.",
                    ),
                )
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
