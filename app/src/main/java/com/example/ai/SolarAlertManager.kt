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
 * offline Vietnamese TextToSpeech alerts/reports for VTSOLAR v2.9.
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

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        ensureNotificationChannel()
        initTextToSpeech()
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
                    engine.setSpeechRate(0.96f)
                    engine.setPitch(1.0f)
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
        val clean = text.trim()
        if (clean.isBlank()) return
        val engine = tts
        if (engine == null || !ttsReady) {
            pendingUtterance = clean
            if (engine == null) {
                initTextToSpeech()
            }
            return
        }
        runCatching {
            engine.speak(
                clean,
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
    }
}
