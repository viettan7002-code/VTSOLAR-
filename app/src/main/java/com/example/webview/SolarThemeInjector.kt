package com.example.webview

import android.webkit.WebView
import org.json.JSONObject

/**
 * Full-coverage Cement Gray Neumorphism (#2A2D32 / #2E3238) + Energy Orange (#FF6B00)
 * CSS/JS injector for https://manhquansolar.io.vn/ (v1.6).
 *
 * Uses CSS rules + computed-style DOM inspection + semantic metric-card matching +
 * MutationObserver + lightweight 500ms interval + SPA history hooks to ensure:
 * - Zero overflow on top summary cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM)
 * - Clean Volt/Amp spacing (40.1V  1.6A) on ĐẦU VÀO PV & PIN LƯU TRỮ
 * - Ultra-slim 2px semi-transparent orange scrollbars
 * - Consistent #2E3238 + 1px #FF6B00 borders on all detail sub-cards (Bù lưới, Tiêu thụ,
 *   Hòa lưới, Solar, Lấy lưới) and zero square frame around the bottom circular "+" button.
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

        /* 2. Hero Header, Solar Cards, Web Dialogs & Detail Sub-Cards -> #2E3238 + 1px #FF6B00 */
        html[data-vtsolar-themed="1"] [data-vtsolar-card="1"],
        html[data-vtsolar-themed="1"] [data-vtsolar-hero="1"],
        html[data-vtsolar-themed="1"] [role="dialog"]:not([data-vtsolar-promo-hidden="1"]),
        html[data-vtsolar-themed="1"] [aria-modal="true"]:not([data-vtsolar-promo-hidden="1"]),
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

        /* Inverter Detail Sub-Cards (Bù lưới, Tiêu thụ, Hòa lưới, Solar, Lấy lưới) */
        html[data-vtsolar-themed="1"] [data-vtsolar-subcard="1"] {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            box-sizing: border-box !important;
            overflow: hidden !important;
        }

        /* 3. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Zero Overflow Inside Border */
        html[data-vtsolar-themed="1"] [data-vtsolar-top-stat="1"] {
            background: #2E3238 !important;
            background-color: #2E3238 !important;
            background-image: none !important;
            border: 1px solid #FF6B00 !important;
            border-radius: 14px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            padding: 8px 6px !important;
            min-width: 0 !important;
            max-width: 100% !important;
            overflow: hidden !important;
            box-sizing: border-box !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-top-stat-grid="1"] {
            gap: 6px !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-top-stat="1"] * {
            min-width: 0 !important;
            max-width: 100% !important;
            box-sizing: border-box !important;
            line-height: 1.24 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-stat-label="1"] {
            font-size: 10px !important;
            letter-spacing: -0.2px !important;
            color: #CBD2DC !important;
            white-space: nowrap !important;
            overflow: hidden !important;
            text-overflow: ellipsis !important;
            display: block !important;
            max-width: 100% !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-stat-value="1"] {
            font-size: clamp(11.5px, 3.1vw, 15px) !important;
            font-weight: 700 !important;
            white-space: nowrap !important;
            overflow: hidden !important;
            text-overflow: ellipsis !important;
            max-width: 100% !important;
        }

        /* 4. Volt / Amp Spacing (ĐẦU VÀO PV & PIN LƯU TRỮ: 40.1V  1.6A) */
        html[data-vtsolar-themed="1"] [data-vtsolar-va-row="1"] {
            display: inline-flex !important;
            flex-wrap: wrap !important;
            align-items: baseline !important;
            gap: 10px !important;
            column-gap: 10px !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-va-volt="1"] {
            margin-right: 8px !important;
        }

        /* 5. Bottom Navigation Bar -> Cement Gray + Energy Orange Top Border */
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

        /* Remove any redundant square wrapper around center circular "+" button */
        html[data-vtsolar-themed="1"] [data-vtsolar-fab-wrapper="1"] {
            background: transparent !important;
            background-color: transparent !important;
            background-image: none !important;
            border: none !important;
            box-shadow: none !important;
            outline: none !important;
        }

        /* 6. Center Circular "+" Button on Bottom Bar -> Crisp Circular Orange Ring Only */
        html[data-vtsolar-themed="1"] [data-vtsolar-fab-plus="1"] {
            background: linear-gradient(135deg, #32363D 0%, #26292E 100%) !important;
            background-color: #2E3238 !important;
            border: 1.5px solid #FF6B00 !important;
            border-radius: 9999px !important;
            box-shadow: 4px 4px 8px #1a1c20, -4px -4px 8px #3c4048, 0 0 12px rgba(255, 107, 0, 0.42) !important;
            color: #FF6B00 !important;
        }

        html[data-vtsolar-themed="1"] [data-vtsolar-fab-plus="1"] * {
            background: transparent !important;
            border: none !important;
            box-shadow: none !important;
            color: #FF7A1A !important;
            stroke: #FF7A1A !important;
        }

        /* 7. Action Buttons ("+ Thêm thiết bị", Green Buttons) -> Cement Neumorphism + Orange */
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
            border-radius: 9999px !important;
            box-shadow: 3px 3px 6px #1a1c20, -3px -3px 6px #3c4048 !important;
            color: #FF9E00 !important;
        }

        /* 8. Active Tabs, Selected Icons & Replaced Green Nav Text -> Energy Orange #FF6B00 */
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

        /* 9. Inputs & Selects */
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

        /* 10. Ultra-Slim Semi-Transparent Orange Scrollbars (Horizontal Tabs & Right Edge) */
        html[data-vtsolar-themed="1"] ::-webkit-scrollbar,
        html[data-vtsolar-themed="1"] *::-webkit-scrollbar {
            width: 2px !important;
            height: 2px !important;
        }
        html[data-vtsolar-themed="1"] ::-webkit-scrollbar-track,
        html[data-vtsolar-themed="1"] *::-webkit-scrollbar-track {
            background: transparent !important;
        }
        html[data-vtsolar-themed="1"] ::-webkit-scrollbar-thumb,
        html[data-vtsolar-themed="1"] *::-webkit-scrollbar-thumb {
            background: rgba(255, 107, 0, 0.5) !important;
            border-radius: 2px !important;
        }
        html[data-vtsolar-themed="1"] * {
            scrollbar-width: thin;
            scrollbar-color: rgba(255, 107, 0, 0.5) transparent;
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
                        if (a < 0.08) return null;
                        return { r: parseInt(m[1], 10), g: parseInt(m[2], 10), b: parseInt(m[3], 10), a: a };
                    }

                    function isGreenOrTealRgb(rgb) {
                        if (!rgb) return false;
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

                    function isTintedTileBg(rgb) {
                        if (!rgb) return false;
                        var lum = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                        return (rgb.a >= 0.08 && rgb.a <= 0.65) || (lum < 95 && rgb.a >= 0.5);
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

                    function isMetricSubcardLabel(upperTxt) {
                        var keywords = [
                            'SẢN LƯỢNG HÔM NAY', 'SAN LUONG HOM NAY',
                            'TIỀN TIẾT KIỆM', 'TIEN TIET KIEM',
                            'BÙ LƯỚI', 'BU LUOI',
                            'TIÊU THỤ', 'TIEU THU',
                            'HÒA LƯỚI', 'HOA LUOI',
                            'SOLAR',
                            'LẤY LƯỚI', 'LAY LUOI',
                            'ĐIỆN LƯỚI', 'DIEN LUOI',
                            'PHÁT LƯỚI', 'PHAT LUOI',
                            'ĐẦU VÀO PV', 'DAU VAO PV',
                            'PIN LƯU TRỮ', 'PIN LUU TRU'
                        ];
                        for (var k = 0; k < keywords.length; k++) {
                            if (upperTxt === keywords[k] || upperTxt.indexOf(keywords[k]) !== -1) {
                                return true;
                            }
                        }
                        return false;
                    }

                    function findEnclosingTile(labelEl, winW, maxWidthRatio) {
                        var selfRect = labelEl.getBoundingClientRect();
                        var selfStyle = window.getComputedStyle(labelEl);
                        if (selfRect.width >= 76 && selfRect.width <= winW * maxWidthRatio &&
                            selfRect.height >= 34 && selfRect.height <= 190 &&
                            !labelEl.hasAttribute('data-vtsolar-card')) {
                            var selfRadius = parseFloat(selfStyle.borderTopLeftRadius) || 0;
                            var selfHasBg = !!parseSingleRgb(selfStyle.backgroundColor) ||
                                (selfStyle.backgroundImage && selfStyle.backgroundImage !== 'none');
                            var selfHasBorder = (parseFloat(selfStyle.borderTopWidth) || 0) > 0;
                            if ((selfRadius >= 6 || selfHasBg || selfHasBorder) && labelEl.children.length >= 1) {
                                return labelEl;
                            }
                        }

                        var cur = labelEl.parentElement;
                        var best = null;
                        for (var depth = 0; depth < 4 && cur; depth++) {
                            if (cur.tagName === 'BODY' || cur.tagName === 'MAIN' || cur.tagName === 'HTML') break;
                            if (cur.hasAttribute('data-vtsolar-card')) break;
                            var r = cur.getBoundingClientRect();
                            var st = window.getComputedStyle(cur);
                            if (r.width >= 64 && r.width <= winW * maxWidthRatio && r.height >= 34 && r.height <= 210) {
                                var radius = parseFloat(st.borderTopLeftRadius) || 0;
                                var hasBg = !!parseSingleRgb(st.backgroundColor) || (st.backgroundImage && st.backgroundImage !== 'none');
                                var hasBorder = (parseFloat(st.borderTopWidth) || 0) > 0;
                                var parentStyle = cur.parentElement ? window.getComputedStyle(cur.parentElement) : null;
                                var inGridOrFlexRow = parentStyle && (
                                    parentStyle.display === 'grid' ||
                                    (parentStyle.display === 'flex' && parentStyle.flexDirection.indexOf('row') === 0)
                                );
                                if (radius >= 6 || hasBg || hasBorder || inGridOrFlexRow) {
                                    best = cur;
                                    if (inGridOrFlexRow) break;
                                } else if (!best) {
                                    best = cur;
                                }
                            } else if (r.width > winW * maxWidthRatio || r.height > 210) {
                                break;
                            }
                            cur = cur.parentElement;
                        }
                        return best;
                    }

                    function propagateSubcardToSiblings(cardEl, winW) {
                        var parent = cardEl && cardEl.parentElement;
                        if (!parent) return;
                        var pStyle = window.getComputedStyle(parent);
                        if (!pStyle) return;
                        var isGridOrRow = pStyle.display === 'grid' ||
                            (pStyle.display === 'flex' && pStyle.flexDirection.indexOf('row') === 0);
                        if (!isGridOrRow) return;

                        var children = parent.children;
                        if (!children || children.length < 2 || children.length > 6) return;
                        for (var i = 0; i < children.length; i++) {
                            var sib = children[i];
                            if (!sib || sib === cardEl) continue;
                            if (sib.tagName === 'BUTTON' || sib.tagName === 'NAV' || isChartSubtree(sib)) continue;
                            if (sib.hasAttribute('data-vtsolar-top-stat') || sib.hasAttribute('data-vtsolar-card') ||
                                sib.hasAttribute('data-vtsolar-fab-plus') || sib.hasAttribute('data-vtsolar-fab-wrapper')) continue;
                            var r = sib.getBoundingClientRect();
                            if (r.width >= 68 && r.width <= winW * 0.62 && r.height >= 34 && r.height <= 200) {
                                sib.setAttribute('data-vtsolar-subcard', '1');
                            }
                        }
                    }

                    function fixVoltAmpSpacing(container) {
                        if (!container) return;
                        // 1. Separate sibling inline Volt & Amp elements via flex gap + right margin
                        var elems = container.querySelectorAll('span, div, p, strong, b, small');
                        for (var i = 0; i < elems.length; i++) {
                            var node = elems[i];
                            if (!node || node.children.length > 0) continue;
                            var t = (node.textContent || '').trim();
                            if (/^-?\d+(?:[.,]\d+)?\s*V$/i.test(t)) {
                                node.setAttribute('data-vtsolar-va-volt', '1');
                                if (node.parentElement) {
                                    node.parentElement.setAttribute('data-vtsolar-va-row', '1');
                                }
                            }
                        }

                        // 2. Separate concatenated text nodes such as "40.1V1.6A" -> "40.1V  1.6A"
                        var walker = document.createTreeWalker(container, NodeFilter.SHOW_TEXT, null, false);
                        var textNode;
                        while ((textNode = walker.nextNode())) {
                            var val = textNode.nodeValue;
                            if (!val) continue;
                            if (/\d+(?:[.,]\d+)?\s*[Vv]\s*-?\d+(?:[.,]\d+)?\s*[Aa]/.test(val)) {
                                var spaced = val.replace(/(\d+(?:[.,]\d+)?\s*[Vv])\s*(-?\d+(?:[.,]\d+)?\s*[Aa])/g, '$1\u00A0\u00A0$2');
                                if (spaced !== val) {
                                    textNode.nodeValue = spaced;
                                }
                            }
                        }
                    }

                    function markBottomFabAndCleanWrappers(fabEl) {
                        fabEl.setAttribute('data-vtsolar-fab-plus', '1');
                        fabEl.removeAttribute('data-vtsolar-card');
                        fabEl.removeAttribute('data-vtsolar-subcard');
                        fabEl.removeAttribute('data-vtsolar-active');
                        fabEl.removeAttribute('data-vtsolar-orange-btn');

                        var p = fabEl.parentElement;
                        for (var depth = 0; depth < 3 && p; depth++) {
                            if (p.hasAttribute('data-vtsolar-bottom-nav') || p.tagName === 'NAV' || p.tagName === 'BODY') {
                                break;
                            }
                            var pr = p.getBoundingClientRect();
                            if (pr.width <= 120 && pr.height <= 120) {
                                p.removeAttribute('data-vtsolar-card');
                                p.removeAttribute('data-vtsolar-subcard');
                                p.removeAttribute('data-vtsolar-active');
                                p.removeAttribute('data-vtsolar-orange-btn');
                                p.setAttribute('data-vtsolar-fab-wrapper', '1');
                            }
                            p = p.parentElement;
                        }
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

                            // B. Center Floating "+" Circular Button on Bottom Navigation Bar (strip outer square wrapper)
                            var isNearBottom = rect.bottom >= winH - 115 && rect.top >= winH * 0.70;
                            var isCircularFab = Math.abs(rect.width - rect.height) <= 10 && rect.width >= 38 && rect.width <= 78;
                            if (isNearBottom && isCircularFab && (hasGreenBg || txt === '+' || el.querySelector('svg'))) {
                                if (rect.left > winW * 0.28 && rect.right < winW * 0.72) {
                                    markBottomFabAndCleanWrappers(el);
                                    continue;
                                }
                            }

                            // C. "MQ" Header Avatar / Badge Button
                            if (upperTxt === 'MQ' && rect.width <= 72 && rect.height <= 72) {
                                el.setAttribute('data-vtsolar-mq-badge', '1');
                                continue;
                            }

                            // D. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Compact & Zero Overflow
                            if ((upperTxt === 'THU PV' || upperTxt === 'HÒA LƯỚI' || upperTxt === 'TIỀN TIẾT KIỆM' ||
                                 upperTxt === 'HOA LUOI' || upperTxt === 'TIEN TIET KIEM') && rect.top < winH * 0.42) {
                                el.setAttribute('data-vtsolar-stat-label', '1');
                                var statCard = findEnclosingTile(el, winW, 0.45);
                                if (statCard) {
                                    statCard.setAttribute('data-vtsolar-top-stat', '1');
                                    statCard.removeAttribute('data-vtsolar-card');
                                    if (statCard.parentElement) {
                                        statCard.parentElement.setAttribute('data-vtsolar-top-stat-grid', '1');
                                    }
                                    var siblings = statCard.children;
                                    for (var s = 0; s < siblings.length; s++) {
                                        if (siblings[s] !== el && !siblings[s].contains(el) && (siblings[s].textContent || '').trim().length > 0) {
                                            siblings[s].setAttribute('data-vtsolar-stat-value', '1');
                                        }
                                    }
                                }
                                continue;
                            }

                            // E. Home Device Sub-Cards ("Sản lượng hôm nay", "Tiền tiết kiệm") & Detail Sub-Cards
                            //    (Bù lưới, Tiêu thụ, Hòa lưới, Solar, Lấy lưới, ĐẦU VÀO PV, PIN LƯU TRỮ)
                            if (el.children.length <= 3 && upperTxt.length >= 4 && upperTxt.length <= 42 && isMetricSubcardLabel(upperTxt)) {
                                if (!el.closest || !el.closest('[data-vtsolar-top-stat="1"], [data-vtsolar-bottom-nav="1"]')) {
                                    var tile = findEnclosingTile(el, winW, 0.94);
                                    if (tile && !tile.hasAttribute('data-vtsolar-top-stat')) {
                                        tile.setAttribute('data-vtsolar-subcard', '1');
                                        propagateSubcardToSiblings(tile, winW);
                                        if (upperTxt.indexOf('ĐẦU VÀO PV') !== -1 || upperTxt.indexOf('DAU VAO PV') !== -1 ||
                                            upperTxt.indexOf('PIN LƯU TRỮ') !== -1 || upperTxt.indexOf('PIN LUU TRU') !== -1) {
                                            fixVoltAmpSpacing(tile);
                                        }
                                    }
                                }
                            }

                            // F. Direct Volt/Amp spacing scan on any compact V/A reading
                            if (el.children.length === 0 && /^-?\d+(?:[.,]\d+)?\s*V$/i.test(txt)) {
                                el.setAttribute('data-vtsolar-va-volt', '1');
                                if (el.parentElement) {
                                    el.parentElement.setAttribute('data-vtsolar-va-row', '1');
                                }
                            } else if (el.children.length === 0 && /\d+(?:[.,]\d+)?\s*[Vv]\s*-?\d+(?:[.,]\d+)?\s*[Aa]/.test(txt)) {
                                fixVoltAmpSpacing(el);
                            }

                            // G. "+ Thêm thiết bị" and Green Action Buttons
                            var isInteractive = tag === 'BUTTON' || tag === 'A' || el.getAttribute('role') === 'button' || style.cursor === 'pointer';
                            if (isInteractive && !el.hasAttribute('data-vtsolar-fab-plus') && !el.hasAttribute('data-vtsolar-fab-wrapper') && (
                                upperTxt.indexOf('THÊM THIẾT BỊ') !== -1 ||
                                upperTxt.indexOf('THEM THIET BI') !== -1 ||
                                (hasGreenBg && rect.height <= 68 && rect.width <= winW * 0.85)
                            )) {
                                el.setAttribute('data-vtsolar-orange-btn', '1');
                                continue;
                            }

                            // H. Active Bottom Nav Tabs & Green Selected Icons/Labels -> Energy Orange #FF6B00
                            var inBottomNav = !!(el.closest && el.closest('nav, [data-vtsolar-bottom-nav="1"], [role="tablist"]'));
                            if (inBottomNav) {
                                if (el.hasAttribute('data-vtsolar-fab-wrapper') || el.hasAttribute('data-vtsolar-fab-plus')) {
                                    continue;
                                }
                                if (isGreenOrTealRgb(textRgb)) {
                                    el.setAttribute('data-vtsolar-green-accent', '1');
                                }
                                if (hasGreenBg) {
                                    if (rect.width <= 36 && rect.height <= 10) {
                                        el.setAttribute('data-vtsolar-orange-dot', '1');
                                    } else if (rect.width >= 38 && rect.height >= 38 && Math.abs(rect.width - rect.height) <= 10) {
                                        markBottomFabAndCleanWrappers(el);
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

                            // I. Replace Remaining Green/Emerald/Teal Surfaces (Hero Header, Cards, Containers)
                            if (hasGreenBg && !isChartSubtree(el)) {
                                if (rect.width <= 14 && rect.height <= 14) {
                                    el.setAttribute('data-vtsolar-orange-dot', '1');
                                } else if (rect.height <= 38 && rect.width <= 130) {
                                    el.setAttribute('data-vtsolar-orange-btn', '1');
                                } else if (!el.hasAttribute('data-vtsolar-top-stat')) {
                                    el.setAttribute('data-vtsolar-card', '1');
                                    propagateSubcardToSiblings(el, winW);
                                }
                                continue;
                            }

                            // J. Convert Green Active Filter/Tab Text Outside Charts to Orange Accent
                            if (isInteractive && isGreenOrTealRgb(textRgb) && !isChartSubtree(el)) {
                                el.setAttribute('data-vtsolar-green-accent', '1');
                            }

                            // K. Outer Dark-Black Page Backgrounds & Rounded Dark/Tinted Metric Cards
                            if (bgRgb && !isAlreadyCement(bgRgb) && !isChartSubtree(el)) {
                                if (isDarkOrBlackBg(bgRgb)) {
                                    var isFullBackdrop = rect.width >= winW * 0.94 && (rect.height >= winH * 0.45 || tag === 'BODY' || tag === 'MAIN');
                                    var isScroller = (style.overflowY === 'auto' || style.overflowY === 'scroll') && rect.height >= winH * 0.45;
                                    if (isFullBackdrop || isScroller) {
                                        el.setAttribute('data-vtsolar-bg', '1');
                                        continue;
                                    }
                                }

                                var radius = parseFloat(style.borderTopLeftRadius) || 0;
                                var hasBorder = (parseFloat(style.borderTopWidth) || 0) > 0;
                                if (!isInteractive && rect.width >= 76 && rect.height >= 44 && rect.width <= winW * 0.96 &&
                                    (radius >= 8 || hasBorder || style.boxShadow !== 'none') &&
                                    (isDarkOrBlackBg(bgRgb) || isTintedTileBg(bgRgb))) {
                                    if (!el.hasAttribute('data-vtsolar-top-stat') &&
                                        !el.hasAttribute('data-vtsolar-subcard') &&
                                        !el.hasAttribute('data-vtsolar-fab-wrapper')) {
                                        el.setAttribute('data-vtsolar-card', '1');
                                        propagateSubcardToSiblings(el, winW);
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

                    if (!window.__vtsolarInterval) {
                        window.__vtsolarInterval = window.setInterval(function() {
                            if (window.__vtsolarThemeEnabled) {
                                scanDom();
                            }
                        }, 500);
                    }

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
                        'data-vtsolar-subcard',
                        'data-vtsolar-hero',
                        'data-vtsolar-top-stat',
                        'data-vtsolar-top-stat-grid',
                        'data-vtsolar-stat-label',
                        'data-vtsolar-stat-value',
                        'data-vtsolar-va-row',
                        'data-vtsolar-va-volt',
                        'data-vtsolar-bottom-nav',
                        'data-vtsolar-fab-plus',
                        'data-vtsolar-fab-wrapper',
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

                    hideAndDismissPromo();

                    if (!window.__vtsolarPromoObserver) {
                        window.__vtsolarPromoObserver = new MutationObserver(function() {
                            hideAndDismissPromo();
                        });
                        window.__vtsolarPromoObserver.observe(document.documentElement, {
                            childList: true,
                            subtree: true
                        });
                    }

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
