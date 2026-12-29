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
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.webkit.CookieManager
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
import kotlin.math.abs

object SolarPortalConfig {
    const val HOME_URL = "https://manhquansolar.io.vn/"
    const val PRIMARY_HOST = "manhquansolar.io.vn"
}

/**
 * Custom WebView subclass supporting smooth, conflict-free Pull-to-Refresh when scrolled to top,
 * while preserving horizontal scrolling for solar charts and multi-touch pinch zoom.
 */
class VTSolarWebView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : WebView(context, attrs, defStyleAttr) {

    var isRefreshBusy: Boolean = false
    var onPullOffsetChanged: ((offsetPx: Float, triggerPx: Float) -> Unit)? = null
    var onPullRefreshTriggered: (() -> Unit)? = null

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop.toFloat()
    private val density = resources.displayMetrics.density
    private val triggerThresholdPx = 84f * density
    private val maxPullPx = 148f * density

    private var downX = 0f
    private var downY = 0f
    private var isTrackingPull = false
    private var currentPullPx = 0f

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.pointerCount > 1) {
            if (isTrackingPull) {
                resetPull()
            }
            return super.onTouchEvent(event)
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                isTrackingPull = false
                currentPullPx = 0f
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - downX
                val dy = event.y - downY

                if (!isTrackingPull) {
                    val atTop = scrollY <= 0
                    val isVerticalDownPull = dy > touchSlop && dy > abs(dx) * 1.35f
                    if (atTop && isVerticalDownPull && !isRefreshBusy) {
                        isTrackingPull = true
                        downY = event.y
                        // Send cancel to WebView content so links/cards don't stay pressed
                        val cancelEvent = MotionEvent.obtain(event).apply {
                            action = MotionEvent.ACTION_CANCEL
                        }
                        super.onTouchEvent(cancelEvent)
                        cancelEvent.recycle()
                        return true
                    }
                } else {
                    val rawPull = (event.y - downY).coerceAtLeast(0f)
                    if (rawPull <= 0f) {
                        resetPull()
                        return super.onTouchEvent(event)
                    }
                    // Smooth rubber-band damping
                    val damped = (rawPull * 0.48f).coerceAtMost(maxPullPx)
                    currentPullPx = damped
                    onPullOffsetChanged?.invoke(damped, triggerThresholdPx)
                    return true
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (isTrackingPull) {
                    val shouldTrigger = currentPullPx >= triggerThresholdPx && !isRefreshBusy
                    resetPull()
                    if (shouldTrigger) {
                        onPullRefreshTriggered?.invoke()
                    }
                    return true
                }
            }
        }

        return super.onTouchEvent(event)
    }

    private fun resetPull() {
        isTrackingPull = false
        currentPullPx = 0f
        onPullOffsetChanged?.invoke(0f, triggerThresholdPx)
    }
}

interface SolarWebViewCallbacks {
    fun onPageStarted(url: String, canGoBack: Boolean)
    fun onPageFinished(url: String, title: String?, canGoBack: Boolean)
    fun onProgressChanged(progress: Int)
    fun onMainFrameError(description: String)
    fun onStatusMessage(message: String)
    fun onShowFileChooser(
        filePathCallback: ValueCallback<Array<Uri>>,
        acceptTypes: Array<String>,
    ): Boolean
}

@SuppressLint("SetJavaScriptEnabled")
@Suppress("DEPRECATION")
fun VTSolarWebView.configureForManhQuanSolar(
    callbacks: SolarWebViewCallbacks,
) {
    setBackgroundColor("#2A2D32".toColorInt())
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
        textZoom = 100
        layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING

        // Caching & media
        cacheMode = WebSettings.LOAD_DEFAULT
        mediaPlaybackRequiresUserGesture = false
        allowFileAccess = false
        allowContentAccess = true
        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
    }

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

        override fun onPageFinished(view: WebView, url: String?) {
            super.onPageFinished(view, url)
            CookieManager.getInstance().flush()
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

    // On Android 10+ (API 29+), DownloadManager writes to public Downloads without storage permissions.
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

    // Zero-permission fallback for older APIs or restricted downloads
    callbacks.onStatusMessage(context.getString(R.string.download_fallback_browser))
    openExternalUriSafely(context, uri, callbacks)
}

fun flushPersistentCookies() {
    runCatching {
        CookieManager.getInstance().flush()
    }
}
