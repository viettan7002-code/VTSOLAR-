package com.example.ai

import com.example.util.SolarWeatherCondition
import com.example.util.SolarWeatherInfo
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class SolarAlertSeverity {
    NORMAL,
    WARNING,
    CRITICAL,
}

data class SolarAlertSettings(
    val lowBatteryThresholdV: Float = 11.5f,
    val highTempThresholdC: Int = 55,
    val voiceAlertsEnabled: Boolean = true,
)

data class SolarTelemetrySnapshot(
    val pvPowerW: Double? = null,
    val gridPowerW: Double? = null,
    val inverterPowerW: Double? = null,
    val batteryVoltageV: Double? = null,
    val batteryAmpA: Double? = null,
    val batteryPercent: Int? = null,
    val inverterTempC: Double? = null,
    val todayYieldKwh: Double? = null,
    val todaySavingsText: String? = null,
    val deviceName: String? = null,
    val statusLabel: String? = null,
    val isOffline: Boolean = false,
    val capturedAtMillis: Long = 0L,
) {
    val hasAnyData: Boolean
        get() = pvPowerW != null ||
            gridPowerW != null ||
            inverterPowerW != null ||
            batteryVoltageV != null ||
            inverterTempC != null ||
            todayYieldKwh != null ||
            isOffline ||
            !statusLabel.isNullOrBlank()

    companion object {
        fun fromJson(rawJson: String): SolarTelemetrySnapshot? {
            return runCatching {
                val obj = JSONObject(rawJson)
                SolarTelemetrySnapshot(
                    pvPowerW = obj.optNullableDouble("pvPowerW"),
                    gridPowerW = obj.optNullableDouble("gridPowerW"),
                    inverterPowerW = obj.optNullableDouble("inverterPowerW"),
                    batteryVoltageV = obj.optNullableDouble("batteryVoltageV"),
                    batteryAmpA = obj.optNullableDouble("batteryAmpA"),
                    batteryPercent = obj.optNullableInt("batteryPercent"),
                    inverterTempC = obj.optNullableDouble("inverterTempC"),
                    todayYieldKwh = obj.optNullableDouble("todayYieldKwh"),
                    todaySavingsText = obj.optString("todaySavingsText", "").trim().ifBlank { null },
                    deviceName = obj.optString("deviceName", "").trim().ifBlank { null },
                    statusLabel = obj.optString("statusLabel", "").trim().ifBlank { null },
                    isOffline = obj.optBoolean("isOffline", false),
                    capturedAtMillis = System.currentTimeMillis(),
                )
            }.getOrNull()
        }

        private fun JSONObject.optNullableDouble(key: String): Double? {
            if (!has(key) || isNull(key)) return null
            val v = optDouble(key, Double.NaN)
            return if (v.isNaN() || v.isInfinite()) null else v
        }

        private fun JSONObject.optNullableInt(key: String): Int? {
            if (!has(key) || isNull(key)) return null
            val v = optDouble(key, Double.NaN)
            return if (v.isNaN() || v.isInfinite()) null else v.toInt()
        }
    }
}

data class SolarSmartAlert(
    val id: String,
    val title: String,
    val message: String,
    val spokenMessage: String,
    val severity: SolarAlertSeverity,
)

data class SolarAiAnalysisReport(
    val severity: SolarAlertSeverity,
    val headline: String,
    val overviewSummary: String,
    val loadRecommendations: List<String>,
    val activeAlerts: List<SolarSmartAlert>,
    val spokenFullReport: String,
    val analyzedAtMillis: Long,
) {
    val hasAlert: Boolean
        get() = activeAlerts.isNotEmpty()
}

/**
 * 100% On-Device Offline Solar AI Analysis Engine (no API key or cloud account required).
 * Evaluates live WebView telemetry against Open-Meteo weather & user alert thresholds to produce
 * natural Vietnamese status assessments, smart load advice, and TTS voice reports.
 */
object SolarAiEngine {

    private val VIETNAM_TZ: TimeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")

    fun analyze(
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        nowMillis: Long = System.currentTimeMillis(),
    ): SolarAiAnalysisReport {
        val cal = Calendar.getInstance(VIETNAM_TZ).apply { timeInMillis = nowMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val isPeakSunWindow = (hour in 9..14) || (hour == 15 && minute <= 30)
        val isDaytime = hour in 6..17

        if (telemetry == null || !telemetry.hasAnyData) {
            val weatherSnippet = weather?.let {
                "Thời tiết hiện tại ${it.temperatureCelsius}°C, ${it.description.lowercase(Locale.ROOT)}."
            } ?: "Đang cập nhật thông tin thời tiết khu vực."

            val overview = "Trợ lý AI VTSOLAR đã sẵn sàng hoạt động hoàn toàn offline trên thiết bị. " +
                "Hãy mở Trang chủ hoặc chi tiết thiết bị Mạnh Quân Solar để hệ thống tự động đọc công suất PV, " +
                "điện áp bình lưu trữ và nhiệt độ biến tần mỗi 15 giây. $weatherSnippet"

            val recommendations = buildList {
                if (weather != null) {
                    when (weather.condition) {
                        SolarWeatherCondition.CLEAR_SUNNY, SolarWeatherCondition.PARTLY_CLOUDY -> {
                            if (isDaytime) {
                                add("Trời đang ${weather.description.lowercase(Locale.ROOT)} (${weather.temperatureCelsius}°C) — điều kiện thuận lợi để khai thác tải lớn từ điện mặt trời.")
                            } else {
                                add("Đang là buổi tối (${weather.temperatureCelsius}°C), nên ưu tiên dùng điện lưới hoặc tiết kiệm dung lượng bình lưu trữ.")
                            }
                        }
                        SolarWeatherCondition.RAINY, SolarWeatherCondition.THUNDERSTORM -> {
                            add("Khu vực đang có ${weather.description.lowercase(Locale.ROOT)} — hãy kiểm tra thiết bị chống sét lan truyền và giữ mức dự phòng pin lưu trữ.")
                        }
                        else -> {
                            add("Trời đang ${weather.description.lowercase(Locale.ROOT)} (${weather.temperatureCelsius}°C) — sản lượng PV có thể dao động nhẹ, nên phân bổ tải hợp lý.")
                        }
                    }
                }
                add("Ngưỡng bảo vệ đang bật: Pin thấp ≤ ${formatOneDecimal(settings.lowBatteryThresholdV.toDouble())}V, Biến tần nóng ≥ ${settings.highTempThresholdC}°C.")
            }

            return SolarAiAnalysisReport(
                severity = SolarAlertSeverity.NORMAL,
                headline = "Đang chờ dữ liệu từ trang giám sát",
                overviewSummary = overview,
                loadRecommendations = recommendations,
                activeAlerts = emptyList(),
                spokenFullReport = "Trợ lý AI Vê Tê Sô La xin chào. Hiện chưa đọc được thông số từ trang thiết bị. $weatherSnippet Vui lòng mở màn hình trang chủ để tôi phân tích chi tiết.",
                analyzedAtMillis = nowMillis,
            )
        }

        val alerts = mutableListOf<SolarSmartAlert>()
        val pvW = telemetry.pvPowerW
        val gridW = telemetry.gridPowerW
        val battV = telemetry.batteryVoltageV
        val battPct = telemetry.batteryPercent
        val tempC = telemetry.inverterTempC
        val yieldKwh = telemetry.todayYieldKwh

        // 1. Offline / Disconnect check
        if (telemetry.isOffline) {
            alerts += SolarSmartAlert(
                id = "alert_offline",
                title = "Thiết bị mất kết nối (Ngoại tuyến)",
                message = "Phát hiện thiết bị ${telemetry.deviceName ?: "điện mặt trời"} đang ở trạng thái ngoại tuyến. Kiểm tra Wi-Fi bộ logger và nguồn cấp biến tần.",
                spokenMessage = "Cảnh báo khẩn cấp! Thiết bị điện mặt trời đang mất kết nối ngoại tuyến. Vui lòng kiểm tra Wi-Fi và nguồn biến tần.",
                severity = SolarAlertSeverity.CRITICAL,
            )
        }

        // 2. High Inverter Temperature check
        if (tempC != null && tempC >= settings.highTempThresholdC) {
            val isCriticalTemp = tempC >= settings.highTempThresholdC + 5
            val tempStr = formatCleanNumber(tempC)
            alerts += SolarSmartAlert(
                id = "alert_high_temp",
                title = if (isCriticalTemp) "Biến tần quá nhiệt nghiêm trọng ($tempStr°C)" else "Biến tần nhiệt độ cao ($tempStr°C)",
                message = "Nhiệt độ đo được $tempStr°C đã vượt ngưỡng cảnh báo ${settings.highTempThresholdC}°C. Hãy giảm tải tiêu thụ và kiểm tra quạt tản nhiệt.",
                spokenMessage = "Cảnh báo nhiệt độ! Biến tần đang nóng $tempStr độ C, vượt ngưỡng ${settings.highTempThresholdC} độ C. Bạn nên giảm tải và kiểm tra quạt làm mát.",
                severity = if (isCriticalTemp) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }

        // 3. Low Battery Voltage check (ignore 0V when viewing grid-tie inverter with no battery)
        if (battV != null && battV > 3.0 && battV <= settings.lowBatteryThresholdV.toDouble()) {
            val isCriticalBatt = battV <= settings.lowBatteryThresholdV.toDouble() - 0.5
            val voltStr = formatOneDecimal(battV)
            val threshStr = formatOneDecimal(settings.lowBatteryThresholdV.toDouble())
            alerts += SolarSmartAlert(
                id = "alert_low_battery",
                title = if (isCriticalBatt) "Pin lưu trữ cạn sâu ($voltStr V)" else "Pin lưu trữ dưới ngưỡng an toàn ($voltStr V)",
                message = "Điện áp bình hiện còn $voltStr V (ngưỡng cài đặt $threshStr V). Nên tắt bớt tải không cần thiết để bảo vệ tuổi thọ bình.",
                spokenMessage = "Cảnh báo pin yếu! Điện áp bình lưu trữ đang giảm xuống $voltStr vôn, thấp hơn ngưỡng an toàn $threshStr vôn. Hãy ngắt bớt tải để bảo vệ bình.",
                severity = if (isCriticalBatt) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }

        // 4. Sunny Weather vs Abnormally Low PV Output check
        val isSunnyWeather = weather != null &&
            (weather.condition == SolarWeatherCondition.CLEAR_SUNNY || weather.condition == SolarWeatherCondition.PARTLY_CLOUDY)
        if (!telemetry.isOffline && isPeakSunWindow && isSunnyWeather && pvW != null && pvW < 20.0) {
            val pvStr = formatCleanNumber(pvW)
            alerts += SolarSmartAlert(
                id = "alert_low_pv_sunny",
                title = "Nắng tốt nhưng thu PV thấp bất thường ($pvStr W)",
                message = "Thời tiết hiện đang ${weather?.description?.lowercase(Locale.ROOT)} (${weather?.temperatureCelsius}°C) vào khung giờ nắng cao điểm, nhưng công suất thu PV chỉ đạt $pvStr W. Hãy kiểm tra cầu dao DC, giắc MC4 hoặc bóng che tấm pin.",
                spokenMessage = "Lưu ý bất thường! Trời đang nắng đẹp nhưng công suất thu điện mặt trời chỉ đạt $pvStr oát. Bạn nên kiểm tra cầu dao pin mặt trời hoặc bóng che trên mái.",
                severity = SolarAlertSeverity.WARNING,
            )
        }

        val overallSeverity = when {
            alerts.any { it.severity == SolarAlertSeverity.CRITICAL } -> SolarAlertSeverity.CRITICAL
            alerts.any { it.severity == SolarAlertSeverity.WARNING } -> SolarAlertSeverity.WARNING
            else -> SolarAlertSeverity.NORMAL
        }

        val headline = when (overallSeverity) {
            SolarAlertSeverity.CRITICAL -> "Phát hiện ${alerts.size} cảnh báo cần xử lý ngay"
            SolarAlertSeverity.WARNING -> "Hệ thống có ${alerts.size} điểm cần lưu ý"
            SolarAlertSeverity.NORMAL -> "Hệ thống điện mặt trời vận hành ổn định"
        }

        // Build natural Vietnamese overview summary
        val overviewParts = mutableListOf<String>()
        if (pvW != null || gridW != null) {
            val powerSegment = buildString {
                if (pvW != null) append("Công suất thu PV hiện đạt ${formatCleanNumber(pvW)} W")
                if (pvW != null && gridW != null) append(", hòa lưới ${formatCleanNumber(gridW)} W")
                else if (gridW != null) append("Công suất hòa lưới hiện đạt ${formatCleanNumber(gridW)} W")
                append(".")
            }
            overviewParts += powerSegment
        }
        if (battV != null && battV > 3.0) {
            val battState = classifyBatteryState(battV, settings.lowBatteryThresholdV)
            val pctPart = if (battPct != null && battPct in 1..100) " ($battPct%)" else ""
            overviewParts += "Bình lưu trữ ở mức ${formatOneDecimal(battV)}V$pctPart — $battState."
        }
        if (tempC != null) {
            val tempState = when {
                tempC >= settings.highTempThresholdC -> "đang nóng vượt ngưỡng"
                tempC >= settings.highTempThresholdC - 6 -> "hơi ấm, cần theo dõi"
                else -> "mát mẻ ổn định"
            }
            overviewParts += "Nhiệt độ biến tần ${formatCleanNumber(tempC)}°C ($tempState)."
        }
        if (yieldKwh != null) {
            val savingsPart = telemetry.todaySavingsText?.let { " (tiết kiệm khoảng $it)" } ?: ""
            overviewParts += "Sản lượng tích lũy hôm nay đạt ${formatTwoDecimals(yieldKwh)} kWh$savingsPart."
        }
        if (weather != null) {
            overviewParts += "Đối chiếu thời tiết Open-Meteo: ${weather.temperatureCelsius}°C, ${weather.description.lowercase(Locale.ROOT)}."
        }

        // Build smart load recommendations
        val recommendations = buildLoadRecommendations(
            telemetry = telemetry,
            weather = weather,
            settings = settings,
            isDaytime = isDaytime,
            isPeakSunWindow = isPeakSunWindow,
            alerts = alerts,
        )

        // Build natural Vietnamese speech script for TextToSpeech
        val spoken = buildSpokenReport(
            telemetry = telemetry,
            weather = weather,
            overallSeverity = overallSeverity,
            alerts = alerts,
            primaryRecommendation = recommendations.firstOrNull(),
        )

        return SolarAiAnalysisReport(
            severity = overallSeverity,
            headline = headline,
            overviewSummary = overviewParts.joinToString(" "),
            loadRecommendations = recommendations,
            activeAlerts = alerts,
            spokenFullReport = spoken,
            analyzedAtMillis = nowMillis,
        )
    }

    private fun classifyBatteryState(voltage: Double, lowThresholdV: Float): String {
        val nominalScale = when {
            lowThresholdV >= 40f -> 4.0
            lowThresholdV >= 20f -> 2.0
            else -> 1.0
        }
        val highFullV = 13.4 * nominalScale
        val healthyV = 12.6 * nominalScale
        return when {
            voltage <= lowThresholdV -> "điện áp thấp dưới ngưỡng an toàn"
            voltage >= highFullV -> "đang sạc đầy rất tốt"
            voltage >= healthyV -> "trạng thái khỏe mạnh"
            else -> "mức trung bình, đang xả nhẹ"
        }
    }

    private fun buildLoadRecommendations(
        telemetry: SolarTelemetrySnapshot,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        isDaytime: Boolean,
        isPeakSunWindow: Boolean,
        alerts: List<SolarSmartAlert>,
    ): List<String> {
        val tips = mutableListOf<String>()
        val pvW = telemetry.pvPowerW ?: 0.0
        val gridW = telemetry.gridPowerW ?: 0.0
        val totalSolarW = maxOf(pvW, gridW)
        val battV = telemetry.batteryVoltageV
        val tempC = telemetry.inverterTempC

        val nominalScale = when {
            settings.lowBatteryThresholdV >= 40f -> 4.0
            settings.lowBatteryThresholdV >= 20f -> 2.0
            else -> 1.0
        }
        val isBatteryHigh = battV != null && battV >= 13.3 * nominalScale
        val isBatteryLow = battV != null && battV > 3.0 && battV <= settings.lowBatteryThresholdV + 0.3

        if (telemetry.isOffline) {
            tips += "Kiểm tra lại kết nối Wi-Fi bộ thu phát dữ liệu và trạng thái nguồn AC/DC của biến tần trước khi đóng tải mới."
        }
        if (tempC != null && tempC >= settings.highTempThresholdC - 5) {
            tips += "Biến tần đang ấm (${formatCleanNumber(tempC)}°C): hạn chế chạy đồng thời các thiết bị công suất lớn và đảm bảo khe tản nhiệt thông thoáng."
        }
        if (isBatteryLow) {
            tips += "Bình lưu trữ đang xuống thấp (${formatOneDecimal(battV!!)}V): hãy tắt bớt tải không thiết yếu (điều hòa, ấm siêu tốc, bơm nước) để tránh xả sâu."
        } else if (isDaytime && (totalSolarW >= 250.0 || isBatteryHigh) &&
            (weather == null || weather.condition == SolarWeatherCondition.CLEAR_SUNNY || weather.condition == SolarWeatherCondition.PARTLY_CLOUDY)
        ) {
            tips += "Nguồn nắng & năng lượng đang rất dồi dào (${formatCleanNumber(totalSolarW)}W): thời điểm lý tưởng để bật thêm tải hữu ích như máy giặt, bơm nước hoặc bình nóng lạnh."
        } else if (!isDaytime) {
            tips += "Hiện đang là ban đêm (thu PV bằng 0): nên ưu tiên chạy tải nhẹ để giữ dung lượng bình lưu trữ dự phòng cho tới sáng mai."
        } else if (weather != null && (weather.condition == SolarWeatherCondition.CLOUDY || weather.condition == SolarWeatherCondition.RAINY || weather.condition == SolarWeatherCondition.THUNDERSTORM)) {
            tips += "Trời đang ${weather.description.lowercase(Locale.ROOT)}: công suất mặt trời giảm tự nhiên, nên cân đối sử dụng các thiết bị vừa và nhỏ."
        } else if (isPeakSunWindow && totalSolarW in 20.0..249.0) {
            tips += "Hệ thống đang thu ổn định ở mức trung bình (${formatCleanNumber(totalSolarW)}W): phù hợp nuôi quạt, đèn, TV, tủ lạnh và các thiết bị gia dụng cơ bản."
        }

        if (alerts.none { it.id == "alert_low_pv_sunny" } && tips.isEmpty()) {
            tips += "Các thông số vận hành cân bằng — tiếp tục duy trì chế độ sử dụng tải hiện tại."
        }
        return tips
    }

    private fun buildSpokenReport(
        telemetry: SolarTelemetrySnapshot,
        weather: SolarWeatherInfo?,
        overallSeverity: SolarAlertSeverity,
        alerts: List<SolarSmartAlert>,
        primaryRecommendation: String?,
    ): String {
        return buildString {
            append("Báo cáo trợ lý AI Vê Tê Sô La. ")
            when (overallSeverity) {
                SolarAlertSeverity.CRITICAL -> append("Chú ý! Hệ thống đang có cảnh báo quan trọng. ")
                SolarAlertSeverity.WARNING -> append("Hệ thống có điểm cần lưu ý. ")
                SolarAlertSeverity.NORMAL -> append("Hệ thống điện mặt trời đang hoạt động ổn định. ")
            }
            if (alerts.isNotEmpty()) {
                alerts.forEach { alert ->
                    append(alert.spokenMessage)
                    append(" ")
                }
            }
            telemetry.pvPowerW?.let {
                append("Công suất thu pin mặt trời hiện tại là ${formatCleanNumber(it)} oát. ")
            }
            telemetry.gridPowerW?.let {
                append("Công suất hòa lưới là ${formatCleanNumber(it)} oát. ")
            }
            telemetry.batteryVoltageV?.takeIf { it > 3.0 }?.let {
                append("Điện áp bình lưu trữ là ${formatOneDecimal(it)} vôn. ")
            }
            telemetry.inverterTempC?.let {
                append("Nhiệt độ biến tần là ${formatCleanNumber(it)} độ C. ")
            }
            telemetry.todayYieldKwh?.let {
                append("Sản lượng hôm nay đạt ${formatTwoDecimals(it)} ký điện. ")
            }
            weather?.let {
                append("Thời tiết bên ngoài ${it.temperatureCelsius} độ C, ${it.description.lowercase(Locale.ROOT)}. ")
            }
            if (!primaryRecommendation.isNullOrBlank()) {
                append("Gợi ý: $primaryRecommendation")
            }
        }
    }

    fun formatCleanNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }

    fun formatOneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)

    fun formatTwoDecimals(value: Double): String = String.format(Locale.US, "%.2f", value)
}
