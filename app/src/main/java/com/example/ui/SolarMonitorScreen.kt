package com.example.ui

import android.app.Activity
import android.net.Uri
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.ValueCallback
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.ExitConfirmationDialog
import com.example.ui.components.InitialLoadingOverlay
import com.example.ui.components.NeumorphicStatusToast
import com.example.ui.components.OfflineErrorOverlay
import com.example.ui.components.QuickControlOverlay
import com.example.ui.components.TopEnergyProgressBar
import com.example.ui.components.UpdateAvailableDialog
import com.example.ui.theme.CementGrayBase
import com.example.util.AppUpdateChecker
import com.example.util.ScreenshotShareHelper
import com.example.webview.SolarPortalConfig
import com.example.webview.SolarWebViewCallbacks
import com.example.webview.VTSolarWebView
import com.example.webview.configureForManhQuanSolar
import com.example.webview.flushPersistentCookies
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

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
    var pendingDownloadAfterInstallPermission by remember { mutableStateOf(false) }

    fun installDownloadedApk(apkFile: File) {
        val launched = AppUpdateChecker.launchApkInstaller(context, apkFile)
        if (!launched) {
            viewModel.showStatusMessage(context.getString(R.string.update_error_install_failed))
        }
    }

    fun startOtaDownloadNow() {
        viewModel.startInAppApkDownload(
            noApkErrorMsg = context.getString(R.string.update_error_no_apk),
            downloadFailedMsg = context.getString(R.string.update_error_download_failed),
            onApkReadyToInstall = { apkFile ->
                installDownloadedApk(apkFile)
            },
        )
    }

    // Launcher for system "Install unknown apps" permission screen -> auto-resumes download on return
    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        if (pendingDownloadAfterInstallPermission) {
            pendingDownloadAfterInstallPermission = false
            if (AppUpdateChecker.canInstallPackages(context)) {
                startOtaDownloadNow()
            } else {
                viewModel.showStatusMessage(context.getString(R.string.update_permission_denied))
            }
        }
    }

    fun triggerOtaDownloadWithPermissionCheck() {
        if (AppUpdateChecker.canInstallPackages(context)) {
            startOtaDownloadNow()
        } else {
            pendingDownloadAfterInstallPermission = true
            viewModel.showStatusMessage(context.getString(R.string.update_permission_required))
            runCatching {
                unknownSourcesLauncher.launch(
                    AppUpdateChecker.createManageUnknownAppSourcesIntent(context),
                )
            }.onFailure {
                pendingDownloadAfterInstallPermission = false
                viewModel.showStatusMessage(context.getString(R.string.update_permission_denied))
            }
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents(),
    ) { uris ->
        pendingFileChooserCallback?.onReceiveValue(
            if (uris.isEmpty()) null else uris.toTypedArray(),
        )
        pendingFileChooserCallback = null
    }

    // Apply FLAG_KEEP_SCREEN_ON cleanly whenever keepScreenOn toggles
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

    // Keep cookies flushed and WebView timers synchronized with Activity lifecycle
    DisposableEffect(lifecycleOwner, webViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> webViewRef?.onResume()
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

    // Live-toggle Cement Gray Neumorphism + Energy Orange CSS injection in WebView
    LaunchedEffect(uiState.orangeGrayThemeEnabled, webViewRef) {
        webViewRef?.syncInjectedTheme(uiState.orangeGrayThemeEnabled)
    }

    // Auto-dismiss status toast after a short delay
    LaunchedEffect(uiState.statusBannerMessage) {
        if (uiState.statusBannerMessage != null) {
            delay(2800L)
            viewModel.clearStatusMessage()
        }
    }

    // Physical / gesture back navigation: collapse menu -> WebView history -> Exit confirmation
    BackHandler(enabled = true) {
        when {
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

    // Root container synced to Cement Gray #2A2D32 with full Edge-to-Edge safe insets
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CementGrayBase)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("solar_monitor_root"),
    ) {
        // Primary Fullscreen WebView for Mạnh Quân Solar (native uninterrupted scrolling)
        AndroidView(
            factory = { viewContext ->
                VTSolarWebView(viewContext).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    isOrangeGrayThemeEnabled = uiState.orangeGrayThemeEnabled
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
                .testTag("solar_webview"),
        )

        // Slim Glowing Orange Progress Line along the top
        TopEnergyProgressBar(
            progress = uiState.loadingProgress,
            modifier = Modifier.align(Alignment.TopCenter),
        )

        // Offline / Network Error State Overlay
        val errorMsg = uiState.errorMessage
        if (errorMsg != null) {
            OfflineErrorOverlay(
                errorDetail = errorMsg,
                onRetry = { triggerRefresh() },
                onGoHome = { triggerGoHome() },
            )
        }

        // First-launch VTSOLAR Splash Loading Overlay
        InitialLoadingOverlay(visible = uiState.isInitialLoad && errorMsg == null)

        // Single Compact Draggable Neumorphic FAB & Settings Menu
        if (!uiState.isCapturingShare) {
            QuickControlOverlay(
                isExpanded = uiState.isMenuExpanded,
                keepScreenOn = uiState.keepScreenOn,
                orangeGrayThemeEnabled = uiState.orangeGrayThemeEnabled,
                isCheckingUpdate = uiState.isCheckingUpdate,
                fabVerticalFraction = uiState.fabVerticalFraction,
                fabAnchoredRight = uiState.fabAnchoredRight,
                onToggleMenu = { viewModel.toggleMenu() },
                onCloseMenu = { viewModel.closeMenu() },
                onFabMoved = { fraction, anchoredRight ->
                    viewModel.updateFabPosition(fraction, anchoredRight)
                },
                onRefresh = { triggerRefresh() },
                onGoHome = { triggerGoHome() },
                onToggleKeepScreenOn = {
                    viewModel.toggleKeepScreenOn(
                        activeMsg = context.getString(R.string.status_keep_screen_on_active),
                        inactiveMsg = context.getString(R.string.status_keep_screen_on_inactive),
                    )
                },
                onToggleOrangeGrayTheme = {
                    viewModel.toggleOrangeGrayTheme(
                        enabledMsg = context.getString(R.string.status_orange_gray_theme_enabled),
                        disabledMsg = context.getString(R.string.status_orange_gray_theme_disabled),
                    )
                },
                onCaptureAndShare = { triggerCaptureAndShare() },
                onCheckUpdate = {
                    viewModel.checkForUpdates(
                        upToDateMsg = context.getString(R.string.update_up_to_date),
                        notFoundMsg = context.getString(R.string.update_error_not_found),
                        networkErrorMsg = context.getString(R.string.update_error_network),
                    )
                },
            )
        }

        // Status Feedback Toast Pill
        NeumorphicStatusToast(
            message = uiState.statusBannerMessage,
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        // In-App OTA Update Dialog (Live Progress + Auto Android Package Installer)
        val updateInfo = uiState.availableUpdate
        if (updateInfo != null) {
            UpdateAvailableDialog(
                updateInfo = updateInfo,
                downloadState = uiState.updateDownloadState,
                onDismiss = { viewModel.dismissUpdateDialog() },
                onStartDownload = { triggerOtaDownloadWithPermissionCheck() },
                onCancelDownload = { viewModel.cancelApkDownload() },
                onLaunchInstaller = { apkFile -> installDownloadedApk(apkFile) },
            )
        }

        // Exit Confirmation Dialog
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
