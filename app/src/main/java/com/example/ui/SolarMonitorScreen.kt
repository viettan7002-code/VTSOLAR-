package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.ValueCallback
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.SolarAiVoiceGender
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.InitialLoadingOverlay
import com.example.ui.components.NeumorphicStatusToast
import com.example.ui.components.OfflineErrorOverlay
import com.example.ui.components.QuickControlOverlay
import com.example.ui.components.SolarAiAssistantDialog
import com.example.ui.components.SolarForecastDialog
import com.example.ui.components.SolarInfoHeaderBar
import com.example.ui.components.TopEnergyProgressBar
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.UpdateCheckErrorDialog
import com.example.ui.theme.AshGrayBase
import com.example.ui.theme.IceSkyBgBottom
import com.example.ui.theme.IceSkyBgMid
import com.example.ui.theme.IceSkyStatusBar
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.SolarThemeMode
import com.example.util.AppUpdateChecker
import com.example.util.DownloadedApk
import com.example.util.ScreenshotShareHelper
import com.example.util.SolarWeatherService
import com.example.webview.SolarPortalConfig
import com.example.webview.SolarWebViewCallbacks
import com.example.webview.VTSolarWebView
import com.example.webview.configureForManhQuanSolar
import com.example.webview.flushPersistentCookies
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SolarMonitorScreen(
    viewModel: MonitorViewModel,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var webViewRef by remember { mutableStateOf<VTSolarWebView?>(null) }
    var pendingFileChooserCallback by remember {
        mutableStateOf<ValueCallback<Array<Uri>>?>(null)
    }
    var pendingApkToInstall by remember { mutableStateOf<DownloadedApk?>(null) }

    val rootBackgroundModifier = when (uiState.themeMode) {
        SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier.background(
            Brush.verticalGradient(
                colors = listOf(IceSkyStatusBar, IceSkyBgMid, IceSkyBgBottom),
            ),
        )
        SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.background(LightNeuBase)
        SolarThemeMode.ASH_GRAY_3D, SolarThemeMode.ORIGINAL_WEB -> Modifier.background(AshGrayBase)
    }

    fun openSystemApkInstaller(downloadedApk: DownloadedApk) {
        val result = AppUpdateChecker.launchApkInstaller(context, downloadedApk)
        result.onFailure { err ->
            val reason = err.localizedMessage?.takeIf { it.isNotBlank() } ?: err.javaClass.simpleName
            viewModel.reportInstallError(
                context.getString(R.string.update_error_install_failed, reason),
            )
        }
    }

    // Bước D: Sau khi người dùng quay lại từ màn hình cấp quyền "Cài đặt ứng dụng không rõ nguồn gốc"
    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        val apkToInstall = pendingApkToInstall
        if (apkToInstall != null) {
            pendingApkToInstall = null
            if (AppUpdateChecker.canInstallPackages(context)) {
                openSystemApkInstaller(apkToInstall)
            } else {
                viewModel.showStatusMessage(context.getString(R.string.update_permission_denied))
            }
        }
    }

    fun installDownloadedApkWithPermissionCheck(downloadedApk: DownloadedApk) {
        if (AppUpdateChecker.canInstallPackages(context)) {
            openSystemApkInstaller(downloadedApk)
        } else {
            pendingApkToInstall = downloadedApk
            viewModel.showStatusMessage(context.getString(R.string.update_permission_required))
            runCatching {
                unknownSourcesLauncher.launch(
                    AppUpdateChecker.createManageUnknownAppSourcesIntent(context),
                )
            }.onFailure { err ->
                pendingApkToInstall = null
                val reason = err.localizedMessage?.takeIf { it.isNotBlank() } ?: err.javaClass.simpleName
                viewModel.reportInstallError(
                    context.getString(R.string.update_error_install_failed, reason),
                )
            }
        }
    }

    fun startOtaDownloadNow() {
        viewModel.startInAppApkDownload(
            noApkErrorMsg = context.getString(R.string.update_error_no_apk),
            onApkReadyToInstall = { downloadedApk ->
                installDownloadedApkWithPermissionCheck(downloadedApk)
            },
        )
    }

    fun triggerCheckForUpdates() {
        viewModel.checkForUpdates(
            upToDateMsg = context.getString(R.string.update_up_to_date),
            noApkErrorMsg = context.getString(R.string.update_error_no_apk),
        )
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        pendingFileChooserCallback?.onReceiveValue(
            if (uris.isEmpty()) null else uris.toTypedArray(),
        )
        pendingFileChooserCallback = null
    }

    // Runtime permission launcher for optional coarse location & Android 13+ high-priority solar alerts
    val runtimePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        if (results[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            viewModel.refreshWeather(force = true)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshWeather()
        val permissionsToRequest = buildList {
            if (!SolarWeatherService.hasCoarseLocationPermission(context)) {
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (permissionsToRequest.isNotEmpty()) {
            runCatching {
                runtimePermissionsLauncher.launch(permissionsToRequest.toTypedArray())
            }
        }
    }

    DisposableEffect(activity, uiState.keepScreenOn) {
        val window = activity?.window
        if (window != null) {
            if (uiState.keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    webViewRef?.onResume()
                    viewModel.syncAutoDayNightThemeNow()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    flushPersistentCookies()
                    webViewRef?.onPause()
                }
                Lifecycle.Event.ON_STOP -> flushPersistentCookies()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.themeMode, webViewRef) {
        webViewRef?.syncInjectedTheme(uiState.themeMode)
    }

    LaunchedEffect(uiState.themeMode, uiState.aiReport.hasAlert, webViewRef) {
        webViewRef?.syncAiAlertIndicator(uiState.themeMode, uiState.aiReport.hasAlert)
    }

    // Immediate live regex scan on AI dialog open + continuous 5-second live telemetry refresh
    LaunchedEffect(uiState.showAiAssistantDialog, webViewRef) {
        val wv = webViewRef ?: return@LaunchedEffect
        if (uiState.showAiAssistantDialog) {
            while (true) {
                wv.scanTelemetryNow { rawJson ->
                    viewModel.onWebTelemetryReceived(rawJson)
                }
                delay(5_000L)
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        if (uiState.statusBannerMessage != null) {
            delay(2800L)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = true) {
        when {
            uiState.showAiAssistantDialog -> viewModel.dismissAiAssistantDialog()
            uiState.showForecastDialog -> viewModel.dismissForecastDialog()
            uiState.isMenuExpanded -> viewModel.closeMenu()
            webViewRef?.canGoBack() == true -> webViewRef?.goBack()
            else -> viewModel.showExitConfirmation()
        }
    }

    val webCallbacks = remember(viewModel) {
        object : SolarWebViewCallbacks {
            override fun onPageStarted(url: String, canGoBack: Boolean) {
                viewModel.onPageStarted(url, canGoBack)
            }

            override fun onPageFinished(url: String, title: String?, canGoBack: Boolean) {
                viewModel.onPageFinished(url, title, canGoBack)
            }

            override fun onProgressChanged(progress: Int) {
                viewModel.onProgressChanged(progress)
            }

            override fun onMainFrameError(description: String) {
                viewModel.onMainFrameError(description)
            }

            override fun onStatusMessage(message: String) {
                viewModel.showStatusMessage(message)
            }

            override fun onOpenAiAssistant() {
                webViewRef?.scanTelemetryNow { rawJson ->
                    viewModel.onWebTelemetryReceived(rawJson)
                }
                viewModel.openAiAssistantDialog()
            }

            override fun onTelemetryJson(rawJson: String) {
                viewModel.onWebTelemetryReceived(rawJson)
            }

            override fun onShowFileChooser(
                filePathCallback: ValueCallback<Array<Uri>>,
                acceptTypes: Array<String>,
            ): Boolean {
                pendingFileChooserCallback?.onReceiveValue(null)
                pendingFileChooserCallback = filePathCallback
                val mimeType = acceptTypes.firstOrNull { it.contains("/") } ?: "*/*"
                return runCatching {
                    filePickerLauncher.launch(mimeType)
                    true
                }.getOrElse {
                    pendingFileChooserCallback?.onReceiveValue(null)
                    pendingFileChooserCallback = null
                    false
                }
            }
        }
    }

    fun triggerRefresh() {
        val wv = webViewRef ?: return
        viewModel.onRefreshStarted(context.getString(R.string.status_refreshing))
        flushPersistentCookies()
        if (wv.url.isNullOrBlank() || wv.url == "about:blank") {
            wv.loadUrl(SolarPortalConfig.HOME_URL)
        } else {
            wv.reload()
        }
    }

    fun triggerGoHome() {
        val wv = webViewRef ?: return
        viewModel.onRefreshStarted()
        wv.loadUrl(SolarPortalConfig.HOME_URL)
    }

    fun triggerCaptureAndShare() {
        val currentActivity = activity ?: return
        val targetView = webViewRef ?: return
        if (uiState.isCapturingShare) return

        viewModel.setCapturingShare(true)
        coroutineScope.launch {
            delay(220L)
            val success = ScreenshotShareHelper.captureAndShare(
                activity = currentActivity,
                targetView = targetView,
            )
            viewModel.setCapturingShare(false)
            if (!success) {
                viewModel.showStatusMessage(context.getString(R.string.share_error))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(rootBackgroundModifier)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("solar_monitor_root"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedVisibility(
                visible = uiState.showInfoHeaderBar,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                SolarInfoHeaderBar(
                    themeMode = uiState.themeMode,
                    weatherInfo = uiState.weatherInfo,
                    isWeatherLoading = uiState.isWeatherLoading,
                    onOpenWeatherForecast = { viewModel.openForecastDialog() },
                )
            }

            AndroidView(
                factory = { viewContext ->
                    VTSolarWebView(viewContext).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                        currentThemeMode = uiState.themeMode
                        configureForManhQuanSolar(callbacks = webCallbacks)
                        loadUrl(SolarPortalConfig.HOME_URL)
                        webViewRef = this
                    }
                },
                onRelease = { webView ->
                    flushPersistentCookies()
                    webView.stopLoading()
                    webView.destroy()
                    if (webViewRef === webView) {
                        webViewRef = null
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .testTag("solar_webview"),
            )
        }

        TopEnergyProgressBar(
            progress = uiState.loadingProgress,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        val errorMsg = uiState.errorMessage
        if (errorMsg != null) {
            OfflineErrorOverlay(
                errorDetail = errorMsg,
                onRetry = { triggerRefresh() },
                onGoHome = { triggerGoHome() },
            )
        }

        InitialLoadingOverlay(visible = uiState.isInitialLoad && errorMsg == null)

        if (!uiState.isCapturingShare) {
            QuickControlOverlay(
                isExpanded = uiState.isMenuExpanded,
                keepScreenOn = uiState.keepScreenOn,
                showInfoHeaderBar = uiState.showInfoHeaderBar,
                themeMode = uiState.themeMode,
                autoDayNightTheme = uiState.autoDayNightTheme,
                isCheckingUpdate = uiState.isCheckingUpdate,
                onToggleMenu = { viewModel.toggleMenu() },
                onCloseMenu = { viewModel.closeMenu() },
                onOpenAiAssistant = {
                    webViewRef?.scanTelemetryNow { rawJson ->
                        viewModel.onWebTelemetryReceived(rawJson)
                    }
                    viewModel.openAiAssistantDialog()
                },
                onGoHome = { triggerGoHome() },
                onToggleKeepScreenOn = {
                    viewModel.toggleKeepScreenOn(
                        activeMsg = context.getString(R.string.status_keep_screen_on_active),
                        inactiveMsg = context.getString(R.string.status_keep_screen_on_inactive),
                    )
                },
                onToggleShowInfoHeaderBar = {
                    viewModel.toggleShowInfoHeaderBar(
                        shownMsg = context.getString(R.string.status_info_header_shown),
                        hiddenMsg = context.getString(R.string.status_info_header_hidden),
                    )
                },
                onToggleAutoDayNightTheme = {
                    viewModel.toggleAutoDayNightTheme(
                        enabledDayMsg = context.getString(R.string.status_auto_theme_day_active),
                        enabledNightMsg = context.getString(R.string.status_auto_theme_night_active),
                        disabledMsg = context.getString(R.string.status_auto_theme_disabled),
                    )
                },
                onSelectThemeMode = { selectedMode ->
                    val statusMsg = when (selectedMode) {
                        SolarThemeMode.LIGHT_NEUMORPHISM -> context.getString(R.string.status_theme_light_neu)
                        SolarThemeMode.ASH_GRAY_3D -> context.getString(R.string.status_theme_ash_gray_3d)
                        SolarThemeMode.ICE_SKY_BLUE_3D -> context.getString(R.string.status_theme_ice_sky_blue_3d)
                        SolarThemeMode.ORIGINAL_WEB -> context.getString(R.string.status_theme_original_web)
                    }
                    viewModel.selectThemeMode(selectedMode, statusMsg)
                },
                onCaptureAndShare = { triggerCaptureAndShare() },
                onCheckUpdate = { triggerCheckForUpdates() },
            )
        }

        NeumorphicStatusToast(
            message = uiState.statusBannerMessage,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        // Detailed error dialog when Step A (GitHub Releases API check) fails
        val checkError = uiState.updateCheckError
        if (checkError != null) {
            UpdateCheckErrorDialog(
                errorMessage = checkError,
                onDismiss = { viewModel.dismissUpdateCheckError() },
                onRetry = { triggerCheckForUpdates() },
            )
        }

        // In-App OTA Update Dialog (Immediate MediaStore.Downloads Download -> Package Installer)
        val updateInfo = uiState.availableUpdate
        if (updateInfo != null) {
            UpdateAvailableDialog(
                updateInfo = updateInfo,
                downloadState = uiState.updateDownloadState,
                onDismiss = { viewModel.dismissUpdateDialog() },
                onStartDownload = { startOtaDownloadNow() },
                onCancelDownload = { viewModel.cancelApkDownload() },
                onLaunchInstaller = { downloadedApk ->
                    installDownloadedApkWithPermissionCheck(downloadedApk)
                },
            )
        }

        if (uiState.showForecastDialog) {
            SolarForecastDialog(
                themeMode = uiState.themeMode,
                forecasts = uiState.tenDayForecast,
                isLoading = uiState.isForecastLoading,
                errorMessage = uiState.forecastError,
                onRefresh = {
                    viewModel.refreshWeather(force = true)
                    viewModel.loadTenDayForecast(force = true)
                },
                onDismiss = { viewModel.dismissForecastDialog() },
            )
        }

        if (uiState.showAiAssistantDialog) {
            SolarAiAssistantDialog(
                themeMode = uiState.themeMode,
                telemetry = uiState.latestTelemetry,
                weatherInfo = uiState.weatherInfo,
                report = uiState.aiReport,
                alertSettings = uiState.alertSettings,
                aiVoiceGender = uiState.aiVoiceGender,
                systemProfile = uiState.systemProfile,
                geminiApiKey = uiState.geminiApiKey,
                onlineSummary = uiState.onlineAiSummary,
                isOnlineAiLoading = uiState.isOnlineAiLoading,
                isOnlineAiActive = uiState.isOnlineAiActive,
                isGeminiOnline = uiState.isGeminiOnline,
                onlineAiError = uiState.onlineAiError,
                chatMessages = uiState.aiChatMessages,
                isChatReplying = uiState.isAiChatReplying,
                isSpeaking = uiState.isAiSpeaking,
                onAdjust12vThreshold = { volts ->
                    viewModel.updateLowBattery12vThreshold(
                        volts = volts,
                        savedMsg = context.getString(R.string.status_ai_threshold_saved),
                    )
                },
                onAdjust24vThreshold = { volts ->
                    viewModel.updateLowBattery24vThreshold(
                        volts = volts,
                        savedMsg = context.getString(R.string.status_ai_threshold_saved),
                    )
                },
                onAdjustHighTempThreshold = { tempC ->
                    viewModel.updateHighTempThreshold(
                        tempC = tempC,
                        savedMsg = context.getString(R.string.status_ai_threshold_saved),
                    )
                },
                onToggleVoiceAlerts = {
                    viewModel.toggleVoiceAlerts(
                        enabledMsg = context.getString(R.string.status_ai_voice_enabled),
                        disabledMsg = context.getString(R.string.status_ai_voice_disabled),
                    )
                },
                onSelectVoiceGender = { gender ->
                    val statusMsg = when (gender) {
                        SolarAiVoiceGender.FEMALE -> context.getString(R.string.status_ai_voice_female_selected)
                        SolarAiVoiceGender.MALE -> context.getString(R.string.status_ai_voice_male_selected)
                    }
                    viewModel.selectAiVoiceGender(gender = gender, statusMsg = statusMsg)
                },
                onSaveSystemProfile = { profile ->
                    viewModel.saveSystemProfile(
                        profile = profile,
                        savedMsg = context.getString(R.string.status_ai_profile_saved),
                    )
                },
                onSaveAndConnectGeminiKey = { apiKey ->
                    viewModel.saveGeminiApiKeyAndConnect(
                        apiKey = apiKey,
                        savedMsg = context.getString(R.string.status_gemini_key_saved),
                        clearedMsg = context.getString(R.string.status_gemini_key_cleared),
                    )
                },
                onRefreshScan = {
                    val wv = webViewRef
                    if (wv != null) {
                        wv.scanTelemetryNow { rawJson ->
                            viewModel.onWebTelemetryReceived(rawJson)
                            viewModel.refreshOnlineAiSummary(force = true)
                        }
                    } else {
                        viewModel.refreshOnlineAiSummary(force = true)
                    }
                    viewModel.refreshWeather(force = true)
                },
                onSendQuestion = { question -> viewModel.sendAiChatQuestion(question) },
                onSpeakMessage = { msg -> viewModel.speakAiText(msg) },
                onToggleSpeakReport = { viewModel.toggleSpeakAiReport() },
                onDismiss = { viewModel.dismissAiAssistantDialog() },
            )
        }

        if (uiState.showExitDialog) {
            ExitConfirmationDialog(
                onDismiss = { viewModel.dismissExitConfirmation() },
                onConfirmExit = {
                    flushPersistentCookies()
                    viewModel.dismissExitConfirmation()
                    onExitApp()
                },
            )
        }
    }
}
