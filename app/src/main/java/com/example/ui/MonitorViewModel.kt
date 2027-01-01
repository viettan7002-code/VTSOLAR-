package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.DEFAULT_SOLAR_SYSTEM_PROFILE
import com.example.ai.PollinationsAiService
import com.example.ai.SolarAiAnalysisReport
import com.example.ai.SolarAiChatMessage
import com.example.ai.SolarAiEngine
import com.example.ai.SolarAiVoiceGender
import com.example.ai.SolarAlertManager
import com.example.ai.SolarAlertSettings
import com.example.ai.SolarSystemPage
import com.example.ai.SolarTelemetrySnapshot
import com.example.data.DEFAULT_SOLAR_IOT_URL
import com.example.data.SolarPreferencesRepository
import com.example.ui.theme.SolarThemeMode
import com.example.util.ApkDownloadResult
import com.example.util.AppUpdateChecker
import com.example.util.DailyWeatherForecast
import com.example.util.DownloadedApk
import com.example.util.SolarWeatherInfo
import com.example.util.SolarWeatherService
import com.example.util.UpdateCheckResult
import com.example.util.UpdateDownloadState
import com.example.util.UpdateInfo
import com.example.webview.SolarPortalConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class MonitorUiState(
    val activeSystemPage: SolarSystemPage = SolarSystemPage.MANH_QUAN,
    val solarIotUrl: String = DEFAULT_SOLAR_IOT_URL,
    val showSolarIotUrlDialog: Boolean = false,
    val solarIotDialogOpenImmediately: Boolean = true,
    val currentUrl: String = SolarPortalConfig.HOME_URL,
    val pageTitle: String = "VTSOLAR",
    val isInitialLoad: Boolean = true,
    val isRefreshing: Boolean = false,
    val loadingProgress: Int = 0,
    val solarIotLoadingProgress: Int = 0,
    val canGoBack: Boolean = false,
    val errorMessage: String? = null,
    val solarIotErrorMessage: String? = null,
    val isMenuExpanded: Boolean = false,
    val showExitDialog: Boolean = false,
    val isCapturingShare: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val updateCheckError: String? = null,
    val availableUpdate: UpdateInfo? = null,
    val updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
    val keepScreenOn: Boolean = false,
    val themeMode: SolarThemeMode = SolarThemeMode.ICE_SKY_BLUE_3D,
    val autoDayNightTheme: Boolean = true,
    val showInfoHeaderBar: Boolean = true,
    val weatherInfo: SolarWeatherInfo? = null,
    val isWeatherLoading: Boolean = false,
    val showForecastDialog: Boolean = false,
    val tenDayForecast: List<DailyWeatherForecast> = emptyList(),
    val isForecastLoading: Boolean = false,
    val forecastError: String? = null,
    val alertSettings: SolarAlertSettings = SolarAlertSettings(),
    val aiVoiceGender: SolarAiVoiceGender = SolarAiVoiceGender.FEMALE,
    val systemProfile: String = DEFAULT_SOLAR_SYSTEM_PROFILE,
    val geminiApiKey: String = "",
    val latestTelemetry: SolarTelemetrySnapshot? = null,
    val aiReport: SolarAiAnalysisReport = SolarAiEngine.analyze(null, null, SolarAlertSettings()),
    val onlineAiSummary: String? = null,
    val isOnlineAiLoading: Boolean = false,
    val isOnlineAiActive: Boolean = false,
    val isGeminiOnline: Boolean = false,
    val onlineAiError: String? = null,
    val aiChatMessages: List<SolarAiChatMessage> = emptyList(),
    val isAiChatReplying: Boolean = false,
    val showAiAssistantDialog: Boolean = false,
    val isAiSpeaking: Boolean = false,
    val fabVerticalFraction: Float = 0.04f,
    val fabAnchoredRight: Boolean = true,
    val statusBannerMessage: String? = null,
)

class MonitorViewModel(
    application: Application,
) : AndroidViewModel(application) {

    private val preferencesRepository = SolarPreferencesRepository(application)
    private val alertManager = SolarAlertManager(application)

    private val initialAlertSettings = preferencesRepository.getAlertSettings()
    private val initialVoiceGender = preferencesRepository.getAiVoiceGender()
    private val initialSystemProfile = preferencesRepository.getSystemProfile()
    private val initialGeminiApiKey = preferencesRepository.getGeminiApiKey()
    private val initialSolarIotUrl = preferencesRepository.getSolarIotUrl()
    private val initialAutoDayNight = preferencesRepository.getAutoDayNightTheme()
    private val initialThemeMode = preferencesRepository.resolveEffectiveThemeMode()
    private val _uiState = MutableStateFlow(
        MonitorUiState(
            solarIotUrl = initialSolarIotUrl,
            themeMode = initialThemeMode,
            autoDayNightTheme = initialAutoDayNight,
            showInfoHeaderBar = preferencesRepository.getShowInfoHeaderBar(),
            alertSettings = initialAlertSettings,
            aiVoiceGender = initialVoiceGender,
            systemProfile = initialSystemProfile,
            geminiApiKey = initialGeminiApiKey,
            aiReport = SolarAiEngine.analyze(null, null, initialAlertSettings),
        ),
    )
    val uiState: StateFlow<MonitorUiState> = _uiState.asStateFlow()

    private var downloadJob: Job? = null
    private var weatherJob: Job? = null
    private var forecastJob: Job? = null
    private var onlineAiSummaryJob: Job? = null
    private var aiChatJob: Job? = null
    private var hasFetchedOnlineSummaryForOpenSession: Boolean = false

    init {
        alertManager.setVoiceGender(initialVoiceGender)

        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                alertManager.setVoiceGender(prefs.aiVoiceGender)
                _uiState.update { state ->
                    val refreshedReport = SolarAiEngine.analyze(
                        telemetry = state.latestTelemetry,
                        weather = state.weatherInfo,
                        settings = prefs.alertSettings,
                    )
                    state.copy(
                        keepScreenOn = prefs.keepScreenOn,
                        themeMode = prefs.themeMode,
                        autoDayNightTheme = prefs.autoDayNightTheme,
                        showInfoHeaderBar = prefs.showInfoHeaderBar,
                        alertSettings = prefs.alertSettings,
                        aiVoiceGender = prefs.aiVoiceGender,
                        systemProfile = prefs.systemProfile,
                        geminiApiKey = prefs.geminiApiKey,
                        solarIotUrl = prefs.solarIotUrl,
                        aiReport = refreshedReport,
                        fabVerticalFraction = prefs.fabVerticalFraction,
                        fabAnchoredRight = prefs.fabAnchoredRight,
                    )
                }
            }
        }

        viewModelScope.launch {
            alertManager.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isAiSpeaking = speaking) }
            }
        }

        // Auto-check Day/Night theme every 60 seconds (06:00-17:59 -> Ice Sky Blue, 18:00-05:59 -> Ash Gray 3D)
        viewModelScope.launch {
            while (isActive) {
                delay(AUTO_THEME_CHECK_INTERVAL_MS)
                syncAutoDayNightThemeNow()
            }
        }

        // Auto-refresh live Open-Meteo weather every 30 minutes while app is active
        viewModelScope.launch {
            while (isActive) {
                delay(WEATHER_AUTO_REFRESH_INTERVAL_MS)
                if (_uiState.value.showInfoHeaderBar) {
                    refreshWeather()
                }
            }
        }
    }

    fun onPageStarted(url: String, canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                canGoBack = canGoBack,
                errorMessage = null,
                loadingProgress = it.loadingProgress.coerceAtLeast(12),
            )
        }
    }

    fun onProgressChanged(progress: Int) {
        _uiState.update {
            it.copy(
                loadingProgress = progress.coerceIn(0, 100),
                isInitialLoad = if (progress >= 85) false else it.isInitialLoad,
            )
        }
    }

    fun onPageFinished(url: String, title: String?, canGoBack: Boolean) {
        _uiState.update {
            it.copy(
                currentUrl = url,
                pageTitle = title?.takeIf { t -> t.isNotBlank() } ?: "VTSOLAR",
                canGoBack = canGoBack,
                isInitialLoad = false,
                isRefreshing = false,
                loadingProgress = 100,
            )
        }
    }

    fun onMainFrameError(description: String) {
        _uiState.update {
            it.copy(
                isInitialLoad = false,
                isRefreshing = false,
                loadingProgress = 0,
                errorMessage = description.ifBlank { "Lỗi kết nối mạng" },
            )
        }
    }

    fun onSolarIotPageStarted() {
        _uiState.update {
            it.copy(
                solarIotErrorMessage = null,
                solarIotLoadingProgress = it.solarIotLoadingProgress.coerceAtLeast(12),
            )
        }
    }

    fun onSolarIotProgressChanged(progress: Int) {
        _uiState.update {
            it.copy(solarIotLoadingProgress = progress.coerceIn(0, 100))
        }
    }

    fun onSolarIotPageFinished() {
        _uiState.update {
            it.copy(
                solarIotLoadingProgress = 100,
                solarIotErrorMessage = null,
            )
        }
    }

    fun onSolarIotMainFrameError(description: String) {
        _uiState.update {
            it.copy(
                solarIotLoadingProgress = 0,
                solarIotErrorMessage = description.ifBlank { "Lỗi kết nối trang Solar IOT 3KW" },
            )
        }
    }

    fun onRequestOpenSolarIot(switchedStatusMsg: String) {
        val currentSavedUrl = _uiState.value.solarIotUrl.trim()
        if (currentSavedUrl.isBlank()) {
            _uiState.update {
                it.copy(
                    isMenuExpanded = false,
                    showSolarIotUrlDialog = true,
                    solarIotDialogOpenImmediately = true,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    activeSystemPage = SolarSystemPage.SOLAR_IOT,
                    isMenuExpanded = false,
                    statusBannerMessage = switchedStatusMsg,
                )
            }
        }
    }

    fun switchToManhQuanPage(switchedStatusMsg: String? = null) {
        _uiState.update {
            it.copy(
                activeSystemPage = SolarSystemPage.MANH_QUAN,
                isMenuExpanded = false,
                statusBannerMessage = switchedStatusMsg ?: it.statusBannerMessage,
            )
        }
    }

    fun openSolarIotUrlSettingsDialog(openImmediatelyAfterSave: Boolean = true) {
        _uiState.update {
            it.copy(
                isMenuExpanded = false,
                showSolarIotUrlDialog = true,
                solarIotDialogOpenImmediately = openImmediatelyAfterSave,
            )
        }
    }

    fun dismissSolarIotUrlDialog() {
        _uiState.update { it.copy(showSolarIotUrlDialog = false) }
    }

    fun saveSolarIotUrl(
        normalizedUrl: String,
        openImmediately: Boolean,
        savedMsg: String,
        switchedMsg: String,
    ) {
        val saved = preferencesRepository.saveSolarIotUrl(normalizedUrl)
        _uiState.update { state ->
            state.copy(
                solarIotUrl = saved,
                showSolarIotUrlDialog = false,
                solarIotErrorMessage = null,
                activeSystemPage = if (openImmediately) SolarSystemPage.SOLAR_IOT else state.activeSystemPage,
                statusBannerMessage = if (openImmediately) switchedMsg else savedMsg,
            )
        }
    }

    fun onRefreshStarted(message: String? = null) {
        _uiState.update {
            if (it.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
                it.copy(
                    solarIotErrorMessage = null,
                    solarIotLoadingProgress = 18,
                    statusBannerMessage = message ?: it.statusBannerMessage,
                )
            } else {
                it.copy(
                    isRefreshing = true,
                    errorMessage = null,
                    loadingProgress = 18,
                    statusBannerMessage = message ?: it.statusBannerMessage,
                )
            }
        }
    }

    fun toggleMenu() {
        _uiState.update { it.copy(isMenuExpanded = !it.isMenuExpanded) }
    }

    fun closeMenu() {
        _uiState.update { it.copy(isMenuExpanded = false) }
    }

    fun toggleKeepScreenOn(
        activeMsg: String,
        inactiveMsg: String,
    ) {
        val nextValue = !_uiState.value.keepScreenOn
        _uiState.update {
            it.copy(
                keepScreenOn = nextValue,
                statusBannerMessage = if (nextValue) activeMsg else inactiveMsg,
            )
        }
        viewModelScope.launch {
            preferencesRepository.setKeepScreenOn(nextValue)
        }
    }

    fun selectThemeMode(
        mode: SolarThemeMode,
        statusMessage: String,
    ) {
        val wasAutoEnabled = _uiState.value.autoDayNightTheme
        if (_uiState.value.themeMode == mode && !wasAutoEnabled) return
        preferencesRepository.saveAutoDayNightTheme(false)
        preferencesRepository.saveThemeMode(mode)
        _uiState.update {
            it.copy(
                themeMode = mode,
                autoDayNightTheme = false,
                statusBannerMessage = statusMessage,
            )
        }
    }

    fun toggleAutoDayNightTheme(
        enabledDayMsg: String,
        enabledNightMsg: String,
        disabledMsg: String,
    ) {
        val nextEnabled = !_uiState.value.autoDayNightTheme
        preferencesRepository.saveAutoDayNightTheme(nextEnabled)
        if (nextEnabled) {
            val autoMode = SolarPreferencesRepository.resolveAutoDayNightThemeMode()
            preferencesRepository.saveThemeMode(autoMode)
            val statusMsg = if (autoMode == SolarThemeMode.ICE_SKY_BLUE_3D) {
                enabledDayMsg
            } else {
                enabledNightMsg
            }
            _uiState.update {
                it.copy(
                    autoDayNightTheme = true,
                    themeMode = autoMode,
                    statusBannerMessage = statusMsg,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    autoDayNightTheme = false,
                    statusBannerMessage = disabledMsg,
                )
            }
        }
    }

    fun syncAutoDayNightThemeNow() {
        if (!_uiState.value.autoDayNightTheme) return
        val expectedMode = SolarPreferencesRepository.resolveAutoDayNightThemeMode()
        if (_uiState.value.themeMode != expectedMode) {
            preferencesRepository.saveThemeMode(expectedMode)
            _uiState.update { it.copy(themeMode = expectedMode) }
        }
    }

    fun toggleShowInfoHeaderBar(
        shownMsg: String,
        hiddenMsg: String,
    ) {
        val nextValue = !_uiState.value.showInfoHeaderBar
        preferencesRepository.saveShowInfoHeaderBar(nextValue)
        _uiState.update {
            it.copy(
                showInfoHeaderBar = nextValue,
                statusBannerMessage = if (nextValue) shownMsg else hiddenMsg,
            )
        }
        if (nextValue && _uiState.value.weatherInfo == null) {
            refreshWeather()
        }
    }

    fun refreshWeather(
        successToastMsg: String? = null,
        force: Boolean = false,
    ) {
        if (_uiState.value.isWeatherLoading && !force) return
        weatherJob?.cancel()
        _uiState.update { it.copy(isWeatherLoading = true) }

        weatherJob = viewModelScope.launch {
            val latest = SolarWeatherService.fetchCurrentWeather(getApplication())
            _uiState.update { state ->
                val resolvedWeather = latest ?: state.weatherInfo
                val refreshedReport = SolarAiEngine.analyze(
                    telemetry = state.latestTelemetry,
                    weather = resolvedWeather,
                    settings = state.alertSettings,
                )
                state.copy(
                    weatherInfo = resolvedWeather,
                    aiReport = refreshedReport,
                    isWeatherLoading = false,
                    statusBannerMessage = if (latest != null && successToastMsg != null) {
                        successToastMsg
                    } else {
                        state.statusBannerMessage
                    },
                )
            }
        }
    }

    fun onWebTelemetryReceived(
        rawJson: String,
        sourcePage: SolarSystemPage = SolarSystemPage.MANH_QUAN,
    ) {
        val currentState = _uiState.value
        // Ignore background telemetry events from the inactive WebView so Solar IOT & Mạnh Quân never overwrite each other
        if (sourcePage != currentState.activeSystemPage) return

        val snapshot = SolarTelemetrySnapshot.fromJson(rawJson, fallbackSource = sourcePage) ?: return
        val previousHadContent = currentState.latestTelemetry?.hasAnyScreenContent == true &&
            currentState.latestTelemetry.sourceSystem == sourcePage
        val report = SolarAiEngine.analyze(
            telemetry = snapshot,
            weather = currentState.weatherInfo,
            settings = currentState.alertSettings,
        )
        _uiState.update { state ->
            state.copy(
                latestTelemetry = snapshot,
                aiReport = report,
            )
        }
        if (report.activeAlerts.isNotEmpty() && sourcePage == SolarSystemPage.MANH_QUAN) {
            alertManager.dispatchAlertsIfNeeded(
                alerts = report.activeAlerts,
                voiceAlertsEnabled = currentState.alertSettings.voiceAlertsEnabled,
            )
        }
        // If AI dialog is open and we just obtained fresh screen text/telemetry for this open session,
        // immediately ask Gemini AI to summarize using the exact live screen content.
        if (_uiState.value.showAiAssistantDialog && snapshot.hasAnyScreenContent && (!hasFetchedOnlineSummaryForOpenSession || !previousHadContent)) {
            refreshOnlineAiSummary(force = true)
        }
    }

    fun openAiAssistantDialog() {
        hasFetchedOnlineSummaryForOpenSession = false
        _uiState.update { state ->
            val freshReport = SolarAiEngine.analyze(
                telemetry = state.latestTelemetry,
                weather = state.weatherInfo,
                settings = state.alertSettings,
            )
            state.copy(
                showAiAssistantDialog = true,
                isMenuExpanded = false,
                aiReport = freshReport,
            )
        }
        if (_uiState.value.weatherInfo == null) {
            refreshWeather()
        }
        // Kick off online AI summary slightly delayed (260ms) so immediate evaluateJavascript screen text lands first
        onlineAiSummaryJob?.cancel()
        onlineAiSummaryJob = viewModelScope.launch {
            delay(260L)
            if (_uiState.value.showAiAssistantDialog && !hasFetchedOnlineSummaryForOpenSession) {
                refreshOnlineAiSummary(force = true)
            }
        }
    }

    fun refreshOnlineAiSummary(force: Boolean = true) {
        if (_uiState.value.isOnlineAiLoading && !force) return
        hasFetchedOnlineSummaryForOpenSession = true
        onlineAiSummaryJob?.cancel()
        _uiState.update {
            it.copy(
                isOnlineAiLoading = true,
                onlineAiError = null,
            )
        }

        onlineAiSummaryJob = viewModelScope.launch {
            val stateSnapshot = _uiState.value
            val response = PollinationsAiService.generateLiveSummary(
                telemetry = stateSnapshot.latestTelemetry,
                weather = stateSnapshot.weatherInfo,
                settings = stateSnapshot.alertSettings,
                systemProfile = stateSnapshot.systemProfile,
                geminiApiKey = stateSnapshot.geminiApiKey,
                voiceGender = stateSnapshot.aiVoiceGender,
                offlineReport = stateSnapshot.aiReport,
            )
            _uiState.update { state ->
                state.copy(
                    onlineAiSummary = response.text,
                    isOnlineAiActive = response.isOnline,
                    isGeminiOnline = response.isOnline && response.isGeminiSource,
                    onlineAiError = response.errorReason,
                    isOnlineAiLoading = false,
                )
            }
        }
    }

    fun sendAiChatQuestion(rawQuestion: String) {
        val cleanQuestion = rawQuestion.trim()
        if (cleanQuestion.isBlank() || _uiState.value.isAiChatReplying) return

        val userMessage = SolarAiChatMessage(
            isUser = true,
            text = cleanQuestion,
            isOnlineSource = true,
        )
        _uiState.update { state ->
            state.copy(
                aiChatMessages = state.aiChatMessages + userMessage,
                isAiChatReplying = true,
                onlineAiError = null,
            )
        }

        aiChatJob?.cancel()
        aiChatJob = viewModelScope.launch {
            val stateSnapshot = _uiState.value
            val response = PollinationsAiService.askQuestion(
                question = cleanQuestion,
                telemetry = stateSnapshot.latestTelemetry,
                weather = stateSnapshot.weatherInfo,
                settings = stateSnapshot.alertSettings,
                systemProfile = stateSnapshot.systemProfile,
                geminiApiKey = stateSnapshot.geminiApiKey,
                voiceGender = stateSnapshot.aiVoiceGender,
                offlineReport = stateSnapshot.aiReport,
                recentMessages = stateSnapshot.aiChatMessages.dropLast(1),
            )
            val replyMessage = SolarAiChatMessage(
                isUser = false,
                text = response.text,
                isOnlineSource = response.isOnline,
            )
            _uiState.update { state ->
                state.copy(
                    aiChatMessages = state.aiChatMessages + replyMessage,
                    isOnlineAiActive = if (response.isOnline) true else state.isOnlineAiActive,
                    isGeminiOnline = if (response.isOnline && response.isGeminiSource) true else state.isGeminiOnline,
                    onlineAiError = response.errorReason,
                    isAiChatReplying = false,
                )
            }
        }
    }

    fun speakAiText(text: String) {
        if (text.isBlank()) return
        alertManager.speakNow(text)
    }

    fun dismissAiAssistantDialog() {
        alertManager.stopSpeaking()
        onlineAiSummaryJob?.cancel()
        _uiState.update {
            it.copy(
                showAiAssistantDialog = false,
                isOnlineAiLoading = false,
            )
        }
    }

    fun toggleSpeakAiReport() {
        if (_uiState.value.isAiSpeaking) {
            alertManager.stopSpeaking()
        } else {
            val state = _uiState.value
            val onlineSummary = state.onlineAiSummary?.trim()
            val script = if (!onlineSummary.isNullOrBlank()) {
                onlineSummary
            } else {
                state.aiReport.spokenFullReport
            }
            alertManager.speakNow(script)
        }
    }

    fun updateLowBattery12vThreshold(
        volts: Float,
        savedMsg: String,
    ) {
        val rounded = kotlin.math.round(volts.coerceIn(9.5f, 14.5f) * 10f) / 10f
        val updated = _uiState.value.alertSettings.copy(lowBattery12vThresholdV = rounded)
        preferencesRepository.saveAlertSettings(updated)
        _uiState.update { state ->
            state.copy(
                alertSettings = updated,
                aiReport = SolarAiEngine.analyze(state.latestTelemetry, state.weatherInfo, updated),
                statusBannerMessage = "$savedMsg: Hệ 12V < ${SolarAiEngine.formatOneDecimal(rounded.toDouble())}V",
            )
        }
    }

    fun updateLowBattery24vThreshold(
        volts: Float,
        savedMsg: String,
    ) {
        val rounded = kotlin.math.round(volts.coerceIn(19.0f, 29.0f) * 10f) / 10f
        val updated = _uiState.value.alertSettings.copy(lowBattery24vThresholdV = rounded)
        preferencesRepository.saveAlertSettings(updated)
        _uiState.update { state ->
            state.copy(
                alertSettings = updated,
                aiReport = SolarAiEngine.analyze(state.latestTelemetry, state.weatherInfo, updated),
                statusBannerMessage = "$savedMsg: Hệ 24V < ${SolarAiEngine.formatOneDecimal(rounded.toDouble())}V",
            )
        }
    }

    fun updateHighTempThreshold(
        tempC: Int,
        savedMsg: String,
    ) {
        val clamped = tempC.coerceIn(40, 80)
        val updated = _uiState.value.alertSettings.copy(highTempThresholdC = clamped)
        preferencesRepository.saveAlertSettings(updated)
        _uiState.update { state ->
            state.copy(
                alertSettings = updated,
                aiReport = SolarAiEngine.analyze(state.latestTelemetry, state.weatherInfo, updated),
                statusBannerMessage = "$savedMsg: Quá nhiệt ≥ ${clamped}°C",
            )
        }
    }

    fun toggleVoiceAlerts(
        enabledMsg: String,
        disabledMsg: String,
    ) {
        val next = !_uiState.value.alertSettings.voiceAlertsEnabled
        val updated = _uiState.value.alertSettings.copy(voiceAlertsEnabled = next)
        preferencesRepository.saveAlertSettings(updated)
        if (!next) {
            alertManager.stopSpeaking()
        }
        _uiState.update { state ->
            state.copy(
                alertSettings = updated,
                statusBannerMessage = if (next) enabledMsg else disabledMsg,
            )
        }
    }

    fun selectAiVoiceGender(
        gender: SolarAiVoiceGender,
        statusMsg: String,
    ) {
        if (_uiState.value.aiVoiceGender == gender) return
        preferencesRepository.saveAiVoiceGender(gender)
        alertManager.stopSpeaking()
        alertManager.setVoiceGender(gender)
        _uiState.update { state ->
            state.copy(
                aiVoiceGender = gender,
                statusBannerMessage = statusMsg,
            )
        }
        if (_uiState.value.showAiAssistantDialog) {
            refreshOnlineAiSummary(force = true)
        }
    }

    fun saveSystemProfile(
        profile: String,
        savedMsg: String,
    ) {
        val saved = preferencesRepository.saveSystemProfile(profile)
        _uiState.update { state ->
            state.copy(
                systemProfile = saved,
                statusBannerMessage = savedMsg,
            )
        }
        if (_uiState.value.showAiAssistantDialog) {
            refreshOnlineAiSummary(force = true)
        }
    }

    fun saveGeminiApiKeyAndConnect(
        apiKey: String,
        savedMsg: String,
        clearedMsg: String,
    ) {
        val saved = preferencesRepository.saveGeminiApiKey(apiKey)
        _uiState.update { state ->
            state.copy(
                geminiApiKey = saved,
                onlineAiError = null,
                statusBannerMessage = if (saved.isNotEmpty()) savedMsg else clearedMsg,
            )
        }
        if (_uiState.value.showAiAssistantDialog) {
            refreshOnlineAiSummary(force = true)
        }
    }

    fun openForecastDialog() {
        _uiState.update {
            it.copy(
                showForecastDialog = true,
                isMenuExpanded = false,
            )
        }
        val shouldFetch = _uiState.value.tenDayForecast.isEmpty() || _uiState.value.forecastError != null
        if (shouldFetch) {
            loadTenDayForecast(force = false)
        }
        if (_uiState.value.weatherInfo == null) {
            refreshWeather()
        }
    }

    fun dismissForecastDialog() {
        _uiState.update { it.copy(showForecastDialog = false) }
    }

    fun loadTenDayForecast(force: Boolean = true) {
        if (_uiState.value.isForecastLoading && !force) return
        forecastJob?.cancel()
        _uiState.update {
            it.copy(
                isForecastLoading = true,
                forecastError = null,
            )
        }

        forecastJob = viewModelScope.launch {
            val result = SolarWeatherService.fetchTenDayForecast(getApplication())
            result.onSuccess { days ->
                _uiState.update { state ->
                    state.copy(
                        tenDayForecast = days,
                        isForecastLoading = false,
                        forecastError = null,
                    )
                }
            }.onFailure { err ->
                _uiState.update { state ->
                    state.copy(
                        isForecastLoading = false,
                        forecastError = err.localizedMessage?.takeIf { it.isNotBlank() }
                            ?: "Không thể tải dự báo thời tiết 10 ngày.",
                    )
                }
            }
        }
    }

    fun checkForUpdates(
        upToDateMsg: String,
        noApkErrorMsg: String,
    ) {
        if (_uiState.value.isCheckingUpdate) return
        _uiState.update {
            it.copy(
                isCheckingUpdate = true,
                updateCheckError = null,
            )
        }

        viewModelScope.launch {
            when (val result = AppUpdateChecker.checkLatestRelease()) {
                is UpdateCheckResult.UpdateAvailable -> {
                    val initialDownloadState = if (result.info.apkDownloadUrl.isNullOrBlank()) {
                        UpdateDownloadState.Failed(noApkErrorMsg)
                    } else {
                        UpdateDownloadState.Idle
                    }
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            isMenuExpanded = false,
                            updateCheckError = null,
                            availableUpdate = result.info,
                            updateDownloadState = initialDownloadState,
                        )
                    }
                }
                is UpdateCheckResult.UpToDate -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            isMenuExpanded = false,
                            updateCheckError = null,
                            statusBannerMessage = "$upToDateMsg (${result.latestTag})",
                        )
                    }
                }
                is UpdateCheckResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingUpdate = false,
                            isMenuExpanded = false,
                            updateCheckError = result.message,
                        )
                    }
                }
            }
        }
    }

    fun dismissUpdateCheckError() {
        _uiState.update { it.copy(updateCheckError = null) }
    }

    fun startInAppApkDownload(
        noApkErrorMsg: String,
        onApkReadyToInstall: (DownloadedApk) -> Unit,
    ) {
        val update = _uiState.value.availableUpdate ?: return
        val apkUrl = update.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            _uiState.update {
                it.copy(updateDownloadState = UpdateDownloadState.Failed(noApkErrorMsg))
            }
            return
        }

        downloadJob?.cancel()
        _uiState.update {
            it.copy(
                updateDownloadState = UpdateDownloadState.Downloading(
                    progressPercent = 0,
                    downloadedBytes = 0L,
                    totalBytes = -1L,
                ),
            )
        }

        downloadJob = viewModelScope.launch {
            try {
                when (
                    val result = AppUpdateChecker.downloadApkInApp(
                        context = getApplication(),
                        apkUrl = apkUrl,
                        onProgress = { percent, downloaded, total ->
                            _uiState.update { state ->
                                if (state.updateDownloadState is UpdateDownloadState.Downloading) {
                                    state.copy(
                                        updateDownloadState = UpdateDownloadState.Downloading(
                                            progressPercent = percent,
                                            downloadedBytes = downloaded,
                                            totalBytes = total,
                                        ),
                                    )
                                } else {
                                    state
                                }
                            }
                        },
                    )
                ) {
                    is ApkDownloadResult.Success -> {
                        _uiState.update {
                            it.copy(
                                updateDownloadState = UpdateDownloadState.ReadyToInstall(
                                    result.downloadedApk,
                                ),
                            )
                        }
                        onApkReadyToInstall(result.downloadedApk)
                    }
                    is ApkDownloadResult.Failure -> {
                        _uiState.update {
                            it.copy(
                                updateDownloadState = UpdateDownloadState.Failed(
                                    result.errorMessage,
                                ),
                            )
                        }
                    }
                }
            } catch (_: CancellationException) {
                _uiState.update {
                    it.copy(updateDownloadState = UpdateDownloadState.Idle)
                }
            } catch (e: Exception) {
                val detail = e.localizedMessage?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                _uiState.update {
                    it.copy(
                        updateDownloadState = UpdateDownloadState.Failed(
                            "Lỗi không mong muốn khi tải APK: $detail",
                        ),
                    )
                }
            }
        }
    }

    fun reportInstallError(errorMessage: String) {
        _uiState.update {
            it.copy(updateDownloadState = UpdateDownloadState.Failed(errorMessage))
        }
    }

    fun cancelApkDownload() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.update {
            it.copy(updateDownloadState = UpdateDownloadState.Idle)
        }
    }

    fun dismissUpdateDialog() {
        downloadJob?.cancel()
        downloadJob = null
        _uiState.update {
            it.copy(
                availableUpdate = null,
                updateDownloadState = UpdateDownloadState.Idle,
            )
        }
    }

    fun updateFabPosition(
        verticalFraction: Float,
        anchoredRight: Boolean,
    ) {
        val clamped = verticalFraction.coerceIn(0.02f, 0.88f)
        _uiState.update {
            it.copy(
                fabVerticalFraction = clamped,
                fabAnchoredRight = anchoredRight,
            )
        }
        viewModelScope.launch {
            preferencesRepository.saveFabPosition(clamped, anchoredRight)
        }
    }

    fun setCapturingShare(capturing: Boolean) {
        _uiState.update {
            it.copy(
                isCapturingShare = capturing,
                isMenuExpanded = if (capturing) false else it.isMenuExpanded,
            )
        }
    }

    fun showExitConfirmation() {
        _uiState.update { it.copy(showExitDialog = true, isMenuExpanded = false) }
    }

    fun dismissExitConfirmation() {
        _uiState.update { it.copy(showExitDialog = false) }
    }

    fun showStatusMessage(message: String) {
        _uiState.update { it.copy(statusBannerMessage = message) }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        downloadJob?.cancel()
        weatherJob?.cancel()
        forecastJob?.cancel()
        onlineAiSummaryJob?.cancel()
        aiChatJob?.cancel()
        alertManager.release()
    }

    companion object {
        private const val AUTO_THEME_CHECK_INTERVAL_MS = 60L * 1_000L
        private const val WEATHER_AUTO_REFRESH_INTERVAL_MS = 30L * 60L * 1_000L
    }
}
