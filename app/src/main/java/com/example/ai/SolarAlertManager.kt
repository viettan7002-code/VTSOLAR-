package com.example.ai

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages high-priority Android notifications (Android 13+ POST_NOTIFICATIONS aware) and
 * natural, expressive Vietnamese TextToSpeech alerts/reports for VTSOLAR v3.0.
 */
class SolarAlertManager(
    private val context: Context,
) {
    private val appContext = context.applicationContext
    private val lastAlertTimestampMap = ConcurrentHashMap<String, Long>()

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady: Boolean = false

    @Volatile
    private var pendingUtterance: String? = null

    @Volatile
    private var currentVoiceGender: SolarAiVoiceGender = SolarAiVoiceGender.FEMALE

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        ensureNotificationChannel()
        initTextToSpeech()
    }

    fun setVoiceGender(gender: SolarAiVoiceGender) {
        currentVoiceGender = gender
        val engine = tts
        if (engine != null && ttsReady) {
            selectBestVietnameseVoice(engine, gender)
            applyVoiceProsody(engine, gender)
        }
    }

    private fun applyVoiceProsody(
        engine: TextToSpeech,
        gender: SolarAiVoiceGender,
    ) {
        runCatching {
            when (gender) {
                SolarAiVoiceGender.FEMALE -> {
                    engine.setSpeechRate(0.96f)
                    engine.setPitch(FEMALE_VOICE_PITCH)
                }
                SolarAiVoiceGender.MALE -> {
                    engine.setSpeechRate(0.95f)
                    engine.setPitch(MALE_VOICE_PITCH)
                }
            }
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Cảnh báo Năng lượng VTSOLAR",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Thông báo khẩn khi bình lưu trữ yếu, biến tần quá nhiệt hoặc mất kết nối hệ thống điện mặt trời."
                enableVibration(true)
                vibrationPattern = longArrayOf(0L, 280L, 140L, 280L)
            }
            val manager = appContext.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun initTextToSpeech() {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val engine = tts ?: return@TextToSpeech
                    val viLocale = Locale.forLanguageTag("vi-VN")
                    val langResult = engine.setLanguage(viLocale)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale.getDefault())
                    }

                    // Prefer Google's natural high-quality online/network Vietnamese voice matching user's Female/Male choice
                    selectBestVietnameseVoice(engine, currentVoiceGender)
                    applyVoiceProsody(engine, currentVoiceGender)

                    engine.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                _isSpeaking.value = true
                            }

                            override fun onDone(utteranceId: String?) {
                                _isSpeaking.value = false
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                _isSpeaking.value = false
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                _isSpeaking.value = false
                            }
                        },
                    )
                    ttsReady = true
                    val queued = pendingUtterance
                    if (!queued.isNullOrBlank()) {
                        pendingUtterance = null
                        speakNow(queued)
                    }
                }
            }
        }
    }

    private fun selectBestVietnameseVoice(
        engine: TextToSpeech,
        gender: SolarAiVoiceGender,
    ) {
        runCatching {
            val voices = engine.voices ?: return
            val viVoices = voices.filter { voice ->
                voice.locale?.language.equals("vi", ignoreCase = true) ||
                    voice.name.contains("vi-vn", ignoreCase = true) ||
                    voice.name.contains("vi_vn", ignoreCase = true)
            }
            if (viVoices.isEmpty()) return

            val bestVoice = viVoices.maxByOrNull { scoreVietnameseVoice(it, gender) }
            if (bestVoice != null) {
                engine.voice = bestVoice
            }
        }
    }

    private fun scoreVietnameseVoice(
        voice: Voice,
        gender: SolarAiVoiceGender,
    ): Int {
        val name = voice.name.lowercase(Locale.ROOT)
        var score = 0

        if (name.contains("vi-vn") || name.contains("vi_vn")) score += 40
        // Strongly prefer Google online neural/network voices for lifelike intonation
        if (voice.isNetworkConnectionRequired || name.contains("network") || name.contains("neural") || name.contains("wavenet")) {
            score += 55
        }

        val isPreferredFemale = name.contains("female") ||
            name.contains("gft") ||
            name.contains("vif") ||
            name.contains("vic") ||
            name.contains("vie") ||
            name.contains("sfg")
        val isLikelyMale = (name.contains("male") && !name.contains("female")) ||
            name.contains("vid") ||
            name.contains("vig") ||
            name.contains("vnm")

        when (gender) {
            SolarAiVoiceGender.FEMALE -> {
                if (isPreferredFemale) score += 45
                if (isLikelyMale) score -= 25
            }
            SolarAiVoiceGender.MALE -> {
                if (isLikelyMale) score += 45
                if (isPreferredFemale) score -= 25
            }
        }

        // Voice quality bonus (VERY_HIGH = 500, HIGH = 400, NORMAL = 300)
        score += (voice.quality / 10)
        // Lower latency bonus as tie-breaker
        if (voice.latency <= Voice.LATENCY_NORMAL) score += 5

        return score
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Dispatches high-priority notifications and optional Vietnamese voice warnings for newly
     * triggered alerts while respecting a 5-minute cooldown per alert ID to prevent spam.
     */
    fun dispatchAlertsIfNeeded(
        alerts: List<SolarSmartAlert>,
        voiceAlertsEnabled: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
    ) {
        if (alerts.isEmpty()) return

        val freshAlerts = alerts.filter { alert ->
            val lastSent = lastAlertTimestampMap[alert.id] ?: 0L
            (nowMillis - lastSent) >= ALERT_COOLDOWN_MS
        }
        if (freshAlerts.isEmpty()) return

        freshAlerts.forEach { alert ->
            lastAlertTimestampMap[alert.id] = nowMillis
            postHighPriorityNotification(alert)
        }

        if (voiceAlertsEnabled) {
            val primarySpoken = freshAlerts
                .sortedByDescending { it.severity.ordinal }
                .first()
                .spokenMessage
            speakNow(primarySpoken)
        }
    }

    private fun postHighPriorityNotification(alert: SolarSmartAlert) {
        if (!hasNotificationPermission()) return
        ensureNotificationChannel()

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            alert.id.hashCode(),
            openAppIntent,
            pendingFlags,
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(alert.title)
            .setContentText(alert.message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(alert.message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext)
                .notify(NOTIFICATION_BASE_ID + (alert.id.hashCode() and 0xFF), notification)
        }
    }

    fun speakNow(text: String) {
        val naturalSpeech = normalizeTextForNaturalVietnameseSpeech(text)
        if (naturalSpeech.isBlank()) return
        val engine = tts
        if (engine == null || !ttsReady) {
            pendingUtterance = naturalSpeech
            if (engine == null) {
                initTextToSpeech()
            }
            return
        }
        runCatching {
            selectBestVietnameseVoice(engine, currentVoiceGender)
            applyVoiceProsody(engine, currentVoiceGender)
            engine.speak(
                naturalSpeech,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "vtsolar_ai_${System.currentTimeMillis()}",
            )
        }
    }

    fun stopSpeaking() {
        pendingUtterance = null
        runCatching {
            tts?.stop()
        }
        _isSpeaking.value = false
    }

    fun release() {
        stopSpeaking()
        runCatching {
            tts?.shutdown()
        }
        tts = null
        ttsReady = false
    }

    companion object {
        private const val CHANNEL_ID = "vtsolar_smart_alerts"
        private const val NOTIFICATION_BASE_ID = 4200
        private const val ALERT_COOLDOWN_MS = 5L * 60L * 1_000L
        private const val FEMALE_VOICE_PITCH = 1.08f
        private const val MALE_VOICE_PITCH = 0.85f

        /**
         * Converts technical solar metrics and raw markdown into warm, natural Vietnamese phrasing
         * with proper pauses so TextToSpeech sounds smooth like a human announcer.
         */
        fun normalizeTextForNaturalVietnameseSpeech(raw: String): String {
            var s = raw.trim()
            if (s.isBlank()) return ""

            // Strip markdown formatting & emojis that sound unnatural when read aloud
            s = s.replace(Regex("[*_`~#>]"), " ")
            s = s.replace("•", ", ")
            s = s.replace("—", ", ")
            s = s.replace("–", ", ")
            s = s.replace("|", ", ")
            s = s.replace(Regex("[\uD83C-\uDBFF\uDC00-\uDFFF]+"), " ")
            s = s.replace(Regex("[☀⚡🔋🌡✨✦✅⚠🔄]"), " ")

            // Brand & solar acronyms
            s = s.replace(Regex("\\bVTSOLAR\\b", RegexOption.IGNORE_CASE), "Vê Tê Sô La")
            s = s.replace(Regex("\\bOpen-Meteo\\b", RegexOption.IGNORE_CASE), "dự báo thời tiết")
            s = s.replace(Regex("\\bMPPT\\b", RegexOption.IGNORE_CASE), "sạc năng lượng")
            s = s.replace(Regex("\\bPV\\b"), "pin mặt trời")
            s = s.replace(Regex("\\bAC/DC\\b", RegexOption.IGNORE_CASE), "xoay chiều và một chiều")
            s = s.replace(Regex("\\bDC\\b"), "một chiều")
            s = s.replace(Regex("\\bAC\\b"), "xoay chiều")

            // Technical units -> smooth spoken Vietnamese
            s = s.replace(Regex("(?i)MJ/m²"), "mê ga jun trên mét vuông")
            s = s.replace(Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*kWh\\b"), "$1 ký điện")
            s = s.replace(Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*kW\\b"), "$1 ki lô oát")
            s = s.replace(Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*W\\b"), "$1 oát")
            s = s.replace(Regex("(\\d+(?:[.,]\\d+)?)\\s*(?:[°º]\\s*C|℃)"), "$1 độ C")
            s = s.replace(Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*V\\b"), "$1 vôn")
            s = s.replace(Regex("(?i)(\\d+(?:[.,]\\d+)?)\\s*A\\b"), "$1 am pe")
            s = s.replace(Regex("(\\d+(?:[.,]\\d+)?)\\s*%"), "$1 phần trăm")
            s = s.replace(Regex("(\\d[\\d.,]*)\\s*đ\\b"), "$1 đồng")

            // Pronounce decimal numbers naturally in Vietnamese ("12.5" -> "12 phẩy 5")
            s = s.replace(Regex("(\\d+)\\.(\\d{1,2})(?!\\d)"), "$1 phẩy $2")

            // Turn line breaks into natural breathing pauses
            s = s.replace(Regex("\\n+"), ". ")
            s = s.replace(Regex("\\s*,\\s*,+"), ", ")
            s = s.replace(Regex("\\s*\\.\\s*\\.+"), ". ")
            s = s.replace(Regex("\\s{2,}"), " ")

            return s.trim()
        }
    }
}
