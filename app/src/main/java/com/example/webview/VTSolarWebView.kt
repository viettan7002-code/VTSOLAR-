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
import android.os.Message
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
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
import com.example.data.DEFAULT_SOLAR_IOT_URL
import com.example.ui.theme.SolarThemeMode

object SolarPortalConfig {
    const val HOME_URL = "https://manhquansolar.io.vn/"
    const val PRIMARY_HOST = "manhquansolar.io.vn"
    const val SOLAR_IOT_DEFAULT_URL = DEFAULT_SOLAR_IOT_URL
    const val SOLAR_IOT_PRIMARY_HOST = "solariot.net"
}

/**
 * Dedicated WebView supporting both Mạnh Quân Solar (with 4-mode theme injection) and
 * Hệ Độc Lập 3KW Solar IOT (original crisp web styling) with persistent cookies,
 * reliable IME keyboard focus, Google OAuth popup support, and live telemetry.
 */
class VTSolarWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : WebView(context, attrs, defStyleAttr) {

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    @Volatile
    var currentThemeMode: SolarThemeMode = SolarThemeMode.LIGHT_NEUMORPHISM

    @Volatile
    var currentHasAiAlert: Boolean = false

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event?.action == MotionEvent.ACTION_DOWN) {
            if (!isFocusable) isFocusable = true
            if (!isFocusableInTouchMode) isFocusableInTouchMode = true
            if (!hasFocus()) {
                requestFocus(View.FOCUS_DOWN)
            }
        }
        return super.onTouchEvent(event)
    }

    /**
     * Explicitly restores touch focus so Android's soft keyboard always opens when
     * switching between parallel WebViews (especially Page 2: SolarIOT).
     */
    fun activateForInputFocus() {
        isFocusable = true
        isFocusableInTouchMode = true
        requestFocus()
        requestFocusFromTouch()
    }

    /**
     * Clears focus on the background WebView so Android IME never binds to the hidden tab.
     */
    fun deactivateInputFocus() {
        clearFocus()
        isFocusable = false
        isFocusableInTouchMode = false
    }

    fun syncInjectedTheme(mode: SolarThemeMode) {
        currentThemeMode = mode
        applyWebViewSurfaceColor(mode)
        SolarThemeInjector.applyTheme(this, mode)
        SolarAiBridgeInjector.installAndSync(this, mode, currentHasAiAlert)
    }

    fun syncSolarIotTheme(mode: SolarThemeMode) {
        currentThemeMode = mode
        applySolarIotSurfaceColor(mode)
        SolarIotThemeInjector.applyTheme(this, mode)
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

    internal fun applySolarIotSurfaceColor(mode: SolarThemeMode) {
        val hex = when (mode) {
            SolarThemeMode.ICE_SKY_BLUE_3D -> "#D2F0FF"
            SolarThemeMode.LIGHT_NEUMORPHISM -> "#E0E5EC"
            SolarThemeMode.ASH_GRAY_3D -> "#32363D"
            SolarThemeMode.ORIGINAL_WEB -> "#0B1526"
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

    /**
     * Handles `window.open` / `target="_blank"` requests (such as Google OAuth sign-in popups).
     * Return `true` when [resultMsg] has been delivered to a child WebView transport.
     */
    fun onOpenPopupWindow(resultMsg: Message, isDialog: Boolean): Boolean = false
}

/**
 * Strips the Android WebView marker (`; wv`) from the User-Agent string so Google OAuth
 * recognizes the browser as standard Chrome and offers one-tap on-device Google accounts.
 */
fun sanitizeUserAgentForGoogleOAuth(rawUserAgent: String?): String {
    val current = rawUserAgent.orEmpty()
    if (current.isBlank()) return current
    return current.replace("; wv", "")
}

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Suppress("DEPRECATION")
fun VTSolarWebView.configureForManhQuanSolar(
    callbacks: SolarWebViewCallbacks,
) {
    applyWebViewSurfaceColor(currentThemeMode)
    isFocusable = true
    isFocusableInTouchMode = true
    overScrollMode = View.OVER_SCROLL_NEVER
    isVerticalScrollBarEnabled = true
    isHorizontalScrollBarEnabled = false

    settings.apply {
        // Persistent JS, DOM & DB storage for long-lived login sessions
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        setSupportMultipleWindows(true)
        javaScriptCanOpenWindowsAutomatically = true
        userAgentString = sanitizeUserAgentForGoogleOAuth(userAgentString)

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

            // Keep Mạnh Quân Solar, its subdomains, and Google OAuth flows inside the WebView
            if ((scheme == "https" || scheme == "http") &&
                (isInternalPortalHost(host) || isGoogleOAuthHost(host))
            ) {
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
            val host = runCatching { url?.toUri()?.host?.lowercase().orEmpty() }.getOrDefault("")
            if (isInternalPortalHost(host)) {
                SolarThemeInjector.dismissGooglePlayPromoOverlay(view)
                SolarThemeInjector.replaceMqBadgeWithVt(view)
                if (currentThemeMode != SolarThemeMode.ORIGINAL_WEB) {
                    SolarThemeInjector.applyTheme(view, currentThemeMode)
                }
                SolarAiBridgeInjector.installAndSync(view, currentThemeMode, currentHasAiAlert)
            }
        }

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            CookieManager.getInstance().flush()
            val host = runCatching { url?.toUri()?.host?.lowercase().orEmpty() }.getOrDefault("")
            if (isInternalPortalHost(host)) {
                SolarThemeInjector.dismissGooglePlayPromoOverlay(view)
                SolarThemeInjector.replaceMqBadgeWithVt(view)
                SolarThemeInjector.applyTheme(view, currentThemeMode)
                SolarAiBridgeInjector.installAndSync(view, currentThemeMode, currentHasAiAlert)
            }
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

        override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: Message?,
        ): Boolean {
            val msg = resultMsg ?: return false
            return callbacks.onOpenPopupWindow(msg, isDialog)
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
 * - Strips `; wv` from User-Agent and enables multi-window popups for smooth Google OAuth 1-tap login.
 * - Preserves persistent cookies, DOM Storage, and login sessions independently.
 */
@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
fun VTSolarWebView.configureForSolarIot(
    callbacks: SolarWebViewCallbacks,
) {
    applySolarIotSurfaceColor(currentThemeMode)
    isFocusable = true
    isFocusableInTouchMode = true
    overScrollMode = View.OVER_SCROLL_NEVER
    isVerticalScrollBarEnabled = true
    isHorizontalScrollBarEnabled = false

    settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        databaseEnabled = true
        setSupportMultipleWindows(true)
        javaScriptCanOpenWindowsAutomatically = true
        userAgentString = sanitizeUserAgentForGoogleOAuth(userAgentString)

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
            // Keep HTTP/HTTPS navigation (including Solar IOT dashboards, Google OAuth redirects, and LAN portals) in-app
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

        override fun onPageCommitVisible(view: WebView, url: String?) {
            super.onPageCommitVisible(view, url)
            val host = runCatching { url?.toUri()?.host?.lowercase().orEmpty() }.getOrDefault("")
            if (isSolarIotHost(host)) {
                SolarIotPageInjector.installAndClean(view)
                SolarIotThemeInjector.applyTheme(view, currentThemeMode)
            }
        }

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            CookieManager.getInstance().flush()
            val host = runCatching { url?.toUri()?.host?.lowercase().orEmpty() }.getOrDefault("")
            if (isSolarIotHost(host)) {
                SolarIotPageInjector.installAndClean(view)
                SolarIotThemeInjector.applyTheme(view, currentThemeMode)
            }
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

        override fun onCreateWindow(
            view: WebView?,
            isDialog: Boolean,
            isUserGesture: Boolean,
            resultMsg: Message?,
        ): Boolean {
            val msg = resultMsg ?: return false
            return callbacks.onOpenPopupWindow(msg, isDialog)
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
 * Creates a hardened, Chrome-compatible child [VTSolarWebView] for `onCreateWindow` popups
 * (e.g., Google OAuth sign-in).
 * - Strips `; wv` from User-Agent and shares persistent cookies with both parent WebViews.
 * - Preserves `window.opener` so Google / Firebase `signInWithPopup` completes cleanly and closes itself.
 * - Disables file access and exposes NO `JavascriptInterface`.
 */
@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
fun createOAuthPopupWebView(
    context: Context,
    sourcePage: SolarSystemPage,
    onTitleOrHostChanged: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onAutoReturnToParent: (returnUrl: String?) -> Unit,
    onCloseRequested: () -> Unit,
): VTSolarWebView {
    return VTSolarWebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        setBackgroundColor("#FFFFFF".toColorInt())
        isFocusable = true
        isFocusableInTouchMode = true

        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            setSupportMultipleWindows(true)
            javaScriptCanOpenWindowsAutomatically = true
            userAgentString = sanitizeUserAgentForGoogleOAuth(userAgentString)

            useWideViewPort = true
            loadWithOverviewMode = true
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            textZoom = 100
            layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING

            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        }

        // Strict isolation: never expose JavascriptInterface inside third-party OAuth popups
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
                val rawUrl = uri.toString()
                val scheme = uri.scheme?.lowercase().orEmpty()

                // Allow about:blank initial window.open() bootstrap and HTTP/HTTPS inside the OAuth popup;
                // block dangerous schemes (javascript:, file:, data:, content:, intent:)
                if (rawUrl.equals("about:blank", ignoreCase = true)) {
                    return false
                }
                if (scheme != "https" && scheme != "http") {
                    return true
                }

                // If Google OAuth redirected back to solariot.net/app with no OAuth params remaining,
                // flush cookies immediately, close popup, and reload the main SolarIOT WebView.
                if (sourcePage == SolarSystemPage.SOLAR_IOT && isCompletedSolarIotAppUrl(rawUrl)) {
                    CookieManager.getInstance().flush()
                    onAutoReturnToParent(rawUrl)
                    return true
                }
                return false
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                val host = runCatching { url?.toUri()?.host?.removePrefix("www.").orEmpty() }.getOrDefault("")
                if (host.isNotBlank()) {
                    onTitleOrHostChanged(host)
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
                val loadedUrl = url.orEmpty()
                val host = runCatching { loadedUrl.toUri().host?.removePrefix("www.").orEmpty() }.getOrDefault("")
                if (host.isNotBlank()) {
                    onTitleOrHostChanged(host)
                }

                if (sourcePage == SolarSystemPage.SOLAR_IOT && isCompletedSolarIotAppUrl(loadedUrl)) {
                    onAutoReturnToParent(loadedUrl)
                }
            }

            override fun onRenderProcessGone(
                view: WebView,
                detail: RenderProcessGoneDetail,
            ): Boolean {
                CookieManager.getInstance().flush()
                onCloseRequested()
                return true
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                onProgressChanged(newProgress)
            }

            override fun onCloseWindow(window: WebView?) {
                super.onCloseWindow(window)
                CookieManager.getInstance().flush()
                onCloseRequested()
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?,
            ): Boolean {
                // Keep nested popup navigation inside the same OAuth popup WebView
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                transport.webView = this@apply
                resultMsg.sendToTarget()
                return true
            }
        }
    }
}

/**
 * Returns true when the OAuth popup has redirected all the way back to `solariot.net/app`
 * and no longer carries active OAuth handshake parameters (`code=`, `state=`, `token=`, etc.).
 */
private fun isCompletedSolarIotAppUrl(url: String): Boolean {
    if (url.isBlank()) return false
    val lower = url.lowercase()
    if (!lower.contains("solariot.net/app")) return false
    val parsed = runCatching { url.toUri() }.getOrNull() ?: return false
    val host = parsed.host?.lowercase().orEmpty()
    if (!isSolarIotHost(host)) return false
    val queryAndFragment = buildString {
        append(parsed.encodedQuery.orEmpty().lowercase())
        append('&')
        append(parsed.encodedFragment.orEmpty().lowercase())
    }
    val path = parsed.path?.lowercase().orEmpty()
    val hasOAuthParams = queryAndFragment.contains("code=") ||
        queryAndFragment.contains("state=") ||
        queryAndFragment.contains("id_token=") ||
        queryAndFragment.contains("access_token=") ||
        queryAndFragment.contains("oauth") ||
        queryAndFragment.contains("client_id=") ||
        queryAndFragment.contains("redirect_uri=") ||
        queryAndFragment.contains("credential=") ||
        path.contains("/__/auth/") ||
        path.contains("oauth") ||
        path.contains("callback")
    return !hasOAuthParams
}

private fun isInternalPortalHost(host: String): Boolean {
    return host == SolarPortalConfig.PRIMARY_HOST ||
        host.endsWith(".${SolarPortalConfig.PRIMARY_HOST}")
}

private fun isSolarIotHost(host: String): Boolean {
    return host == SolarPortalConfig.SOLAR_IOT_PRIMARY_HOST ||
        host.endsWith(".${SolarPortalConfig.SOLAR_IOT_PRIMARY_HOST}")
}

private fun isGoogleOAuthHost(host: String): Boolean {
    if (host.isBlank()) return false
    return host == "accounts.google.com" ||
        host == "accounts.youtube.com" ||
        host == "google.com" ||
        host.endsWith(".google.com") ||
        host.endsWith(".googleapis.com") ||
        host.endsWith(".googleusercontent.com") ||
        host.endsWith(".gstatic.com") ||
        host.endsWith(".firebaseapp.com") ||
        host.endsWith(".web.app")
}

private fun openExternalUriSafely(
    context: Context,
    uri: Uri,
    callbacks: SolarWebViewCallbacks,
) {
    val scheme = uri.scheme?.lowercase().orEmpty()
    if (scheme == "javascript" || scheme == "file" || scheme == "data" || scheme == "content") {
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
