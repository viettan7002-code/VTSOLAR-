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
    private const val USER_AGENT = "VTSOLAR-Android/3.1"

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
                telemetry.todaySavingsText?.let { appendLine("- Tiền tiết kiệm hôm nay: $it") }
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
