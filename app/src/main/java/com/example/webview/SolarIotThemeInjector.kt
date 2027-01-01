package com.example.webview

import android.webkit.WebView
import com.example.ui.theme.SolarThemeMode
import org.json.JSONObject

/**
 * Multi-theme CSS/JS injector dedicated to `https://solariot.net/app` (v4.2).
 *
 * Synchronizes all 4 VTSOLAR theme modes (and Auto Day/Night transitions):
 * - [SolarThemeMode.LIGHT_NEUMORPHISM] ("Xám sáng"): `#E0E5EC` borderless 3D convex surfaces
 *   (`6px 6px 12px #B8BFC9, -6px -6px 12px #FFFFFF`) with `#1E242B` primary & `#4A5568` secondary text.
 * - [SolarThemeMode.ASH_GRAY_3D] ("Xám tro 3D"): `#32363D` deep 3D surfaces
 *   (`6px 6px 12px #22252A, -6px -6px 12px #424750`) with `#F1F5F9` silver-white text.
 * - [SolarThemeMode.ICE_SKY_BLUE_3D] ("Xanh băng"): luminous sky gradient
 *   (`linear-gradient(160deg, #F0FAFF 0%, #D2F0FF 45%, #A5DFFF 100%)`) with frosted milky-white glass
 *   cards (`rgba(255, 255, 255, 0.75)` + `backdrop-filter: blur(12px)`) and `#0C2D48` deep ocean text.
 * - [SolarThemeMode.ORIGINAL_WEB] ("Web gốc"): cleanly removes all injected theme rules & markers.
 *
 * Strictly protects vivid technical elements:
 * - Battery cell voltage bars (`3.161V`, `3.159V`, `3.156V` yellow/green/blue fills)
 * - Charge/discharge progress bars & circular SOC rings
 * - Status badges (`ON`, `Đang xả`, `Đang sạc`, `Bật Sạc AC`, `Gia hạn`, `Trực tiếp`)
 * - `SOC HÔM NAY` chart curves/areas & `Energy Flow` animated SVG arrows & inverter images
 * - Photo banner backgrounds (`url(...)`)
 */
object SolarIotThemeInjector {

    fun applyTheme(webView: WebView, mode: SolarThemeMode) {
        if (mode == SolarThemeMode.ORIGINAL_WEB) {
            removeTheme(webView)
            return
        }
        val modeKey = when (mode) {
            SolarThemeMode.LIGHT_NEUMORPHISM -> "light"
            SolarThemeMode.ASH_GRAY_3D -> "ash"
            SolarThemeMode.ICE_SKY_BLUE_3D -> "ice"
            SolarThemeMode.ORIGINAL_WEB -> return
        }
        val cssText = when (mode) {
            SolarThemeMode.LIGHT_NEUMORPHISM -> LIGHT_CSS
            SolarThemeMode.ASH_GRAY_3D -> ASH_CSS
            SolarThemeMode.ICE_SKY_BLUE_3D -> ICE_CSS
            SolarThemeMode.ORIGINAL_WEB -> return
        }
        injectTheme(webView = webView, modeKey = modeKey, cssText = cssText)
    }

    fun removeTheme(webView: WebView) {
        val script = """
            (function() {
              try {
                window.__vtsolarIotThemeEnabled = false;
                window.__vtsolarIotThemeMode = 'original';
                var styleEl = document.getElementById('vtsolar-solariot-theme-style');
                if (styleEl && styleEl.parentNode) {
                  styleEl.parentNode.removeChild(styleEl);
                }
                document.documentElement.removeAttribute('data-vtsolar-iot-theme');
                var attrs = [
                  'data-vtsolar-iot-canvas',
                  'data-vtsolar-iot-card',
                  'data-vtsolar-iot-subcard',
                  'data-vtsolar-iot-track',
                  'data-vtsolar-iot-nav',
                  'data-vtsolar-iot-text-primary',
                  'data-vtsolar-iot-text-secondary',
                  'data-vtsolar-iot-svg-text'
                ];
                for (var i = 0; i < attrs.length; i++) {
                  var nodes = document.querySelectorAll('[' + attrs[i] + ']');
                  for (var j = 0; j < nodes.length; j++) {
                    nodes[j].removeAttribute(attrs[i]);
                  }
                }
              } catch (e) {}
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun injectTheme(
        webView: WebView,
        modeKey: String,
        cssText: String,
    ) {
        val quotedMode = JSONObject.quote(modeKey)
        val quotedCss = JSONObject.quote(cssText)
        val script = """
            (function() {
              try {
                var host = (window.location && window.location.hostname || '').toLowerCase();
                if (host !== 'solariot.net' && !host.endsWith('.solariot.net')) {
                  return;
                }

                var MODE = $quotedMode;
                var CSS_TEXT = $quotedCss;
                var STYLE_ID = 'vtsolar-solariot-theme-style';

                var prevMode = window.__vtsolarIotThemeMode;
                window.__vtsolarIotThemeEnabled = true;
                window.__vtsolarIotThemeMode = MODE;
                window.__vtsolarIotCssText = CSS_TEXT;

                function ensureStyle() {
                  var head = document.head || document.documentElement;
                  if (!head) return;
                  var styleEl = document.getElementById(STYLE_ID);
                  if (!styleEl) {
                    styleEl = document.createElement('style');
                    styleEl.id = STYLE_ID;
                    styleEl.type = 'text/css';
                    head.appendChild(styleEl);
                  }
                  if (styleEl.textContent !== window.__vtsolarIotCssText) {
                    styleEl.textContent = window.__vtsolarIotCssText;
                  }
                  document.documentElement.setAttribute('data-vtsolar-iot-theme', window.__vtsolarIotThemeMode);
                }

                function clearMarkers() {
                  var attrs = [
                    'data-vtsolar-iot-canvas',
                    'data-vtsolar-iot-card',
                    'data-vtsolar-iot-subcard',
                    'data-vtsolar-iot-track',
                    'data-vtsolar-iot-nav',
                    'data-vtsolar-iot-text-primary',
                    'data-vtsolar-iot-text-secondary',
                    'data-vtsolar-iot-svg-text'
                  ];
                  for (var i = 0; i < attrs.length; i++) {
                    var nodes = document.querySelectorAll('[' + attrs[i] + ']');
                    for (var j = 0; j < nodes.length; j++) {
                      nodes[j].removeAttribute(attrs[i]);
                    }
                  }
                }

                if (prevMode && prevMode !== MODE) {
                  clearMarkers();
                }

                ensureStyle();

                function parseRgb(str) {
                  if (!str || str === 'transparent' || str === 'rgba(0, 0, 0, 0)') return null;
                  var m = str.match(/rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*([\d.]+))?\s*\)/i);
                  if (!m) return null;
                  var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
                  if (a < 0.06) return null;
                  return {
                    r: parseInt(m[1], 10),
                    g: parseInt(m[2], 10),
                    b: parseInt(m[3], 10),
                    a: a
                  };
                }

                function luminance(rgb) {
                  return 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                }

                function chroma(rgb) {
                  return Math.max(rgb.r, rgb.g, rgb.b) - Math.min(rgb.r, rgb.g, rgb.b);
                }

                // True ONLY for SolarIOT's dark-navy / dark-slate surfaces (never vivid green, yellow, blue, red, amber)
                function isDarkNavyDashboardBg(rgb) {
                  if (!rgb || rgb.a < 0.20) return false;
                  var lum = luminance(rgb);
                  // Dark navy cards on solariot.net sit around rgb(7..34, 15..52, 32..84)
                  return lum < 74 && rgb.r < 58 && rgb.g < 76 && rgb.b < 112;
                }

                // True for bright/saturated accent fills (cell bars, ON pills, Đang xả, Bật Sạc AC, progress fills)
                function isVividAccentColor(rgb) {
                  if (!rgb || rgb.a < 0.25) return false;
                  var ch = chroma(rgb);
                  var lum = luminance(rgb);
                  return (ch >= 42 && lum >= 52) ||
                    rgb.r >= 135 ||
                    rgb.g >= 125 ||
                    (rgb.b >= 150 && ch >= 35);
                }

                function hasPhotoBackground(cs) {
                  var bgImg = cs && cs.backgroundImage ? cs.backgroundImage : '';
                  return bgImg && bgImg !== 'none' && bgImg.indexOf('url(') !== -1;
                }

                function isInsidePhotoBanner(el) {
                  var cur = el;
                  var depth = 0;
                  while (cur && cur !== document.body && depth < 7) {
                    var cs = window.getComputedStyle(cur);
                    if (hasPhotoBackground(cs)) return true;
                    cur = cur.parentElement;
                    depth++;
                  }
                  return false;
                }

                function isInsideChartOrGraphic(el) {
                  return !!(el.closest && el.closest(
                    'canvas, .recharts-wrapper, .echarts, [class*="chart"], [class*="apexcharts"]'
                  ));
                }

                function isProtectedBadgeOrCellBar(el, cs, rect) {
                  if (!el) return true;
                  var tag = (el.tagName || '').toLowerCase();
                  if (tag === 'img' || tag === 'canvas' || tag === 'video' || tag === 'input' || tag === 'textarea' || tag === 'select') {
                    return true;
                  }
                  if (hasPhotoBackground(cs)) return true;

                  var bgRgb = parseRgb(cs.backgroundColor);
                  if (isVividAccentColor(bgRgb)) return true;

                  // Protect gradient buttons/bars (e.g., Bật Sạc AC, Gia hạn, yellow/green/blue cell fills)
                  var bgImg = cs.backgroundImage || '';
                  if (bgImg && bgImg !== 'none' && bgImg.indexOf('gradient') !== -1) {
                    // Only allow replacing dark-navy gradients, never bright colored gradients
                    var stops = bgImg.match(/rgba?\(\s*\d+\s*,\s*\d+\s*,\s*\d+(?:\s*,\s*[\d.]+)?\s*\)/gi);
                    if (stops) {
                      for (var s = 0; s < stops.length; s++) {
                        var sRgb = parseRgb(stops[s]);
                        if (isVividAccentColor(sRgb)) return true;
                      }
                    }
                  }

                  // Protect tiny colored indicators / horizontal progress bar fills
                  if (rect && rect.height > 0 && rect.height <= 14 && rect.width > 0) {
                    return true;
                  }

                  // Protect short badge pills (ON, OFF, Đang xả, Đang sạc, Bật Sạc AC, Gia hạn, TECH, Trực tiếp, cell voltage numbers)
                  var txt = (el.innerText || el.textContent || '').replace(/\s+/g, ' ').trim().toLowerCase();
                  if (txt.length > 0 && txt.length <= 18 && rect && rect.height <= 42) {
                    if (txt === 'on' || txt === 'off' ||
                        txt === 'đang xả' || txt === 'đang sạc' ||
                        txt === 'bật sạc ac' || txt === 'tắt sạc ac' ||
                        txt.indexOf('gia hạn') === 0 ||
                        txt === 'tech' ||
                        txt === 'hi' || txt === 'lo' ||
                        /^\d\.\d{2,3}\s*v?$/.test(txt)) {
                      return true;
                    }
                  }

                  return false;
                }

                function isInsideProtectedBadge(el) {
                  var cur = el;
                  var depth = 0;
                  while (cur && cur !== document.body && depth < 5) {
                    var cs = window.getComputedStyle(cur);
                    var bgRgb = parseRgb(cs.backgroundColor);
                    if (isVividAccentColor(bgRgb)) return true;
                    if (hasPhotoBackground(cs)) return true;
                    var tag = (cur.tagName || '').toLowerCase();
                    if (tag === 'button' && bgRgb && (chroma(bgRgb) >= 35 || luminance(bgRgb) < 35)) {
                      // Keep white text on dark/vivid buttons (like black "Đăng nhập" or blue "Bật Sạc AC")
                      var txt = (cur.innerText || '').trim().toLowerCase();
                      if (txt === 'đăng nhập' || txt.indexOf('bật sạc') !== -1 || txt.indexOf('gia hạn') !== -1) {
                        return true;
                      }
                    }
                    cur = cur.parentElement;
                    depth++;
                  }
                  return false;
                }

                function isCellBarContainerTrack(el, rect) {
                  if (!rect) return false;
                  // Vertical cell bar tracks in BMS 1 / BMS 2 are narrow (~24-54px wide) and tall (~52-125px high)
                  if (rect.width >= 20 && rect.width <= 62 && rect.height >= 48 && rect.height <= 140) {
                    var txt = (el.innerText || '').replace(/\s+/g, ' ').trim();
                    if (/3\.\d{2,3}|2\.\d{2,3}|4\.\d{2,3}/.test(txt)) {
                      return true;
                    }
                  }
                  return false;
                }

                function applyDomThemePass() {
                  if (!window.__vtsolarIotThemeEnabled) return;
                  ensureStyle();

                  var mode = window.__vtsolarIotThemeMode;
                  var isLightSurface = (mode === 'light' || mode === 'ice');
                  var vw = window.innerWidth || 390;
                  var vh = window.innerHeight || 800;

                  // Skip recoloring login screen when the page is mainly the white login form
                  var bodyText = (document.body ? document.body.innerText : '').toLowerCase();
                  var isLoginOnlyView = bodyText.indexOf('tên đăng nhập, email') !== -1 &&
                    bodyText.indexOf('tổng quan') === -1 &&
                    bodyText.indexOf('pin lưu trữ') === -1;
                  if (isLoginOnlyView) {
                    return;
                  }

                  if (document.body) {
                    document.body.setAttribute('data-vtsolar-iot-canvas', '1');
                  }
                  var rootEl = document.getElementById('root') || document.getElementById('app');
                  if (rootEl) {
                    rootEl.setAttribute('data-vtsolar-iot-canvas', '1');
                  }

                  var all = document.querySelectorAll('div, section, article, main, nav, footer, header, aside, button, span, p, h1, h2, h3, h4, h5, label, a, strong, b, small');
                  for (var i = 0; i < all.length; i++) {
                    var el = all[i];
                    if (!el || el.nodeType !== 1) continue;
                    if (el.getAttribute('data-vtsolar-hidden-notice') === '1') continue;
                    if (el.getAttribute('data-vtsolar-hidden-iot-logo') === '1') continue;

                    var tag = (el.tagName || '').toLowerCase();
                    var cs = window.getComputedStyle(el);
                    if (!cs || cs.display === 'none' || cs.visibility === 'hidden') continue;

                    var rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
                    if (!rect || (rect.width === 0 && rect.height === 0)) continue;

                    // 1. Classify dark-navy containers into canvas / nav / track / card / subcard
                    var isBlockContainer = (tag === 'div' || tag === 'section' || tag === 'article' || tag === 'main' || tag === 'nav' || tag === 'footer' || tag === 'aside');
                    if (isBlockContainer && !isProtectedBadgeOrCellBar(el, cs, rect) && !isInsidePhotoBanner(el)) {
                      var bgRgb = parseRgb(cs.backgroundColor);
                      var hasDarkBg = isDarkNavyDashboardBg(bgRgb);
                      var borderColorRgb = parseRgb(cs.borderTopColor || cs.borderColor);
                      var hasBorder = (parseFloat(cs.borderTopWidth || '0') >= 0.5 || parseFloat(cs.borderWidth || '0') >= 0.5) &&
                        borderColorRgb && !isVividAccentColor(borderColorRgb);
                      var radius = parseFloat(cs.borderTopLeftRadius || cs.borderRadius || '0');

                      // Bottom fixed/sticky navigation bar (Tổng quan / Pin / Thống kê / Cài đặt)
                      var isBottomNav = (tag === 'nav' || tag === 'footer' || cs.position === 'fixed' || cs.position === 'sticky') &&
                        rect.width >= vw * 0.85 &&
                        rect.height >= 44 && rect.height <= 96 &&
                        rect.bottom >= vh - 24 &&
                        (el.innerText || '').toLowerCase().indexOf('tổng quan') !== -1;

                      if (isBottomNav) {
                        el.setAttribute('data-vtsolar-iot-nav', '1');
                      } else if (hasDarkBg && rect.width >= vw * 0.94 && rect.height >= vh * 0.65 && radius < 4) {
                        // Full-bleed dark page wrapper -> transparent / canvas
                        el.setAttribute('data-vtsolar-iot-canvas', '1');
                      } else if (hasDarkBg && isCellBarContainerTrack(el, rect)) {
                        // Vertical battery cell track behind the bright yellow/green/blue fill bar
                        el.setAttribute('data-vtsolar-iot-track', '1');
                      } else if ((hasDarkBg || (hasBorder && radius >= 10)) && rect.width >= 76 && rect.height >= 36 && radius >= 8) {
                        var parentCard = el.parentElement && el.parentElement.closest('[data-vtsolar-iot-card="1"]');
                        if (parentCard) {
                          el.setAttribute('data-vtsolar-iot-subcard', '1');
                        } else {
                          el.setAttribute('data-vtsolar-iot-card', '1');
                        }
                      }
                    }

                    // 2. High-contrast text adaptation on light themes (Xám sáng & Xanh băng)
                    if (isLightSurface && !isInsidePhotoBanner(el) && !isInsideProtectedBadge(el)) {
                      var colorRgb = parseRgb(cs.color);
                      if (colorRgb) {
                        var cLum = luminance(colorRgb);
                        var cChroma = chroma(colorRgb);
                        // Bright white or near-white low-saturation text -> primary dark charcoal / deep ocean
                        if (cLum >= 182 && cChroma < 52) {
                          el.setAttribute('data-vtsolar-iot-text-primary', '1');
                        } else if (cLum >= 112 && cLum < 182 && cChroma < 56) {
                          // Muted light-gray / cool-slate sublabels (ĐIỆN ÁP, DÒNG ĐIỆN, SOH, trên 5.1 kWh...)
                          el.setAttribute('data-vtsolar-iot-text-secondary', '1');
                        }
                      }
                    }
                  }

                  // 3. Adapt ONLY pure-white SVG text labels on light themes (never touch colored strokes/fills/arrows/bars!)
                  if (isLightSurface) {
                    var svgTexts = document.querySelectorAll('svg text, svg tspan');
                    for (var t = 0; t < svgTexts.length; t++) {
                      var st = svgTexts[t];
                      if (isInsidePhotoBanner(st)) continue;
                      var stCs = window.getComputedStyle(st);
                      var fillRgb = parseRgb(stCs.fill || st.getAttribute('fill'));
                      if (fillRgb && luminance(fillRgb) >= 188 && chroma(fillRgb) < 48) {
                        st.setAttribute('data-vtsolar-iot-svg-text', '1');
                      }
                    }
                  }
                }

                applyDomThemePass();
                setTimeout(applyDomThemePass, 200);
                setTimeout(applyDomThemePass, 750);

                if (!window.__vtsolarIotThemeObserverInstalled && document.body && typeof MutationObserver !== 'undefined') {
                  window.__vtsolarIotThemeObserverInstalled = true;
                  var timer = null;
                  var obs = new MutationObserver(function() {
                    if (!window.__vtsolarIotThemeEnabled) return;
                    if (timer) clearTimeout(timer);
                    timer = setTimeout(applyDomThemePass, 90);
                  });
                  obs.observe(document.body, { childList: true, subtree: true });
                }
              } catch (e) {}
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private const val LIGHT_CSS = """
html[data-vtsolar-iot-theme="light"],
html[data-vtsolar-iot-theme="light"] body,
html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-canvas="1"] {
  background: #E0E5EC !important;
  background-color: #E0E5EC !important;
  background-image: none !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-card="1"] {
  background: #E0E5EC !important;
  background-color: #E0E5EC !important;
  background-image: none !important;
  box-shadow: 6px 6px 12px #B8BFC9, -6px -6px 12px #FFFFFF !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-subcard="1"] {
  background: #E0E5EC !important;
  background-color: #E0E5EC !important;
  background-image: none !important;
  box-shadow: 4px 4px 9px #B8BFC9, -4px -4px 9px #FFFFFF !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-track="1"] {
  background: #D2DAE6 !important;
  background-color: #D2DAE6 !important;
  box-shadow: inset 2px 2px 5px #B8BFC9, inset -2px -2px 5px #FFFFFF !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-nav="1"] {
  background: #E0E5EC !important;
  background-color: #E0E5EC !important;
  background-image: none !important;
  box-shadow: 0 -4px 14px #B8BFC9 !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-text-primary="1"] {
  color: #1E242B !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-text-secondary="1"] {
  color: #4A5568 !important;
}

html[data-vtsolar-iot-theme="light"] [data-vtsolar-iot-svg-text="1"] {
  fill: #1E242B !important;
}
"""

    private const val ASH_CSS = """
html[data-vtsolar-iot-theme="ash"],
html[data-vtsolar-iot-theme="ash"] body,
html[data-vtsolar-iot-theme="ash"] [data-vtsolar-iot-canvas="1"] {
  background: #32363D !important;
  background-color: #32363D !important;
  background-image: none !important;
  color: #F1F5F9;
}

html[data-vtsolar-iot-theme="ash"] [data-vtsolar-iot-card="1"] {
  background: #32363D !important;
  background-color: #32363D !important;
  background-image: none !important;
  box-shadow: 6px 6px 12px #22252A, -6px -6px 12px #424750 !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="ash"] [data-vtsolar-iot-subcard="1"] {
  background: #32363D !important;
  background-color: #32363D !important;
  background-image: none !important;
  box-shadow: 4px 4px 9px #22252A, -4px -4px 9px #424750 !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="ash"] [data-vtsolar-iot-track="1"] {
  background: #282B31 !important;
  background-color: #282B31 !important;
  box-shadow: inset 2px 2px 5px #1E2025, inset -2px -2px 5px #3D424B !important;
  border: none !important;
}

html[data-vtsolar-iot-theme="ash"] [data-vtsolar-iot-nav="1"] {
  background: #32363D !important;
  background-color: #32363D !important;
  background-image: none !important;
  box-shadow: 0 -4px 14px #22252A !important;
  border: none !important;
}
"""

    private const val ICE_CSS = """
html[data-vtsolar-iot-theme="ice"],
html[data-vtsolar-iot-theme="ice"] body {
  background: linear-gradient(160deg, #F0FAFF 0%, #D2F0FF 45%, #A5DFFF 100%) !important;
  background-attachment: fixed !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-canvas="1"] {
  background: transparent !important;
  background-color: transparent !important;
  background-image: none !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-card="1"] {
  background: rgba(255, 255, 255, 0.75) !important;
  background-image: none !important;
  -webkit-backdrop-filter: blur(12px) !important;
  backdrop-filter: blur(12px) !important;
  border: 1px solid rgba(255, 255, 255, 0.85) !important;
  box-shadow: 0 8px 22px rgba(12, 45, 72, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.92) !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-subcard="1"] {
  background: rgba(255, 255, 255, 0.68) !important;
  background-image: none !important;
  -webkit-backdrop-filter: blur(10px) !important;
  backdrop-filter: blur(10px) !important;
  border: 1px solid rgba(255, 255, 255, 0.82) !important;
  box-shadow: 0 4px 14px rgba(12, 45, 72, 0.06) !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-track="1"] {
  background: rgba(186, 230, 253, 0.58) !important;
  border: 1px solid rgba(255, 255, 255, 0.80) !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-nav="1"] {
  background: rgba(240, 250, 255, 0.86) !important;
  background-image: none !important;
  -webkit-backdrop-filter: blur(14px) !important;
  backdrop-filter: blur(14px) !important;
  border-top: 1px solid rgba(255, 255, 255, 0.90) !important;
  box-shadow: 0 -4px 16px rgba(12, 45, 72, 0.08) !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-text-primary="1"] {
  color: #0C2D48 !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-text-secondary="1"] {
  color: #3B6988 !important;
}

html[data-vtsolar-iot-theme="ice"] [data-vtsolar-iot-svg-text="1"] {
  fill: #0C2D48 !important;
}
"""
}
