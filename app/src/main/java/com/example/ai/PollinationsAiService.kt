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
 * (`https://text.pollinations.ai/openai` — OpenAI-compatible POST JSON primary with
 * GET URL-encoded fallback) and seamless on-device offline fallback whenever offline.
 */
object PollinationsAiService {

    private const val ENDPOINT_OPENAI = "https://text.pollinations.ai/openai"
    private const val ENDPOINT_GET_FALLBACK = "https://text.pollinations.ai/"
    private const val TIMEOUT_MS = 25_000
    private const val USER_AGENT = "Mozilla/5.0"

    private const val SYSTEM_PROMPT =
        "Bạn là nữ trợ lý kỹ thuật điện mặt trời thân thiện của ứng dụng VTSOLAR. " +
            "Hãy nói chuyện tự nhiên, gần gũi, nhẹ nhàng bằng tiếng Việt như một người bạn am hiểu kỹ thuật " +
            "(xưng 'em' và gọi người dùng là 'anh/chị' hoặc 'bạn'). " +
            "Trả lời súc tích, rõ ràng trong 3 đến 5 câu, không dùng ký hiệu markdown phức tạp (không dùng dấu ** hay #), " +
            "kết hợp chính xác Hồ sơ hệ thống thực tế của người dùng cùng thông số trực tiếp từ WebView và thời tiết để " +
            "nhận xét tình trạng hai hệ 12V/24V và gợi ý bật/giảm thiết bị tải hợp lý."

    /**
     * Generates a warm, natural Vietnamese overview & load recommendation based on user's
     * saved system profile, live telemetry, and Open-Meteo weather. Falls back cleanly to
     * [offlineReport] if offline or timed out.
     */
    suspend fun generateLiveSummary(
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        systemProfile: String,
        offlineReport: SolarAiAnalysisReport,
    ): OnlineAiResponse = withContext(Dispatchers.IO) {
        val contextBlock = buildLiveContextBlock(telemetry, weather, settings, systemProfile)
        val userPrompt = buildString {
            appendLine("Dưới đây là hồ sơ hệ thống và thông số trực tiếp vừa đọc từ ứng dụng VTSOLAR:")
            appendLine(contextBlock)
            if (offlineReport.activeAlerts.isNotEmpty()) {
                appendLine("Cảnh báo đang kích hoạt:")
                offlineReport.activeAlerts.forEach { alert ->
                    appendLine("- ${alert.title}: ${alert.message}")
                }
            }
            append(
                "Hãy đưa ra một nhận xét ngắn gọn, tự nhiên bằng tiếng Việt dựa trên hồ sơ hệ thống và số liệu thực tế về " +
                    "tình hình phát điện, bình lưu trữ 12V/24V, nhiệt độ biến tần và gợi ý cụ thể nên bật hay giảm thiết bị tải nào lúc này.",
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
     * user system profile + live telemetry + weather context, falling back offline if unreachable.
     */
    suspend fun askQuestion(
        question: String,
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        systemProfile: String,
        offlineReport: SolarAiAnalysisReport,
        recentMessages: List<SolarAiChatMessage>,
    ): OnlineAiResponse = withContext(Dispatchers.IO) {
        val cleanQuestion = question.trim()
        val contextBlock = buildLiveContextBlock(telemetry, weather, settings, systemProfile)
        val userPrompt = buildString {
            appendLine("[Hồ sơ & Thông số hệ thống hiện tại]")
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
        systemProfile: String,
    ): String {
        val timeFmt = SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        }
        val nowStr = timeFmt.format(Date())
        val trimmedProfile = systemProfile.trim().ifBlank { DEFAULT_SOLAR_SYSTEM_PROFILE }

        return buildString {
            appendLine("[Hồ sơ hệ thống của người dùng]")
            appendLine(trimmedProfile)
            appendLine()
            appendLine("[Thông số trực tiếp từ WebView & Thời tiết]")
            appendLine("- Thời gian hiện tại (Việt Nam): $nowStr")
            if (telemetry != null && telemetry.hasAnyData) {
                telemetry.deviceName?.let { appendLine("- Thiết bị giám sát: $it") }
                telemetry.statusLabel?.let { appendLine("- Trạng thái chung: $it") }
                telemetry.pvPowerW?.let { appendLine("- Công suất Thu PV tổng: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.gridPowerW?.let { appendLine("- Công suất Hòa lưới tổng: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.system12vVoltageV?.let { v12 ->
                    val temp12 = telemetry.system12vTempC?.let { ", nhiệt độ máy ${SolarAiEngine.formatCleanNumber(it)}°C" } ?: ""
                    val amp12 = telemetry.system12vAmpA?.let { ", dòng ${SolarAiEngine.formatOneDecimal(it)}A" } ?: ""
                    appendLine("- Hệ sạc 12V (HỆ CỎ 12V): Pin lưu trữ ${SolarAiEngine.formatOneDecimal(v12)} V$amp12$temp12")
                }
                telemetry.system24vVoltageV?.let { v24 ->
                    val temp24 = telemetry.system24vTempC?.let { ", nhiệt độ máy ${SolarAiEngine.formatCleanNumber(it)}°C" } ?: ""
                    val amp24 = telemetry.system24vAmpA?.let { ", dòng ${SolarAiEngine.formatOneDecimal(it)}A" } ?: ""
                    val p24 = telemetry.system24vPowerW?.let { ", công suất ${SolarAiEngine.formatCleanNumber(it)} W" } ?: ""
                    appendLine("- Máy Hòa lưới 24V (HÒA LƯỚI): Đầu vào DC ${SolarAiEngine.formatOneDecimal(v24)} V$amp24$p24$temp24")
                }
                if (telemetry.system12vTempC == null && telemetry.system24vTempC == null) {
                    telemetry.inverterTempC?.let { appendLine("- Nhiệt độ biến tần: ${SolarAiEngine.formatCleanNumber(it)}°C") }
                }
                telemetry.todayYieldKwh?.let { appendLine("- Sản lượng hôm nay: ${SolarAiEngine.formatTwoDecimals(it)} kWh") }
                val cleanSavings = telemetry.todaySavingsText
                    ?.trim()
                    ?.takeIf {
                        it.isNotEmpty() &&
                            !it.equals("null", ignoreCase = true) &&
                            !it.equals("undefined", ignoreCase = true)
                    }
                cleanSavings?.let { appendLine("- Tiền tiết kiệm hôm nay: $it") }
            } else {
                appendLine("- Thông số thiết bị: Chưa đọc được trên trang hiện tại.")
            }
            if (weather != null) {
                appendLine("- Thời tiết khu vực: ${weather.temperatureCelsius}°C, ${weather.description}")
            }
            appendLine(
                "- Ngưỡng bảo vệ người dùng cài: Hệ 12V < ${SolarAiEngine.formatOneDecimal(settings.lowBattery12vThresholdV.toDouble())}V, " +
                    "Hòa lưới 24V < ${SolarAiEngine.formatOneDecimal(settings.lowBattery24vThresholdV.toDouble())}V, " +
                    "Quá nhiệt ≥ ${settings.highTempThresholdC}°C",
            )
        }.trim()
    }

    private fun callPollinations(
        systemPrompt: String,
        userPrompt: String,
        history: List<SolarAiChatMessage>,
    ): String? {
        // 1. Primary: OpenAI-compatible POST JSON to https://text.pollinations.ai/openai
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
                .put("model", "openai")
                .put("messages", messages)

            val conn = (URL(ENDPOINT_OPENAI).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                doInput = true
                useCaches = false
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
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
            val parsed = extractOpenAiChoiceContent(postResult)
            if (!parsed.isNullOrBlank()) return parsed
        }

        // 2. Fallback: GET URL-encoded prompt to https://text.pollinations.ai/<prompt>?model=openai
        val getResult = runCatching {
            val compactPrompt = "$systemPrompt\n\n$userPrompt".take(1800)
            val encoded = URLEncoder.encode(compactPrompt, "UTF-8").replace("+", "%20")
            val getUrl = "${ENDPOINT_GET_FALLBACK}${encoded}?model=openai"
            val conn = (URL(getUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("Accept", "text/plain, application/json")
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

        return getResult?.takeIf { it.isNotBlank() }?.let { extractOpenAiChoiceContent(it) }
    }

    private fun readAllText(conn: HttpURLConnection): String {
        val stream = conn.inputStream ?: return ""
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
            reader.readText()
        }.trim()
    }

    private fun extractOpenAiChoiceContent(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            val extracted = runCatching {
                val obj = JSONObject(trimmed)
                val choices = obj.optJSONArray("choices")
                if (choices != null && choices.length() > 0) {
                    val firstChoice = choices.optJSONObject(0)
                    val messageObj = firstChoice?.optJSONObject("message")
                    if (messageObj != null && !messageObj.isNull("content")) {
                        val content = messageObj.optString("content", "").trim()
                        if (content.isNotBlank() && !content.equals("null", ignoreCase = true)) {
                            return@runCatching content
                        }
                    }
                    if (firstChoice != null && !firstChoice.isNull("text")) {
                        val choiceText = firstChoice.optString("text", "").trim()
                        if (choiceText.isNotBlank() && !choiceText.equals("null", ignoreCase = true)) {
                            return@runCatching choiceText
                        }
                    }
                }
                val direct = when {
                    !obj.isNull("content") -> obj.optString("content", "").trim()
                    !obj.isNull("text") -> obj.optString("text", "").trim()
                    !obj.isNull("response") -> obj.optString("response", "").trim()
                    else -> ""
                }
                direct.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            }.getOrNull()
            return extracted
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
        val v12 = telemetry?.system12vVoltageV
        val v24 = telemetry?.system24vVoltageV
        val pvW = telemetry?.pvPowerW
        val gridW = telemetry?.gridPowerW
        val tempC = telemetry?.peakInverterTempC

        return when {
            q.contains("pin") || q.contains("bình") || q.contains("bao lâu") || q.contains("vôn") || q.contains("volt") || q.contains("12v") || q.contains("24v") -> {
                if (v12 != null || v24 != null) {
                    buildString {
                        append("Em kiểm tra nhanh tại chỗ cho 2 hệ của mình nhé: ")
                        if (v12 != null) {
                            val t12 = SolarAiEngine.formatOneDecimal(settings.lowBattery12vThresholdV.toDouble())
                            val s12 = SolarAiEngine.formatOneDecimal(v12)
                            append("Hệ 12V hiện còn ${s12}V (ngưỡng bảo vệ ${t12}V)")
                            append(if (v12 < settings.lowBattery12vThresholdV) " — đang yếu, nên giảm tải ngay. " else " — đang an toàn. ")
                        }
                        if (v24 != null) {
                            val t24 = SolarAiEngine.formatOneDecimal(settings.lowBattery24vThresholdV.toDouble())
                            val s24 = SolarAiEngine.formatOneDecimal(v24)
                            append("Hệ 24V hòa lưới đầu vào DC hiện đạt ${s24}V (ngưỡng bảo vệ ${t24}V)")
                            append(if (v24 < settings.lowBattery24vThresholdV) " — đang xuống thấp, nên giảm công suất xả hòa lưới." else " — vẫn còn khỏe cho tải hiện tại.")
                        }
                    }.trim()
                } else {
                    "Hiện em chưa thấy thông số bình 12V hoặc DC 24V trên màn hình đang mở. Bạn quay về Trang chủ rồi bấm làm mới để em đọc chính xác cả hai hệ nhé."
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
