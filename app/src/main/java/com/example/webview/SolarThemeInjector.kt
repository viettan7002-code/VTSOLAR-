package com.example.webview

import android.webkit.WebView
import org.json.JSONObject

/**
 * Full-coverage Cement Gray Neumorphism (#2A2D32 / #2E3238) + Energy Orange (#FF6B00)
 * CSS/JS injector for https://manhquansolar.io.vn/.
 *
 * Uses CSS rules + full DOM computed-style inspection (`document.querySelectorAll('*')`) +
 * `MutationObserver` + lightweight `500ms` `setInterval` + SPA history hooks to eliminate
 * every remaining green/emerald/teal gradient, dark-black wrapper, and truncated top stat label.
 */
object SolarThemeInjector {

    private val CEMENT_ORANGE_CSS = """
        /* 1. Force Entire Page & Outer Dark/Black Containers -> Cement Gray #2A2D32 */
        html[data-vtsolar-themed="1"],
        html[data-vtsolar-themed="1"] body,
        html[data-vtsolar-themed="1"] #root,
        html[data-vtsolar-themed="1"] #app,
        html[data-vtsolar-themed="1"] main,
        html[data-vtsolar-themed="1"] [data-vtsolar-bg="1"],
        html[data-vtsolar-themed="1"] [class*="bg-black"],
        html[data-vtsolar-themed="1"] [class*="bg-slate-9"],
        html[data-vtsolar-themed="1"] [class*="bg-gray-9"],
        html[data-vtsolar-themed="1"] [class*="bg-zinc-9"],
        html[data-vtsolar-themed="1"] [class*="bg-neutral-9"],
        html[data-vtsolar-themed="1"] [class*="bg-stone-9"],
        html[data-vtsolar-themed="1"] [class*="bg-blue-950"],
        html[data-vtsolar-themed="1"] [class*="bg-emerald-950"],
        html[data-vtsolar-themed="1"] [class*="bg-teal-950"] {
            background-color: #2A2D32 !important;
            background-image: none !important;
        }

        html[data-vtsolar-themed="1"],
        html[data-vtsolar-themed="1"] body {
            background: #2A2D32 !important;
        }

        /* 2. Hero Header, Solar Cards & Replaced Green/Emerald Blocks -> Neumorphic #2E3238 + 1px #FF6B00 */
        html[data-vtsolar-themed="1"] [data-vtsolar-card="1"],
        html[data-vtsolar-themed="1"] [data-vtsolar-hero="1"],
        html[data-vtsolar-themed="1"] .card,
        html[data-vtsolar-themed="1"] .ant-card,
        html[data-vtsolar-themed="1"] .el-card,
        html[data-vtsolar-themed="1"] .v-card,
        html[data-vtsolar-themed="1"] [class*="from-emerald"],
        html[data-vtsolar-themed="1"] [class*="from-green"],
        html[data-vtsolar-themed="1"] [class*="from-teal"],
        html[data-vtsolar-themed="1"] [class*="bg-emerald"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-themed="1"] [class*="bg-green"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-themed="1"] [class*="bg-teal"]:not(svg):not(path):not(button):not(a):not(span),
        html[data-vtsolar-themed="1"] [class*="bg-slate-8"]:not(button):not(a):not(span),
        html[data-vtsolar-themed="1"] [class*="bg-gray-8"]:not(button):not(a):not(span) {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 16px !important;
            box-shadow: 4px 4px 8px #1a1c20, -4px -4px 8px #3c4048 !important;
        }

        /* Nested sub-cards inside the top hero (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) */
        html[data-vtsolar-themed="1"] [data-vtsolar-top-stat="1"] {
            background: #2A2D32 !important;
            background-color: #2A2D32 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            padding: 8px 6px !important;
            min-width: 0 !important;
            overflow: visible !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-top-stat-grid="1"] {
            gap: 7px !important;
        }

        /* Eliminate "..." ellipsis clipping on THU PV / HÒA LƯỚI / TIỀN TIẾT KIỆM */
        html[data-vtsolar-themed="1"] [data-vtsolar-top-stat="1"] * {
            text-overflow: clip !important;
            overflow: visible !important;
            white-space: normal !important;
            word-break: keep-all !important;
            overflow-wrap: break-word !important;
            line-height: 1.22 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-stat-label="1"] {
            font-size: clamp(9.5px, 2.55vw, 11.5px) !important;
            letter-spacing: 0px !important;
            color: #CBD2DC !important;
            white-space: nowrap !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-stat-value="1"] {
            font-size: clamp(12.5px, 3.4vw, 16px) !important;
            font-weight: 700 !important;
            white-space: nowrap !important;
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
            box-shadow: 0 -4px 12px #1a1c20 !important;
        }

        /* 4. Center Circular "+" Button on Bottom Bar -> Energy Orange on Cement Gray */
        html[data-vtsolar-themed="1"] [data-vtsolar-fab-plus="1"] {
            background: linear-gradient(135deg, #32363D 0%, #26292E 100%) !important;
            background-color: #2E3238 !important;
            border: 1.5px solid #FF6B00 !important;
            box-shadow: 4px 4px 8px #1a1c20, -4px -4px 8px #3c4048, 0 0 12px rgba(255, 107, 0, 0.42) !important;
            color: #FF6B00 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-fab-plus="1"] *,
        html[data-vtsolar-themed="1"] [data-vtsolar-fab-plus="1"] svg {
            color: #FF7A1A !important;
            stroke: #FF7A1A !important;
        }

        /* 5. Action Buttons ("+ Thêm thiết bị", "MQ", Green Buttons) -> Cement Neumorphism + Orange */
        html[data-vtsolar-themed="1"] [data-vtsolar-orange-btn="1"] {
            background: linear-gradient(135deg, rgba(255, 107, 0, 0.22) 0%, #2E3238 100%) !important;
            background-color: #2E3238 !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 7px #1a1c20, -3px -3px 7px #3c4048 !important;
            color: #FFB066 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-orange-btn="1"] svg {
            color: #FF6B00 !important;
            stroke: #FF6B00 !important;
        }

        /* MQ Badge / Circular Avatar Button */
        html[data-vtsolar-themed="1"] [data-vtsolar-mq-badge="1"] {
            background: #2E3238 !important;
            background-image: none !important;
            border: 1.2px solid #FF6B00 !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            color: #FF9E00 !important;
        }

        /* 6. Active Tabs, Selected Icons & Replaced Green Nav Text -> Energy Orange #FF6B00 */
        html[data-vtsolar-themed="1"] [data-vtsolar-active="1"],
        html[data-vtsolar-themed="1"] [aria-selected="true"],
        html[data-vtsolar-themed="1"] [aria-current="page"],
        html[data-vtsolar-themed="1"] [data-state="active"],
        html[data-vtsolar-themed="1"] [role="tab"][aria-selected="true"] {
            background: rgba(255, 107, 0, 0.18) !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 12px !important;
            color: #FF8C24 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-active="1"] *,
        html[data-vtsolar-themed="1"] [data-vtsolar-green-accent="1"],
        html[data-vtsolar-themed="1"] [data-vtsolar-green-accent="1"] * {
            color: #FF6B00 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-active="1"] svg,
        html[data-vtsolar-themed="1"] [data-vtsolar-green-accent="1"] svg {
            color: #FF6B00 !important;
            stroke: #FF6B00 !important;
        }

        /* Active indicator bars/dots that were emerald/green */
        html[data-vtsolar-themed="1"] [data-vtsolar-orange-dot="1"] {
            background: #FF6B00 !important;
            background-color: #FF6B00 !important;
            box-shadow: 0 0 6px rgba(255, 107, 0, 0.7) !important;
        }

        /* 7. Inputs & Selects */
        html[data-vtsolar-themed="1"] input:not([type="checkbox"]):not([type="radio"]):not([type="range"]),
        html[data-vtsolar-themed="1"] select,
        html[data-vtsolar-themed="1"] textarea {
            background-color: #25282D !important;
            border: 1px solid rgba(255, 107, 0, 0.75) !important;
            border-radius: 12px !important;
            box-shadow: inset 2px 2px 5px #18191C, inset -2px -2px 5px #3A3D42 !important;
        }

        /* Preserve Canvas / Chart visuals cleanly */
        html[data-vtsolar-themed="1"] canvas,
        html[data-vtsolar-themed="1"] svg,
        html[data-vtsolar-themed="1"] svg * {
            box-shadow: none !important;
        }

        /* Cement & Orange Scrollbars */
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

                    function parseSingleRgb(str) {
                        if (!str || str === 'transparent' || str === 'rgba(0, 0, 0, 0)') return null;
                        var m = str.match(/rgba?\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)(?:\s*,\s*([\d.]+))?\s*\)/i);
                        if (!m) return null;
                        var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
                        if (a < 0.15) return null;
                        return { r: parseInt(m[1], 10), g: parseInt(m[2], 10), b: parseInt(m[3], 10), a: a };
                    }

                    function isGreenOrTealRgb(rgb) {
                        if (!rgb) return false;
                        // Catches emerald (#10b981, #059669, #047857), teal (#14b8a6, #0d9488),
                        // green (#22c55e, #16a34a, #15803d), and dark forest/teal shades
                        var gDominant = rgb.g >= 65 && (rgb.g - rgb.r) >= 18 && (rgb.g >= rgb.b - 25);
                        var darkEmerald = rgb.g >= 34 && (rgb.g - rgb.r) >= 12 && (rgb.g >= rgb.b - 15) && rgb.r < 95;
                        var tealShade = rgb.g >= 70 && rgb.b >= 70 && (rgb.g - rgb.r) >= 24 && (rgb.b - rgb.r) >= 20;
                        return gDominant || darkEmerald || tealShade;
                    }

                    function hasGreenOrTealGradient(bgImage) {
                        if (!bgImage || bgImage === 'none') return false;
                        var matches = bgImage.match(/rgba?\(\s*\d+\s*,\s*\d+\s*,\s*\d+(?:\s*,\s*[\d.]+)?\s*\)/gi);
                        if (!matches) return false;
                        for (var i = 0; i < matches.length; i++) {
                            var rgb = parseSingleRgb(matches[i]);
                            if (isGreenOrTealRgb(rgb)) return true;
                        }
                        return false;
                    }

                    function isDarkOrBlackBg(rgb) {
                        if (!rgb) return false;
                        var maxC = Math.max(rgb.r, rgb.g, rgb.b);
                        var minC = Math.min(rgb.r, rgb.g, rgb.b);
                        var lum = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                        return lum < 68 && (maxC - minC) < 52;
                    }

                    function isAlreadyCement(rgb) {
                        if (!rgb) return false;
                        var d1 = Math.abs(rgb.r - 42) + Math.abs(rgb.g - 45) + Math.abs(rgb.b - 50);
                        var d2 = Math.abs(rgb.r - 46) + Math.abs(rgb.g - 50) + Math.abs(rgb.b - 56);
                        return d1 <= 12 || d2 <= 12;
                    }

                    function isChartSubtree(el) {
                        return !!(el.closest && el.closest('canvas, .recharts-wrapper, .echarts, [class*="chart-container"], [class*="apexcharts"]'));
                    }

                    function scanDom() {
                        if (!window.__vtsolarThemeEnabled) return;
                        ensureStyleTag();
                        if (!document.body) return;

                        var winW = window.innerWidth || 360;
                        var winH = window.innerHeight || 640;
                        var allNodes = document.querySelectorAll('*');

                        for (var i = 0; i < allNodes.length; i++) {
                            var el = allNodes[i];
                            if (!el || el.nodeType !== 1) continue;
                            var tag = el.tagName;
                            if (tag === 'HTML' || tag === 'HEAD' || tag === 'STYLE' || tag === 'SCRIPT' ||
                                tag === 'META' || tag === 'LINK' || tag === 'TITLE' || tag === 'CANVAS' || tag === 'IMG') {
                                continue;
                            }

                            var style = window.getComputedStyle(el);
                            if (!style || style.display === 'none' || style.visibility === 'hidden') continue;

                            var rect = el.getBoundingClientRect();
                            if (rect.width <= 0 || rect.height <= 0) continue;

                            var bgRgb = parseSingleRgb(style.backgroundColor);
                            var bgImage = style.backgroundImage;
                            var textRgb = parseSingleRgb(style.color);
                            var hasGreenBg = isGreenOrTealRgb(bgRgb) || hasGreenOrTealGradient(bgImage);
                            var txt = (el.textContent || '').trim();
                            var upperTxt = txt.toUpperCase();
                            var position = style.position;

                            // A. Fixed/Sticky Bottom Navigation Bar
                            if ((position === 'fixed' || position === 'sticky') &&
                                rect.bottom >= winH - 30 &&
                                rect.top > winH * 0.72 &&
                                rect.height >= 42 && rect.height <= 112 &&
                                rect.width >= winW * 0.72) {
                                el.setAttribute('data-vtsolar-bottom-nav', '1');
                                continue;
                            }

                            // B. Center Floating "+" Circular Button on Bottom Navigation Bar
                            var isNearBottom = rect.bottom >= winH - 115 && rect.top >= winH * 0.70;
                            var isCircularFab = Math.abs(rect.width - rect.height) <= 10 && rect.width >= 38 && rect.width <= 78;
                            if (isNearBottom && isCircularFab && (hasGreenBg || txt === '+' || el.querySelector('svg'))) {
                                if (rect.left > winW * 0.28 && rect.right < winW * 0.72) {
                                    el.setAttribute('data-vtsolar-fab-plus', '1');
                                    continue;
                                }
                            }

                            // C. "MQ" Header Avatar / Badge Button
                            if (upperTxt === 'MQ' && rect.width <= 72 && rect.height <= 72) {
                                el.setAttribute('data-vtsolar-mq-badge', '1');
                                continue;
                            }

                            // D. Fix Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) & Eliminate "..." Clipping
                            if (upperTxt === 'THU PV' || upperTxt === 'HÒA LƯỚI' || upperTxt === 'TIỀN TIẾT KIỆM' ||
                                upperTxt === 'HOA LUOI' || upperTxt === 'TIEN TIET KIEM') {
                                el.setAttribute('data-vtsolar-stat-label', '1');
                                var statCard = el.parentElement;
                                if (statCard && statCard.getBoundingClientRect().width < winW * 0.45) {
                                    statCard.setAttribute('data-vtsolar-top-stat', '1');
                                    if (statCard.parentElement) {
                                        statCard.parentElement.setAttribute('data-vtsolar-top-stat-grid', '1');
                                    }
                                    // Mark sibling value node inside this stat card
                                    var siblings = statCard.children;
                                    for (var s = 0; s < siblings.length; s++) {
                                        if (siblings[s] !== el && (siblings[s].textContent || '').trim().length > 0) {
                                            siblings[s].setAttribute('data-vtsolar-stat-value', '1');
                                        }
                                    }
                                }
                                continue;
                            }

                            // E. "+ Thêm thiết bị" and Green Action Buttons
                            var isInteractive = tag === 'BUTTON' || tag === 'A' || el.getAttribute('role') === 'button' || style.cursor === 'pointer';
                            if (isInteractive && (
                                upperTxt.indexOf('THÊM THIẾT BỊ') !== -1 ||
                                upperTxt.indexOf('THEM THIET BI') !== -1 ||
                                (hasGreenBg && rect.height <= 68 && rect.width <= winW * 0.85)
                            )) {
                                el.setAttribute('data-vtsolar-orange-btn', '1');
                                continue;
                            }

                            // F. Active Bottom Nav Tabs & Green Selected Icons/Labels -> Energy Orange #FF6B00
                            var inBottomNav = !!(el.closest && el.closest('nav, [data-vtsolar-bottom-nav="1"], [role="tablist"]'));
                            if (inBottomNav) {
                                if (isGreenOrTealRgb(textRgb)) {
                                    el.setAttribute('data-vtsolar-green-accent', '1');
                                }
                                if (hasGreenBg) {
                                    if (rect.width <= 36 && rect.height <= 10) {
                                        el.setAttribute('data-vtsolar-orange-dot', '1');
                                    } else if (rect.width >= 38 && rect.height >= 38 && Math.abs(rect.width - rect.height) <= 10) {
                                        el.setAttribute('data-vtsolar-fab-plus', '1');
                                    } else {
                                        el.setAttribute('data-vtsolar-active', '1');
                                    }
                                }
                                if (tag === 'SVG' || tag === 'PATH') {
                                    var strokeRgb = parseSingleRgb(style.stroke);
                                    var fillRgb = parseSingleRgb(style.fill);
                                    if (isGreenOrTealRgb(strokeRgb) || isGreenOrTealRgb(fillRgb) || isGreenOrTealRgb(textRgb)) {
                                        el.setAttribute('data-vtsolar-green-accent', '1');
                                    }
                                }
                                continue;
                            }

                            // G. Replace Remaining Green/Emerald/Teal Surfaces (Hero Header, Cards, Containers)
                            if (hasGreenBg && !isChartSubtree(el)) {
                                if (rect.width <= 14 && rect.height <= 14) {
                                    // Keep tiny online status LED dots clean or orange-accented
                                    el.setAttribute('data-vtsolar-orange-dot', '1');
                                } else if (rect.height <= 38 && rect.width <= 130) {
                                    // Compact pill/badge -> orange button treatment
                                    el.setAttribute('data-vtsolar-orange-btn', '1');
                                } else {
                                    // Large Header ("Chào mừng trở lại, Quản lý Solar") & Green Cards
                                    el.setAttribute('data-vtsolar-card', '1');
                                }
                                continue;
                            }

                            // H. Convert Green Active Filter/Tab Text Outside Charts to Orange Accent
                            if (isInteractive && isGreenOrTealRgb(textRgb) && !isChartSubtree(el)) {
                                el.setAttribute('data-vtsolar-green-accent', '1');
                            }

                            // I. Outer Dark-Black Page Backgrounds ("Thiết bị của tôi" backdrop) -> #2A2D32
                            if (bgRgb && isDarkOrBlackBg(bgRgb) && !isAlreadyCement(bgRgb) && !isChartSubtree(el)) {
                                var isFullBackdrop = rect.width >= winW * 0.94 && (rect.height >= winH * 0.45 || tag === 'BODY' || tag === 'MAIN');
                                var isScroller = (style.overflowY === 'auto' || style.overflowY === 'scroll') && rect.height >= winH * 0.45;
                                if (isFullBackdrop || isScroller) {
                                    el.setAttribute('data-vtsolar-bg', '1');
                                    continue;
                                }

                                // Inner dark-slate / dark-navy solar cards -> Raised Neumorphic #2E3238 + Orange Border
                                var radius = parseFloat(style.borderTopLeftRadius) || 0;
                                var hasBorder = (parseFloat(style.borderTopWidth) || 0) > 0;
                                if (rect.width >= 90 && rect.height >= 48 && rect.width <= winW * 0.96 &&
                                    (radius >= 6 || hasBorder || style.boxShadow !== 'none')) {
                                    if (!el.hasAttribute('data-vtsolar-top-stat')) {
                                        el.setAttribute('data-vtsolar-card', '1');
                                    }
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

                    // MutationObserver for dynamic SPA updates (Home, Plants, Hòa lưới, Thống kê)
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

                    // Lightweight 500ms interval fallback to catch late-hydrated / animated dynamic DOM nodes
                    if (!window.__vtsolarInterval) {
                        window.__vtsolarInterval = window.setInterval(function() {
                            if (window.__vtsolarThemeEnabled) {
                                scanDom();
                            }
                        }, 500);
                    }

                    // Hook SPA navigation events once
                    if (!window.__vtsolarHistoryHooked) {
                        window.__vtsolarHistoryHooked = true;
                        var origPush = history.pushState;
                        var origReplace = history.replaceState;
                        history.pushState = function() {
                            var res = origPush.apply(this, arguments);
                            scheduleScan();
                            setTimeout(scheduleScan, 180);
                            return res;
                        };
                        history.replaceState = function() {
                            var res = origReplace.apply(this, arguments);
                            scheduleScan();
                            setTimeout(scheduleScan, 180);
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
                    if (window.__vtsolarInterval) {
                        window.clearInterval(window.__vtsolarInterval);
                        window.__vtsolarInterval = null;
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
                    var attrs = [
                        'data-vtsolar-bg',
                        'data-vtsolar-card',
                        'data-vtsolar-hero',
                        'data-vtsolar-top-stat',
                        'data-vtsolar-top-stat-grid',
                        'data-vtsolar-stat-label',
                        'data-vtsolar-stat-value',
                        'data-vtsolar-bottom-nav',
                        'data-vtsolar-fab-plus',
                        'data-vtsolar-orange-btn',
                        'data-vtsolar-mq-badge',
                        'data-vtsolar-active',
                        'data-vtsolar-green-accent',
                        'data-vtsolar-orange-dot'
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

    /**
     * Automatically dismisses the "Mạnh Quân Solar - Đã có trên Google Play" interstitial modal
     * by clicking "Tiếp tục trên trình duyệt", hiding any enclosing Google Play promo overlay
     * with `display: none !important`, and hiding the small circular floating Google Play / "M"
     * button at the bottom-right corner of the page. Runs immediately, via MutationObserver,
     * and on a lightweight 300ms interval.
     */
    fun dismissGooglePlayPromoOverlay(webView: WebView) {
        val script = """
            (function() {
                try {
                    function normalizeText(str) {
                        return (str || '').replace(/\s+/g, ' ').trim().toLowerCase();
                    }

                    function isContinueInBrowserText(txt) {
                        return txt === 'tiếp tục trên trình duyệt' ||
                            txt === 'tiep tuc tren trinh duyet' ||
                            txt.indexOf('tiếp tục trên trình duyệt') !== -1 ||
                            txt.indexOf('tiep tuc tren trinh duyet') !== -1;
                    }

                    function isGooglePlayPromoText(txt) {
                        return txt.indexOf('đã có trên google play') !== -1 ||
                            txt.indexOf('da co tren google play') !== -1 ||
                            txt.indexOf('google play cho android') !== -1 ||
                            txt.indexOf('google play for android') !== -1;
                    }

                    function isProtectedRoot(el) {
                        if (!el || el.nodeType !== 1) return true;
                        var tag = el.tagName;
                        if (tag === 'HTML' || tag === 'BODY' || tag === 'MAIN') return true;
                        var id = (el.id || '').toLowerCase();
                        return id === 'root' || id === 'app' || id === '__next';
                    }

                    function hideElementHard(el) {
                        if (!el || isProtectedRoot(el)) return;
                        el.style.setProperty('display', 'none', 'important');
                        el.style.setProperty('visibility', 'hidden', 'important');
                        el.style.setProperty('opacity', '0', 'important');
                        el.style.setProperty('pointer-events', 'none', 'important');
                        el.setAttribute('data-vtsolar-promo-hidden', '1');
                    }

                    function findModalContainer(node) {
                        var winW = window.innerWidth || 360;
                        var winH = window.innerHeight || 640;
                        var cur = node;
                        var bestModal = null;

                        while (cur && !isProtectedRoot(cur)) {
                            var style = window.getComputedStyle(cur);
                            var rect = cur.getBoundingClientRect();
                            var cls = (typeof cur.className === 'string' ? cur.className : '').toLowerCase();
                            var role = (cur.getAttribute('role') || '').toLowerCase();
                            var ariaModal = cur.getAttribute('aria-modal') === 'true';
                            var pos = style ? style.position : '';
                            var zIdx = style ? (parseInt(style.zIndex, 10) || 0) : 0;

                            var looksLikeOverlay =
                                ariaModal ||
                                role === 'dialog' ||
                                pos === 'fixed' ||
                                (pos === 'absolute' && zIdx >= 10) ||
                                cls.indexOf('modal') !== -1 ||
                                cls.indexOf('overlay') !== -1 ||
                                cls.indexOf('backdrop') !== -1 ||
                                cls.indexOf('popup') !== -1 ||
                                cls.indexOf('dialog') !== -1;

                            if (looksLikeOverlay && rect.width >= winW * 0.65 && rect.height >= winH * 0.25) {
                                bestModal = cur;
                            }
                            cur = cur.parentElement;
                        }
                        return bestModal;
                    }

                    function hideBottomRightPlayBadge() {
                        var winW = window.innerWidth || 360;
                        var winH = window.innerHeight || 640;
                        var candidates = document.querySelectorAll('a, button, div');

                        for (var i = 0; i < candidates.length; i++) {
                            var el = candidates[i];
                            if (!el || isProtectedRoot(el) || el.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            if (el.closest && el.closest('nav, [data-vtsolar-bottom-nav="1"], [role="tablist"]')) continue;

                            var style = window.getComputedStyle(el);
                            if (!style || style.display === 'none' || style.visibility === 'hidden') continue;
                            if (style.position !== 'fixed' && style.position !== 'sticky') continue;

                            var rect = el.getBoundingClientRect();
                            var isCompactSquare = rect.width >= 28 && rect.width <= 84 &&
                                rect.height >= 28 && rect.height <= 84 &&
                                Math.abs(rect.width - rect.height) <= 18;
                            var isBottomRight = rect.right >= winW - 44 &&
                                rect.left >= winW * 0.65 &&
                                rect.bottom >= winH - 190 &&
                                rect.top >= winH * 0.55;

                            if (!isCompactSquare || !isBottomRight) continue;

                            var href = (el.getAttribute('href') || '').toLowerCase();
                            var title = (el.getAttribute('title') || '').toLowerCase();
                            var aria = (el.getAttribute('aria-label') || '').toLowerCase();
                            var cls = (typeof el.className === 'string' ? el.className : '').toLowerCase();
                            var txt = normalizeText(el.textContent);
                            var img = el.querySelector('img');
                            var imgSrc = img ? ((img.getAttribute('src') || '') + ' ' + (img.getAttribute('alt') || '')).toLowerCase() : '';
                            var hasSvgOrImg = !!(img || el.querySelector('svg'));
                            var radius = parseFloat(style.borderTopLeftRadius) || 0;
                            var isCircular = radius >= Math.min(rect.width, rect.height) * 0.35;

                            var isPlayOrAppBadge =
                                href.indexOf('play.google.com') !== -1 ||
                                href.indexOf('apk') !== -1 ||
                                title.indexOf('google play') !== -1 ||
                                title.indexOf('android') !== -1 ||
                                title.indexOf('app') !== -1 ||
                                title.indexOf('tải') !== -1 ||
                                aria.indexOf('google play') !== -1 ||
                                aria.indexOf('android') !== -1 ||
                                aria.indexOf('app') !== -1 ||
                                imgSrc.indexOf('play') !== -1 ||
                                imgSrc.indexOf('google') !== -1 ||
                                imgSrc.indexOf('android') !== -1 ||
                                imgSrc.indexOf('logo') !== -1 ||
                                cls.indexOf('play') !== -1 ||
                                cls.indexOf('download') !== -1 ||
                                cls.indexOf('install') !== -1 ||
                                txt === 'm' ||
                                txt === 'mq' ||
                                (isCircular && hasSvgOrImg && txt.length <= 2);

                            if (isPlayOrAppBadge) {
                                hideElementHard(el);
                            }
                        }
                    }

                    function hideAndDismissPromo() {
                        if (!document.body) return false;
                        var handled = false;

                        // 1. Click "Tiếp tục trên trình duyệt" (case-insensitive)
                        var clickTargets = document.querySelectorAll('button, a, div, span, p');
                        for (var i = 0; i < clickTargets.length; i++) {
                            var el = clickTargets[i];
                            if (!el || isProtectedRoot(el)) continue;
                            var txt = normalizeText(el.textContent);
                            if (txt.length > 0 && txt.length <= 48 && isContinueInBrowserText(txt)) {
                                var hasInnerMatch = false;
                                var children = el.querySelectorAll('button, a, div, span, p');
                                for (var c = 0; c < children.length; c++) {
                                    if (isContinueInBrowserText(normalizeText(children[c].textContent))) {
                                        hasInnerMatch = true;
                                        break;
                                    }
                                }
                                if (!hasInnerMatch && el.getAttribute('data-vtsolar-promo-clicked') !== '1') {
                                    el.setAttribute('data-vtsolar-promo-clicked', '1');
                                    try {
                                        el.click();
                                    } catch (e1) {}
                                    try {
                                        el.dispatchEvent(new MouseEvent('click', {
                                            bubbles: true,
                                            cancelable: true,
                                            view: window
                                        }));
                                    } catch (e2) {}
                                    handled = true;
                                }
                            }
                        }

                        // 2. Immediately hide any modal/overlay containing "Đã có trên Google Play"
                        var allNodes = document.querySelectorAll('div, section, aside, article, dialog, p, span, h1, h2, h3, h4');
                        for (var j = 0; j < allNodes.length; j++) {
                            var node = allNodes[j];
                            if (!node || isProtectedRoot(node)) continue;
                            var nodeText = normalizeText(node.textContent);
                            if (nodeText.length > 0 && nodeText.length <= 320 && isGooglePlayPromoText(nodeText)) {
                                var modal = findModalContainer(node);
                                var targetToHide = modal || (!isProtectedRoot(node.parentElement) ? node.parentElement : node);
                                if (targetToHide && !isProtectedRoot(targetToHide)) {
                                    hideElementHard(targetToHide);
                                    handled = true;
                                }
                            }
                        }

                        // 3. Hide the small floating Google Play / "M" badge at the bottom-right corner
                        hideBottomRightPlayBadge();

                        if (handled) {
                            if (document.body.style.overflow === 'hidden') {
                                document.body.style.overflow = '';
                            }
                            if (document.documentElement.style.overflow === 'hidden') {
                                document.documentElement.style.overflow = '';
                            }
                        }
                        return handled;
                    }

                    // Run immediately on injection
                    hideAndDismissPromo();

                    // Watch dynamically injected modals & badges via MutationObserver
                    if (!window.__vtsolarPromoObserver) {
                        window.__vtsolarPromoObserver = new MutationObserver(function() {
                            hideAndDismissPromo();
                        });
                        window.__vtsolarPromoObserver.observe(document.documentElement, {
                            childList: true,
                            subtree: true
                        });
                    }

                    // Continuous lightweight 300ms scanner
                    if (!window.__vtsolarPromoInterval) {
                        window.__vtsolarPromoInterval = window.setInterval(function() {
                            hideAndDismissPromo();
                        }, 300);
                    }
                } catch (e) {}
            })();
        """.trimIndent()

        webView.evaluateJavascript(script, null)
    }
}
