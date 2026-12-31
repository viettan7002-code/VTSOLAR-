package com.example.ai

import com.example.util.SolarWeatherInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import javax.net.ssl.SSLException

data class SolarAiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isOnlineSource: Boolean = true,
)

data class OnlineAiResponse(
    val text: String,
    val isOnline: Boolean,
    val isGeminiSource: Boolean = false,
    val errorReason: String? = null,
)

private data class GeminiCallResult(
    val text: String? = null,
    val errorReason: String? = null,
)

private data class SingleGeminiAttempt(
    val text: String? = null,
    val httpCode: Int? = null,
    val errorReason: String? = null,
)

/**
 * Online Solar AI Assistant supporting official Google Gemini REST API
 * (`https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent?key=...`
 * with automatic HTTP 404 fallback to `gemini-3.5-flash` and `gemini-2.5-flash-lite`)
 * using the user's saved API key, with transparent diagnostics and on-device offline fallback.
 */
object PollinationsAiService {

    private const val GEMINI_API_MODELS_BASE =
        "https://generativelanguage.googleapis.com/v1beta/models"
    private val GEMINI_MODEL_FALLBACK_CHAIN = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.5-flash",
        "gemini-2.5-flash-lite",
    )
    private const val GEMINI_CONNECT_TIMEOUT_MS = 15_000
    private const val GEMINI_READ_TIMEOUT_MS = 25_000

    private const val ENDPOINT_OPENAI = "https://text.pollinations.ai/openai"
    private const val ENDPOINT_GET_FALLBACK = "https://text.pollinations.ai/"
    private const val POLLINATIONS_TIMEOUT_MS = 25_000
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
     * saved system profile, live telemetry, and Open-Meteo weather. Uses Google Gemini 2.5 Flash
     * directly when [geminiApiKey] is configured, and falls back cleanly with clear diagnostics.
     */
    suspend fun generateLiveSummary(
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        systemProfile: String,
        geminiApiKey: String,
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

        val fallbackText = buildString {
            append(offlineReport.overviewSummary)
            val firstTip = offlineReport.loadRecommendations.firstOrNull()
            if (!firstTip.isNullOrBlank()) {
                append(" ")
                append(firstTip)
            }
        }

        val cleanKey = geminiApiKey.trim()
        if (cleanKey.isNotEmpty()) {
            val geminiResult = callGeminiApi(
                apiKey = cleanKey,
                systemPrompt = SYSTEM_PROMPT,
                userPrompt = userPrompt,
                history = emptyList(),
            )
            return@withContext if (!geminiResult.text.isNullOrBlank()) {
                OnlineAiResponse(
                    text = cleanReplyText(geminiResult.text),
                    isOnline = true,
                    isGeminiSource = true,
                    errorReason = null,
                )
            } else {
                OnlineAiResponse(
                    text = fallbackText,
                    isOnline = false,
                    isGeminiSource = false,
                    errorReason = geminiResult.errorReason
                        ?: "Không nhận được phản hồi từ Google Gemini. Vui lòng kiểm tra mạng hoặc API Key.",
                )
            }
        }

        // No Gemini API key yet: try public Pollinations fallback, otherwise guide user to enter key
        val onlineText = callPollinations(
            systemPrompt = SYSTEM_PROMPT,
            userPrompt = userPrompt,
            history = emptyList(),
        )
        if (!onlineText.isNullOrBlank()) {
            OnlineAiResponse(
                text = cleanReplyText(onlineText),
                isOnline = true,
                isGeminiSource = false,
                errorReason = null,
            )
        } else {
            OnlineAiResponse(
                text = fallbackText,
                isOnline = false,
                isGeminiSource = false,
                errorReason = "Chưa nhập Gemini API Key. Mở mục Cài đặt (⚙️) bên trên để dán Key và kết nối Google Gemini AI chính chủ.",
            )
        }
    }

    /**
     * Answers a free-form user question about their solar system using Google Gemini 2.5 Flash
     * (when [geminiApiKey] is provided) with full system profile + live telemetry + weather context.
     */
    suspend fun askQuestion(
        question: String,
        telemetry: SolarTelemetrySnapshot?,
        weather: SolarWeatherInfo?,
        settings: SolarAlertSettings,
        systemProfile: String,
        geminiApiKey: String,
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

        val cleanKey = geminiApiKey.trim()
        if (cleanKey.isNotEmpty()) {
            val geminiResult = callGeminiApi(
                apiKey = cleanKey,
                systemPrompt = SYSTEM_PROMPT,
                userPrompt = userPrompt,
                history = recentMessages.takeLast(6),
            )
            return@withContext if (!geminiResult.text.isNullOrBlank()) {
                OnlineAiResponse(
                    text = cleanReplyText(geminiResult.text),
                    isOnline = true,
                    isGeminiSource = true,
                    errorReason = null,
                )
            } else {
                val offlineAnswer = buildOfflineQuestionFallback(
                    cleanQuestion,
                    telemetry,
                    weather,
                    settings,
                    offlineReport,
                )
                val reason = geminiResult.errorReason
                    ?: "Không thể kết nối Google Gemini lúc này."
                OnlineAiResponse(
                    text = "$reason\n\n[Phân tích dự phòng] $offlineAnswer",
                    isOnline = false,
                    isGeminiSource = false,
                    errorReason = reason,
                )
            }
        }

        val onlineText = callPollinations(
            systemPrompt = SYSTEM_PROMPT,
            userPrompt = userPrompt,
            history = recentMessages.takeLast(4),
        )
        if (!onlineText.isNullOrBlank()) {
            OnlineAiResponse(
                text = cleanReplyText(onlineText),
                isOnline = true,
                isGeminiSource = false,
                errorReason = null,
            )
        } else {
            OnlineAiResponse(
                text = buildOfflineQuestionFallback(cleanQuestion, telemetry, weather, settings, offlineReport),
                isOnline = false,
                isGeminiSource = false,
                errorReason = "Chưa nhập Gemini API Key. Mở Cài đặt (⚙️) bên trên để dán Key và kết nối Google Gemini AI.",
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
            appendLine("[Hồ sơ hệ thống của tôi]")
            appendLine(trimmedProfile)
            appendLine()
            appendLine("[Thông số trực tiếp từ WebView & Thời tiết]")
            appendLine("- Thời gian hiện tại (Việt Nam): $nowStr")
            if (telemetry != null && telemetry.hasAnyData) {
                telemetry.deviceName?.let { appendLine("- Thiết bị giám sát: $it") }
                telemetry.statusLabel?.let { appendLine("- Trạng thái chung: $it") }
                telemetry.pvPowerW?.let { appendLine("- Thu PV: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.gridPowerW?.let { appendLine("- Hòa lưới: ${SolarAiEngine.formatCleanNumber(it)} W") }
                telemetry.system12vVoltageV?.let { v12 ->
                    val temp12 = telemetry.system12vTempC?.let { ", Nhiệt độ máy ${SolarAiEngine.formatCleanNumber(it)}°C" } ?: ""
                    val amp12 = telemetry.system12vAmpA?.let { ", dòng ${SolarAiEngine.formatOneDecimal(it)}A" } ?: ""
                    appendLine("- Pin Hệ 12V (HỆ CỎ 12V): ${SolarAiEngine.formatOneDecimal(v12)} V$amp12$temp12")
                }
                telemetry.system24vVoltageV?.let { v24 ->
                    val temp24 = telemetry.system24vTempC?.let { ", Nhiệt độ máy ${SolarAiEngine.formatCleanNumber(it)}°C" } ?: ""
                    val amp24 = telemetry.system24vAmpA?.let { ", dòng ${SolarAiEngine.formatOneDecimal(it)}A" } ?: ""
                    val p24 = telemetry.system24vPowerW?.let { ", công suất ${SolarAiEngine.formatCleanNumber(it)} W" } ?: ""
                    appendLine("- DC Hệ 24V (HÒA LƯỚI): ${SolarAiEngine.formatOneDecimal(v24)} V$amp24$p24$temp24")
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
                appendLine("- Thời tiết: ${weather.temperatureCelsius}°C, ${weather.description}")
            }
            appendLine(
                "- Ngưỡng bảo vệ người dùng cài: Hệ 12V < ${SolarAiEngine.formatOneDecimal(settings.lowBattery12vThresholdV.toDouble())}V, " +
                    "Hòa lưới 24V < ${SolarAiEngine.formatOneDecimal(settings.lowBattery24vThresholdV.toDouble())}V, " +
                    "Quá nhiệt ≥ ${settings.highTempThresholdC}°C",
            )
        }.trim()
    }

    /**
     * Direct POST JSON call to official Google Gemini REST API (`gemini-3.5-flash-lite` primary),
     * automatically falling back through [GEMINI_MODEL_FALLBACK_CHAIN] if HTTP 404 occurs.
     */
    private fun callGeminiApi(
        apiKey: String,
        systemPrompt: String,
        userPrompt: String,
        history: List<SolarAiChatMessage>,
    ): GeminiCallResult {
        val encodedKey = URLEncoder.encode(apiKey.trim(), "UTF-8")

        val contents = JSONArray().apply {
            history.forEach { msg ->
                val role = if (msg.isUser) "user" else "model"
                val parts = JSONArray().put(JSONObject().put("text", msg.text))
                put(JSONObject().put("role", role).put("parts", parts))
            }
            val userParts = JSONArray().put(JSONObject().put("text", userPrompt))
            put(JSONObject().put("role", "user").put("parts", userParts))
        }

        val payloadJson = JSONObject()
            .put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemPrompt)),
                ),
            )
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.65)
                    .put("maxOutputTokens", 2048),
            )
            .toString()

        var lastError: String? = null
        for (modelName in GEMINI_MODEL_FALLBACK_CHAIN) {
            val endpoint = "$GEMINI_API_MODELS_BASE/$modelName:generateContent?key=$encodedKey"
            val attempt = callSingleGeminiModel(
                modelName = modelName,
                endpoint = endpoint,
                payloadJson = payloadJson,
            )
            if (!attempt.text.isNullOrBlank()) {
                return GeminiCallResult(text = attempt.text)
            }
            lastError = attempt.errorReason
            if (attempt.httpCode != 404) {
                return GeminiCallResult(errorReason = lastError)
            }
        }

        return GeminiCallResult(
            errorReason = lastError
                ?: "Không tìm thấy mô hình Gemini khả dụng (HTTP 404). Vui lòng kiểm tra lại API Key hoặc thử lại sau.",
        )
    }

    private fun callSingleGeminiModel(
        modelName: String,
        endpoint: String,
        payloadJson: String,
    ): SingleGeminiAttempt {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = GEMINI_CONNECT_TIMEOUT_MS
                readTimeout = GEMINI_READ_TIMEOUT_MS
                doOutput = true
                doInput = true
                useCaches = false
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payloadJson)
                writer.flush()
            }

            val code = conn.responseCode
            if (code in 200..299) {
                val rawBody = readAllText(conn)
                val parsed = extractGeminiCandidateText(rawBody)
                if (!parsed.isNullOrBlank()) {
                    SingleGeminiAttempt(text = parsed, httpCode = code)
                } else {
                    SingleGeminiAttempt(
                        httpCode = code,
                        errorReason = "Google Gemini ($modelName) trả về nội dung trống (HTTP $code). Vui lòng bấm làm mới để thử lại.",
                    )
                }
            } else {
                val errBody = readErrorText(conn)
                SingleGeminiAttempt(
                    httpCode = code,
                    errorReason = formatGeminiHttpError(code, modelName, errBody),
                )
            }
        } catch (_: SocketTimeoutException) {
            SingleGeminiAttempt(
                errorReason = "Kết nối Google Gemini bị quá thời gian chờ (>25s) do mạng yếu. Hãy kiểm tra Wi-Fi/4G và bấm làm mới.",
            )
        } catch (_: UnknownHostException) {
            SingleGeminiAttempt(
                errorReason = "Không có kết nối Internet hoặc không tìm thấy máy chủ Google Gemini. Vui lòng kiểm tra mạng Wi-Fi/4G.",
            )
        } catch (_: ConnectException) {
            SingleGeminiAttempt(
                errorReason = "Không thể kết nối tới máy chủ Google Gemini (mạng yếu hoặc bị chặn kết nối).",
            )
        } catch (_: SSLException) {
            SingleGeminiAttempt(
                errorReason = "Lỗi bảo mật SSL khi kết nối Google Gemini. Kiểm tra lại ngày giờ hệ thống hoặc kết nối mạng.",
            )
        } catch (e: Exception) {
            val detail = e.localizedMessage?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
            SingleGeminiAttempt(
                errorReason = "Lỗi kết nối Google Gemini: $detail",
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun extractGeminiCandidateText(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        return runCatching {
            val root = JSONObject(trimmed)
            val candidates = root.optJSONArray("candidates") ?: return@runCatching null
            if (candidates.length() == 0) return@runCatching null
            val firstCandidate = candidates.optJSONObject(0) ?: return@runCatching null
            val contentObj = firstCandidate.optJSONObject("content") ?: return@runCatching null
            val parts = contentObj.optJSONArray("parts") ?: return@runCatching null
            if (parts.length() == 0) return@runCatching null

            val collected = buildString {
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    if (part.optBoolean("thought", false)) continue
                    if (!part.isNull("text")) {
                        val segment = part.optString("text", "")
                        if (segment.isNotBlank() && !segment.equals("null", ignoreCase = true)) {
                            if (isNotEmpty()) append("\n")
                            append(segment.trim())
                        }
                    }
                }
            }.trim()

            if (collected.isNotBlank()) {
                collected
            } else {
                val firstText = parts.optJSONObject(0)
                    ?.takeIf { !it.isNull("text") }
                    ?.optString("text", "")
                    ?.trim()
                firstText?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            }
        }.getOrNull()
    }

    private fun formatGeminiHttpError(
        code: Int,
        modelName: String,
        rawErrorBody: String,
    ): String {
        val serverMsg = runCatching {
            val errObj = JSONObject(rawErrorBody).optJSONObject("error")
            errObj?.optString("message", "")?.trim().orEmpty()
        }.getOrDefault("")
        val lowerMsg = serverMsg.lowercase(Locale.ROOT)
        val shortDetail = serverMsg.take(140).takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""

        return when {
            code == 400 && (lowerMsg.contains("api key") || lowerMsg.contains("api_key") || lowerMsg.contains("invalid")) ->
                "Gemini API Key không hợp lệ (HTTP 400). Hãy kiểm tra lại Key đã dán từ Google AI Studio."
            code == 401 || code == 403 ->
                "Gemini API Key sai hoặc không có quyền truy cập (HTTP $code). Hãy kiểm tra lại Key của bạn.$shortDetail"
            code == 404 ->
                "Không tìm thấy mô hình $modelName trên API (HTTP 404).$shortDetail"
            code == 429 ->
                "API Key đã tạm vượt giới hạn lượt gọi miễn phí (HTTP 429). Vui lòng đợi khoảng 1 phút rồi bấm làm mới."
            code in 500..599 ->
                "Máy chủ Google Gemini đang bận tạm thời (HTTP $code). Vui lòng thử lại sau giây lát."
            else ->
                "Lỗi Google Gemini (HTTP $code)$shortDetail"
        }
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
                connectTimeout = POLLINATIONS_TIMEOUT_MS
                readTimeout = POLLINATIONS_TIMEOUT_MS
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
                connectTimeout = POLLINATIONS_TIMEOUT_MS
                readTimeout = POLLINATIONS_TIMEOUT_MS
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

    private fun readErrorText(conn: HttpURLConnection): String {
        val stream = conn.errorStream ?: return ""
        return runCatching {
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { reader ->
                reader.readText()
            }.trim()
        }.getOrDefault("")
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
