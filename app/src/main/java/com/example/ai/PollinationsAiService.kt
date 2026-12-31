package com.example.ai

import com.example.util.SolarWeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class SolarAiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isOnlineSource: Boolean = true,
)

data class OnlineAiResponse(
    val text: String,
    val isOnline: Boolean,
)

/**
 * Free, zero-API-key Online Solar AI Assistant powered by public Pollinations AI
 * (`https://text.pollinations.ai/` — POST JSON primary, GET URL-encoded fallback)
 * with seamless on-device offline fallback whenever the device has no internet access.
 */
object PollinationsAiService {

    private const val ENDPOINT_BASE = "https://text.pollinations.ai/"
    private const val CONNECT_TIMEOUT_MS = 10_000
    private const val READ_TIMEOUT_MS = 22_000
    private const val USER_AGENT = "VTSOLAR-Android/3.0"

    private const val SYSTEM_PROMPT =
        "Bạn là nữ trợ lý kỹ thuật điện mặt trời thân thiện của ứng dụng VTSOLAR. " +
            "Hãy nói chuyện tự nhiên, gần gũi, nhẹ nhàng bằng tiếng Việt như một người bạn am hiểu kỹ thuật " +
            "(xưng 'em' và gọi người dùng là 'anh/chị' hoặc 'bạn'). " +
            "Trả lời súc tích, rõ ràng trong 3 đến 5 câu, không dùng ký hiệu markdown phức tạp (không dùng dấu ** hay #), " +
            "dựa chính xác trên số liệu thực tế và thời tiết được cung cấp để nhận xét tình trạng hệ thống và gợi ý bật/giảm tải hợp lý."

    /**
     * Generates a warm, natural Vietnamese overview & load recommendation based on live telemetry
     * and Open-Meteo weather. Falls back cleanly to [offlineReport] if offline or timed out.
     */
    suspend fun generateLiveSummary(
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        offlineReport: SolarAiAnalysisReport,
    ): OnlineAiResponse = withContext(Dispatchers.IO) {
        val contextBlock = buildLiveContextBlock(telemetry, weather, settings)
        val userPrompt = buildString {
            appendLine("Dưới đây là thông số trực tiếp vừa đọc từ hệ thống điện mặt trời VTSOLAR:")
            appendLine(contextBlock)
            if (offlineReport.activeAlerts.isNotEmpty()) {
                appendLine("Cảnh báo đang kích hoạt:")
                offlineReport.activeAlerts.forEach { alert ->
                    appendLine("- ${alert.title}: ${alert.message}")
                }
            }
            append(
                "Hãy đưa ra một nhận xét ngắn gọn, tự nhiên bằng tiếng Việt về tình hình phát điện, " +
                    "bình lưu trữ, nhiệt độ biến tần và gợi ý cụ thể nên bật hay giảm thiết bị tải nào lúc này.",
            )
        }

        val onlineText = callPollinations(
            systemPrompt = SYSTEM_PROMPT,
            userPrompt = userPrompt,
            history = emptyList(),
        )

        if (!onlineText.isNullOrBlank()) {
            OnlineAiResponse(text = cleanReplyText(onlineText), isOnline = true)
        } else {
            val fallback = buildString {
                append(offlineReport.overviewSummary)
                val firstTip = offlineReport.loadRecommendations.firstOrNull()
                if (!firstTip.isNullOrBlank()) {
                    append(" ")
                    append(firstTip)
                }
            }
            OnlineAiResponse(text = fallback, isOnline = false)
        }
    }

    /**
     * Answers a free-form user question about their solar system using Pollinations AI with full
     * live telemetry + weather context, falling back to a smart offline answer if unreachable.
     */
    suspend fun askQuestion(
        question: String,
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        offlineReport: SolarAiAnalysisReport,
        recentMessages: List<SolarAiChatMessage>,
    ): OnlineAiResponse = withContext(Dispatchers.IO) {
        val cleanQuestion = question.trim()
        val contextBlock = buildLiveContextBlock(telemetry, weather, settings)
        val userPrompt = buildString {
            appendLine("[Thông số hệ thống hiện tại]")
            appendLine(contextBlock)
            appendLine()
            append("Câu hỏi của người dùng: ")
            append(cleanQuestion)
        }

        val onlineText = callPollinations(
            systemPrompt = SYSTEM_PROMPT,
            userPrompt = userPrompt,
            history = recentMessages.takeLast(4),
        )

        if (!onlineText.isNullOrBlank()) {
            OnlineAiResponse(text = cleanReplyText(onlineText), isOnline = true)
        } else {
            OnlineAiResponse(
                text = buildOfflineQuestionFallback(cleanQuestion, telemetry, weather, settings, offlineReport),
                isOnline = false,
            )
        }
    }

    private fun buildLiveContextBlock(
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
    ): String {
        val timeFmt = SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        }
        val nowStr = timeFmt.format(Date())

        return buildString {
            appendLine("- Thời gian hiện tại (Việt Nam): $nowStr")
            if (telemetry != null && telemetry.hasAnyData) {
                telemetry.deviceName?.let { appendLine("- Thiết bị: $it") }
                telemetry.statusLabel?.let { appendLine("- Trạng thái: $it") }
                telemetry.pvPowerW?.let { appendLine("- Công suất Thu PV: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.gridPowerW?.let { appendLine("- Công suất Hòa lưới: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.inverterPowerW?.let { appendLine("- Công suất Biến tần: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.batteryVoltageV?.takeIf { it > 0.5 }?.let { v ->
                    val pctPart = telemetry.batteryPercent?.let { " ($it%)" } ?: ""
                    val ampPart = telemetry.batteryAmpA?.let { ", dòng ${SolarAiEngine.formatOneDecimal(it)} A" } ?: ""
                    appendLine("- Pin lưu trữ: ${SolarAiEngine.formatOneDecimal(v)} V$pctPart$ampPart")
                } ?: telemetry.batteryPercent?.let {
                    appendLine("- Mức pin/tín hiệu hiển thị: $it%")
                }
                telemetry.inverterTempC?.let { appendLine("- Nhiệt độ biến tần: ${SolarAiEngine.formatCleanNumber(it)}°C") }
                telemetry.todayYieldKwh?.let { appendLine("- Sản lượng hôm nay: ${SolarAiEngine.formatTwoDecimals(it)} kWh") }
                telemetry.todaySavingsText?.let { appendLine("- Tiền tiết kiệm hôm nay: $it") }
            } else {
                appendLine("- Thông số thiết bị: Chưa đọc được trên trang hiện tại.")
            }
            if (weather != null) {
                appendLine("- Thời tiết khu vực: ${weather.temperatureCelsius}°C, ${weather.description}")
            }
            appendLine("- Ngưỡng bảo vệ người dùng đặt: Pin yếu ≤ ${SolarAiEngine.formatOneDecimal(settings.lowBatteryThresholdV.toDouble())}V, Quá nhiệt ≥ ${settings.highTempThresholdC}°C")
        }.trim()
    }

    private fun callPollinations(
        systemPrompt: String,
        userPrompt: String,
        history: List<SolarAiChatMessage>,
    ): String? {
        // 1. Primary: POST JSON to https://text.pollinations.ai/
        val postResult = runCatching {
            val messages = JSONArray().apply {
                put(JSONObject().put("role", "system").put("content", systemPrompt))
                history.forEach { msg ->
                    put(
                        JSONObject()
                            .put("role", if (msg.isUser) "user" else "assistant")
                            .put("content", msg.text),
                    )
                }
                put(JSONObject().put("role", "user").put("content", userPrompt))
            }
            val payload = JSONObject()
                .put("messages", messages)
                .put("model", "openai")
                .put("private", true)
                .put("seed", (System.currentTimeMillis() / 1000L).toInt())

            val conn = (URL(ENDPOINT_BASE).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "text/plain, application/json")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            try {
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                    writer.flush()
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    readAllText(conn)
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()

        if (!postResult.isNullOrBlank()) {
            return extractTextIfJsonWrapped(postResult)
        }

        // 2. Fallback: GET URL-encoded prompt to https://text.pollinations.ai/<prompt>
        val getResult = runCatching {
            val compactPrompt = "$systemPrompt\n\n$userPrompt".take(1600)
            val encoded = URLEncoder.encode(compactPrompt, "UTF-8").replace("+", "%20")
            val getUrl = "${ENDPOINT_BASE}${encoded}?model=openai&private=true"
            val conn = (URL(getUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                setRequestProperty("Accept", "text/plain")
                setRequestProperty("User-Agent", USER_AGENT)
            }
            try {
                val code = conn.responseCode
                if (code in 200..299) {
                    readAllText(conn)
                } else {
                    null
                }
            } finally {
                conn.disconnect()
            }
        }.getOrNull()

        return getResult?.takeIf { it.isNotBlank() }?.let { extractTextIfJsonWrapped(it) }
    }

    private fun readAllText(conn: HttpURLConnection): String {
        val stream = conn.inputStream ?: return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            reader.readText()
        }.trim()
    }

    private fun extractTextIfJsonWrapped(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            runCatching {
                val obj = JSONObject(trimmed)
                val choices = obj.optJSONArray("choices")
                if (choices != null && choices.length() > 0) {
                    val content = choices.optJSONObject(0)
                        ?.optJSONObject("message")
                        ?.optString("content")
                    if (!content.isNullOrBlank()) return content.trim()
                }
                val direct = obj.optString("text").ifBlank { obj.optString("response") }
                if (direct.isNotBlank()) return direct.trim()
            }
        }
        return trimmed
    }

    private fun cleanReplyText(raw: String): String {
        return raw
            .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
            .replace(Regex("(?m)^#+\\s*"), "")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun buildOfflineQuestionFallback(
        question: String,
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        offlineReport: SolarAiAnalysisReport,
    ): String {
        val q = question.lowercase(Locale.ROOT)
        val battV = telemetry?.batteryVoltageV?.takeIf { it > 3.0 }
        val pvW = telemetry?.pvPowerW
        val gridW = telemetry?.gridPowerW
        val tempC = telemetry?.inverterTempC

        return when {
            q.contains("pin") || q.contains("bình") || q.contains("bao lâu") || q.contains("vôn") || q.contains("volt") -> {
                if (battV != null) {
                    val margin = battV - settings.lowBatteryThresholdV
                    val voltStr = SolarAiEngine.formatOneDecimal(battV)
                    val threshStr = SolarAiEngine.formatOneDecimal(settings.lowBatteryThresholdV.toDouble())
                    if (margin <= 0.2) {
                        "Hiện kết nối AI online đang tạm gián đoạn nên em phân tích nhanh tại chỗ nhé: bình đang ở $voltStr V, đã rất sát ngưỡng bảo vệ $threshStr V rồi. Bạn nên tắt bớt tải lớn để tránh xả sâu gây chai bình."
                    } else if (margin >= 1.2) {
                        "Em kiểm tra nhanh ngoại tuyến thấy bình lưu trữ đang rất khỏe ở mức $voltStr V (cao hơn ngưỡng bảo vệ $threshStr V). Với các thiết bị gia dụng nhẹ như quạt, đèn, TV thì vẫn dùng thoải mái thêm nhiều giờ nữa."
                    } else {
                        "Bình lưu trữ hiện đạt $voltStr V (ngưỡng an toàn cài đặt là $threshStr V). Mức này còn dùng ổn cho tải nhẹ như đèn và quạt khoảng vài tiếng, nhưng nên hạn chế bật tải công suất cao nhé."
                    }
                } else {
                    "Hiện em chưa thấy thông số điện áp bình lưu trữ trên màn hình đang mở. Bạn hãy quay về thẻ thiết bị có mục PIN LƯU TRỮ rồi bấm làm mới để em tính kỹ hơn nhé."
                }
            }
            q.contains("nhiệt") || q.contains("nóng") || q.contains("quạt") -> {
                if (tempC != null) {
                    val tempStr = SolarAiEngine.formatCleanNumber(tempC)
                    if (tempC >= settings.highTempThresholdC) {
                        "Biến tần hiện đang ở $tempStr°C, đã chạm ngưỡng cảnh báo ${settings.highTempThresholdC}°C. Bạn nên giảm bớt tải công suất lớn và kiểm tra quạt tản nhiệt ngay nhé."
                    } else {
                        "Nhiệt độ biến tần hiện đang là $tempStr°C (dưới ngưỡng cảnh báo ${settings.highTempThresholdC}°C), máy chạy khá mát mẻ và an toàn."
                    }
                } else {
                    "Hiện chưa đọc được nhiệt độ biến tần trên màn hình. Bạn bấm nút làm mới ở góc trên để em quét lại nhé."
                }
            }
            q.contains("tải") || q.contains("bật") || q.contains("dùng gì") || q.contains("máy giặt") || q.contains("bơm") -> {
                val tip = offlineReport.loadRecommendations.firstOrNull()
                    ?: "Hệ thống đang vận hành ổn định, bạn có thể dùng các thiết bị gia dụng cơ bản phù hợp công suất hiện có."
                val powerNote = when {
                    pvW != null && gridW != null -> "Hiện thu PV đạt ${SolarAiEngine.formatCleanNumber(pvW)} W và hòa lưới ${SolarAiEngine.formatCleanNumber(gridW)} W. "
                    pvW != null -> "Hiện thu PV đạt ${SolarAiEngine.formatCleanNumber(pvW)} W. "
                    else -> ""
                }
                "${powerNote}${tip}"
            }
            q.contains("thời tiết") || q.contains("nắng") || q.contains("mưa") -> {
                if (weather != null) {
                    "Thời tiết khu vực hiện tại là ${weather.temperatureCelsius}°C, ${weather.description.lowercase(Locale.ROOT)}. ${offlineReport.loadRecommendations.firstOrNull().orEmpty()}"
                } else {
                    "Đang cập nhật dữ liệu thời tiết Open-Meteo, bạn bấm nút làm mới để tải lại nhé."
                }
            }
            else -> {
                "Kết nối AI trực tuyến đang tạm bận nên em tóm tắt nhanh tại chỗ: ${offlineReport.overviewSummary} ${offlineReport.loadRecommendations.firstOrNull().orEmpty()}"
            }
        }
    }
}
