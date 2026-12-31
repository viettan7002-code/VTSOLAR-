package com.example.webview

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.ui.theme.SolarThemeMode
import org.json.JSONObject

/**
 * Android <-> WebView JavaScript bridge registered as `window.VTSolarBridge`.
 * Enables the injected "AI" button beside "VT" on the Home welcome card to open the native
 * offline AI Assistant dialog and streams real-time DOM solar telemetry every 15 seconds.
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
 * 3. Lightweight 15-second real-time DOM telemetry scraper feeding [VTSolarJsBridge.onTelemetryJson].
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
                        // Fallback: find exact "VT" or "MQ" compact badge near the top welcome card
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

                    function ensureAiButtonMounted() {
                        ensureAiStyleTag();
                        if (!document.body) return;

                        var vtBadge = findWelcomeVtBadge();
                        var existing = document.getElementById(AI_BTN_ID);
                        if (!vtBadge) {
                            // Keep existing button only if still attached to DOM; otherwise wait for Home welcome card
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
                                    if (window.__vtsolarScanTelemetry) {
                                        window.__vtsolarScanTelemetry();
                                    }
                                } catch (e1) {}
                                try {
                                    if (window.VTSolarBridge && typeof window.VTSolarBridge.openAiAssistant === 'function') {
                                        window.VTSolarBridge.openAiAssistant();
                                    }
                                } catch (e2) {}
                            }, true);
                        }

                        // Mount immediately to the left of VT without reparenting React's VT element
                        if (btn.parentElement !== parent || btn.nextElementSibling !== vtBadge) {
                            try {
                                parent.insertBefore(btn, vtBadge);
                            } catch (eIns) {}
                        }
                        applyAiBtnVisualState(btn, vtBadge);
                    }

                    function parsePowerWatts(text) {
                        if (!text) return null;
                        var m = text.match(/(-?\d+(?:[.,]\d+)?)\s*(kW|W)\b/i);
                        if (!m) return null;
                        var raw = parseFloat(m[1].replace(',', '.'));
                        if (isNaN(raw)) return null;
                        return m[2].toLowerCase() === 'kw' ? raw * 1000.0 : raw;
                    }

                    function parseNumberUnit(text, unitRegex) {
                        if (!text) return null;
                        var m = text.match(unitRegex);
                        if (!m) return null;
                        var raw = parseFloat(m[1].replace(',', '.'));
                        return isNaN(raw) ? null : raw;
                    }

                    function extractMetricNearLabel(labelKeywords, extractorFn) {
                        var nodes = document.querySelectorAll('div, span, p, section, article, h2, h3, h4, strong');
                        for (var i = 0; i < nodes.length; i++) {
                            var el = nodes[i];
                            if (!el || el.id === AI_BTN_ID) continue;
                            var direct = (el.textContent || '').trim();
                            if (direct.length === 0 || direct.length > 90) continue;
                            var upper = direct.toUpperCase();
                            var matched = false;
                            for (var k = 0; k < labelKeywords.length; k++) {
                                if (upper.indexOf(labelKeywords[k]) !== -1) {
                                    matched = true;
                                    break;
                                }
                            }
                            if (!matched) continue;

                            // Check self first, then up to 2 ancestor containers
                            var cur = el;
                            for (var d = 0; d < 3 && cur; d++) {
                                if (cur.tagName === 'BODY' || cur.tagName === 'MAIN') break;
                                var t = (cur.textContent || '').replace(/\s+/g, ' ').trim();
                                if (t.length <= 160) {
                                    var val = extractorFn(t);
                                    if (val !== null && val !== undefined) return val;
                                }
                                cur = cur.parentElement;
                            }
                        }
                        return null;
                    }

                    function scanSolarTelemetry() {
                        if (!document.body) return;
                        var bodyText = (document.body.innerText || document.body.textContent || '').replace(/\s+/g, ' ');
                        if (!bodyText || bodyText.length < 10) return;
                        var bodyUpper = bodyText.toUpperCase();

                        // 1. THU PV / SOLAR (W)
                        var pvPowerW = extractMetricNearLabel(['THU PV', 'SOLAR'], function(t) {
                            return parsePowerWatts(t);
                        });
                        // 2. HÒA LƯỚI (W)
                        var gridPowerW = extractMetricNearLabel(['HÒA LƯỚI', 'HOA LUOI'], function(t) {
                            return parsePowerWatts(t);
                        });
                        // 3. Inverter / Công suất (W)
                        var inverterPowerW = extractMetricNearLabel(['CÔNG SUẤT', 'CONG SUAT', 'INV', 'MPPT'], function(t) {
                            return parsePowerWatts(t);
                        });

                        // 4. Pin lưu trữ / Battery Volt & Amp
                        var batteryVoltageV = extractMetricNearLabel(['PIN LƯU TRỮ', 'PIN LUU TRU', 'BATTERY'], function(t) {
                            return parseNumberUnit(t, /(\d+(?:[.,]\d+)?)\s*V\b/i);
                        });
                        var batteryAmpA = extractMetricNearLabel(['PIN LƯU TRỮ', 'PIN LUU TRU', 'BATTERY'], function(t) {
                            return parseNumberUnit(t, /(-?\d+(?:[.,]\d+)?)\s*A\b/i);
                        });

                        // 5. Inverter Temperature (°C) - highest plausible device temp on page
                        var inverterTempC = null;
                        var tempMatches = bodyText.match(/(\d{1,2}(?:[.,]\d)?)\s*°\s*C/gi);
                        if (tempMatches) {
                            for (var tm = 0; tm < tempMatches.length; tm++) {
                                var tv = parseNumberUnit(tempMatches[tm], /(\d{1,2}(?:[.,]\d)?)/);
                                if (tv !== null && tv >= 10 && tv <= 110) {
                                    if (inverterTempC === null || tv > inverterTempC) {
                                        inverterTempC = tv;
                                    }
                                }
                            }
                        }

                        // 6. Battery / Status percentage (%)
                        var batteryPercent = null;
                        var pctMatches = bodyText.match(/\b(\d{1,3})\s*%/g);
                        if (pctMatches) {
                            for (var pm = 0; pm < pctMatches.length; pm++) {
                                var pv = parseInt(pctMatches[pm], 10);
                                if (!isNaN(pv) && pv >= 0 && pv <= 100) {
                                    batteryPercent = pv;
                                    break;
                                }
                            }
                        }

                        // 7. Sản lượng hôm nay (kWh)
                        var todayYieldKwh = extractMetricNearLabel(['SẢN LƯỢNG HÔM NAY', 'SAN LUONG HOM NAY', 'HÔM NAY', 'HOM NAY'], function(t) {
                            return parseNumberUnit(t, /(\d+(?:[.,]\d+)?)\s*kWh\b/i);
                        });

                        // 8. Tiền tiết kiệm (VND text)
                        var todaySavingsText = extractMetricNearLabel(['TIỀN TIẾT KIỆM', 'TIEN TIET KIEM', 'TIẾT KIỆM'], function(t) {
                            var m = t.match(/([\d.,]+\s*đ)/i);
                            return m ? m[1].trim() : null;
                        });

                        // 9. Online / Offline status
                        var isOffline = bodyUpper.indexOf('NGOẠI TUYẾN') !== -1 ||
                            bodyUpper.indexOf('NGOAI TUYEN') !== -1 ||
                            bodyUpper.indexOf('MẤT KẾT NỐI') !== -1 ||
                            bodyUpper.indexOf('MAT KET NOI') !== -1 ||
                            bodyUpper.indexOf('OFFLINE') !== -1;

                        var statusLabel = null;
                        var statusCandidates = [
                            'NGOẠI TUYẾN', 'MẤT KẾT NỐI', 'DỪNG SẠC (NẮNG YẾU)',
                            'ĐANG HOẠT ĐỘNG', 'TRỰC TUYẾN', 'ĐANG SẠC', 'CHỜ HOẠT ĐỘNG'
                        ];
                        for (var sc = 0; sc < statusCandidates.length; sc++) {
                            if (bodyUpper.indexOf(statusCandidates[sc]) !== -1) {
                                statusLabel = statusCandidates[sc];
                                break;
                            }
                        }

                        var payload = {
                            pvPowerW: pvPowerW,
                            gridPowerW: gridPowerW,
                            inverterPowerW: inverterPowerW,
                            batteryVoltageV: batteryVoltageV,
                            batteryAmpA: batteryAmpA,
                            batteryPercent: batteryPercent,
                            inverterTempC: inverterTempC,
                            todayYieldKwh: todayYieldKwh,
                            todaySavingsText: todaySavingsText,
                            deviceName: null,
                            statusLabel: statusLabel,
                            isOffline: isOffline
                        };

                        if (window.VTSolarBridge && typeof window.VTSolarBridge.onTelemetryJson === 'function') {
                            window.VTSolarBridge.onTelemetryJson(JSON.stringify(payload));
                        }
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

                    if (!window.__vtsolarTelemetryInterval) {
                        window.setTimeout(scanSolarTelemetry, 1200);
                        window.setTimeout(scanSolarTelemetry, 3500);
                        window.__vtsolarTelemetryInterval = window.setInterval(function() {
                            if (window.__vtsolarScanTelemetry) {
                                window.__vtsolarScanTelemetry();
                            }
                        }, 15000);
                    }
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

    fun requestImmediateTelemetryScan(webView: WebView) {
        webView.evaluateJavascript(
            "try { if (window.__vtsolarScanTelemetry) window.__vtsolarScanTelemetry(); } catch (e) {}",
            null,
        )
    }
}
