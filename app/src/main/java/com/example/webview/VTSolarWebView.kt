package com.example.webview

import android.annotation.SuppressLint
import android.app.DownloadManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.util.AttributeSet
import android.view.View
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.graphics.toColorInt
import androidx.core.net.toUri
import com.example.R
import com.example.ai.SolarSystemPage
import com.example.ui.theme.SolarThemeMode

object SolarPortalConfig {
    const val HOME_URL = "https://manhquansolar.io.vn/"
    const val PRIMARY_HOST = "manhquansolar.io.vn"
}

/**
 * Dedicated WebView supporting both Mạnh Quân Solar (with 4-mode theme injection) and
 * Hệ Độc Lập 3KW Solar IOT (original crisp web styling) with persistent cookies and live telemetry.
 */
class VTSolarWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : WebView(context, attrs, defStyleAttr) {

    @Volatile
    var currentThemeMode: SolarThemeMode = SolarThemeMode.LIGHT_NEUMORPHISM

    @Volatile
    var currentHasAiAlert: Boolean = false

    fun syncInjectedTheme(mode: SolarThemeMode) {
        currentThemeMode = mode
        applyWebViewSurfaceColor(mode)
        SolarThemeInjector.applyTheme(this, mode)
        SolarAiBridgeInjector.installAndSync(this, mode, currentHasAiAlert)
    }

    fun syncAiAlertIndicator(mode: SolarThemeMode, hasAlert: Boolean) {
        currentThemeMode = mode
        currentHasAiAlert = hasAlert
        SolarAiBridgeInjector.syncAiButtonState(this, mode, hasAlert)
    }

    fun scanTelemetryNow(
        sourcePage: SolarSystemPage = SolarSystemPage.MANH_QUAN,
        onResult: (String) -> Unit = {},
    ) {
        SolarAiBridgeInjector.scanTelemetryNow(this, sourcePage, onResult)
    }

    internal fun applyWebViewSurfaceColor(mode: SolarThemeMode) {
        val hex = when (mode) {
            SolarThemeMode.ICE_SKY_BLUE_3D -> "#A5DFFF"
            SolarThemeMode.LIGHT_NEUMORPHISM -> "#E0E5EC"
            SolarThemeMode.ASH_GRAY_3D, SolarThemeMode.ORIGINAL_WEB -> "#32363D"
        }
        setBackgroundColor(hex.toColorInt())
    }
}

interface SolarWebViewCallbacks {
    fun onPageStarted(url: String, canGoBack: Boolean)
    fun onPageFinished(url: String, title: String?, canGoBack: Boolean)
    fun onProgressChanged(progress: Int)
    fun onMainFrameError(description: String)
    fun onStatusMessage(message: String)
    fun onOpenAiAssistant()
    fun onOpenSolarIotPage() {}
    fun onOpenManhQuanPage() {}
    fun onTelemetryJson(rawJson: String)
    fun onShowFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>,
        acceptTypes: Array<String>,
    ): Boolean
}

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Suppress("DEPRECATION")
fun VTSolarWebView.configureForManhQuanSolar(
    callbacks: SolarWebViewCallbacks,
) {
    applyWebViewSurfaceColor(currentThemeMode)
    overScrollMode = View.OVER_SCROLL_NEVER
    isVerticalScrollBarEnabled = true
    isHorizontalScrollBarEnabled = false

    settings.apply {
        // Persistent JS, DOM & DB storage for long-lived login sessions
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        javaScriptCanOpenWindowsAutomatically = false

        // Optimal mobile viewport fit for Mạnh Quân Solar metric cards
        useWideViewPort = true
        loadWithOverviewMode = true
        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false
        textZoom = 88
        layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING

        // Caching & media
        cacheMode = WebSettings.LOAD_DEFAULT
        mediaPlaybackRequiresUserGesture = false
        allowFileAccess = false
        allowContentAccess = true
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    }

    // Native Android <-> WebView bridge for injected AI + 3D Solar IOT buttons & telemetry
    removeJavascriptInterface("VTSolarBridge")
    addJavascriptInterface(
        VTSolarJsBridge(
            onOpenAiAssistant = callbacks::onOpenAiAssistant,
            onTelemetryJson = callbacks::onTelemetryJson,
            onOpenSolarIotPage = callbacks::onOpenSolarIotPage,
            onOpenManhQuanPage = callbacks::onOpenManhQuanPage,
        ),
        "VTSolarBridge",
    )

    // Persistent cookies (1st-party + 3rd-party)
    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(this, true)
    cookieManager.flush()

    webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView,
            request: WebResourceRequest,
        ): Boolean {
            val uri = request.url ?: return false
            val scheme = uri.scheme?.lowercase().orEmpty()
            val host = uri.host?.lowercase().orEmpty()

            // Keep Mạnh Quân Solar and its subdomains inside the WebView
            if ((scheme == "https" || scheme == "http") && isInternalPortalHost(host)) {
                return false
            }

            // Safely open external links (Zalo, tel, mailto, external docs/browsers)
            openExternalUriSafely(context, uri, callbacks)
            return true
        }

        override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            callbacks.onPageStarted(
                url = url ?: SolarPortalConfig.HOME_URL,
                canGoBack = view.canGoBack(),
            )
        }

        override fun onPageCommitVisible(view: WebView, url: String?) {
            super.onPageCommitVisible(view, url)
            SolarThemeInjector.dismissGooglePlayPromoOverlay(view)
            SolarThemeInjector.replaceMqBadgeWithVt(view)
            if (currentThemeMode != SolarThemeMode.ORIGINAL_WEB) {
                SolarThemeInjector.applyTheme(view, currentThemeMode)
            }
            SolarAiBridgeInjector.installAndSync(view, currentThemeMode, currentHasAiAlert)
        }

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            CookieManager.getInstance().flush()
            SolarThemeInjector.dismissGooglePlayPromoOverlay(view)
            SolarThemeInjector.replaceMqBadgeWithVt(view)
            SolarThemeInjector.applyTheme(view, currentThemeMode)
            SolarAiBridgeInjector.installAndSync(view, currentThemeMode, currentHasAiAlert)
            callbacks.onPageFinished(
                url = url ?: SolarPortalConfig.HOME_URL,
                title = view.title,
                canGoBack = view.canGoBack(),
            )
        }

        override fun onReceivedError(
            view: WebView,
            request: WebResourceRequest,
            error: WebResourceError,
        ) {
            super.onReceivedError(view, request, error)
            if (request.isForMainFrame) {
                callbacks.onMainFrameError(
                    error.description?.toString().orEmpty(),
                )
            }
        }

        override fun onRenderProcessGone(
            view: WebView,
            detail: RenderProcessGoneDetail,
        ): Boolean {
            callbacks.onMainFrameError(context.getString(R.string.error_title))
            return true
        }
    }

    webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            callbacks.onProgressChanged(newProgress)
        }

        override fun onShowFileChooser(
            webView: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: FileChooserParams?,
        ): Boolean {
            val acceptTypes = fileChooserParams?.acceptTypes
                ?.filter { it.isNotBlank() }
                ?.toTypedArray()
                ?: arrayOf("*/*")
            return callbacks.onShowFileChooser(filePathCallback, acceptTypes)
        }
    }

    setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
        handleSafeDownload(
            context = context,
            url = url,
            userAgent = userAgent,
            contentDisposition = contentDisposition,
            mimeType = mimeType,
            callbacks = callbacks,
        )
    }
}

/**
 * Configures the second parallel WebView for **Hệ Độc Lập 3KW (Solar IOT)**:
 * - Keeps original crisp web UI untouched (no custom CSS theme injection).
 * - Preserves persistent cookies, DOM Storage, and login sessions independently.
 * - Exposes `VTSolarBridge` so Gemini AI can scan PV, Load, Battery, BMS 1/2, cell diff mV, and temps.
 */
@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Suppress("DEPRECATION")
fun VTSolarWebView.configureForSolarIot(
    callbacks: SolarWebViewCallbacks,
) {
    setBackgroundColor("#0F172A".toColorInt())
    overScrollMode = View.OVER_SCROLL_NEVER
    isVerticalScrollBarEnabled = true
    isHorizontalScrollBarEnabled = false

    settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        javaScriptCanOpenWindowsAutomatically = false

        useWideViewPort = true
        loadWithOverviewMode = true
        setSupportZoom(true)
        builtInZoomControls = true
        displayZoomControls = false
        textZoom = 100
        layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING

        cacheMode = WebSettings.LOAD_DEFAULT
        mediaPlaybackRequiresUserGesture = false
        allowFileAccess = false
        allowContentAccess = true
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    }

    // Do not expose JavascriptInterface on user-supplied URLs; AI scanning uses evaluateJavascript callbacks directly
    removeJavascriptInterface("VTSolarBridge")

    val cookieManager = CookieManager.getInstance()
    cookieManager.setAcceptCookie(true)
    cookieManager.setAcceptThirdPartyCookies(this, true)
    cookieManager.flush()

    webViewClient = object : WebViewClient() {
        override fun shouldOverrideUrlLoading(
            view: WebView,
            request: WebResourceRequest,
        ): Boolean {
            val uri = request.url ?: return false
            val scheme = uri.scheme?.lowercase().orEmpty()
            // Keep HTTP/HTTPS navigation (including Solar IOT dashboards, login redirects, and LAN portals) in-app
            if (scheme == "https" || scheme == "http") {
                return false
            }
            openExternalUriSafely(context, uri, callbacks)
            return true
        }

        override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            callbacks.onPageStarted(
                url = url.orEmpty(),
                canGoBack = view.canGoBack(),
            )
        }

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            CookieManager.getInstance().flush()
            callbacks.onPageFinished(
                url = url.orEmpty(),
                title = view.title,
                canGoBack = view.canGoBack(),
            )
        }

        override fun onReceivedError(
            view: WebView,
            request: WebResourceRequest,
            error: WebResourceError,
        ) {
            super.onReceivedError(view, request, error)
            if (request.isForMainFrame) {
                callbacks.onMainFrameError(
                    error.description?.toString().orEmpty(),
                )
            }
        }

        override fun onRenderProcessGone(
            view: WebView,
            detail: RenderProcessGoneDetail,
        ): Boolean {
            callbacks.onMainFrameError(context.getString(R.string.error_title))
            return true
        }
    }

    webChromeClient = object : WebChromeClient() {
        override fun onProgressChanged(view: WebView?, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            callbacks.onProgressChanged(newProgress)
        }

        override fun onShowFileChooser(
            webView: WebView?,
            filePathCallback: ValueCallback<Array<Uri>>,
            fileChooserParams: FileChooserParams?,
        ): Boolean {
            val acceptTypes = fileChooserParams?.acceptTypes
                ?.filter { it.isNotBlank() }
                ?.toTypedArray()
                ?: arrayOf("*/*")
            return callbacks.onShowFileChooser(filePathCallback, acceptTypes)
        }
    }

    setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
        handleSafeDownload(
            context = context,
            url = url,
            userAgent = userAgent,
            contentDisposition = contentDisposition,
            mimeType = mimeType,
            callbacks = callbacks,
        )
    }
}

private fun isInternalPortalHost(host: String): Boolean {
    return host == SolarPortalConfig.PRIMARY_HOST ||
        host.endsWith(".${SolarPortalConfig.PRIMARY_HOST}")
}

private fun openExternalUriSafely(
    context: Context,
    uri: Uri,
    callbacks: SolarWebViewCallbacks,
) {
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme == "javascript" || scheme == "file" || scheme == "data") {
        return
    }
    try {
        val intent = if (scheme == "intent") {
            Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                component = null
                selector = null
            }
        } else {
            Intent(Intent.ACTION_VIEW, uri)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        callbacks.onStatusMessage(context.getString(R.string.external_link_error))
    } catch (_: Exception) {
        callbacks.onStatusMessage(context.getString(R.string.external_link_error))
    }
}

private fun handleSafeDownload(
    context: Context,
    url: String,
    userAgent: String?,
    contentDisposition: String?,
    mimeType: String?,
    callbacks: SolarWebViewCallbacks,
) {
    val uri = runCatching { url.toUri() }.getOrNull() ?: return
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme != "https" && scheme != "http") {
        openExternalUriSafely(context, uri, callbacks)
        return
    }

    val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        try {
            val request = DownloadManager.Request(uri).apply {
                if (!mimeType.isNullOrBlank()) {
                    setMimeType(mimeType)
                }
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrBlank()) {
                    addRequestHeader("Cookie", cookies)
                }
                if (!userAgent.isNullOrBlank()) {
                    addRequestHeader("User-Agent", userAgent)
                }
                setTitle(fileName)
                setDescription(context.getString(R.string.app_name))
                setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED,
                )
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val downloadManager = context.getSystemService(DownloadManager::class.java)
            downloadManager?.enqueue(request)
            callbacks.onStatusMessage(context.getString(R.string.download_started, fileName))
            return
        } catch (_: Exception) {
            // Fall through to browser download
        }
    }

    callbacks.onStatusMessage(context.getString(R.string.download_fallback_browser))
    openExternalUriSafely(context, uri, callbacks)
}

fun flushPersistentCookies() {
    runCatching {
        CookieManager.getInstance().flush()
    }
}
