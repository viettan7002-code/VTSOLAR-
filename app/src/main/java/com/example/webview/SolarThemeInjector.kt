package com.example.webview

import android.webkit.WebView
import org.json.JSONObject

/**
 * Injects and live-maintains Cement Gray Neumorphism (#2A2D32 / #2E3238) + Energy Orange (#FF6B00)
 * styling into https://manhquansolar.io.vn/ across SPA route/tab transitions (Home, Plants,
 * Hòa lưới, Thống kê) using both targeted CSS and a MutationObserver + History hook.
 * Can be toggled ON/OFF cleanly at runtime without reloading the page.
 */
object SolarThemeInjector {

    private val CEMENT_ORANGE_CSS = """
        /* 1. Root & Main Page Canvas -> Cement Gray #2A2D32 */
        html[data-vtsolar-themed="1"],
        html[data-vtsolar-themed="1"] body,
        html[data-vtsolar-themed="1"] #root,
        html[data-vtsolar-themed="1"] #app,
        html[data-vtsolar-themed="1"] main,
        html[data-vtsolar-themed="1"] [data-vtsolar-bg="1"],
        html[data-vtsolar-themed="1"] [class*="bg-slate-9"],
        html[data-vtsolar-themed="1"] [class*="bg-gray-9"],
        html[data-vtsolar-themed="1"] [class*="bg-zinc-9"],
        html[data-vtsolar-themed="1"] [class*="bg-neutral-9"],
        html[data-vtsolar-themed="1"] [class*="bg-blue-950"],
        html[data-vtsolar-themed="1"] [class*="bg-indigo-950"],
        html[data-vtsolar-themed="1"] [class*="bg-[#0"],
        html[data-vtsolar-themed="1"] [class*="bg-[#1"] {
            background-color: #2A2D32 !important;
        }

        html[data-vtsolar-themed="1"],
        html[data-vtsolar-themed="1"] body {
            background: #2A2D32 !important;
        }

        /* 2. Solar Metric Cards & Containers -> Raised Neumorphism #2E3238 + 1px #FF6B00 */
        html[data-vtsolar-themed="1"] [data-vtsolar-card="1"],
        html[data-vtsolar-themed="1"] .card,
        html[data-vtsolar-themed="1"] .ant-card,
        html[data-vtsolar-themed="1"] .el-card,
        html[data-vtsolar-themed="1"] .v-card,
        html[data-vtsolar-themed="1"] [class*="card"]:not(svg):not(path):not(img):not(canvas):not(button):not(a):not(span),
        html[data-vtsolar-themed="1"] [class*="panel"]:not(svg):not(path):not(img):not(canvas):not(button):not(span),
        html[data-vtsolar-themed="1"] [class*="widget"]:not(svg):not(path):not(img):not(canvas),
        html[data-vtsolar-themed="1"] [class*="bg-slate-8"]:not(button):not(a):not(span),
        html[data-vtsolar-themed="1"] [class*="bg-gray-8"]:not(button):not(a):not(span) {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 16px !important;
            box-shadow: 4px 4px 8px #1a1c20, -4px -4px 8px #3c4048 !important;
        }

        /* Avoid harsh double borders on tiny inner badges/pills inside styled cards */
        html[data-vtsolar-themed="1"] [data-vtsolar-card="1"] [data-vtsolar-card="1"] {
            border-color: rgba(255, 107, 0, 0.55) !important;
            box-shadow: 2px 2px 5px #1a1c20, -2px -2px 5px #3c4048 !important;
        }

        /* 3. Bottom Navigation Bar -> Cement Gray + Energy Orange Border */
        html[data-vtsolar-themed="1"] [data-vtsolar-bottom-nav="1"],
        html[data-vtsolar-themed="1"] nav[class*="bottom"],
        html[data-vtsolar-themed="1"] [class*="bottom-nav"],
        html[data-vtsolar-themed="1"] [class*="bottomNav"],
        html[data-vtsolar-themed="1"] [class*="tabbar"],
        html[data-vtsolar-themed="1"] [class*="tab-bar"] {
            background: #2A2D32 !important;
            background-color: #2A2D32 !important;
            background-image: none !important;
            border-top: 1px solid #FF6B00 !important;
            border-left: 1px solid rgba(255, 107, 0, 0.65) !important;
            border-right: 1px solid rgba(255, 107, 0, 0.65) !important;
            box-shadow: 0 -4px 12px #1a1c20 !important;
        }

        /* 4. Header / Top Bar Alignment */
        html[data-vtsolar-themed="1"] header,
        html[data-vtsolar-themed="1"] [data-vtsolar-header="1"] {
            background: #2A2D32 !important;
            background-color: #2A2D32 !important;
            border-bottom: 1px solid rgba(255, 107, 0, 0.55) !important;
        }

        /* 5. Active Tabs, Filter Chips & Selected Nav Buttons -> Energy Orange #FF6B00 */
        html[data-vtsolar-themed="1"] [data-vtsolar-active="1"],
        html[data-vtsolar-themed="1"] [aria-selected="true"],
        html[data-vtsolar-themed="1"] [aria-current="page"],
        html[data-vtsolar-themed="1"] [data-state="active"],
        html[data-vtsolar-themed="1"] button.active,
        html[data-vtsolar-themed="1"] a.active,
        html[data-vtsolar-themed="1"] [role="tab"][aria-selected="true"] {
            background: rgba(255, 107, 0, 0.22) !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 12px !important;
            box-shadow: 0 0 8px rgba(255, 107, 0, 0.28) !important;
        }

        /* 6. Inputs, Selects & Modals -> Cohesive Cement Neumorphism */
        html[data-vtsolar-themed="1"] input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
        html[data-vtsolar-themed="1"] select,
        html[data-vtsolar-themed="1"] textarea {
            background-color: #25282D !important;
            border: 1px solid rgba(255, 107, 0, 0.7) !important;
            border-radius: 12px !important;
            box-shadow: inset 2px 2px 5px #18191C, inset -2px -2px 5px #3A3D42 !important;
        }

        /* 7. Preserve Chart & Energy Flow Colors Untouched */
        html[data-vtsolar-themed="1"] canvas,
        html[data-vtsolar-themed="1"] svg,
        html[data-vtsolar-themed="1"] svg * {
            box-shadow: none !important;
        }

        /* Clean Cement Scrollbars */
        html[data-vtsolar-themed="1"] ::-webkit-scrollbar {
            width: 5px;
            height: 5px;
        }
        html[data-vtsolar-themed="1"] ::-webkit-scrollbar-track {
            background: #25272B;
        }
        html[data-vtsolar-themed="1"] ::-webkit-scrollbar-thumb {
            background: #FF6B00;
            border-radius: 4px;
        }
    """.trimIndent()

    fun applyTheme(webView: WebView) {
        val quotedCss = JSONObject.quote(CEMENT_ORANGE_CSS)
        val script = """
            (function() {
                try {
                    window.__vtsolarThemeEnabled = true;
                    var STYLE_ID = 'vtsolar-neumorphic-theme';
                    var CSS_TEXT = $quotedCss;

                    function ensureStyleTag() {
                        var head = document.head || document.documentElement;
                        if (!head) return;
                        var styleEl = document.getElementById(STYLE_ID);
                        if (!styleEl) {
                            styleEl = document.createElement('style');
                            styleEl.id = STYLE_ID;
                            styleEl.type = 'text/css';
                            head.appendChild(styleEl);
                        }
                        if (styleEl.textContent !== CSS_TEXT) {
                            styleEl.textContent = CSS_TEXT;
                        }
                        document.documentElement.setAttribute('data-vtsolar-themed', '1');
                    }

                    function parseRgb(bg) {
                        if (!bg || bg === 'transparent' || bg === 'rgba(0, 0, 0, 0)') return null;
                        var m = bg.match(/rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*([\d.]+))?\s*\)/i);
                        if (!m) return null;
                        var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
                        if (a < 0.25) return null;
                        return { r: parseInt(m[1], 10), g: parseInt(m[2], 10), b: parseInt(m[3], 10), a: a };
                    }

                    function isDarkNavyOrSlate(rgb) {
                        if (!rgb) return false;
                        var maxC = Math.max(rgb.r, rgb.g, rgb.b);
                        var minC = Math.min(rgb.r, rgb.g, rgb.b);
                        var lum = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                        // Dark surfaces (navy, blue-black, dark slate/charcoal), excluding vivid saturated badges
                        return lum < 74 && (maxC - minC) < 62;
                    }

                    function isVeryDarkPageBg(rgb) {
                        if (!rgb) return false;
                        var lum = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                        return lum < 38;
                    }

                    function isVibrantAccentBg(rgb) {
                        if (!rgb) return false;
                        var maxC = Math.max(rgb.r, rgb.g, rgb.b);
                        var minC = Math.min(rgb.r, rgb.g, rgb.b);
                        // Bright blue/teal/indigo active filter/tab buttons
                        return (maxC - minC) >= 55 && (rgb.b >= 115 || (rgb.r >= 200 && rgb.g >= 80));
                    }

                    function scanDom() {
                        if (!window.__vtsolarThemeEnabled) return;
                        ensureStyleTag();
                        if (!document.body) return;

                        var winW = window.innerWidth || 360;
                        var winH = window.innerHeight || 640;
                        var candidates = document.body.querySelectorAll('div, section, article, aside, nav, header, footer, button, a, li');

                        for (var i = 0; i < candidates.length; i++) {
                            var el = candidates[i];
                            if (!el || el.nodeType !== 1) continue;
                            var tag = el.tagName;
                            if (tag === 'SVG' || tag === 'CANVAS' || tag === 'IMG') continue;

                            var style = window.getComputedStyle(el);
                            if (!style || style.display === 'none' || style.visibility === 'hidden') continue;

                            var rect = el.getBoundingClientRect();
                            if (rect.width < 24 || rect.height < 20) continue;

                            var bgRgb = parseRgb(style.backgroundColor);
                            var position = style.position;

                            // Detect fixed bottom navigation bar
                            if ((position === 'fixed' || position === 'sticky') &&
                                rect.bottom >= winH - 28 &&
                                rect.top > winH * 0.72 &&
                                rect.height >= 42 && rect.height <= 108 &&
                                rect.width >= winW * 0.75) {
                                el.setAttribute('data-vtsolar-bottom-nav', '1');
                                continue;
                            }

                            // Detect fixed/sticky top header
                            if ((position === 'fixed' || position === 'sticky') &&
                                rect.top <= 12 &&
                                rect.height >= 40 && rect.height <= 88 &&
                                rect.width >= winW * 0.85 &&
                                isDarkNavyOrSlate(bgRgb)) {
                                el.setAttribute('data-vtsolar-header', '1');
                                continue;
                            }

                            // Detect active tabs / filter chips / selected buttons
                            if (tag === 'BUTTON' || tag === 'A' || el.getAttribute('role') === 'tab') {
                                var cls = (typeof el.className === 'string' ? el.className : '').toLowerCase();
                                var isActiveAttr = el.getAttribute('aria-selected') === 'true' ||
                                    el.getAttribute('aria-current') === 'page' ||
                                    el.getAttribute('data-state') === 'active';
                                var isActiveClass = cls.indexOf('active') !== -1 || cls.indexOf('selected') !== -1;
                                var inNavOrTabs = !!el.closest('nav, [role="tablist"], [data-vtsolar-bottom-nav="1"]');

                                if (isActiveAttr || isActiveClass || (inNavOrTabs && isVibrantAccentBg(bgRgb))) {
                                    el.setAttribute('data-vtsolar-active', '1');
                                } else {
                                    el.removeAttribute('data-vtsolar-active');
                                }
                                continue;
                            }

                            // Skip full-viewport page wrappers -> paint as #2A2D32 background
                            if (rect.width >= winW * 0.96 && rect.height >= winH * 0.75) {
                                if (isVeryDarkPageBg(bgRgb) || isDarkNavyOrSlate(bgRgb)) {
                                    el.setAttribute('data-vtsolar-bg', '1');
                                }
                                continue;
                            }

                            // Detect solar metric cards & panels (PV, Battery, Grid, Energy Flow, Stats)
                            var radius = parseFloat(style.borderTopLeftRadius) || 0;
                            var hasBorder = (parseFloat(style.borderTopWidth) || 0) > 0;
                            var isCardSize = rect.width >= 96 && rect.height >= 54 && rect.width <= winW * 0.97;
                            if (isCardSize && (isDarkNavyOrSlate(bgRgb)) && (radius >= 6 || hasBorder || style.boxShadow !== 'none')) {
                                // Skip if this element is just a full-width scroll viewport container
                                var isScroller = (style.overflowY === 'auto' || style.overflowY === 'scroll') && rect.height > winH * 0.65;
                                if (!isScroller) {
                                    el.setAttribute('data-vtsolar-card', '1');
                                } else {
                                    el.setAttribute('data-vtsolar-bg', '1');
                                }
                            }
                        }
                    }

                    function scheduleScan() {
                        if (!window.__vtsolarThemeEnabled) return;
                        if (window.__vtsolarScanRaf) return;
                        window.__vtsolarScanRaf = window.requestAnimationFrame(function() {
                            window.__vtsolarScanRaf = null;
                            scanDom();
                        });
                    }

                    ensureStyleTag();
                    scanDom();
                    setTimeout(scanDom, 350);
                    setTimeout(scanDom, 1100);

                    // Attach MutationObserver to catch SPA tab switches (Home, Plants, Hòa lưới, Thống kê)
                    if (!window.__vtsolarObserver) {
                        window.__vtsolarObserver = new MutationObserver(function() {
                            scheduleScan();
                        });
                        window.__vtsolarObserver.observe(document.documentElement, {
                            childList: true,
                            subtree: true,
                            attributes: true,
                            attributeFilter: ['class', 'style', 'aria-selected', 'aria-current', 'data-state']
                        });
                    }

                    // Hook SPA navigation events once
                    if (!window.__vtsolarHistoryHooked) {
                        window.__vtsolarHistoryHooked = true;
                        var origPush = history.pushState;
                        var origReplace = history.replaceState;
                        history.pushState = function() {
                            var res = origPush.apply(this, arguments);
                            scheduleScan();
                            setTimeout(scheduleScan, 250);
                            return res;
                        };
                        history.replaceState = function() {
                            var res = origReplace.apply(this, arguments);
                            scheduleScan();
                            setTimeout(scheduleScan, 250);
                            return res;
                        };
                        window.addEventListener('popstate', scheduleScan);
                        window.addEventListener('hashchange', scheduleScan);
                    }
                } catch (e) {}
            })();
        """.trimIndent()

        webView.evaluateJavascript(script, null)
    }

    fun removeTheme(webView: WebView) {
        val script = """
            (function() {
                try {
                    window.__vtsolarThemeEnabled = false;
                    if (window.__vtsolarScanRaf) {
                        window.cancelAnimationFrame(window.__vtsolarScanRaf);
                        window.__vtsolarScanRaf = null;
                    }
                    if (window.__vtsolarObserver) {
                        window.__vtsolarObserver.disconnect();
                        window.__vtsolarObserver = null;
                    }
                    var styleEl = document.getElementById('vtsolar-neumorphic-theme');
                    if (styleEl && styleEl.parentNode) {
                        styleEl.parentNode.removeChild(styleEl);
                    }
                    document.documentElement.removeAttribute('data-vtsolar-themed');
                    var attrs = ['data-vtsolar-bg', 'data-vtsolar-card', 'data-vtsolar-bottom-nav', 'data-vtsolar-header', 'data-vtsolar-active'];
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
}
