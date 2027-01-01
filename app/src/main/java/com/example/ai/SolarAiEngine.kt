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

enum class SolarAiVoiceGender(val storageKey: String) {
    FEMALE("female"),
    MALE("male"),
    ;

    companion object {
        fun fromStorageKey(key: String?): SolarAiVoiceGender {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: FEMALE
        }
    }
}

enum class SolarSystemPage(val storageKey: String) {
    MANH_QUAN("manh_quan"),
    SOLAR_IOT("solar_iot"),
    ;

    companion object {
        fun fromStorageKey(key: String?): SolarSystemPage {
            return entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: MANH_QUAN
        }
    }
}

enum class SolarScreenContext {
    HOME_OVERVIEW,
    GRID_TIE_24V_DETAIL,
    MPPT_12V_DETAIL,
    SOLAR_IOT_3KW,
    OTHER_PAGE,
}

const val DEFAULT_SOLAR_SYSTEM_PROFILE: String =
    "- Dàn pin: 1.600Wp (4 tấm 415W).\n" +
        "- Hệ 24V & Hòa lưới: Pin LiFePO4 24V (100Ah + 200Ah, BMS JK), biến tần hòa lưới 1200W, đêm xả nền ~500W, ngày dùng ~1.5 kWh, ngưỡng an toàn 24.0V - 24.5V.\n" +
        "- Hệ 12V: 3 bình Yamato 12V 30Ah song song (tổng 90Ah), ngưỡng an toàn 11.7V.\n" +
        "- Tải: Điện lưới yếu, máy bơm 2HP (1.200W)."

/**
 * Dual-voltage solar protection thresholds for parallel 12V (HỆ CỎ 12V) and 24V (HÒA LƯỚI) systems.
 */
data class SolarAlertSettings(
    val lowBattery12vThresholdV: Float = 11.7f,
    val lowBattery24vThresholdV: Float = 24.0f,
    val highTempThresholdC: Int = 55,
    val voiceAlertsEnabled: Boolean = true,
)

data class SolarTelemetrySnapshot(
    val sourceSystem: SolarSystemPage = SolarSystemPage.MANH_QUAN,
    val pvPowerW: Double? = null,
    val gridPowerW: Double? = null,
    val loadPowerW: Double? = null,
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
    // Independent 12V System ("HỆ CỎ 12V" -> PIN LƯU TRỮ)
    val system12vVoltageV: Double? = null,
    val system12vAmpA: Double? = null,
    val system12vTempC: Double? = null,
    val system12vPercent: Int? = null,
    val system12vPowerW: Double? = null,
    val system12vOffline: Boolean = false,
    // Independent 24V System ("HÒA LƯỚI" -> ĐẦU VÀO DC)
    val system24vVoltageV: Double? = null,
    val system24vAmpA: Double? = null,
    val system24vTempC: Double? = null,
    val system24vPercent: Int? = null,
    val system24vPowerW: Double? = null,
    val system24vOffline: Boolean = false,
    // Solar IOT 3KW Off-Grid / Hybrid BMS telemetry (v3.8)
    val bms1Summary: String? = null,
    val bms2Summary: String? = null,
    val cellDiffMv: Double? = null,
    // Full-page context extracted from any active WebView page (v3.6-v3.8)
    val pageTitle: String? = null,
    val pageUrl: String? = null,
    val rawScreenText: String? = null,
    val capturedAtMillis: Long = 0L,
) {
    val hasAnyData: Boolean
        get() = pvPowerW != null ||
            gridPowerW != null ||
            loadPowerW != null ||
            inverterPowerW != null ||
            batteryVoltageV != null ||
            system12vVoltageV != null ||
            system24vVoltageV != null ||
            inverterTempC != null ||
            system12vTempC != null ||
            system24vTempC != null ||
            todayYieldKwh != null ||
            cellDiffMv != null ||
            !bms1Summary.isNullOrBlank() ||
            !bms2Summary.isNullOrBlank() ||
            isOffline ||
            system12vOffline ||
            system24vOffline ||
            !statusLabel.isNullOrBlank()

    val hasAnyScreenContent: Boolean
        get() = hasAnyData || !rawScreenText.isNullOrBlank()

    val peakInverterTempC: Double?
        get() = listOfNotNull(inverterTempC, system12vTempC, system24vTempC).maxOrNull()

    fun detectScreenContext(): SolarScreenContext {
        if (sourceSystem == SolarSystemPage.SOLAR_IOT) {
            return SolarScreenContext.SOLAR_IOT_3KW
        }

        val combined = buildString {
            pageTitle?.let { append(it).append('\n') }
            pageUrl?.let { append(it).append('\n') }
            rawScreenText?.let { append(it) }
        }.uppercase(Locale.ROOT)

        if (combined.isBlank()) return SolarScreenContext.HOME_OVERVIEW

        val isSolarIotPage = combined.contains("SOLAR IOT") ||
            combined.contains("BMS 1") ||
            combined.contains("BMS1") ||
            combined.contains("BMS 2") ||
            combined.contains("BMS2") ||
            combined.contains("LỆCH CELL") ||
            combined.contains("LECH CELL") ||
            cellDiffMv != null ||
            !bms1Summary.isNullOrBlank() ||
            !bms2Summary.isNullOrBlank()
        if (isSolarIotPage) {
            return SolarScreenContext.SOLAR_IOT_3KW
        }

        val hasEnergyFlow = combined.contains("ENERGY FLOW") ||
            (combined.contains("BÙ LƯỚI") && combined.contains("TIÊU THỤ")) ||
            (combined.contains("GTIL") && (combined.contains("SOLAR") || combined.contains("GRID") || combined.contains("HOME")))
        if (hasEnergyFlow) {
            return SolarScreenContext.GRID_TIE_24V_DETAIL
        }

        val isHomeDashboard = combined.contains("CHÀO MỪNG TRỞ LẠI") ||
            combined.contains("THU PV") ||
            (combined.contains("HỆ CỎ 12V") && combined.contains("HÒA LƯỚI"))
        if (isHomeDashboard) {
            return SolarScreenContext.HOME_OVERVIEW
        }

        val is12vDetail = combined.contains("HỆ CỎ 12V") ||
            combined.contains("HE CO 12V") ||
            combined.contains("MPPT") ||
            combined.contains("BỘ SẠC") ||
            combined.contains("BO SAC") ||
            combined.contains("YAMATO") ||
            (system12vVoltageV != null && system24vVoltageV == null)
        if (is12vDetail) {
            return SolarScreenContext.MPPT_12V_DETAIL
        }

        return SolarScreenContext.OTHER_PAGE
    }

    companion object {
        fun fromJson(
            rawJson: String,
            fallbackSource: SolarSystemPage = SolarSystemPage.MANH_QUAN,
        ): SolarTelemetrySnapshot? {
            return runCatching {
                val obj = JSONObject(rawJson)
                val sourceKey = obj.optNullableString("sourceSystem")
                val resolvedSource = if (sourceKey != null) {
                    SolarSystemPage.fromStorageKey(sourceKey)
                } else {
                    fallbackSource
                }
                val v12 = obj.optNullableDouble("system12vVoltageV")
                val v24 = obj.optNullableDouble("system24vVoltageV")
                val rawBattV = obj.optNullableDouble("batteryVoltageV")
                val resolved12v = v12 ?: rawBattV?.takeIf {
                    resolvedSource == SolarSystemPage.MANH_QUAN && it in 8.0..17.5
                }
                val resolved24v = v24 ?: rawBattV?.takeIf {
                    resolvedSource == SolarSystemPage.MANH_QUAN && it in 17.5..35.0
                }

                val t12 = obj.optNullableDouble("system12vTempC")
                val t24 = obj.optNullableDouble("system24vTempC")
                val rawTemp = obj.optNullableDouble("inverterTempC")
                val maxTemp = listOfNotNull(rawTemp, t12, t24).maxOrNull()

                SolarTelemetrySnapshot(
                    sourceSystem = resolvedSource,
                    pvPowerW = obj.optNullableDouble("pvPowerW"),
                    gridPowerW = obj.optNullableDouble("gridPowerW"),
                    loadPowerW = obj.optNullableDouble("loadPowerW"),
                    inverterPowerW = obj.optNullableDouble("inverterPowerW"),
                    batteryVoltageV = rawBattV ?: resolved12v ?: resolved24v,
                    batteryAmpA = obj.optNullableDouble("batteryAmpA") ?: obj.optNullableDouble("system12vAmpA"),
                    batteryPercent = obj.optNullableInt("batteryPercent") ?: obj.optNullableInt("system12vPercent"),
                    inverterTempC = maxTemp,
                    todayYieldKwh = obj.optNullableDouble("todayYieldKwh"),
                    todaySavingsText = obj.optNullableString("todaySavingsText"),
                    deviceName = obj.optNullableString("deviceName"),
                    statusLabel = obj.optNullableString("statusLabel"),
                    isOffline = obj.optBoolean("isOffline", false),
                    system12vVoltageV = resolved12v,
                    system12vAmpA = obj.optNullableDouble("system12vAmpA"),
                    system12vTempC = t12,
                    system12vPercent = obj.optNullableInt("system12vPercent"),
                    system12vPowerW = obj.optNullableDouble("system12vPowerW"),
                    system12vOffline = obj.optBoolean("system12vOffline", false),
                    system24vVoltageV = resolved24v,
                    system24vAmpA = obj.optNullableDouble("system24vAmpA"),
                    system24vTempC = t24,
                    system24vPercent = obj.optNullableInt("system24vPercent"),
                    system24vPowerW = obj.optNullableDouble("system24vPowerW"),
                    system24vOffline = obj.optBoolean("system24vOffline", false),
                    bms1Summary = obj.optNullableString("bms1Summary")?.take(240),
                    bms2Summary = obj.optNullableString("bms2Summary")?.take(240),
                    cellDiffMv = obj.optNullableDouble("cellDiffMv"),
                    pageTitle = obj.optNullableString("pageTitle")?.take(180),
                    pageUrl = obj.optNullableString("pageUrl")?.take(240),
                    rawScreenText = obj.optNullableString("rawScreenText")?.take(3500),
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

        private fun JSONObject.optNullableString(key: String): String? {
            if (!has(key) || isNull(key)) return null
            val raw = optString(key, "").trim()
            if (raw.isBlank() || raw.equals("null", ignoreCase = true) || raw.equals("undefined", ignoreCase = true)) {
                return null
            }
            return raw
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
 * Dual-Voltage (12V + 24V) On-Device Solar AI Analysis Engine for VTSOLAR v3.1.
 * Evaluates independent 12V ("HỆ CỎ 12V") and 24V ("HÒA LƯỚI") telemetry blocks against their
 * dedicated protection thresholds so 12V and 24V alerts never cross-trigger.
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

            val overview = "Trợ lý AI VTSOLAR đã sẵn sàng giám sát song song hệ 12V và hòa lưới 24V. " +
                "Hãy mở Trang chủ Mạnh Quân Solar để hệ thống tự động đọc công suất PV, bình 12V, nguồn DC 24V và nhiệt độ biến tần mỗi 5 giây. $weatherSnippet"

            val recommendations = buildList {
                if (weather != null) {
                    when (weather.condition) {
                        SolarWeatherCondition.CLEAR_SUNNY, SolarWeatherCondition.PARTLY_CLOUDY -> {
                            if (isDaytime) {
                                add("Trời đang ${weather.description.lowercase(Locale.ROOT)} (${weather.temperatureCelsius}°C) — điều kiện thuận lợi để khai thác tải lớn từ điện mặt trời.")
                            } else {
                                add("Đang là buổi tối (${weather.temperatureCelsius}°C), nên ưu tiên tải nhẹ để bảo vệ dung lượng bình lưu trữ.")
                            }
                        }
                        SolarWeatherCondition.RAINY, SolarWeatherCondition.THUNDERSTORM -> {
                            add("Khu vực đang có ${weather.description.lowercase(Locale.ROOT)} — hãy kiểm tra thiết bị chống sét và giữ mức dự phòng cho cả bình 12V lẫn 24V.")
                        }
                        else -> {
                            add("Trời đang ${weather.description.lowercase(Locale.ROOT)} (${weather.temperatureCelsius}°C) — sản lượng PV có thể dao động nhẹ, nên phân bổ tải hợp lý.")
                        }
                    }
                }
                add(
                    "Ngưỡng bảo vệ đang bật: Hệ 12V < ${formatOneDecimal(settings.lowBattery12vThresholdV.toDouble())}V, " +
                        "Hòa lưới 24V < ${formatOneDecimal(settings.lowBattery24vThresholdV.toDouble())}V, " +
                        "Biến tần nóng ≥ ${settings.highTempThresholdC}°C.",
                )
            }

            return SolarAiAnalysisReport(
                severity = SolarAlertSeverity.NORMAL,
                headline = "Đang chờ dữ liệu từ trang giám sát",
                overviewSummary = overview,
                loadRecommendations = recommendations,
                activeAlerts = emptyList(),
                spokenFullReport = "Trợ lý AI Vê Tê Sô La xin chào. Hiện chưa đọc được thông số từ trang thiết bị. $weatherSnippet Vui lòng mở màn hình trang chủ để em phân tích chi tiết.",
                analyzedAtMillis = nowMillis,
            )
        }

        val alerts = mutableListOf<SolarSmartAlert>()
        val pvW = telemetry.pvPowerW
        val gridW = telemetry.gridPowerW
        val v12 = telemetry.system12vVoltageV?.takeIf { it in 8.0..17.5 }
        val v24 = telemetry.system24vVoltageV?.takeIf { it in 17.5..35.0 }
        val t12 = telemetry.system12vTempC
        val t24 = telemetry.system24vTempC
        val peakTempC = telemetry.peakInverterTempC
        val yieldKwh = telemetry.todayYieldKwh

        // 1. Independent Offline / Disconnect checks
        if (telemetry.system12vOffline || telemetry.system24vOffline || telemetry.isOffline) {
            val offlineLabel = when {
                telemetry.system12vOffline && telemetry.system24vOffline -> "Hệ 12V và Hòa lưới 24V"
                telemetry.system12vOffline -> "Hệ 12V (HỆ CỎ 12V)"
                telemetry.system24vOffline -> "Máy Hòa lưới 24V"
                else -> telemetry.deviceName ?: "thiết bị điện mặt trời"
            }
            alerts += SolarSmartAlert(
                id = "alert_offline",
                title = "Mất kết nối: $offlineLabel",
                message = "Phát hiện $offlineLabel đang ở trạng thái ngoại tuyến. Kiểm tra Wi-Fi bộ logger và nguồn cấp thiết bị.",
                spokenMessage = "Cảnh báo VTSOLAR: $offlineLabel đang mất kết nối ngoại tuyến. Vui lòng kiểm tra Wi-Fi và nguồn thiết bị.",
                severity = SolarAlertSeverity.CRITICAL,
            )
        }

        // 2. Independent 12V System Low Battery Check (HỆ CỎ 12V -> PIN LƯU TRỮ, default < 11.7V)
        if (v12 != null && v12 < settings.lowBattery12vThresholdV.toDouble()) {
            val isCritical12 = v12 <= settings.lowBattery12vThresholdV.toDouble() - 0.5
            val voltStr = formatOneDecimal(v12)
            val threshStr = formatOneDecimal(settings.lowBattery12vThresholdV.toDouble())
            alerts += SolarSmartAlert(
                id = "alert_low_battery_12v",
                title = if (isCritical12) "Bình hệ 12V cạn sâu ($voltStr V)" else "Bình hệ 12V xuống thấp ($voltStr V)",
                message = "Cảnh báo VTSOLAR: Bình lưu trữ hệ 12V đang xuống thấp, hiện còn ${voltStr}V (ngưỡng cài đặt ${threshStr}V). Hãy ngắt bớt tải để bảo vệ bình.",
                spokenMessage = "Cảnh báo VTSOLAR: Bình lưu trữ hệ 12 vôn đang xuống thấp, hiện còn $voltStr vôn.",
                severity = if (isCritical12) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }

        // 3. Independent 24V Grid-Tie System Low Battery Check (HÒA LƯỚI -> ĐẦU VÀO DC, default < 24.0V)
        if (v24 != null && v24 < settings.lowBattery24vThresholdV.toDouble()) {
            val isCritical24 = v24 <= settings.lowBattery24vThresholdV.toDouble() - 0.8
            val voltStr = formatOneDecimal(v24)
            val threshStr = formatOneDecimal(settings.lowBattery24vThresholdV.toDouble())
            alerts += SolarSmartAlert(
                id = "alert_low_battery_24v",
                title = if (isCritical24) "Pin hệ 24V hòa lưới yếu nghiêm trọng ($voltStr V)" else "Nguồn pin hệ 24V hòa lưới yếu ($voltStr V)",
                message = "Cảnh báo VTSOLAR: Nguồn pin hệ 24V của máy hòa lưới đang yếu, hiện còn ${voltStr}V (ngưỡng cài đặt ${threshStr}V). Nên giảm công suất xả hòa lưới.",
                spokenMessage = "Cảnh báo VTSOLAR: Nguồn pin hệ 24 vôn của máy hòa lưới đang yếu, hiện còn $voltStr vôn.",
                severity = if (isCritical24) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }

        // 4. Independent High Temperature Check for 12V & 24V Machines (default >= 55°C)
        if (t12 != null && t12 >= settings.highTempThresholdC) {
            val isCrit = t12 >= settings.highTempThresholdC + 5
            val tempStr = formatCleanNumber(t12)
            alerts += SolarSmartAlert(
                id = "alert_high_temp_12v",
                title = "Máy hệ 12V quá nhiệt ($tempStr°C)",
                message = "Nhiệt độ máy Hệ 12V đo được $tempStr°C đã vượt ngưỡng ${settings.highTempThresholdC}°C. Hãy giảm tải và kiểm tra quạt tản nhiệt.",
                spokenMessage = "Cảnh báo VTSOLAR: Máy sạc hệ 12 vôn đang nóng $tempStr độ C, vượt ngưỡng ${settings.highTempThresholdC} độ C.",
                severity = if (isCrit) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }
        if (t24 != null && t24 >= settings.highTempThresholdC) {
            val isCrit = t24 >= settings.highTempThresholdC + 5
            val tempStr = formatCleanNumber(t24)
            alerts += SolarSmartAlert(
                id = "alert_high_temp_24v",
                title = "Máy Hòa lưới 24V quá nhiệt ($tempStr°C)",
                message = "Nhiệt độ máy Hòa lưới 24V đo được $tempStr°C đã vượt ngưỡng ${settings.highTempThresholdC}°C. Hãy giảm công suất tải và kiểm tra tản nhiệt.",
                spokenMessage = "Cảnh báo VTSOLAR: Biến tần hòa lưới 24 vôn đang nóng $tempStr độ C, vượt ngưỡng ${settings.highTempThresholdC} độ C.",
                severity = if (isCrit) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }
        if (t12 == null && t24 == null && peakTempC != null && peakTempC >= settings.highTempThresholdC) {
            val isCrit = peakTempC >= settings.highTempThresholdC + 5
            val tempStr = formatCleanNumber(peakTempC)
            alerts += SolarSmartAlert(
                id = "alert_high_temp",
                title = "Biến tần nhiệt độ cao ($tempStr°C)",
                message = "Nhiệt độ biến tần đo được $tempStr°C đã vượt ngưỡng cảnh báo ${settings.highTempThresholdC}°C. Hãy giảm tải và kiểm tra quạt làm mát.",
                spokenMessage = "Cảnh báo VTSOLAR: Biến tần đang nóng $tempStr độ C, vượt ngưỡng ${settings.highTempThresholdC} độ C.",
                severity = if (isCrit) SolarAlertSeverity.CRITICAL else SolarAlertSeverity.WARNING,
            )
        }

        // 5. Sunny Weather vs Abnormally Low PV Output check
        val isSunnyWeather = weather != null &&
            (weather.condition == SolarWeatherCondition.CLEAR_SUNNY || weather.condition == SolarWeatherCondition.PARTLY_CLOUDY)
        if (!telemetry.isOffline && isPeakSunWindow && isSunnyWeather && pvW != null && pvW < 20.0) {
            val pvStr = formatCleanNumber(pvW)
            alerts += SolarSmartAlert(
                id = "alert_low_pv_sunny",
                title = "Nắng tốt nhưng thu PV thấp bất thường ($pvStr W)",
                message = "Thời tiết đang ${weather?.description?.lowercase(Locale.ROOT)} (${weather?.temperatureCelsius}°C) vào giờ nắng cao điểm, nhưng công suất thu PV chỉ đạt $pvStr W. Hãy kiểm tra cầu dao DC, giắc MC4 hoặc bóng che tấm pin.",
                spokenMessage = "Lưu ý bất thường: Trời đang nắng đẹp nhưng công suất thu pin mặt trời chỉ đạt $pvStr oát. Bạn nên kiểm tra cầu dao hoặc bóng che tấm pin.",
                severity = SolarAlertSeverity.WARNING,
            )
        }

        val overallSeverity = when {
            alerts.any { it.severity == SolarAlertSeverity.CRITICAL } -> SolarAlertSeverity.CRITICAL
            alerts.any { it.severity == SolarAlertSeverity.WARNING } -> SolarAlertSeverity.WARNING
            else -> SolarAlertSeverity.NORMAL
        }

        val isSolarIotSource = telemetry.sourceSystem == SolarSystemPage.SOLAR_IOT
        val headline = when (overallSeverity) {
            SolarAlertSeverity.CRITICAL -> "Phát hiện ${alerts.size} cảnh báo cần xử lý ngay"
            SolarAlertSeverity.WARNING -> "Hệ thống có ${alerts.size} điểm cần lưu ý"
            SolarAlertSeverity.NORMAL -> if (isSolarIotSource) {
                "Hệ Độc Lập 3KW (Solar IOT) vận hành ổn định"
            } else {
                "Cả hai hệ 12V & 24V vận hành ổn định"
            }
        }

        // Natural Vietnamese overview separating 12V/24V or Solar IOT 3KW readings
        val overviewParts = mutableListOf<String>()
        if (isSolarIotSource) {
            val loadW = telemetry.loadPowerW
            if (pvW != null || loadW != null) {
                val seg = buildString {
                    if (pvW != null) append("Công suất thu PV đạt ${formatCleanNumber(pvW)} W")
                    if (pvW != null && loadW != null) append(", tải sử dụng ${formatCleanNumber(loadW)} W")
                    else if (loadW != null) append("Tải sử dụng hiện đạt ${formatCleanNumber(loadW)} W")
                    append(".")
                }
                overviewParts += seg
            }
            telemetry.batteryVoltageV?.let { battV ->
                val ampPart = telemetry.batteryAmpA?.let { ", dòng ${formatOneDecimal(it)}A" } ?: ""
                val socPart = telemetry.batteryPercent?.let { " ($it%)" } ?: ""
                overviewParts += "Ắc quy / Pin lưu trữ đạt ${formatOneDecimal(battV)}V$ampPart$socPart."
            }
            telemetry.cellDiffMv?.let { diffMv ->
                overviewParts += "Độ lệch cell tối đa ${formatCleanNumber(diffMv)} mV."
            }
            if (peakTempC != null) {
                overviewParts += "Nhiệt độ máy/BMS ${formatCleanNumber(peakTempC)}°C."
            }
        } else {
            if (pvW != null || gridW != null) {
                val powerSegment = buildString {
                    if (pvW != null) append("Công suất thu PV hiện đạt ${formatCleanNumber(pvW)} W")
                    if (pvW != null && gridW != null) append(", hòa lưới ${formatCleanNumber(gridW)} W")
                    else if (gridW != null) append("Công suất hòa lưới hiện đạt ${formatCleanNumber(gridW)} W")
                    append(".")
                }
                overviewParts += powerSegment
            }
            if (v12 != null) {
                val state12 = classifyVoltageState(v12, settings.lowBattery12vThresholdV, 12.6, 13.4)
                val temp12Part = t12?.let { ", máy ${formatCleanNumber(it)}°C" } ?: ""
                overviewParts += "Hệ 12V: bình lưu trữ ${formatOneDecimal(v12)}V$temp12Part ($state12)."
            }
            if (v24 != null) {
                val state24 = classifyVoltageState(v24, settings.lowBattery24vThresholdV, 25.2, 26.8)
                val temp24Part = t24?.let { ", máy ${formatCleanNumber(it)}°C" } ?: ""
                overviewParts += "Hòa lưới 24V: đầu vào DC ${formatOneDecimal(v24)}V$temp24Part ($state24)."
            }
            if (v12 == null && v24 == null && peakTempC != null) {
                overviewParts += "Nhiệt độ biến tần ${formatCleanNumber(peakTempC)}°C."
            }
        }
        if (yieldKwh != null) {
            val cleanSavings = telemetry.todaySavingsText
                ?.trim()
                ?.takeIf {
                    it.isNotEmpty() &&
                        !it.equals("null", ignoreCase = true) &&
                        !it.equals("undefined", ignoreCase = true)
                }
            val savingsPart = cleanSavings?.let { " (tiết kiệm $it)" } ?: ""
            overviewParts += "Sản lượng hôm nay đạt ${formatTwoDecimals(yieldKwh)} kWh$savingsPart."
        }
        if (weather != null) {
            overviewParts += "Thời tiết hiện tại ${weather.temperatureCelsius}°C, ${weather.description.lowercase(Locale.ROOT)}."
        }

        val recommendations = buildLoadRecommendations(
            telemetry = telemetry,
            weather = weather,
            settings = settings,
            isDaytime = isDaytime,
            isPeakSunWindow = isPeakSunWindow,
            v12 = v12,
            v24 = v24,
            peakTempC = peakTempC,
            alerts = alerts,
        )

        val spoken = buildSpokenReport(
            telemetry = telemetry,
            weather = weather,
            v12 = v12,
            v24 = v24,
            t12 = t12,
            t24 = t24,
            peakTempC = peakTempC,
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

    private fun classifyVoltageState(
        voltage: Double,
        lowThresholdV: Float,
        healthyV: Double,
        fullV: Double,
    ): String {
        return when {
            voltage < lowThresholdV -> "dưới ngưỡng bảo vệ"
            voltage >= fullV -> "đang sạc đầy rất tốt"
            voltage >= healthyV -> "khỏe mạnh"
            else -> "mức trung bình, đang xả nhẹ"
        }
    }

    private fun buildLoadRecommendations(
        telemetry: SolarTelemetrySnapshot,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        isDaytime: Boolean,
        isPeakSunWindow: Boolean,
        v12: Double?,
        v24: Double?,
        peakTempC: Double?,
        alerts: List<SolarSmartAlert>,
    ): List<String> {
        val tips = mutableListOf<String>()
        val pvW = telemetry.pvPowerW ?: 0.0
        val gridW = telemetry.gridPowerW ?: 0.0
        val totalSolarW = maxOf(pvW, gridW)

        val is12vLow = v12 != null && v12 < settings.lowBattery12vThresholdV + 0.25
        val is24vLow = v24 != null && v24 < settings.lowBattery24vThresholdV + 0.4

        if (telemetry.system12vOffline || telemetry.system24vOffline || telemetry.isOffline) {
            tips += "Kiểm tra lại kết nối Wi-Fi bộ logger và nguồn AC/DC của thiết bị ngoại tuyến trước khi đóng tải mới."
        }
        if (peakTempC != null && peakTempC >= settings.highTempThresholdC - 5) {
            tips += "Biến tần đang ấm (${formatCleanNumber(peakTempC)}°C): hạn chế chạy đồng thời thiết bị công suất lớn và đảm bảo khe tản nhiệt thông thoáng."
        }
        if (is12vLow) {
            tips += "Bình hệ 12V đang thấp (${formatOneDecimal(v12!!)}V): giảm bớt tải 12V để tránh xả sâu làm chai bình."
        }
        if (is24vLow) {
            tips += "Nguồn DC hệ 24V hòa lưới đang xuống thấp (${formatOneDecimal(v24!!)}V): nên hạ công suất bám tải hoặc chờ nắng để sạc hồi phục."
        }
        if (!is12vLow && !is24vLow) {
            if (isDaytime && totalSolarW >= 250.0 &&
                (weather == null || weather.condition == SolarWeatherCondition.CLEAR_SUNNY || weather.condition == SolarWeatherCondition.PARTLY_CLOUDY)
            ) {
                tips += "Nguồn nắng và công suất phát đang dồi dào (${formatCleanNumber(totalSolarW)}W): thời điểm lý tưởng chạy thêm máy giặt, bơm nước hoặc bình nóng lạnh."
            } else if (!isDaytime) {
                tips += "Đang là buổi tối (thu PV bằng 0W): nên ưu tiên tải gia dụng nhẹ để giữ dung lượng bình 12V và 24V ổn định tới sáng."
            } else if (weather != null && (weather.condition == SolarWeatherCondition.CLOUDY || weather.condition == SolarWeatherCondition.RAINY || weather.condition == SolarWeatherCondition.THUNDERSTORM)) {
                tips += "Trời đang ${weather.description.lowercase(Locale.ROOT)}: công suất mặt trời giảm tự nhiên, nên cân đối dùng thiết bị vừa và nhỏ."
            } else if (isPeakSunWindow && totalSolarW in 20.0..249.0) {
                tips += "Hệ thống thu ổn định ở mức trung bình (${formatCleanNumber(totalSolarW)}W): phù hợp nuôi quạt, đèn, TV và tủ lạnh."
            }
        }

        if (alerts.none { it.id == "alert_low_pv_sunny" } && tips.isEmpty()) {
            tips += "Các thông số hệ 12V và 24V đang cân bằng — tiếp tục duy trì chế độ sử dụng tải hiện tại."
        }
        return tips
    }

    private fun buildSpokenReport(
        telemetry: SolarTelemetrySnapshot,
        weather: SolarWeatherInfo?,
        v12: Double?,
        v24: Double?,
        t12: Double?,
        t24: Double?,
        peakTempC: Double?,
        overallSeverity: SolarAlertSeverity,
        alerts: List<SolarSmartAlert>,
        primaryRecommendation: String?,
    ): String {
        return buildString {
            append("Báo cáo trợ lý AI VTSOLAR. ")
            when (overallSeverity) {
                SolarAlertSeverity.CRITICAL -> append("Chú ý! Hệ thống đang có cảnh báo quan trọng. ")
                SolarAlertSeverity.WARNING -> append("Hệ thống có điểm cần lưu ý. ")
                SolarAlertSeverity.NORMAL -> append("Cả hai hệ thống điện mặt trời 12 vôn và hòa lưới 24 vôn đang hoạt động ổn định. ")
            }
            alerts.forEach { alert ->
                append(alert.spokenMessage)
                append(" ")
            }
            telemetry.pvPowerW?.let {
                append("Công suất thu PV hiện đạt ${formatCleanNumber(it)} W. ")
            }
            telemetry.gridPowerW?.let {
                append("Công suất hòa lưới là ${formatCleanNumber(it)} W. ")
            }
            if (v12 != null) {
                append("Bình lưu trữ hệ 12 vôn đạt ${formatOneDecimal(v12)} V")
                if (t12 != null) append(", nhiệt độ máy ${formatCleanNumber(t12)}°C")
                append(". ")
            }
            if (v24 != null) {
                append("Nguồn DC hệ 24 vôn hòa lưới đạt ${formatOneDecimal(v24)} V")
                if (t24 != null) append(", nhiệt độ máy ${formatCleanNumber(t24)}°C")
                append(". ")
            }
            if (t12 == null && t24 == null && peakTempC != null) {
                append("Nhiệt độ biến tần là ${formatCleanNumber(peakTempC)}°C. ")
            }
            weather?.let {
                append("Thời tiết bên ngoài ${it.temperatureCelsius}°C, ${it.description.lowercase(Locale.ROOT)}. ")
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
