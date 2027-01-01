package com.example.webview

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import com.example.ai.SolarSystemPage
import com.example.ui.theme.SolarThemeMode
import org.json.JSONObject
import org.json.JSONTokener

/**
 * Android <-> WebView JavaScript bridge registered as `window.VTSolarBridge`.
 * Connects:
 * - The injected circular "AI" button to the native AI Assistant dialog.
 * - The 3D embossed Solar IOT lightning button (replacing the old "VT" circle on Mạnh Quân Solar)
 *   to smoothly switch to the Solar IOT 3KW page (or prompt for its URL on first tap).
 * - Live telemetry streaming from either Mạnh Quân Solar or Solar IOT 3KW.
 */
class VTSolarJsBridge(
    private val onOpenAiAssistant: () -> Unit,
    private val onTelemetryJson: (String) -> Unit,
    private val onOpenSolarIotPage: () -> Unit = {},
    private val onOpenManhQuanPage: () -> Unit = {},
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun openAiAssistant() {
        mainHandler.post {
            onOpenAiAssistant()
        }
    }

    @JavascriptInterface
    fun openSolarIotPage() {
        mainHandler.post {
            onOpenSolarIotPage()
        }
    }

    @JavascriptInterface
    fun openManhQuanPage() {
        mainHandler.post {
            onOpenManhQuanPage()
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
 * 1. On Mạnh Quân Solar:
 *    - Theme-synchronized circular "AI" button immediately to the left of the Solar IOT lightning button.
 *    - Theme-synchronized 3D embossed circular **Solar IOT Lightning Bolt SVG** button (`#vtsolar-iot-btn`)
 *      cleanly replacing the old "VT" circle (hiding React's original badge without reparenting/deleting it).
 *    - Live status indicator styling on the "AI" button (accent when normal; pulsing red/orange on alert).
 * 2. On BOTH Mạnh Quân Solar and Solar IOT 3KW:
 *    - Direct `document.body.innerText` (+ accessible iframes + SVG text) Regex telemetry extractor
 *      capturing PV, Grid, Load, Battery V/A/SOC, 12V/24V blocks, BMS 1, BMS 2, cell delta mV, and
 *      temperatures for Gemini AI analysis.
 */
object SolarAiBridgeInjector {

    private fun themeKey(mode: SolarThemeMode): String = when (mode) {
        SolarThemeMode.LIGHT_NEUMORPHISM -> "light"
        SolarThemeMode.ASH_GRAY_3D -> "ash"
        SolarThemeMode.ICE_SKY_BLUE_3D -> "ice"
        SolarThemeMode.ORIGINAL_WEB -> "original"
    }

    private const val AI_AND_IOT_BUTTON_CSS = """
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

/* Hide the old React-managed VT/MQ welcome badge cleanly without removing it from React's DOM tree */
[data-vtsolar-vt-replaced="1"] {
  display: none !important;
  visibility: hidden !important;
  pointer-events: none !important;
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

/* ========================================================================= */
/* 3D Embossed Solar IOT Lightning Button (replaces old VT badge beside AI)  */
/* ========================================================================= */
#vtsolar-iot-btn {
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  padding: 0 !important;
  margin: 0 !important;
  border-radius: 50% !important;
  flex-shrink: 0 !important;
  box-sizing: border-box !important;
  cursor: pointer !important;
  user-select: none !important;
  -webkit-tap-highlight-color: transparent !important;
  outline: none !important;
  transition: transform 0.16s ease, box-shadow 0.2s ease, background 0.2s ease, color 0.2s ease !important;
}

#vtsolar-iot-btn:active {
  transform: scale(0.93) !important;
}

#vtsolar-iot-btn svg {
  width: 24px !important;
  height: 24px !important;
  flex-shrink: 0 !important;
  display: block !important;
}

/* 1. Xám sáng: Nền #E0E5EC, đổ bóng nổi 3D kép (4px 4px 8px #B8BFC9, -4px -4px 8px #FFFFFF), tia sét cam đậm #E65100 */
#vtsolar-iot-btn[data-vtsolar-iot-theme="light"] {
  background: #E0E5EC !important;
  color: #E65100 !important;
  border: none !important;
  box-shadow: 4px 4px 8px #B8BFC9, -4px -4px 8px #FFFFFF !important;
}

#vtsolar-iot-btn[data-vtsolar-iot-theme="light"]:active {
  box-shadow: inset 3px 3px 6px #B8BFC9, inset -3px -3px 6px #FFFFFF !important;
}

#vtsolar-iot-btn[data-vtsolar-iot-theme="light"] svg {
  filter: drop-shadow(0 1px 1px rgba(255, 255, 255, 0.7)) !important;
}

/* 2. Xám tro 3D: Nền #32363D, đổ bóng nổi 3D sâu (4px 4px 8px #22252A, -4px -4px 8px #424750), tia sét vàng hổ phách #FBBF24 */
#vtsolar-iot-btn[data-vtsolar-iot-theme="ash"] {
  background: #32363D !important;
  color: #FBBF24 !important;
  border: none !important;
  box-shadow: 4px 4px 8px #22252A, -4px -4px 8px #424750 !important;
}

#vtsolar-iot-btn[data-vtsolar-iot-theme="ash"]:active {
  box-shadow: inset 3px 3px 6px #22252A, inset -3px -3px 6px #424750 !important;
}

#vtsolar-iot-btn[data-vtsolar-iot-theme="ash"] svg {
  filter: drop-shadow(0 0 4px rgba(251, 191, 36, 0.42)) !important;
}

/* 3. Xanh băng: Nền kính mờ trắng xanh nổi khối nhẹ, tia sét xanh đại dương #0284C7 */
#vtsolar-iot-btn[data-vtsolar-iot-theme="ice"] {
  background: rgba(255, 255, 255, 0.84) !important;
  color: #0284C7 !important;
  border: 1px solid rgba(255, 255, 255, 0.96) !important;
  box-shadow: 4px 4px 12px rgba(2, 132, 199, 0.22), -3px -3px 9px rgba(255, 255, 255, 0.94), inset 0 1px 0 rgba(255, 255, 255, 0.96) !important;
  backdrop-filter: blur(10px) !important;
  -webkit-backdrop-filter: blur(10px) !important;
}

#vtsolar-iot-btn[data-vtsolar-iot-theme="ice"] svg {
  filter: drop-shadow(0 1px 2px rgba(2, 132, 199, 0.28)) !important;
}

/* 4. Web gốc: Nền tối tinh tế nổi khối + tia sét vàng hổ phách */
#vtsolar-iot-btn[data-vtsolar-iot-theme="original"] {
  background: linear-gradient(145deg, #1E293B, #0F172A) !important;
  color: #FBBF24 !important;
  border: 1.5px solid rgba(251, 191, 36, 0.62) !important;
  box-shadow: 3px 3px 8px rgba(0, 0, 0, 0.45), -2px -2px 6px rgba(255, 255, 255, 0.08) !important;
}
"""

    /**
     * Self-contained JS expression that parses `document.body.innerText` (plus accessible iframes
     * and SVG text labels) using resilient Regular Expressions so randomized CSS classes never
     * break telemetry extraction on either Mạnh Quân Solar or Solar IOT 3KW.
     */
    private const val DIRECT_INNER_TEXT_SCAN_FN = """
function __vtsolarExtractTelemetryFromText(sourceHint) {
    function collectVisibleText() {
        var parts = [];
        try {
            if (document.body) {
                var mainText = document.body.innerText || document.body.textContent || '';
                if (mainText) parts.push(mainText);

                // Also capture SVG diagram/gauge <text> nodes if not already present in innerText
                var svgTexts = document.querySelectorAll('svg text, svg tspan');
                if (svgTexts && svgTexts.length > 0) {
                    var svgLine = [];
                    var upperMain = mainText.toUpperCase();
                    for (var s = 0; s < svgTexts.length && s < 160; s++) {
                        var st = (svgTexts[s].textContent || '').replace(/\s+/g, ' ').trim();
                        if (st.length >= 2 && upperMain.indexOf(st.toUpperCase()) === -1) {
                            svgLine.push(st);
                        }
                    }
                    if (svgLine.length > 0) {
                        parts.push(svgLine.join(' '));
                    }
                }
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

    function extractFirstTemp(chunk) {
        if (!chunk) return null;
        var m = chunk.match(/(\d{1,2}(?:[.,]\d)?)\s*(?:[°º]\s*C|℃)/i);
        if (!m) return null;
        var v = toNum(m[1]);
        return (v !== null && v >= 10 && v <= 115) ? v : null;
    }

    function extractFirstPercent(chunk) {
        if (!chunk) return null;
        var m = chunk.match(/\b(\d{1,3})\s*%/);
        if (!m) return null;
        var p = parseInt(m[1], 10);
        return (!isNaN(p) && p >= 0 && p <= 100) ? p : null;
    }

    function isChunkOffline(chunk) {
        if (!chunk) return false;
        var u = chunk.toUpperCase();
        return u.indexOf('NGOẠI TUYẾN') !== -1
            || u.indexOf('NGOAI TUYEN') !== -1
            || u.indexOf('MẤT KẾT NỐI') !== -1
            || u.indexOf('MAT KET NOI') !== -1
            || u.indexOf('OFFLINE') !== -1;
    }

    var rawText = collectVisibleText();
    if (!rawText || rawText.trim().length < 4) return null;

    var flat = rawText.replace(/\u00A0/g, ' ').replace(/\r/g, '\n');
    var collapsed = flat.replace(/\s+/g, ' ').trim();
    var upper = collapsed.toUpperCase();

    // Normalized visible screen text (max 3500 chars) sent to Gemini AI on any page
    var normalizedLines = [];
    var rawLines = flat.split('\n');
    for (var li = 0; li < rawLines.length; li++) {
        var cleanLine = rawLines[li].replace(/[ \t]+/g, ' ').trim();
        if (cleanLine.length > 0) {
            normalizedLines.push(cleanLine);
        }
    }
    var rawScreenText = normalizedLines.join('\n').slice(0, 3500);

    var pageUrl = '';
    try {
        pageUrl = (window.location && window.location.href) ? String(window.location.href) : '';
    } catch (eUrl) {}

    var pageTitle = '';
    try {
        var docTitle = (document.title || '').trim();
        var topHeading = '';
        if (normalizedLines.length > 0) {
            topHeading = normalizedLines.slice(0, 3).join(' | ');
        }
        pageTitle = (docTitle && topHeading && topHeading.toUpperCase().indexOf(docTitle.toUpperCase()) === -1)
            ? (docTitle + ' — ' + topHeading)
            : (topHeading || docTitle);
        pageTitle = pageTitle.slice(0, 180);
    } catch (eTitle) {}

    var resolvedSource = sourceHint || (pageUrl.toLowerCase().indexOf('manhquansolar') !== -1 ? 'manh_quan' : 'solar_iot');
    var isSolarIot = resolvedSource === 'solar_iot';
    var isEnergyFlowDetail = upper.indexOf('ENERGY FLOW') !== -1;

    // Global top summary metrics
    var pvPowerW = null;
    var pvMatch = flat.match(/THU\s*PV[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i)
        || flat.match(/(?:CÔNG\s*SUẤT\s*PV|CONG\s*SUAT\s*PV|PV\s*POWER|\bPV1\b|\bPV2\b|\bPV\b|\bSOLAR\b)[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
    if (pvMatch) {
        pvPowerW = parseWatts(pvMatch[1], pvMatch[2]);
    }

    var loadPowerW = null;
    var loadMatch = flat.match(/(?:TẢI\s*SỬ\s*DỤNG|TAI\s*SU\s*DUNG|TẢI\s*TIÊU\s*THỤ|TAI\s*TIEU\s*THU|TIÊU\s*THỤ|TIEU\s*THU|\bTẢI\b|\bTAI\b|\bLOAD\b|\bHOME\b|\bOUTPUT\b)[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
    if (loadMatch) {
        loadPowerW = parseWatts(loadMatch[1], loadMatch[2]);
    }

    var gridPowerW = null;
    var gridMatch = isEnergyFlowDetail
        ? (flat.match(/\bINV\b[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i)
            || flat.match(/\bGRID\b[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i))
        : (flat.match(/(?:HÒA\s*LƯỚI|HOA\s*LUOI)[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i)
            || flat.match(/\bGRID\b[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i));
    if (gridMatch) {
        gridPowerW = parseWatts(gridMatch[1], gridMatch[2]);
    }

    var inverterPowerW = null;
    var invMatch = flat.match(/(?:\bINV\b|CÔNG\s*SUẤT|CONG\s*SUAT)[\s\S]{0,45}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
    if (invMatch) {
        inverterPowerW = parseWatts(invMatch[1], invMatch[2]);
    }

    // =========================================================================
    // INDEPENDENT DEVICE BLOCK 1: HỆ 12V ("HỆ CỎ 12V" -> PIN LƯU TRỮ, 8V..17.5V)
    // =========================================================================
    var system12vVoltageV = null;
    var system12vAmpA = null;
    var system12vTempC = null;
    var system12vPercent = null;
    var system12vPowerW = null;
    var system12vOffline = false;

    if (!isSolarIot) {
        var block12Start = flat.search(/HỆ\s*CỎ\s*12V|HE\s*CO\s*12V/i);
        var block12Chunk = null;
        if (block12Start !== -1) {
            var after12 = flat.slice(block12Start);
            var nextCardRel = after12.slice(12).search(/(?:HÒA\s*LƯỚI|HOA\s*LUOI)[\s\S]{0,120}?(?:CÔNG\s*SUẤT|TRỰC\s*TUYẾN|NGOẠI\s*TUYẾN|ĐẦU\s*VÀO\s*DC)/i);
            block12Chunk = nextCardRel !== -1 ? after12.slice(0, nextCardRel + 12) : after12.slice(0, 420);
        }

        if (block12Chunk) {
            var pin12Match = block12Chunk.match(/(?:PIN\s*LƯU\s*TRỮ|PIN\s*LUU\s*TRU|BATTERY)[\s\S]{0,85}/i);
            if (pin12Match) {
                var v12m = pin12Match[0].match(/(\d+(?:[.,]\d+)?)\s*V\b/i);
                var v12Val = v12m ? toNum(v12m[1]) : null;
                if (v12Val !== null && v12Val >= 8.0 && v12Val <= 17.5) {
                    system12vVoltageV = v12Val;
                }
                var a12m = pin12Match[0].match(/(-?\d+(?:[.,]\d+)?)\s*A\b/i);
                if (a12m) system12vAmpA = toNum(a12m[1]);
            }
            system12vTempC = extractFirstTemp(block12Chunk);
            system12vPercent = extractFirstPercent(block12Chunk);
            var p12m = block12Chunk.match(/(?:CÔNG\s*SUẤT|CONG\s*SUAT)[\s\S]{0,35}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
            if (p12m) system12vPowerW = parseWatts(p12m[1], p12m[2]);
            system12vOffline = isChunkOffline(block12Chunk);
        }

        if (system12vVoltageV === null) {
            var anyPinMatch = flat.match(/(?:PIN\s*LƯU\s*TRỮ|PIN\s*LUU\s*TRU|BATTERY|ẮC\s*QUY|AC\s*QUY)[\s\S]{0,85}/i);
            if (anyPinMatch) {
                var vp = anyPinMatch[0].match(/(\d+(?:[.,]\d+)?)\s*V\b/i);
                var vpVal = vp ? toNum(vp[1]) : null;
                if (vpVal !== null && vpVal >= 8.0 && vpVal <= 17.5) {
                    system12vVoltageV = vpVal;
                }
                if (system12vAmpA === null) {
                    var ap = anyPinMatch[0].match(/(-?\d+(?:[.,]\d+)?)\s*A\b/i);
                    if (ap) system12vAmpA = toNum(ap[1]);
                }
            }
        }
    }

    // =========================================================================
    // INDEPENDENT DEVICE BLOCK 2: HÒA LƯỚI 24V ("HÒA LƯỚI" -> ĐẦU VÀO DC, 17.5V..35V)
    // =========================================================================
    var system24vVoltageV = null;
    var system24vAmpA = null;
    var system24vTempC = null;
    var system24vPercent = null;
    var system24vPowerW = null;
    var system24vOffline = false;
    var block24Chunk = null;

    if (!isSolarIot) {
        var card24Match = flat.match(/(?:HÒA\s*LƯỚI|HOA\s*LUOI)[\s\S]{0,160}?(?:TRỰC\s*TUYẾN|TRUC\s*TUYEN|NGOẠI\s*TUYẾN|NGOAI\s*TUYEN|CÔNG\s*SUẤT|ĐẦU\s*VÀO\s*DC|ENERGY\s*FLOW)[\s\S]{0,420}/i);
        if (card24Match) {
            block24Chunk = card24Match[0];
        } else {
            var dcIdx = flat.search(/ĐẦU\s*VÀO\s*DC|DAU\s*VAO\s*DC/i);
            if (dcIdx !== -1) {
                block24Chunk = flat.slice(Math.max(0, dcIdx - 140), Math.min(flat.length, dcIdx + 260));
            }
        }

        if (block24Chunk) {
            var dc24Match = block24Chunk.match(/(?:ĐẦU\s*VÀO\s*DC|DAU\s*VAO\s*DC)[\s\S]{0,85}/i);
            if (dc24Match) {
                var v24m = dc24Match[0].match(/(\d+(?:[.,]\d+)?)\s*V\b/i);
                var v24Val = v24m ? toNum(v24m[1]) : null;
                if (v24Val !== null && v24Val >= 17.5 && v24Val <= 35.0) {
                    system24vVoltageV = v24Val;
                }
                var a24m = dc24Match[0].match(/(-?\d+(?:[.,]\d+)?)\s*A\b/i);
                if (a24m) system24vAmpA = toNum(a24m[1]);
            }
            system24vTempC = extractFirstTemp(block24Chunk);
            system24vPercent = extractFirstPercent(block24Chunk);
            var p24m = block24Chunk.match(/(?:CÔNG\s*SUẤT|CONG\s*SUAT|\bINV\b)[\s\S]{0,35}?(-?\d+(?:[.,]\d+)?)\s*(kW|W)(?!h)\b/i);
            if (p24m) system24vPowerW = parseWatts(p24m[1], p24m[2]);
            system24vOffline = isChunkOffline(block24Chunk);
        }

        if (system24vVoltageV === null) {
            var anyDcMatch = flat.match(/(?:ĐẦU\s*VÀO\s*DC|DAU\s*VAO\s*DC|ENERGY\s*FLOW[\s\S]{0,90}?SOLAR)[\s\S]{0,95}/i);
            if (anyDcMatch) {
                var vd = anyDcMatch[0].match(/(\d+(?:[.,]\d+)?)\s*V\b/i);
                var vdVal = vd ? toNum(vd[1]) : null;
                if (vdVal !== null && vdVal >= 17.5 && vdVal <= 35.0) {
                    system24vVoltageV = vdVal;
                }
                if (system24vAmpA === null) {
                    var ad = anyDcMatch[0].match(/(-?\d+(?:[.,]\d+)?)\s*A\b/i);
                    if (ad) system24vAmpA = toNum(ad[1]);
                }
            }
        }
    }

    // =========================================================================
    // SOLAR IOT 3KW BLOCK: ẮC QUY / BATTERY, BMS 1, BMS 2, CELL DIFF (mV)
    // =========================================================================
    var iotBatteryVoltageV = null;
    var iotBatteryAmpA = null;
    var iotBatteryPercent = null;
    var bms1Summary = null;
    var bms2Summary = null;
    var cellDiffMv = null;

    var bms1Idx = flat.search(/\bBMS\s*1\b/i);
    var bms2Idx = flat.search(/\bBMS\s*2\b/i);
    if (bms1Idx !== -1) {
        var bms1End = (bms2Idx > bms1Idx) ? Math.min(bms2Idx, bms1Idx + 260) : Math.min(flat.length, bms1Idx + 240);
        bms1Summary = flat.slice(bms1Idx, bms1End).replace(/\s+/g, ' ').trim().slice(0, 220);
    }
    if (bms2Idx !== -1) {
        var bms2End = Math.min(flat.length, bms2Idx + 240);
        bms2Summary = flat.slice(bms2Idx, bms2End).replace(/\s+/g, ' ').trim().slice(0, 220);
    }

    // Max cell diff in mV (e.g., "Lệch cell 12 mV", "Diff: 15mV", "0.014V")
    var mvRegex = /(\d+(?:[.,]\d+)?)\s*mV\b/gi;
    var mvMatch;
    while ((mvMatch = mvRegex.exec(flat)) !== null) {
        var mvVal = toNum(mvMatch[1]);
        if (mvVal !== null && mvVal >= 0 && mvVal <= 2000) {
            if (cellDiffMv === null || mvVal > cellDiffMv) {
                cellDiffMv = mvVal;
            }
        }
    }
    if (cellDiffMv === null) {
        var diffVoltMatch = flat.match(/(?:LỆCH\s*CELL|LECH\s*CELL|DIFF|DELTA)[\s\S]{0,25}?(\d+[.,]\d{2,3})\s*V\b/i);
        if (diffVoltMatch) {
            var dv = toNum(diffVoltMatch[1]);
            if (dv !== null && dv >= 0 && dv < 2.0) {
                cellDiffMv = Math.round(dv * 1000);
            }
        }
    }

    if (isSolarIot) {
        var battBlock = flat.match(/(?:ẮC\s*QUY|AC\s*QUY|BATTERY|\bBATT\b|PIN\s*LƯU\s*TRỮ|\bBMS\s*1\b|\bBMS\b)[\s\S]{0,140}/i);
        if (battBlock) {
            var bvM = battBlock[0].match(/(\d{2}(?:[.,]\d+)?)\s*V\b/i);
            var bvVal = bvM ? toNum(bvM[1]) : null;
            if (bvVal !== null && bvVal >= 8.0 && bvVal <= 68.0) {
                iotBatteryVoltageV = bvVal;
            }
            var baM = battBlock[0].match(/(-?\d+(?:[.,]\d+)?)\s*A\b/i);
            if (baM) iotBatteryAmpA = toNum(baM[1]);
            iotBatteryPercent = extractFirstPercent(battBlock[0]);
        }
        if (iotBatteryVoltageV === null) {
            var fallbackV = flat.match(/\b((?:1[0-5]|2[0-9]|4[4-9]|5[0-8])(?:[.,]\d{1,2}))\s*V\b/i);
            if (fallbackV) {
                iotBatteryVoltageV = toNum(fallbackV[1]);
            }
        }
    }

    // Overall peak inverter/BMS temperature across all visible cards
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
    if (!isSolarIot && isEnergyFlowDetail && system24vTempC === null && inverterTempC !== null) {
        system24vTempC = inverterTempC;
    }

    var batteryPercent = isSolarIot
        ? (iotBatteryPercent !== null ? iotBatteryPercent : extractFirstPercent(flat))
        : (system12vPercent !== null ? system12vPercent : (system24vPercent !== null ? system24vPercent : extractFirstPercent(flat)));

    var todayYieldKwh = null;
    var yieldMatch = flat.match(/(?:SẢN\s*LƯỢNG\s*HÔM\s*NAY|SAN\s*LUONG\s*HOM\s*NAY|TODAY|HÔM\s*NAY)[\s\S]{0,80}?(\d+(?:[.,]\d+)?)\s*kWh\b/i)
        || flat.match(/(\d+(?:[.,]\d+)?)\s*kWh\b/i);
    if (yieldMatch) {
        todayYieldKwh = toNum(yieldMatch[1]);
    }

    var todaySavingsText = null;
    var savMatch = flat.match(/(?:TIỀN\s*TIẾT\s*KIỆM|TIEN\s*TIET\s*KIEM)[\s\S]{0,45}?([\d.,]+\s*đ)/i)
        || flat.match(/([\d.,]+\s*đ)/i);
    if (savMatch) {
        todaySavingsText = savMatch[1].replace(/\s+/g, ' ').trim();
    }

    var deviceName = null;
    if (isSolarIot) {
        deviceName = 'Hệ Độc Lập 3KW (Solar IOT)';
    } else if (isEnergyFlowDetail) {
        deviceName = 'HÒA LƯỚI (Chi tiết ENERGY FLOW)';
    } else if (block12Chunk && block24Chunk) {
        deviceName = 'HỆ CỎ 12V & HÒA LƯỚI 24V';
    } else if (block12Chunk) {
        deviceName = 'HỆ CỎ 12V';
    } else if (block24Chunk) {
        deviceName = 'HÒA LƯỚI';
    }

    var isOffline = system12vOffline || system24vOffline || isChunkOffline(flat);

    var statusLabel = null;
    var statusCandidates = [
        'NGOẠI TUYẾN', 'MẤT KẾT NỐI', 'DỪNG SẠC (NẮNG YẾU)',
        'ĐANG HOẠT ĐỘNG', 'TRỰC TUYẾN', 'ĐANG SẠC', 'CHỜ HOẠT ĐỘNG', 'ONLINE', 'OFFLINE'
    ];
    for (var sc = 0; sc < statusCandidates.length; sc++) {
        if (upper.indexOf(statusCandidates[sc]) !== -1) {
            statusLabel = statusCandidates[sc];
            break;
        }
    }

    var resolvedBattV = isSolarIot
        ? iotBatteryVoltageV
        : (system12vVoltageV !== null ? system12vVoltageV : system24vVoltageV);
    var resolvedBattA = isSolarIot
        ? iotBatteryAmpA
        : (system12vAmpA !== null ? system12vAmpA : system24vAmpA);

    return {
        sourceSystem: resolvedSource,
        pvPowerW: pvPowerW,
        gridPowerW: gridPowerW,
        loadPowerW: loadPowerW,
        inverterPowerW: inverterPowerW,
        batteryVoltageV: resolvedBattV,
        batteryAmpA: resolvedBattA,
        batteryPercent: batteryPercent,
        inverterTempC: inverterTempC,
        todayYieldKwh: todayYieldKwh,
        todaySavingsText: todaySavingsText,
        deviceName: deviceName,
        statusLabel: statusLabel,
        isOffline: isOffline,
        system12vVoltageV: system12vVoltageV,
        system12vAmpA: system12vAmpA,
        system12vTempC: system12vTempC,
        system12vPercent: system12vPercent,
        system12vPowerW: system12vPowerW,
        system12vOffline: system12vOffline,
        system24vVoltageV: system24vVoltageV,
        system24vAmpA: system24vAmpA,
        system24vTempC: system24vTempC,
        system24vPercent: system24vPercent,
        system24vPowerW: system24vPowerW,
        system24vOffline: system24vOffline,
        bms1Summary: bms1Summary,
        bms2Summary: bms2Summary,
        cellDiffMv: cellDiffMv,
        pageTitle: pageTitle,
        pageUrl: pageUrl,
        rawScreenText: rawScreenText
    };
}
"""

    fun installAndSync(
        webView: WebView,
        themeMode: SolarThemeMode,
        hasAlert: Boolean,
    ) {
        val quotedCss = JSONObject.quote(AI_AND_IOT_BUTTON_CSS)
        val quotedTheme = JSONObject.quote(themeKey(themeMode))
        val alertFlag = if (hasAlert) "1" else "0"

        val script = """
            (function() {
                try {
                    var AI_STYLE_ID = 'vtsolar-ai-btn-style';
                    var AI_BTN_ID = 'vtsolar-ai-btn';
                    var IOT_BTN_ID = 'vtsolar-iot-btn';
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
                        // First check if we already tagged and replaced the welcome badge
                        var replaced = document.querySelector('[data-vtsolar-vt-replaced="1"]');
                        if (replaced && document.body.contains(replaced)) {
                            return replaced;
                        }
                        var branded = document.querySelectorAll('[data-vtsolar-vt-brand="1"]');
                        for (var i = 0; i < branded.length; i++) {
                            var el = branded[i];
                            if (!el || el.id === AI_BTN_ID || el.id === IOT_BTN_ID || el.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            var r = el.getBoundingClientRect();
                            if (r.width >= 26 && r.width <= 84 && r.height >= 26 && r.height <= 84 && r.top >= 0 && r.top <= 340) {
                                return el;
                            }
                        }
                        var nodes = document.querySelectorAll('button, a, div, span');
                        for (var j = 0; j < nodes.length; j++) {
                            var n = nodes[j];
                            if (!n || n.id === AI_BTN_ID || n.id === IOT_BTN_ID || n.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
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

                    function cacheBadgeGeometry(vtBadge) {
                        if (!vtBadge || vtBadge.getAttribute('data-vtsolar-vt-replaced') === '1') return;
                        var r = vtBadge.getBoundingClientRect();
                        var st = window.getComputedStyle(vtBadge);
                        var w = Math.max(44, Math.min(54, Math.round(r.width || 46)));
                        var h = Math.max(44, Math.min(54, Math.round(r.height || 46)));
                        var size = Math.max(w, h);
                        vtBadge.setAttribute('data-vtsolar-orig-size', String(size));
                        vtBadge.setAttribute('data-vtsolar-orig-pos', (st && st.position) ? st.position : 'static');
                        vtBadge.setAttribute('data-vtsolar-orig-top', (st && st.top) ? st.top : 'auto');
                        vtBadge.setAttribute('data-vtsolar-orig-right', (st && st.right) ? st.right : 'auto');
                        vtBadge.setAttribute('data-vtsolar-vt-replaced', '1');
                    }

                    function applyButtonsVisualState(aiBtn, iotBtn, vtBadge) {
                        var activeTheme = window.__vtsolarAiThemeKey || 'light';
                        var alertFlagVal = window.__vtsolarAiHasAlert || '0';
                        var size = 46;
                        var origPos = 'static';
                        var origTop = 'auto';
                        var origRight = 'auto';
                        if (vtBadge) {
                            var storedSize = parseInt(vtBadge.getAttribute('data-vtsolar-orig-size') || '46', 10);
                            if (!isNaN(storedSize) && storedSize >= 42 && storedSize <= 56) {
                                size = storedSize;
                            }
                            origPos = vtBadge.getAttribute('data-vtsolar-orig-pos') || 'static';
                            origTop = vtBadge.getAttribute('data-vtsolar-orig-top') || 'auto';
                            origRight = vtBadge.getAttribute('data-vtsolar-orig-right') || 'auto';
                        }

                        if (iotBtn) {
                            iotBtn.setAttribute('data-vtsolar-iot-theme', activeTheme);
                            iotBtn.style.setProperty('width', size + 'px', 'important');
                            iotBtn.style.setProperty('height', size + 'px', 'important');
                            iotBtn.style.setProperty('min-width', size + 'px', 'important');
                            iotBtn.style.setProperty('min-height', size + 'px', 'important');
                            iotBtn.style.setProperty('border-radius', '50%', 'important');

                            if (origPos === 'absolute' && origRight !== 'auto') {
                                iotBtn.style.setProperty('position', 'absolute', 'important');
                                iotBtn.style.setProperty('top', origTop, 'important');
                                iotBtn.style.setProperty('right', origRight, 'important');
                            } else {
                                iotBtn.style.removeProperty('position');
                                iotBtn.style.removeProperty('top');
                                iotBtn.style.removeProperty('right');
                            }
                        }

                        if (aiBtn) {
                            aiBtn.setAttribute('data-vtsolar-ai-theme', activeTheme);
                            aiBtn.setAttribute('data-vtsolar-ai-alert', alertFlagVal);
                            aiBtn.style.setProperty('width', size + 'px', 'important');
                            aiBtn.style.setProperty('height', size + 'px', 'important');
                            aiBtn.style.setProperty('min-width', size + 'px', 'important');
                            aiBtn.style.setProperty('min-height', size + 'px', 'important');
                            aiBtn.style.setProperty('border-radius', '50%', 'important');

                            if (origPos === 'absolute' && origRight !== 'auto') {
                                var rightNum = parseFloat(origRight);
                                if (!isNaN(rightNum)) {
                                    aiBtn.style.setProperty('position', 'absolute', 'important');
                                    aiBtn.style.setProperty('top', origTop, 'important');
                                    aiBtn.style.setProperty('right', (rightNum + size + 10) + 'px', 'important');
                                    aiBtn.style.setProperty('margin-left', '0', 'important');
                                    aiBtn.style.setProperty('margin-right', '0', 'important');
                                }
                            } else {
                                aiBtn.style.removeProperty('position');
                                aiBtn.style.removeProperty('top');
                                aiBtn.style.removeProperty('right');
                                aiBtn.style.setProperty('margin-left', 'auto', 'important');
                                aiBtn.style.setProperty('margin-right', '10px', 'important');
                            }
                        }
                    }

                    function scanSolarTelemetry() {
                        try {
                            var payload = __vtsolarExtractTelemetryFromText('manh_quan');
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

                    function ensureAiAndIotButtonsMounted() {
                        ensureAiStyleTag();
                        if (!document.body) return;

                        var vtBadge = findWelcomeVtBadge();
                        var existingAi = document.getElementById(AI_BTN_ID);
                        var existingIot = document.getElementById(IOT_BTN_ID);
                        if (!vtBadge) {
                            if (existingAi || existingIot) {
                                applyButtonsVisualState(existingAi, existingIot, null);
                            }
                            return;
                        }

                        var parent = vtBadge.parentElement;
                        if (!parent) return;

                        // Cache original geometry & hide old VT badge safely without breaking React
                        cacheBadgeGeometry(vtBadge);

                        // 1. Create or reuse 3D Embossed Solar IOT Lightning Button (replaces VT circle)
                        var iotBtn = existingIot;
                        if (!iotBtn) {
                            iotBtn = document.createElement('button');
                            iotBtn.id = IOT_BTN_ID;
                            iotBtn.type = 'button';
                            iotBtn.setAttribute('data-vtsolar-iot-btn', '1');
                            iotBtn.setAttribute('aria-label', 'Chuyển sang Hệ Độc Lập 3KW Solar IOT');
                            iotBtn.innerHTML =
                                '<svg viewBox="0 0 24 24" aria-hidden="true">' +
                                    '<path fill="currentColor" d="M13.8 2.2L6.6 13.0H11.5L10.2 21.8L17.4 11.0H12.5L13.8 2.2Z"/>' +
                                '</svg>';
                            iotBtn.addEventListener('click', function(ev) {
                                try {
                                    ev.preventDefault();
                                    ev.stopPropagation();
                                } catch (e0) {}
                                try {
                                    if (window.VTSolarBridge && typeof window.VTSolarBridge.openSolarIotPage === 'function') {
                                        window.VTSolarBridge.openSolarIotPage();
                                    }
                                } catch (e1) {}
                            }, true);
                        }

                        // 2. Create or reuse AI Assistant Button immediately to the left of Solar IOT button
                        var aiBtn = existingAi;
                        if (!aiBtn) {
                            aiBtn = document.createElement('button');
                            aiBtn.id = AI_BTN_ID;
                            aiBtn.type = 'button';
                            aiBtn.setAttribute('data-vtsolar-ai-btn', '1');
                            aiBtn.setAttribute('aria-label', 'Mở Trợ lý AI giám sát năng lượng VTSOLAR');
                            aiBtn.innerHTML =
                                '<svg viewBox="0 0 24 24" aria-hidden="true">' +
                                    '<path fill="currentColor" d="M12 2L14.2 8.2L20.5 10.5L14.2 12.8L12 19L9.8 12.8L3.5 10.5L9.8 8.2L12 2Z"/>' +
                                '</svg><span>AI</span>';
                            aiBtn.addEventListener('click', function(ev) {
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

                        // Order inside welcome header: [...greeting...] [AI] [⚡ Solar IOT] [hidden vtBadge]
                        if (iotBtn.parentElement !== parent || iotBtn.nextElementSibling !== vtBadge) {
                            try {
                                parent.insertBefore(iotBtn, vtBadge);
                            } catch (eIns1) {}
                        }
                        if (aiBtn.parentElement !== parent || aiBtn.nextElementSibling !== iotBtn) {
                            try {
                                parent.insertBefore(aiBtn, iotBtn);
                            } catch (eIns2) {}
                        }
                        applyButtonsVisualState(aiBtn, iotBtn, vtBadge);
                    }

                    window.__vtsolarEnsureAiButton = ensureAiAndIotButtonsMounted;
                    window.__vtsolarScanTelemetry = scanSolarTelemetry;

                    ensureAiAndIotButtonsMounted();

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
                    var aiBtn = document.getElementById('vtsolar-ai-btn');
                    var iotBtn = document.getElementById('vtsolar-iot-btn');
                    if (aiBtn) {
                        aiBtn.setAttribute('data-vtsolar-ai-theme', window.__vtsolarAiThemeKey);
                        aiBtn.setAttribute('data-vtsolar-ai-alert', window.__vtsolarAiHasAlert);
                    }
                    if (iotBtn) {
                        iotBtn.setAttribute('data-vtsolar-iot-theme', window.__vtsolarAiThemeKey);
                    }
                    if ((!aiBtn || !iotBtn) && window.__vtsolarEnsureAiButton) {
                        window.__vtsolarEnsureAiButton();
                    }
                } catch (e) {}
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    /**
     * Immediately evaluates the direct `document.body.innerText` (+ SVG text + iframes) regex
     * extractor inside whichever WebView is currently active (Mạnh Quân Solar or Solar IOT 3KW)
     * and returns the raw JSON object string directly through [onResult].
     */
    fun scanTelemetryNow(
        webView: WebView,
        sourcePage: SolarSystemPage = SolarSystemPage.MANH_QUAN,
        onResult: (String) -> Unit,
    ) {
        val quotedSource = JSONObject.quote(sourcePage.storageKey)
        val script = """
            (function() {
                try {
                    $DIRECT_INNER_TEXT_SCAN_FN
                    var payload = __vtsolarExtractTelemetryFromText($quotedSource);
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

