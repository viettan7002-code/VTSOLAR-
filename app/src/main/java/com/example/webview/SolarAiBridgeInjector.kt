package com.example.webview

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.ui.theme.SolarThemeMode
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Android <-> WebView JavaScript bridge registered as `window.VTSolarBridge`.
 * Enables the injected "AI" button beside "VT" on the Home welcome card to open the native
 * AI Assistant dialog and streams live solar telemetry every 5 seconds.
 */
class VTSolarJsBridge(
    private val onOpenAiAssistant: () -> Unit,
    private val onTelemetryJson: (String) -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun openAiAssistant() {
        mainHandler.post {
            onOpenAiAssistant()
        }
    }

    @JavascriptInterface
    fun onTelemetryJson(json: String?) {
        if (json.isNullOrBlank()) return
        mainHandler.post {
            onTelemetryJson(json)
        }
    }
}

/**
 * Injects:
 * 1. The theme-synchronized circular "AI" button immediately to the left of the "VT" badge on the
 *    Home welcome card (never reparenting React-managed DOM nodes).
 * 2. Live status indicator styling on the "AI" button (emerald/ocean accent when normal; pulsing
 *    red/orange alert ring when battery low, inverter overheating, or offline).
 * 3. Direct `document.body.innerText` Regex telemetry extractor running immediately on AI button
 *    tap, on direct [scanTelemetryNow] invocation, and periodically every 5 seconds.
 */
object SolarAiBridgeInjector {

    private fun themeKey(mode: SolarThemeMode): String = when (mode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> "light"
        SolarThemeMode.ASH_GRAY_3D -> "ash"
        SolarThemeMode.ICE_SKY_BLUE_3D -> "ice"
        SolarThemeMode.ORIGINAL_WEB -> "original"
    }

    private const val AI_BUTTON_CSS = """
@keyframes vtsolarAiPulse {
  0% {
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.70), 0 4px 12px rgba(239, 68, 68, 0.42);
    transform: scale(1);
  }
  50% {
    box-shadow: 0 0 0 7px rgba(249, 115, 22, 0.0), 0 6px 16px rgba(239, 68, 68, 0.56);
    transform: scale(1.045);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.0), 0 4px 12px rgba(239, 68, 68, 0.42);
    transform: scale(1);
  }
}

#vtsolar-ai-btn {
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  gap: 2px !important;
  padding: 0 !important;
  margin-left: auto !important;
  margin-right: 10px !important;
  flex-shrink: 0 !important;
  box-sizing: border-box !important;
  cursor: pointer !important;
  user-select: none !important;
  -webkit-tap-highlight-color: transparent !important;
  outline: none !important;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif !important;
  font-size: 13px !important;
  font-weight: 800 !important;
  letter-spacing: 0.3px !important;
  line-height: 1 !important;
  transition: transform 0.16s ease, box-shadow 0.2s ease, background 0.2s ease, color 0.2s ease !important;
}

#vtsolar-ai-btn:active {
  transform: scale(0.93) !important;
}

#vtsolar-ai-btn svg {
  width: 12px !important;
  height: 12px !important;
  flex-shrink: 0 !important;
  display: block !important;
}

/* 1. Xám sáng nổi (Light Neumorphism) */
#vtsolar-ai-btn[data-vtsolar-ai-theme="light"] {
  background: #E0E5EC !important;
  color: #00695C !important;
  border: none !important;
  box-shadow: 6px 6px 12px #B8BFC9, -6px -6px 12px #FFFFFF !important;
}

/* 2. Xám tro 3D (Ash Gray 3D Neumorphism) */
#vtsolar-ai-btn[data-vtsolar-ai-theme="ash"] {
  background: #32363D !important;
  color: #34D399 !important;
  border: none !important;
  box-shadow: 5px 5px 11px #22252A, -5px -5px 11px #424750 !important;
}

/* 3. Xanh băng 3D (Ice Sky Blue Glass) */
#vtsolar-ai-btn[data-vtsolar-ai-theme="ice"] {
  background: rgba(255, 255, 255, 0.84) !important;
  color: #0284C7 !important;
  border: 1px solid rgba(255, 255, 255, 0.96) !important;
  box-shadow: 0 6px 16px rgba(2, 132, 199, 0.18), inset 0 1px 0 rgba(255, 255, 255, 0.95) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
}

/* 4. Web gốc (Original Web) */
#vtsolar-ai-btn[data-vtsolar-ai-theme="original"] {
  background: linear-gradient(135deg, #0F172A, #1E293B) !important;
  color: #34D399 !important;
  border: 1.5px solid rgba(52, 211, 153, 0.55) !important;
  box-shadow: 0 4px 12px rgba(15, 23, 42, 0.35) !important;
}

/* Alert State across ALL 4 themes: vivid Red/Orange with gentle pulse */
#vtsolar-ai-btn[data-vtsolar-ai-alert="1"] {
  background: linear-gradient(135deg, #EF4444, #F97316) !important;
  color: #FFFFFF !important;
  border: 1.5px solid rgba(255, 255, 255, 0.72) !important;
  animation: vtsolarAiPulse 1.8s ease-in-out infinite !important;
}

#vtsolar-ai-btn[data-vtsolar-ai-alert="1"] svg path {
  fill: #FFFFFF !important;
}
"""

    /**
     * Self-contained JS expression that parses `document.body.innerText` (plus accessible iframes)
     * using resilient Regular Expressions so randomized CSS classes never break telemetry extraction.
     * Returns a JSON string directly to `evaluateJavascript` AND pushes it via `VTSolarBridge`.
     */
    private const val DIRECT_INNER_TEXT_SCAN_FN = """
function __vtsolarExtractTelemetryFromText() {
    function collectVisibleText() {
        var parts = [];
        try {
            if (document.body) {
                var mainText = document.body.innerText || document.body.textContent || '';
                if (mainText) parts.push(mainText);
            }
            var frames = document.querySelectorAll('iframe');
            for (var i = 0; i < frames.length; i++) {
                try {
                    var doc = frames[i].contentDocument || (frames[i].contentWindow && frames[i].contentWindow.document);
                    if (doc && doc.body) {
                        var ft = doc.body.innerText || doc.body.textContent || '';
                        if (ft) parts.push(ft);
                    }
                } catch (eFrame) {}
            }
        } catch (eCol) {}
        return parts.join('\n');
    }

    function toNum(raw) {
        if (raw === null || raw === undefined) return null;
        var v = parseFloat(String(raw).replace(',', '.'));
        return isNaN(v) || !isFinite(v) ? null : v;
    }

    function parseWatts(numStr, unitStr) {
        var n = toNum(numStr);
        if (n === null) return null;
        if (unitStr && String(unitStr).toLowerCase() === 'kw') {
            return Math.round(n * 10000) / 10;
        }
        return n;
    }

    var rawText = collectVisibleText();
    if (!rawText || rawText.trim().length < 4) return null;

    var flat = rawText.replace(/\u00A0/g, ' ').replace(/\r/g, '\n');
    var collapsed = flat.replace(/\s+/g, ' ').trim();
    var upper = collapsed.toUpperCase();

    // 1. THU PV / SOLAR (W or kW, never matching kWh)
    var pvPowerW = null;
    var pvMatch = flat.match(/THU\s*PV[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i)
        || flat.match(/\bSOLAR\b[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
    if (pvMatch) {
        pvPowerW = parseWatts(pvMatch[1], pvMatch[2]);
    }

    // 2. HÒA LƯỚI / GRID (W or kW, never matching kWh)
    var gridPowerW = null;
    var gridMatch = flat.match(/(?:HÒA\s*LƯỚI|HOA\s*LUOI)[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i)
        || flat.match(/\bGRID\b[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
    if (gridMatch) {
        gridPowerW = parseWatts(gridMatch[1], gridMatch[2]);
    }

    // 3. CÔNG SUẤT / INV (W or kW, never matching kWh)
    var inverterPowerW = null;
    var invMatch = flat.match(/(?:CÔNG\s*SUẤT|CONG\s*SUAT|\bINV\b)[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
    if (invMatch) {
        inverterPowerW = parseWatts(invMatch[1], invMatch[2]);
    }

    // 4. PIN LƯU TRỮ (Volt & Amp)
    var batteryVoltageV = null;
    var batteryAmpA = null;
    var battSectionMatch = flat.match(/(?:PIN\s*LƯU\s*TRỮ|PIN\s*LUU\s*TRU|BATTERY|ẮC\s*QUY)[\s\S]{0,90}/i);
    if (battSectionMatch) {
        var battChunk = battSectionMatch[0];
        var vMatch = battChunk.match(/(\d+(?:[.,]\d+)?)\s*V\b/i);
        if (vMatch) batteryVoltageV = toNum(vMatch[1]);
        var aMatch = battChunk.match(/(-?\d+(?:[.,]\d+)?)\s*A\b/i);
        if (aMatch) batteryAmpA = toNum(aMatch[1]);
    }
    if (batteryVoltageV === null) {
        // Fallback: detect typical 12V/24V/48V battery voltage (9.0V - 65.0V) when labeled with Volt
        var voltMatches = flat.match(/Volt\s*(\d+(?:[.,]\d+)?)\s*V\b/gi);
        if (voltMatches) {
            for (var vi = 0; vi < voltMatches.length; vi++) {
                var vm = voltMatches[vi].match(/(\d+(?:[.,]\d+)?)/);
                var vv = vm ? toNum(vm[1]) : null;
                if (vv !== null && vv >= 8.0 && vv <= 65.0) {
                    batteryVoltageV = vv;
                }
            }
        }
    }

    // 5. Nhiệt độ biến tần (°C / ℃) - pick highest plausible inverter temperature (10..115°C)
    var inverterTempC = null;
    var tempRegex = /(\d{1,2}(?:[.,]\d)?)\s*(?:[°º]\s*C|℃)/gi;
    var tm;
    while ((tm = tempRegex.exec(flat)) !== null) {
        var tv = toNum(tm[1]);
        if (tv !== null && tv >= 10 && tv <= 115) {
            if (inverterTempC === null || tv > inverterTempC) {
                inverterTempC = tv;
            }
        }
    }

    // 6. Phần trăm pin / trạng thái (%) - prefer percentage right next to temperature badge
    var batteryPercent = null;
    var nearTempPct = flat.match(/\d{1,2}(?:[.,]\d)?\s*(?:[°º]\s*C|℃)[\s\S]{0,40}?(\d{1,3})\s*%/i);
    if (nearTempPct) {
        var np = parseInt(nearTempPct[1], 10);
        if (!isNaN(np) && np >= 0 && np <= 100) batteryPercent = np;
    }
    if (batteryPercent === null) {
        var pctMatch = flat.match(/\b(\d{1,3})\s*%/);
        if (pctMatch) {
            var pv = parseInt(pctMatch[1], 10);
            if (!isNaN(pv) && pv >= 0 && pv <= 100) batteryPercent = pv;
        }
    }

    // 7. Sản lượng hôm nay (kWh)
    var todayYieldKwh = null;
    var yieldMatch = flat.match(/(?:SẢN\s*LƯỢNG\s*HÔM\s*NAY|SAN\s*LUONG\s*HOM\s*NAY)[\s\S]{0,50}?(\d+(?:[.,]\d+)?)\s*kWh\b/i)
        || flat.match(/(\d+(?:[.,]\d+)?)\s*kWh\b/i);
    if (yieldMatch) {
        todayYieldKwh = toNum(yieldMatch[1]);
    }

    // 8. Tiền tiết kiệm (đ)
    var todaySavingsText = null;
    var savMatch = flat.match(/(?:TIỀN\s*TIẾT\s*KIỆM|TIEN\s*TIET\s*KIEM)[\s\S]{0,45}?([\d.,]+\s*đ)/i)
        || flat.match(/([\d.,]+\s*đ)/i);
    if (savMatch) {
        todaySavingsText = savMatch[1].replace(/\s+/g, ' ').trim();
    }

    // 9. Tên thiết bị & trạng thái hoạt động
    var deviceName = null;
    var devMatch = flat.match(/(HỆ\s*CỎ\s*\d+V|HÒA\s*LƯỚI(?:\s+[A-Z0-9]+)?|INVERTER\s*[A-Z0-9-]*)/i);
    if (devMatch) {
        deviceName = devMatch[1].replace(/\s+/g, ' ').trim();
    }

    var isOffline = upper.indexOf('NGOẠI TUYẾN') !== -1
        || upper.indexOf('NGOAI TUYEN') !== -1
        || upper.indexOf('MẤT KẾT NỐI') !== -1
        || upper.indexOf('MAT KET NOI') !== -1
        || upper.indexOf('OFFLINE') !== -1;

    var statusLabel = null;
    var statusCandidates = [
        'NGOẠI TUYẾN', 'MẤT KẾT NỐI', 'DỪNG SẠC (NẮNG YẾU)',
        'ĐANG HOẠT ĐỘNG', 'TRỰC TUYẾN', 'ĐANG SẠC', 'CHỜ HOẠT ĐỘNG'
    ];
    for (var sc = 0; sc < statusCandidates.length; sc++) {
        if (upper.indexOf(statusCandidates[sc]) !== -1) {
            statusLabel = statusCandidates[sc];
            break;
        }
    }

    return {
        pvPowerW: pvPowerW,
        gridPowerW: gridPowerW,
        inverterPowerW: inverterPowerW,
        batteryVoltageV: batteryVoltageV,
        batteryAmpA: batteryAmpA,
        batteryPercent: batteryPercent,
        inverterTempC: inverterTempC,
        todayYieldKwh: todayYieldKwh,
        todaySavingsText: todaySavingsText,
        deviceName: deviceName,
        statusLabel: statusLabel,
        isOffline: isOffline
    };
}
"""

    fun installAndSync(
        webView: WebView,
        themeMode: SolarThemeMode,
        hasAlert: Boolean,
    ) {
        val quotedCss = JSONObject.quote(AI_BUTTON_CSS)
        val quotedTheme = JSONObject.quote(themeKey(themeMode))
        val alertFlag = if (hasAlert) "1" else "0"

        val script = """
            (function() {
                try {
                    var AI_STYLE_ID = 'vtsolar-ai-btn-style';
                    var AI_BTN_ID = 'vtsolar-ai-btn';
                    var AI_CSS = $quotedCss;
                    window.__vtsolarAiThemeKey = $quotedTheme;
                    window.__vtsolarAiHasAlert = '$alertFlag';

                    $DIRECT_INNER_TEXT_SCAN_FN

                    function ensureAiStyleTag() {
                        var head = document.head || document.documentElement;
                        if (!head) return;
                        var styleEl = document.getElementById(AI_STYLE_ID);
                        if (!styleEl) {
                            styleEl = document.createElement('style');
                            styleEl.id = AI_STYLE_ID;
                            styleEl.type = 'text/css';
                            head.appendChild(styleEl);
                        }
                        if (styleEl.textContent !== AI_CSS) {
                            styleEl.textContent = AI_CSS;
                        }
                    }

                    function findWelcomeVtBadge() {
                        var branded = document.querySelectorAll('[data-vtsolar-vt-brand="1"]');
                        for (var i = 0; i < branded.length; i++) {
                            var el = branded[i];
                            if (!el || el.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            var r = el.getBoundingClientRect();
                            if (r.width >= 26 && r.width <= 84 && r.height >= 26 && r.height <= 84 && r.top >= 0 && r.top <= 340) {
                                return el;
                            }
                        }
                        var nodes = document.querySelectorAll('button, a, div, span');
                        for (var j = 0; j < nodes.length; j++) {
                            var n = nodes[j];
                            if (!n || n.id === AI_BTN_ID || n.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            var txt = (n.textContent || '').trim().toUpperCase();
                            if (txt !== 'VT' && txt !== 'MQ') continue;
                            var rect = n.getBoundingClientRect();
                            if (rect.width >= 28 && rect.width <= 76 && rect.height >= 28 && rect.height <= 76 &&
                                rect.top >= 0 && rect.top <= 320 && rect.left >= (window.innerWidth || 360) * 0.52) {
                                return n;
                            }
                        }
                        return null;
                    }

                    function applyAiBtnVisualState(btn, vtBadge) {
                        if (!btn) return;
                        btn.setAttribute('data-vtsolar-ai-theme', window.__vtsolarAiThemeKey || 'light');
                        btn.setAttribute('data-vtsolar-ai-alert', window.__vtsolarAiHasAlert || '0');
                        if (vtBadge) {
                            var vtRect = vtBadge.getBoundingClientRect();
                            var vtStyle = window.getComputedStyle(vtBadge);
                            var targetW = Math.max(42, Math.min(58, Math.round(vtRect.width || 46)));
                            var targetH = Math.max(42, Math.min(58, Math.round(vtRect.height || 46)));
                            var targetRadius = (vtStyle && vtStyle.borderTopLeftRadius && parseFloat(vtStyle.borderTopLeftRadius) >= 10)
                                ? vtStyle.borderTopLeftRadius
                                : '16px';
                            btn.style.setProperty('width', targetW + 'px', 'important');
                            btn.style.setProperty('height', targetH + 'px', 'important');
                            btn.style.setProperty('min-width', targetW + 'px', 'important');
                            btn.style.setProperty('min-height', targetH + 'px', 'important');
                            btn.style.setProperty('border-radius', targetRadius, 'important');

                            if (vtStyle && vtStyle.position === 'absolute') {
                                var rightVal = parseFloat(vtStyle.right);
                                if (!isNaN(rightVal)) {
                                    btn.style.setProperty('position', 'absolute', 'important');
                                    btn.style.setProperty('top', vtStyle.top, 'important');
                                    btn.style.setProperty('right', (rightVal + targetW + 10) + 'px', 'important');
                                    btn.style.setProperty('margin-left', '0', 'important');
                                    btn.style.setProperty('margin-right', '0', 'important');
                                }
                            } else {
                                btn.style.removeProperty('position');
                                btn.style.removeProperty('top');
                                btn.style.removeProperty('right');
                                vtBadge.style.setProperty('margin-left', '0', 'important');
                            }
                        }
                    }

                    function scanSolarTelemetry() {
                        try {
                            var payload = __vtsolarExtractTelemetryFromText();
                            if (!payload) return null;
                            var jsonStr = JSON.stringify(payload);
                            if (window.VTSolarBridge && typeof window.VTSolarBridge.onTelemetryJson === 'function') {
                                window.VTSolarBridge.onTelemetryJson(jsonStr);
                            }
                            return jsonStr;
                        } catch (eScan) {
                            return null;
                        }
                    }

                    function ensureAiButtonMounted() {
                        ensureAiStyleTag();
                        if (!document.body) return;

                        var vtBadge = findWelcomeVtBadge();
                        var existing = document.getElementById(AI_BTN_ID);
                        if (!vtBadge) {
                            if (existing) {
                                applyAiBtnVisualState(existing, null);
                            }
                            return;
                        }

                        var parent = vtBadge.parentElement;
                        if (!parent) return;

                        var btn = existing;
                        if (!btn) {
                            btn = document.createElement('button');
                            btn.id = AI_BTN_ID;
                            btn.type = 'button';
                            btn.setAttribute('data-vtsolar-ai-btn', '1');
                            btn.setAttribute('aria-label', 'Mở Trợ lý AI giám sát năng lượng VTSOLAR');
                            btn.innerHTML =
                                '<svg viewBox="0 0 24 24" aria-hidden="true">' +
                                    '<path fill="currentColor" d="M12 2L14.2 8.2L20.5 10.5L14.2 12.8L12 19L9.8 12.8L3.5 10.5L9.8 8.2L12 2Z"/>' +
                                '</svg><span>AI</span>';
                            btn.addEventListener('click', function(ev) {
                                try {
                                    ev.preventDefault();
                                    ev.stopPropagation();
                                } catch (e0) {}
                                try {
                                    scanSolarTelemetry();
                                } catch (e1) {}
                                try {
                                    if (window.VTSolarBridge && typeof window.VTSolarBridge.openAiAssistant === 'function') {
                                        window.VTSolarBridge.openAiAssistant();
                                    }
                                } catch (e2) {}
                            }, true);
                        }

                        if (btn.parentElement !== parent || btn.nextElementSibling !== vtBadge) {
                            try {
                                parent.insertBefore(btn, vtBadge);
                            } catch (eIns) {}
                        }
                        applyAiBtnVisualState(btn, vtBadge);
                    }

                    window.__vtsolarEnsureAiButton = ensureAiButtonMounted;
                    window.__vtsolarScanTelemetry = scanSolarTelemetry;

                    ensureAiButtonMounted();

                    if (!window.__vtsolarAiBtnObserver) {
                        window.__vtsolarAiBtnObserver = new MutationObserver(function() {
                            if (window.__vtsolarAiRaf) return;
                            window.__vtsolarAiRaf = window.requestAnimationFrame(function() {
                                window.__vtsolarAiRaf = null;
                                if (window.__vtsolarEnsureAiButton) {
                                    window.__vtsolarEnsureAiButton();
                                }
                            });
                        });
                        window.__vtsolarAiBtnObserver.observe(document.documentElement, {
                            childList: true,
                            subtree: true
                        });
                    }

                    if (!window.__vtsolarAiBtnInterval) {
                        window.__vtsolarAiBtnInterval = window.setInterval(function() {
                            if (window.__vtsolarEnsureAiButton) {
                                window.__vtsolarEnsureAiButton();
                            }
                        }, 900);
                    }

                    if (window.__vtsolarTelemetryInterval) {
                        window.clearInterval(window.__vtsolarTelemetryInterval);
                    }
                    window.setTimeout(scanSolarTelemetry, 600);
                    window.setTimeout(scanSolarTelemetry, 2000);
                    window.__vtsolarTelemetryInterval = window.setInterval(function() {
                        if (window.__vtsolarScanTelemetry) {
                            window.__vtsolarScanTelemetry();
                        }
                    }, 5000);
                } catch (e) {}
            })();
        """.trimIndent()

        webView.evaluateJavascript(script, null)
    }

    fun syncAiButtonState(
        webView: WebView,
        themeMode: SolarThemeMode,
        hasAlert: Boolean,
    ) {
        val quotedTheme = JSONObject.quote(themeKey(themeMode))
        val alertFlag = if (hasAlert) "1" else "0"
        val script = """
            (function() {
                try {
                    window.__vtsolarAiThemeKey = $quotedTheme;
                    window.__vtsolarAiHasAlert = '$alertFlag';
                    var btn = document.getElementById('vtsolar-ai-btn');
                    if (btn) {
                        btn.setAttribute('data-vtsolar-ai-theme', window.__vtsolarAiThemeKey);
                        btn.setAttribute('data-vtsolar-ai-alert', window.__vtsolarAiHasAlert);
                    } else if (window.__vtsolarEnsureAiButton) {
                        window.__vtsolarEnsureAiButton();
                    }
                } catch (e) {}
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    /**
     * Immediately evaluates the direct `document.body.innerText` regex extractor inside the WebView
     * and returns the raw JSON object string directly through [onResult] (independent of JS bridge
     * timing so the AI Assistant Dialog always shows 100% live numbers right away).
     */
    fun scanTelemetryNow(
        webView: WebView,
        onResult: (String) -> Unit,
    ) {
        val script = """
            (function() {
                try {
                    $DIRECT_INNER_TEXT_SCAN_FN
                    var payload = __vtsolarExtractTelemetryFromText();
                    if (!payload) return '';
                    var jsonStr = JSON.stringify(payload);
                    if (window.VTSolarBridge && typeof window.VTSolarBridge.onTelemetryJson === 'function') {
                        window.VTSolarBridge.onTelemetryJson(jsonStr);
                    }
                    return jsonStr;
                } catch (e) {
                    return '';
                }
            })();
        """.trimIndent()

        webView.evaluateJavascript(script) { rawResult ->
            val decoded = decodeEvaluateJsJson(rawResult)
            if (!decoded.isNullOrBlank()) {
                onResult(decoded)
            }
        }
    }

    private fun decodeEvaluateJsJson(rawResult: String?): String? {
        if (rawResult.isNullOrBlank() || rawResult == "null" || rawResult == "\"\"") {
            return null
        }
        val trimmed = rawResult.trim()
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            return trimmed
        }
        return runCatching {
            val parsed = JSONTokener(trimmed).nextValue()
            when (parsed) {
                is String -> parsed.trim().takeIf { it.startsWith("{") && it.endsWith("}") }
                is JSONObject -> parsed.toString()
                else -> null
            }
        }.getOrNull()
    }
}
