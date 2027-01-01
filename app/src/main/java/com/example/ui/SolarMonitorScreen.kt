package com.example.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.ValueCallback
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.SolarAiVoiceGender
import com.example.ai.SolarSystemPage
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.InitialLoadingOverlay
import com.example.ui.components.NeumorphicStatusToast
import com.example.ui.components.OAuthPopupDialog
import com.example.ui.components.OfflineErrorOverlay
import com.example.ui.components.QuickControlOverlay
import com.example.ui.components.SolarAiAssistantDialog
import com.example.ui.components.SolarForecastDialog
import com.example.ui.components.SolarInfoHeaderBar
import com.example.ui.components.SolarIotUrlDialog
import com.example.ui.components.TopEnergyProgressBar
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.components.UpdateCheckErrorDialog
import com.example.ui.theme.AshGrayAccentAmber
import com.example.ui.theme.AshGrayAccentEmerald
import com.example.ui.theme.AshGrayBase
import com.example.ui.theme.IceSkyAccentDeepOcean
import com.example.ui.theme.IceSkyAccentOcean
import com.example.ui.theme.IceSkyBgBottom
import com.example.ui.theme.IceSkyBgMid
import com.example.ui.theme.IceSkyStatusBar
import com.example.ui.theme.LightNeuAccentOrange
import com.example.ui.theme.LightNeuBase
import com.example.ui.theme.SolarThemeMode
import com.example.ui.theme.solarThemeSurface
import com.example.util.AppUpdateChecker
import com.example.util.DownloadedApk
import com.example.util.ScreenshotShareHelper
import com.example.util.SolarWeatherService
import com.example.webview.SolarPortalConfig
import com.example.webview.SolarWebViewCallbacks
import com.example.webview.VTSolarWebView
import com.example.webview.configureForManhQuanSolar
import com.example.webview.configureForSolarIot
import com.example.webview.createOAuthPopupWebView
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
    val density = LocalDensity.current

    // Hai WebView độc lập chạy song song: giữ nguyên DOM, trạng thái cuộn và Cookie đăng nhập
    var manhQuanWebViewRef by remember { mutableStateOf<VTSolarWebView?>(null) }
    var solarIotWebViewRef by remember { mutableStateOf<VTSolarWebView?>(null) }
    var lastLoadedSolarIotUrl by remember { mutableStateOf("") }

    // Trạng thái WebView popup Google OAuth hiển thị trực tiếp trong Dialog toàn màn hình
    var oauthPopupWebView by remember { mutableStateOf<VTSolarWebView?>(null) }
    var popupHostLabel by remember { mutableStateOf("accounts.google.com") }
    var popupProgress by remember { mutableIntStateOf(0) }

    var pendingFileChooserCallback by remember {
        mutableStateOf<ValueCallback<Array<Uri>>?>(null)
    }
    var pendingApkToInstall by remember { mutableStateOf<DownloadedApk?>(null) }

    val activeWebView: VTSolarWebView? = when (uiState.activeSystemPage) {
        SolarSystemPage.MANH_QUAN -> manhQuanWebViewRef
        SolarSystemPage.SOLAR_IOT -> solarIotWebViewRef
    }

    fun closeOAuthPopup(
        reloadSolarIot: Boolean = false,
        reloadManhQuan: Boolean = false,
    ) {
        val currentPopup = oauthPopupWebView
        oauthPopupWebView = null
        popupProgress = 0
        flushPersistentCookies()
        if (currentPopup != null) {
            runCatching {
                (currentPopup.parent as? ViewGroup)?.removeView(currentPopup)
            }
            currentPopup.post {
                runCatching {
                    currentPopup.stopLoading()
                    currentPopup.destroy()
                }
            }
        }
        if (reloadSolarIot) {
            solarIotWebViewRef?.reload()
        } else if (reloadManhQuan) {
            manhQuanWebViewRef?.reload()
        }
        val targetWv = if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
            solarIotWebViewRef
        } else {
            manhQuanWebViewRef
        }
        targetWv?.post {
            targetWv.activateForInputFocus()
        }
    }

    fun openOAuthPopupWindow(
        sourcePage: SolarSystemPage,
        resultMsg: Message,
    ): Boolean {
        val transport = resultMsg.obj as? WebView.WebViewTransport ?: return false
        closeOAuthPopup()
        popupHostLabel = "accounts.google.com"
        popupProgress = 12
        val popupWv = createOAuthPopupWebView(
            context = context,
            sourcePage = sourcePage,
            onTitleOrHostChanged = { host -> popupHostLabel = host },
            onProgressChanged = { progress -> popupProgress = progress },
            onAutoReturnToParent = {
                closeOAuthPopup(
                    reloadSolarIot = sourcePage == SolarSystemPage.SOLAR_IOT,
                    reloadManhQuan = sourcePage == SolarSystemPage.MANH_QUAN,
                )
            },
            onCloseRequested = {
                closeOAuthPopup(
                    reloadSolarIot = sourcePage == SolarSystemPage.SOLAR_IOT,
                    reloadManhQuan = sourcePage == SolarSystemPage.MANH_QUAN,
                )
            },
        )
        transport.webView = popupWv
        resultMsg.sendToTarget()
        oauthPopupWebView = popupWv
        return true
    }

    val rootBackgroundModifier = if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
        Modifier.background(androidx.compose.ui.graphics.Color(0xFF0B132B))
    } else {
        when (uiState.themeMode) {
            SolarThemeMode.ICE_SKY_BLUE_3D -> Modifier.background(
                Brush.verticalGradient(
                    colors = listOf(IceSkyStatusBar, IceSkyBgMid, IceSkyBgBottom),
                ),
            )
            SolarThemeMode.LIGHT_NEUMORPHISM -> Modifier.background(LightNeuBase)
            SolarThemeMode.ASH_GRAY_3D, SolarThemeMode.ORIGINAL_WEB -> Modifier.background(AshGrayBase)
        }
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

    DisposableEffect(lifecycleOwner, manhQuanWebViewRef, solarIotWebViewRef, oauthPopupWebView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    manhQuanWebViewRef?.onResume()
                    solarIotWebViewRef?.onResume()
                    oauthPopupWebView?.onResume()
                    viewModel.syncAutoDayNightThemeNow()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    flushPersistentCookies()
                    manhQuanWebViewRef?.onPause()
                    solarIotWebViewRef?.onPause()
                    oauthPopupWebView?.onPause()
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

    DisposableEffect(Unit) {
        onDispose {
            oauthPopupWebView?.let { popup ->
                flushPersistentCookies()
                runCatching {
                    (popup.parent as? ViewGroup)?.removeView(popup)
                    popup.stopLoading()
                    popup.destroy()
                }
            }
        }
    }

    // Bắt buộc chuyển focus bàn phím ảo sang WebView đang mở mỗi khi chuyển tab giữa Mạnh Quân Solar & SolarIOT
    LaunchedEffect(
        uiState.activeSystemPage,
        manhQuanWebViewRef,
        solarIotWebViewRef,
        oauthPopupWebView,
    ) {
        val popup = oauthPopupWebView
        if (popup != null) {
            manhQuanWebViewRef?.deactivateInputFocus()
            solarIotWebViewRef?.deactivateInputFocus()
            popup.post { popup.activateForInputFocus() }
            return@LaunchedEffect
        }
        val activeWv: VTSolarWebView?
        val inactiveWv: VTSolarWebView?
        if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
            activeWv = solarIotWebViewRef
            inactiveWv = manhQuanWebViewRef
        } else {
            activeWv = manhQuanWebViewRef
            inactiveWv = solarIotWebViewRef
        }
        inactiveWv?.deactivateInputFocus()
        activeWv?.visibility = View.VISIBLE
        activeWv?.activateForInputFocus()
        // Xác nhận lại focus ngay sau khi hiệu ứng trượt 300ms kết thúc để bàn phím Android luôn bật bình thường
        delay(320L)
        if (oauthPopupWebView == null) {
            activeWv?.activateForInputFocus()
        }
    }

    // Đồng bộ chủ đề giao diện & chế độ Tự động Sáng/Tối cho Mạnh Quân Solar (SolarIOT giữ nguyên giao diện gốc sắc nét)
    LaunchedEffect(uiState.themeMode, manhQuanWebViewRef) {
        manhQuanWebViewRef?.syncInjectedTheme(uiState.themeMode)
    }

    LaunchedEffect(uiState.themeMode, uiState.aiReport.hasAlert, manhQuanWebViewRef) {
        manhQuanWebViewRef?.syncAiAlertIndicator(uiState.themeMode, uiState.aiReport.hasAlert)
    }

    // Tự động nạp trang Solar IOT 3KW ngay khi có URL mặc định hoặc khi người dùng lưu URL mới (không reload khi chuyển tab)
    LaunchedEffect(uiState.solarIotUrl, solarIotWebViewRef) {
        val iotWv = solarIotWebViewRef ?: return@LaunchedEffect
        val targetUrl = uiState.solarIotUrl.trim().ifBlank { SolarPortalConfig.SOLAR_IOT_DEFAULT_URL }
        if (targetUrl.isNotEmpty() && targetUrl != lastLoadedSolarIotUrl) {
            lastLoadedSolarIotUrl = targetUrl
            iotWv.loadUrl(targetUrl)
        }
    }

    // Quét tức thì từ WebView đang mở (Mạnh Quân Solar hoặc Solar IOT 3KW) & làm mới mỗi 5 giây
    LaunchedEffect(
        uiState.showAiAssistantDialog,
        uiState.activeSystemPage,
        manhQuanWebViewRef,
        solarIotWebViewRef,
    ) {
        val activePage = uiState.activeSystemPage
        val wv = when (activePage) {
            SolarSystemPage.MANH_QUAN -> manhQuanWebViewRef
            SolarSystemPage.SOLAR_IOT -> solarIotWebViewRef
        } ?: return@LaunchedEffect
        if (uiState.showAiAssistantDialog) {
            while (true) {
                wv.scanTelemetryNow(sourcePage = activePage) { rawJson ->
                    viewModel.onWebTelemetryReceived(rawJson, sourcePage = activePage)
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
        val popup = oauthPopupWebView
        when {
            popup != null -> {
                if (popup.canGoBack()) {
                    popup.goBack()
                } else {
                    closeOAuthPopup()
                }
            }
            uiState.showSolarIotUrlDialog -> viewModel.dismissSolarIotUrlDialog()
            uiState.showAiAssistantDialog -> viewModel.dismissAiAssistantDialog()
            uiState.showForecastDialog -> viewModel.dismissForecastDialog()
            uiState.isMenuExpanded -> viewModel.closeMenu()
            activeWebView?.canGoBack() == true -> activeWebView.goBack()
            uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT -> {
                viewModel.switchToManhQuanPage(
                    context.getString(R.string.status_switched_manh_quan),
                )
            }
            else -> viewModel.showExitConfirmation()
        }
    }

    val manhQuanCallbacks = remember(viewModel) {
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
                manhQuanWebViewRef?.scanTelemetryNow(sourcePage = SolarSystemPage.MANH_QUAN) { rawJson ->
                    viewModel.onWebTelemetryReceived(rawJson, sourcePage = SolarSystemPage.MANH_QUAN)
                }
                viewModel.openAiAssistantDialog()
            }

            override fun onOpenSolarIotPage() {
                viewModel.onRequestOpenSolarIot(
                    switchedStatusMsg = context.getString(R.string.status_switched_solar_iot),
                )
            }

            override fun onTelemetryJson(rawJson: String) {
                viewModel.onWebTelemetryReceived(rawJson, sourcePage = SolarSystemPage.MANH_QUAN)
            }

            override fun onOpenPopupWindow(resultMsg: Message, isDialog: Boolean): Boolean {
                return openOAuthPopupWindow(
                    sourcePage = SolarSystemPage.MANH_QUAN,
                    resultMsg = resultMsg,
                )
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

    val solarIotCallbacks = remember(viewModel) {
        object : SolarWebViewCallbacks {
            override fun onPageStarted(url: String, canGoBack: Boolean) {
                viewModel.onSolarIotPageStarted()
            }

            override fun onPageFinished(url: String, title: String?, canGoBack: Boolean) {
                viewModel.onSolarIotPageFinished()
            }

            override fun onProgressChanged(progress: Int) {
                viewModel.onSolarIotProgressChanged(progress)
            }

            override fun onMainFrameError(description: String) {
                viewModel.onSolarIotMainFrameError(description)
            }

            override fun onStatusMessage(message: String) {
                viewModel.showStatusMessage(message)
            }

            override fun onOpenAiAssistant() {
                solarIotWebViewRef?.scanTelemetryNow(sourcePage = SolarSystemPage.SOLAR_IOT) { rawJson ->
                    viewModel.onWebTelemetryReceived(rawJson, sourcePage = SolarSystemPage.SOLAR_IOT)
                }
                viewModel.openAiAssistantDialog()
            }

            override fun onOpenManhQuanPage() {
                viewModel.switchToManhQuanPage(
                    switchedStatusMsg = context.getString(R.string.status_switched_manh_quan),
                )
            }

            override fun onTelemetryJson(rawJson: String) {
                viewModel.onWebTelemetryReceived(rawJson, sourcePage = SolarSystemPage.SOLAR_IOT)
            }

            override fun onOpenPopupWindow(resultMsg: Message, isDialog: Boolean): Boolean {
                return openOAuthPopupWindow(
                    sourcePage = SolarSystemPage.SOLAR_IOT,
                    resultMsg = resultMsg,
                )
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
        flushPersistentCookies()
        if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
            val wv = solarIotWebViewRef ?: return
            val savedUrl = uiState.solarIotUrl.trim().ifBlank { SolarPortalConfig.SOLAR_IOT_DEFAULT_URL }
            viewModel.showStatusMessage(context.getString(R.string.status_refreshing))
            if (wv.url.isNullOrBlank() || wv.url == "about:blank") {
                lastLoadedSolarIotUrl = savedUrl
                wv.loadUrl(savedUrl)
            } else {
                wv.reload()
            }
        } else {
            val wv = manhQuanWebViewRef ?: return
            viewModel.onRefreshStarted(context.getString(R.string.status_refreshing))
            if (wv.url.isNullOrBlank() || wv.url == "about:blank") {
                wv.loadUrl(SolarPortalConfig.HOME_URL)
            } else {
                wv.reload()
            }
        }
    }

    fun triggerGoHome() {
        if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
            val wv = solarIotWebViewRef
            val savedUrl = uiState.solarIotUrl.trim().ifBlank { SolarPortalConfig.SOLAR_IOT_DEFAULT_URL }
            if (wv != null) {
                lastLoadedSolarIotUrl = savedUrl
                wv.loadUrl(savedUrl)
            } else {
                viewModel.switchToManhQuanPage(
                    context.getString(R.string.status_switched_manh_quan),
                )
            }
        } else {
            val wv = manhQuanWebViewRef ?: return
            viewModel.onRefreshStarted()
            wv.loadUrl(SolarPortalConfig.HOME_URL)
        }
    }

    fun triggerCaptureAndShare() {
        val currentActivity = activity ?: return
        val targetView = activeWebView ?: return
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

    // Hiệu ứng chuyển trang mượt 300ms (Crossfade + trượt ngang nhẹ) giữa 2 WebView song song
    val iotTransitionProgress by animateFloatAsState(
        targetValue = if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) 1f else 0f,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "dual_solar_page_transition",
    )
    val slideDistancePx = with(density) { 42.dp.toPx() }

    val activeLoadingProgress = if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
        uiState.solarIotLoadingProgress
    } else {
        uiState.loadingProgress
    }
    val activeErrorMsg = if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) {
        uiState.solarIotErrorMessage
    } else {
        uiState.errorMessage
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(rootBackgroundModifier)
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .imePadding()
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

            // Vùng WebView kép chạy song song (giữ nguyên phiên đăng nhập và DOM cho cả 2 hệ thống)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
            ) {
                // Trang 1: Mạnh Quân Solar (áp dụng đầy đủ 4 chủ đề giao diện & nút AI / Solar IOT)
                AndroidView(
                    factory = { viewContext ->
                        VTSolarWebView(viewContext).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            currentThemeMode = uiState.themeMode
                            configureForManhQuanSolar(callbacks = manhQuanCallbacks)
                            loadUrl(SolarPortalConfig.HOME_URL)
                            manhQuanWebViewRef = this
                        }
                    },
                    update = { webView ->
                        val isHidden = iotTransitionProgress >= 0.999f
                        webView.visibility = if (isHidden) View.INVISIBLE else View.VISIBLE
                        if (isHidden) {
                            if (webView.isFocusable) webView.deactivateInputFocus()
                        } else if (uiState.activeSystemPage == SolarSystemPage.MANH_QUAN && oauthPopupWebView == null) {
                            if (!webView.isFocusable) webView.isFocusable = true
                            if (!webView.isFocusableInTouchMode) webView.isFocusableInTouchMode = true
                        }
                    },
                    onRelease = { webView ->
                        flushPersistentCookies()
                        webView.stopLoading()
                        webView.destroy()
                        if (manhQuanWebViewRef === webView) {
                            manhQuanWebViewRef = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(if (uiState.activeSystemPage == SolarSystemPage.MANH_QUAN) 1f else 0f)
                        .graphicsLayer {
                            alpha = (1f - iotTransitionProgress).coerceIn(0f, 1f)
                            translationX = -slideDistancePx * iotTransitionProgress
                        }
                        .testTag("solar_webview"),
                )

                // Trang 2: Hệ Độc Lập 3KW — Solar IOT (giữ nguyên giao diện gốc xanh đen sắc nét 100%, Cookie vĩnh viễn)
                AndroidView(
                    factory = { viewContext ->
                        VTSolarWebView(viewContext).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT,
                            )
                            currentThemeMode = uiState.themeMode
                            configureForSolarIot(callbacks = solarIotCallbacks)
                            val initialIotUrl = uiState.solarIotUrl
                                .trim()
                                .ifBlank { SolarPortalConfig.SOLAR_IOT_DEFAULT_URL }
                            lastLoadedSolarIotUrl = initialIotUrl
                            loadUrl(initialIotUrl)
                            solarIotWebViewRef = this
                        }
                    },
                    update = { webView ->
                        val isHidden = iotTransitionProgress <= 0.001f
                        webView.visibility = if (isHidden) View.INVISIBLE else View.VISIBLE
                        if (isHidden) {
                            if (webView.isFocusable) webView.deactivateInputFocus()
                        } else if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT && oauthPopupWebView == null) {
                            if (!webView.isFocusable) webView.isFocusable = true
                            if (!webView.isFocusableInTouchMode) webView.isFocusableInTouchMode = true
                        }
                    },
                    onRelease = { webView ->
                        flushPersistentCookies()
                        webView.stopLoading()
                        webView.destroy()
                        if (solarIotWebViewRef === webView) {
                            solarIotWebViewRef = null
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(if (uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT) 1f else 0f)
                        .graphicsLayer {
                            alpha = iotTransitionProgress.coerceIn(0f, 1f)
                            translationX = slideDistancePx * (1f - iotTransitionProgress)
                        }
                        .testTag("solar_iot_webview"),
                )

                // Nút tròn nổi khối 3D "VT" ở góc trên bên trái trang Solar IOT (che lấp hoàn toàn logo SolarIOT gốc)
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.activeSystemPage == SolarSystemPage.SOLAR_IOT &&
                        !uiState.isCapturingShare &&
                        oauthPopupWebView == null,
                    enter = fadeIn(tween(240)) + scaleIn(initialScale = 0.85f),
                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .zIndex(9999f)
                        .padding(top = 9.dp, start = 9.dp),
                ) {
                    SolarIotReturnVtButton(
                        themeMode = uiState.themeMode,
                        onClick = {
                            viewModel.switchToManhQuanPage(
                                context.getString(R.string.status_switched_manh_quan),
                            )
                        },
                    )
                }
            }
        }

        TopEnergyProgressBar(
            progress = activeLoadingProgress,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        if (activeErrorMsg != null && oauthPopupWebView == null) {
            OfflineErrorOverlay(
                errorDetail = activeErrorMsg,
                onRetry = { triggerRefresh() },
                onGoHome = { triggerGoHome() },
            )
        }

        InitialLoadingOverlay(
            visible = uiState.activeSystemPage == SolarSystemPage.MANH_QUAN &&
                uiState.isInitialLoad &&
                activeErrorMsg == null,
        )

        // Dialog toàn màn hình hiển thị trực tiếp popupWebView Google OAuth (có nút X đóng góc trên phải)
        val currentOAuthPopup = oauthPopupWebView
        if (currentOAuthPopup != null) {
            OAuthPopupDialog(
                popupWebView = currentOAuthPopup,
                hostLabel = popupHostLabel,
                progress = popupProgress,
                themeMode = uiState.themeMode,
                onNavigateBack = {
                    if (currentOAuthPopup.canGoBack()) {
                        currentOAuthPopup.goBack()
                    } else {
                        closeOAuthPopup()
                    }
                },
                onClose = { closeOAuthPopup() },
            )
        }

        if (!uiState.isCapturingShare && oauthPopupWebView == null) {
            QuickControlOverlay(
                isExpanded = uiState.isMenuExpanded,
                keepScreenOn = uiState.keepScreenOn,
                showInfoHeaderBar = uiState.showInfoHeaderBar,
                themeMode = uiState.themeMode,
                autoDayNightTheme = uiState.autoDayNightTheme,
                solarIotUrl = uiState.solarIotUrl,
                isCheckingUpdate = uiState.isCheckingUpdate,
                onToggleMenu = { viewModel.toggleMenu() },
                onCloseMenu = { viewModel.closeMenu() },
                onOpenAiAssistant = {
                    val activePage = uiState.activeSystemPage
                    activeWebView?.scanTelemetryNow(sourcePage = activePage) { rawJson ->
                        viewModel.onWebTelemetryReceived(rawJson, sourcePage = activePage)
                    }
                    viewModel.openAiAssistantDialog()
                },
                onGoHome = { triggerGoHome() },
                onOpenSolarIotUrlSettings = { viewModel.openSolarIotUrlSettingsDialog() },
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

        // Hộp thoại nhập / chỉnh sửa đường dẫn Solar IOT 3KW (kèm nút Dán Link)
        if (uiState.showSolarIotUrlDialog) {
            SolarIotUrlDialog(
                themeMode = uiState.themeMode,
                currentUrl = uiState.solarIotUrl,
                openImmediatelyAfterSave = uiState.solarIotDialogOpenImmediately,
                onSaveUrl = { normalizedUrl, openImmediately ->
                    viewModel.saveSolarIotUrl(
                        normalizedUrl = normalizedUrl,
                        openImmediately = openImmediately,
                        savedMsg = context.getString(R.string.status_solar_iot_saved),
                        switchedMsg = context.getString(R.string.status_switched_solar_iot),
                    )
                },
                onDismiss = { viewModel.dismissSolarIotUrlDialog() },
            )
        }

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
                    val activePage = uiState.activeSystemPage
                    val wv = activeWebView
                    if (wv != null) {
                        wv.scanTelemetryNow(sourcePage = activePage) { rawJson ->
                            viewModel.onWebTelemetryReceived(rawJson, sourcePage = activePage)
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

@Composable
private fun SolarIotReturnVtButton(
    themeMode: SolarThemeMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val labelDescription = stringResource(R.string.cd_switch_to_manh_quan)
    val rippleColor = when {
        themeMode.isIceGlass -> IceSkyAccentOcean
        themeMode.isLightNeu -> LightNeuAccentOrange
        else -> AshGrayAccentEmerald
    }
    val textColor = when (themeMode) {
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentDeepOcean
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber
        SolarThemeMode.ORIGINAL_WEB -> androidx.compose.ui.graphics.Color(0xFFFBBF24)
    }
    val ringColor = when (themeMode) {
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyAccentOcean.copy(alpha = 0.55f)
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuAccentOrange.copy(alpha = 0.42f)
        SolarThemeMode.ASH_GRAY_3D -> AshGrayAccentAmber.copy(alpha = 0.55f)
        SolarThemeMode.ORIGINAL_WEB -> androidx.compose.ui.graphics.Color(0xFF38BDF8).copy(alpha = 0.55f)
    }
    val opaqueFillColor = when (themeMode) {
        SolarThemeMode.ICE_SKY_BLUE_3D -> IceSkyStatusBar
        SolarThemeMode.LIGHT_NEUMORPHISM -> LightNeuBase
        SolarThemeMode.ASH_GRAY_3D -> AshGrayBase
        SolarThemeMode.ORIGINAL_WEB -> androidx.compose.ui.graphics.Color(0xFF0F1E36)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(46.dp)
            .solarThemeSurface(
                themeMode = themeMode,
                cornerRadius = 23.dp,
                shadowOffset = 4.dp,
                shadowBlur = 8.dp,
                strongIceGlass = true,
            )
            .background(color = opaqueFillColor, shape = CircleShape)
            .border(
                width = 1.4.dp,
                color = ringColor,
                shape = CircleShape,
            )
            .semantics { contentDescription = labelDescription }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = rippleColor),
                role = Role.Button,
                onClick = onClick,
            )
            .testTag("solar_iot_return_vt_button"),
    ) {
        Text(
            text = "VT",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
            ),
            color = textColor,
            maxLines = 1,
        )
    }
}
