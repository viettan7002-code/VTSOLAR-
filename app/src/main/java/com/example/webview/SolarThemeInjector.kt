package com.example.webview

import android.webkit.WebView
import com.example.ui.theme.SolarThemeMode
import org.json.JSONObject

/**
 * Multi-theme CSS/JS injector for https://manhquansolar.io.vn/ (v2.4).
 *
 * Supports:
 * - [SolarThemeMode.LIGHT_NEUMORPHISM]: Borderless High-Elevation Light Gray (#E0E5EC) with deep
 *   convex (#B8BFC9 / #FFFFFF) and concave inset shadows + high-contrast dark charcoal & vivid
 *   solar metric typography (#1E242B, #4A5568, #E65100, #00695C, #1565C0)
 * - [SolarThemeMode.ASH_GRAY_3D]: Borderless Deep 3D Ash Gray (#32363D) with sculpted dual
 *   shadows (#22252A / #424750), luminous silver-white typography (#F1F5F9, #94A3B8), and emerald
 *   (#34D399) / warm amber (#FBBF24) energy highlights
 * - [SolarThemeMode.ICE_SKY_BLUE_3D]: Ice Sky Blue Glass & Soft 3D with luminous sky-blue light
 *   waves, frosted milky-white glass cards (`rgba(255, 255, 255, 0.72)` + blur), deep ocean navy
 *   typography (#0C2D48 / #3B6988), and ocean-blue/teal metrics (#0284C7 / #0D9488)
 * - [SolarThemeMode.ORIGINAL_WEB]: Clean removal of all injected styles, DOM markers, and SVG
 *   inverter overlays so original device photos and website styling appear untouched
 *
 * Replaces raw inverter device photos (`<img>`) on both the Home device cards and the ENERGY FLOW
 * diagram with a theme-synchronized minimalist Solar Inverter SVG icon (rounded chassis, LCD sine
 * wave, dual status LEDs, lightning/solar emblem), while preserving v2.2 non-overlapping layouts,
 * MQ -> VT branding, and Google Play promo dismissal.
 */
object SolarThemeInjector {

    fun applyTheme(webView: WebView, mode: SolarThemeMode) {
        when (mode) {
            SolarThemeMode.ORIGINAL_WEB -> {
                removeTheme(webView)
                replaceMqBadgeWithVt(webView)
            }
            SolarThemeMode.LIGHT_NEUMORPHISM -> {
                replaceMqBadgeWithVt(webView)
                injectTheme(
                    webView = webView,
                    modeKey = "light",
                    cssText = SolarThemeCss.LIGHT_NEUMORPHISM_CSS,
                )
            }
            SolarThemeMode.ASH_GRAY_3D -> {
                replaceMqBadgeWithVt(webView)
                injectTheme(
                    webView = webView,
                    modeKey = "ash",
                    cssText = SolarThemeCss.ASH_GRAY_3D_CSS,
                )
            }
            SolarThemeMode.ICE_SKY_BLUE_3D -> {
                replaceMqBadgeWithVt(webView)
                injectTheme(
                    webView = webView,
                    modeKey = "ice",
                    cssText = SolarIceThemeCss.ICE_SKY_BLUE_3D_CSS,
                )
            }
        }
    }

    private fun injectTheme(
        webView: WebView,
        modeKey: String,
        cssText: String,
    ) {
        val quotedCss = JSONObject.quote(cssText)
        val quotedMode = JSONObject.quote(modeKey)
        val script = """
            (function() {
                try {
                    var MODE = $quotedMode;
                    var CSS_TEXT = $quotedCss;
                    var STYLE_ID = 'vtsolar-neumorphic-theme';

                    // Minimalist Solar Inverter SVG (rounded chassis, LCD sine wave, dual LEDs, lightning bolt)
                    // Colors automatically sync with active theme via CSS custom properties.
                    var INVERTER_SVG_MARKUP =
                        '<svg viewBox="0 0 48 48" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">' +
                            '<rect x="9" y="5" width="30" height="36" rx="6" stroke="var(--inv-stroke)" stroke-width="2.3" />' +
                            '<rect x="14" y="10" width="20" height="12" rx="3" fill="var(--inv-screen)" stroke="var(--inv-stroke)" stroke-width="1.6" />' +
                            '<path d="M16.5 16 C18.1 12.2, 20.1 12.2, 21.8 16 C23.5 19.8, 25.5 19.8, 27.2 16 C28.2 13.7, 29.9 13.4, 31.5 16" stroke="var(--inv-teal)" stroke-width="2" stroke-linecap="round" fill="none" />' +
                            '<circle cx="17" cy="27.5" r="2.1" fill="var(--inv-teal)" />' +
                            '<circle cx="22.5" cy="27.5" r="1.6" fill="var(--inv-accent)" />' +
                            '<line x1="15" y1="34" x2="21.5" y2="34" stroke="var(--inv-stroke)" stroke-width="1.8" stroke-linecap="round" opacity="0.65" />' +
                            '<path d="M30.6 24.4 L26.3 31.1 H29.9 L28.1 37.2 L33.5 29.6 H29.8 Z" fill="var(--inv-accent)" />' +
                            '<line x1="16" y1="41" x2="16" y2="44.2" stroke="var(--inv-stroke)" stroke-width="2.2" stroke-linecap="round" />' +
                            '<line x1="24" y1="41" x2="24" y2="44.2" stroke="var(--inv-stroke)" stroke-width="2.2" stroke-linecap="round" />' +
                            '<line x1="32" y1="41" x2="32" y2="44.2" stroke="var(--inv-stroke)" stroke-width="2.2" stroke-linecap="round" />' +
                        '</svg>';

                    // Reset stale contrast markers when switching themes
                    if (window.__vtsolarThemeMode && window.__vtsolarThemeMode !== MODE) {
                        var resetAttrs = [
                            'data-vtsolar-light-text',
                            'data-vtsolar-light-icon',
                            'data-vtsolar-ash-text',
                            'data-vtsolar-ash-icon',
                            'data-vtsolar-ice-text',
                            'data-vtsolar-ice-icon'
                        ];
                        for (var r = 0; r < resetAttrs.length; r++) {
                            var oldNodes = document.querySelectorAll('[' + resetAttrs[r] + ']');
                            for (var k = 0; k < oldNodes.length; k++) {
                                oldNodes[k].removeAttribute(resetAttrs[r]);
                            }
                        }
                    }

                    window.__vtsolarThemeEnabled = true;
                    window.__vtsolarThemeMode = MODE;
                    window.__vtsolarCssText = CSS_TEXT;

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
                        if (styleEl.textContent !== window.__vtsolarCssText) {
                            styleEl.textContent = window.__vtsolarCssText;
                        }
                        document.documentElement.setAttribute('data-vtsolar-theme', window.__vtsolarThemeMode);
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

                    function isLightOrWhiteBg(rgb) {
                        if (!rgb) return false;
                        var maxC = Math.max(rgb.r, rgb.g, rgb.b);
                        var minC = Math.min(rgb.r, rgb.g, rgb.b);
                        var lum = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                        return lum >= 200 && (maxC - minC) < 36;
                    }

                    function isTintedTileBg(rgb) {
                        if (!rgb) return false;
                        var lum = 0.299 * rgb.r + 0.587 * rgb.g + 0.114 * rgb.b;
                        return (rgb.a >= 0.08 && rgb.a <= 0.65) || (lum < 95 && rgb.a >= 0.5);
                    }

                    function isAlreadyThemedSurface(rgb) {
                        if (!rgb) return false;
                        if (window.__vtsolarThemeMode === 'light') {
                            var dLight = Math.abs(rgb.r - 224) + Math.abs(rgb.g - 229) + Math.abs(rgb.b - 236);
                            return dLight <= 12;
                        }
                        if (window.__vtsolarThemeMode === 'ice') {
                            return rgb.r >= 234 && rgb.g >= 245 && rgb.b >= 252 && rgb.a >= 0.55 && rgb.a <= 0.92;
                        }
                        var dAsh = Math.abs(rgb.r - 50) + Math.abs(rgb.g - 54) + Math.abs(rgb.b - 61);
                        return dAsh <= 12;
                    }

                    function isChartSubtree(el) {
                        return !!(el.closest && el.closest('canvas, .recharts-wrapper, .echarts, [class*="chart-container"], [class*="apexcharts"]'));
                    }

                    function isInverterSvgSubtree(el) {
                        return !!(el.closest && el.closest('[data-vtsolar-inverter-icon="1"]'));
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
                            'LƯỚI ĐIỆN', 'LUOI DIEN',
                            'PHÁT LƯỚI', 'PHAT LUOI',
                            'ĐẦU VÀO PV', 'DAU VAO PV',
                            'ĐẦU VÀO DC', 'DAU VAO DC',
                            'PIN LƯU TRỮ', 'PIN LUU TRU'
                        ];
                        for (var k = 0; k < keywords.length; k++) {
                            if (upperTxt === keywords[k] || upperTxt.indexOf(keywords[k]) !== -1) {
                                return true;
                            }
                        }
                        return false;
                    }

                    function isDeviceFooterStatLabel(upperTxt) {
                        return upperTxt.indexOf('SẢN LƯỢNG HÔM NAY') !== -1 ||
                            upperTxt.indexOf('SAN LUONG HOM NAY') !== -1 ||
                            upperTxt.indexOf('TIỀN TIẾT KIỆM') !== -1 ||
                            upperTxt.indexOf('TIEN TIET KIEM') !== -1;
                    }

                    function isVoltAmpCardLabel(upperTxt) {
                        return upperTxt.indexOf('ĐẦU VÀO PV') !== -1 ||
                            upperTxt.indexOf('DAU VAO PV') !== -1 ||
                            upperTxt.indexOf('PIN LƯU TRỮ') !== -1 ||
                            upperTxt.indexOf('PIN LUU TRU') !== -1 ||
                            upperTxt.indexOf('ĐẦU VÀO DC') !== -1 ||
                            upperTxt.indexOf('DAU VAO DC') !== -1 ||
                            upperTxt.indexOf('LƯỚI ĐIỆN') !== -1 ||
                            upperTxt.indexOf('LUOI DIEN') !== -1;
                    }

                    function isDeviceStatusPillText(upperTxt) {
                        return upperTxt.indexOf('TRỰC TUYẾN') !== -1 ||
                            upperTxt.indexOf('TRUC TUYEN') !== -1 ||
                            upperTxt.indexOf('ĐANG HOẠT ĐỘNG') !== -1 ||
                            upperTxt.indexOf('DANG HOAT DONG') !== -1 ||
                            upperTxt.indexOf('NGOẠI TUYẾN') !== -1 ||
                            upperTxt.indexOf('NGOAI TUYEN') !== -1 ||
                            upperTxt.indexOf('MẤT KẾT NỐI') !== -1 ||
                            upperTxt.indexOf('MAT KET NOI') !== -1 ||
                            upperTxt.indexOf('CHỜ HOẠT ĐỘNG') !== -1 ||
                            upperTxt.indexOf('CHO HOAT DONG') !== -1 ||
                            upperTxt.indexOf('ĐANG SẠC') !== -1 ||
                            upperTxt.indexOf('DANG SAC') !== -1;
                    }

                    function mountInverterSvgForImage(img, ctx) {
                        if (!img || img.tagName !== 'IMG') return;
                        img.setAttribute('data-vtsolar-inverter-img', '1');

                        var existingNext = img.nextElementSibling;
                        if (existingNext && existingNext.getAttribute('data-vtsolar-inverter-icon') === '1') {
                            if (ctx && existingNext.getAttribute('data-vtsolar-inverter-ctx') !== ctx) {
                                existingNext.setAttribute('data-vtsolar-inverter-ctx', ctx);
                            }
                            return;
                        }

                        var iconBox = document.createElement('span');
                        iconBox.setAttribute('data-vtsolar-inverter-icon', '1');
                        iconBox.setAttribute('data-vtsolar-inverter-ctx', ctx || 'card');
                        iconBox.setAttribute('aria-hidden', 'true');
                        iconBox.innerHTML = INVERTER_SVG_MARKUP;

                        if (img.parentNode) {
                            img.insertAdjacentElement('afterend', iconBox);
                            var host = img.parentElement;
                            if (host && host.tagName !== 'BODY' && host.tagName !== 'MAIN' &&
                                !host.hasAttribute('data-vtsolar-card') &&
                                !host.hasAttribute('data-vtsolar-device-header')) {
                                var hostText = (host.textContent || '').trim();
                                var hostRect = host.getBoundingClientRect();
                                if (hostText === '' && hostRect.width <= 120 && hostRect.height <= 120) {
                                    host.setAttribute('data-vtsolar-inverter-host', '1');
                                    host.removeAttribute('data-vtsolar-subcard');
                                    host.removeAttribute('data-vtsolar-orange-btn');
                                }
                            }
                        }
                    }

                    function detectAndReplaceInverterImages(winW) {
                        var imgs = document.querySelectorAll('img');
                        var pageTextUpper = document.body ? (document.body.textContent || '').toUpperCase() : '';
                        var onEnergyFlowPage = pageTextUpper.indexOf('ENERGY FLOW') !== -1;

                        for (var i = 0; i < imgs.length; i++) {
                            var img = imgs[i];
                            if (!img || img.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            if (img.closest && img.closest('[data-vtsolar-promo-hidden="1"], [data-vtsolar-bottom-nav="1"]')) continue;

                            // If already tagged, ensure sibling SVG icon is still mounted after SPA re-renders
                            if (img.getAttribute('data-vtsolar-inverter-img') === '1') {
                                var prevCtx = (img.nextElementSibling && img.nextElementSibling.getAttribute('data-vtsolar-inverter-ctx')) ||
                                    (img.hasAttribute('data-vtsolar-device-thumb') ? 'card' : 'flow');
                                mountInverterSvgForImage(img, prevCtx);
                                continue;
                            }

                            var rect = img.getBoundingClientRect();
                            if (rect.width < 16 || rect.height < 16 || rect.width > 160 || rect.height > 160) continue;

                            var srcAlt = ((img.getAttribute('src') || '') + ' ' +
                                (img.getAttribute('alt') || '') + ' ' +
                                (typeof img.className === 'string' ? img.className : '')).toLowerCase();

                            // Exclude unrelated icons (solar panel, battery, grid tower, house, avatars, play store badges)
                            if (/(avatar|user|profile|google|play[-_]?store|flag|qr|banner|solar[-_]?panel|battery|grid[-_]?tower|house|home[-_]?icon)/i.test(srcAlt)) {
                                continue;
                            }

                            // 1. Home device list thumbnail (already detected inside device card header)
                            if (img.getAttribute('data-vtsolar-device-thumb') === '1' ||
                                (img.closest && img.closest('[data-vtsolar-device-header="1"]'))) {
                                mountInverterSvgForImage(img, 'card');
                                continue;
                            }

                            // 2. ENERGY FLOW center inverter / MPPT node ("MPPT 34 W" / "INV 204 W")
                            var matchedFlow = false;
                            if (onEnergyFlowPage) {
                                var cur = img.parentElement;
                                for (var d = 0; d < 3 && cur; d++) {
                                    if (cur.tagName === 'BODY' || cur.tagName === 'MAIN' || cur.tagName === 'HTML') break;
                                    var cr = cur.getBoundingClientRect();
                                    var cUpper = (cur.textContent || '').trim().toUpperCase();
                                    if (cr.width <= winW * 0.62 && cr.height <= 220 && cUpper.length <= 80) {
                                        var hasInvLabel = /\b(MPPT|INV|INVERTER|HYBRID|GTIL|CHG)\b/.test(cUpper);
                                        var isOtherFlowNode = /\b(SOLAR|BATTERY|GRID|HOME)\b/.test(cUpper) && !hasInvLabel;
                                        if (hasInvLabel && !isOtherFlowNode) {
                                            matchedFlow = true;
                                            break;
                                        }
                                    }
                                    cur = cur.parentElement;
                                }
                            }
                            if (matchedFlow) {
                                mountInverterSvgForImage(img, 'flow');
                                continue;
                            }

                            // 3. Fallback: explicit inverter/MPPT asset URL/alt OR top-left photo inside a device card
                            if (/(inverter|mppt|gtil|chg|hybrid|grid[-_]?tie|controller|device)/i.test(srcAlt)) {
                                mountInverterSvgForImage(img, onEnergyFlowPage ? 'flow' : 'card');
                                continue;
                            }

                            var cardAncestor = img.parentElement;
                            for (var cd = 0; cd < 5 && cardAncestor; cd++) {
                                if (cardAncestor.tagName === 'BODY' || cardAncestor.tagName === 'MAIN') break;
                                var cardUpper = (cardAncestor.textContent || '').toUpperCase();
                                if (cardUpper.indexOf('CÔNG SUẤT') !== -1 &&
                                    (cardUpper.indexOf('ĐẦU VÀO PV') !== -1 || cardUpper.indexOf('ĐẦU VÀO DC') !== -1)) {
                                    var cardRect = cardAncestor.getBoundingClientRect();
                                    if (rect.left - cardRect.left <= cardRect.width * 0.35 &&
                                        rect.top - cardRect.top <= 120) {
                                        mountInverterSvgForImage(img, 'card');
                                    }
                                    break;
                                }
                                cardAncestor = cardAncestor.parentElement;
                            }
                        }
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
                            if (sib.tagName === 'BUTTON' || sib.tagName === 'NAV' || isChartSubtree(sib) || isInverterSvgSubtree(sib)) continue;
                            if (sib.hasAttribute('data-vtsolar-top-stat') || sib.hasAttribute('data-vtsolar-card') ||
                                sib.hasAttribute('data-vtsolar-fab-plus') || sib.hasAttribute('data-vtsolar-fab-wrapper') ||
                                sib.hasAttribute('data-vtsolar-status-pill') || sib.hasAttribute('data-vtsolar-power-col') ||
                                sib.hasAttribute('data-vtsolar-device-header') || sib.hasAttribute('data-vtsolar-device-thumb-wrap') ||
                                sib.hasAttribute('data-vtsolar-inverter-host') || sib.hasAttribute('data-vtsolar-inverter-icon')) continue;
                            var r = sib.getBoundingClientRect();
                            if (r.width >= 68 && r.width <= winW * 0.62 && r.height >= 34 && r.height <= 200) {
                                sib.setAttribute('data-vtsolar-subcard', '1');
                            }
                        }
                    }

                    function markFooterTileLeaves(tile) {
                        if (!tile) return;
                        var tileUpper = (tile.textContent || '').trim().toUpperCase();
                        var isSavingsTile = tileUpper.indexOf('TIỀN TIẾT KIỆM') !== -1 ||
                            tileUpper.indexOf('TIEN TIET KIEM') !== -1;
                        if (isSavingsTile) {
                            tile.setAttribute('data-vtsolar-savings-card', '1');
                        }
                        var leaves = tile.querySelectorAll('span, div, p, strong, b, small, label');
                        for (var l = 0; l < leaves.length; l++) {
                            var leaf = leaves[l];
                            if (!leaf || leaf.children.length > 0) continue;
                            var rawTxt = (leaf.textContent || '').trim();
                            var lt = rawTxt.toUpperCase();
                            if (isDeviceFooterStatLabel(lt)) {
                                leaf.setAttribute('data-vtsolar-footer-label', '1');
                                if (lt.indexOf('TIỀN TIẾT KIỆM') !== -1 || lt.indexOf('TIEN TIET KIEM') !== -1) {
                                    leaf.setAttribute('data-vtsolar-savings-label', '1');
                                }
                            } else if (isSavingsTile && rawTxt.length > 0 && (/\d/.test(rawTxt) || /đ$/i.test(rawTxt))) {
                                leaf.setAttribute('data-vtsolar-savings-value', '1');
                            }
                        }
                    }

                    function markFooterStatAndSiblings(tile, winW) {
                        if (!tile) return;
                        tile.setAttribute('data-vtsolar-footer-stat', '1');
                        markFooterTileLeaves(tile);
                        var parent = tile.parentElement;
                        if (!parent) return;
                        var pStyle = window.getComputedStyle(parent);
                        var isGridOrRow = pStyle && (
                            pStyle.display === 'grid' ||
                            (pStyle.display === 'flex' && pStyle.flexDirection.indexOf('row') === 0)
                        );
                        if (isGridOrRow) {
                            parent.setAttribute('data-vtsolar-footer-row', '1');
                            var kids = parent.children;
                            if (kids && kids.length >= 2 && kids.length <= 4) {
                                for (var i = 0; i < kids.length; i++) {
                                    var sib = kids[i];
                                    if (!sib || sib.tagName === 'BUTTON' || sib.tagName === 'NAV') continue;
                                    var r = sib.getBoundingClientRect();
                                    if (r.width >= 60 && r.width <= winW * 0.72 && r.height >= 28 && r.height <= 170) {
                                        sib.setAttribute('data-vtsolar-footer-stat', '1');
                                        markFooterTileLeaves(sib);
                                    }
                                }
                            }
                        }
                    }

                    function tagDeviceHeaderFromPowerLabel(powerLabelEl, winW) {
                        var powerCol = powerLabelEl;
                        var headerRow = null;
                        var cur = powerLabelEl.parentElement;
                        for (var depth = 0; depth < 4 && cur; depth++) {
                            if (cur.tagName === 'BODY' || cur.tagName === 'MAIN' || cur.tagName === 'HTML') break;
                            var r = cur.getBoundingClientRect();
                            var p = cur.parentElement;
                            if (p && p.tagName !== 'BODY' && p.tagName !== 'HTML') {
                                var pr = p.getBoundingClientRect();
                                var pStyle = window.getComputedStyle(p);
                                var isRow = pStyle && (
                                    (pStyle.display === 'flex' && pStyle.flexDirection.indexOf('row') === 0) ||
                                    pStyle.display === 'grid'
                                );
                                if (r.width <= winW * 0.44 && r.height <= 120 &&
                                    pr.width >= winW * 0.52 && pr.height <= 170 &&
                                    p.children.length >= 2 && isRow) {
                                    powerCol = cur;
                                    headerRow = p;
                                    break;
                                }
                            }
                            cur = cur.parentElement;
                        }

                        if (!headerRow || !powerCol) return;

                        headerRow.setAttribute('data-vtsolar-device-header', '1');
                        headerRow.removeAttribute('data-vtsolar-card');
                        headerRow.removeAttribute('data-vtsolar-subcard');
                        powerCol.setAttribute('data-vtsolar-power-col', '1');
                        powerCol.removeAttribute('data-vtsolar-card');
                        powerCol.removeAttribute('data-vtsolar-subcard');
                        powerCol.removeAttribute('data-vtsolar-orange-btn');

                        // Tag wattage readout (combined "80 W" OR split "80" + "W") & hide overlapping dividers
                        var powerColText = (powerCol.textContent || '').trim();
                        var hasWattUnit = /(?:^|\s|\d)(?:W|kW)\b/i.test(powerColText);
                        var powerNodes = powerCol.querySelectorAll('*');
                        for (var pn = 0; pn < powerNodes.length; pn++) {
                            var pNode = powerNodes[pn];
                            if (!pNode || pNode.nodeType !== 1) continue;
                            var pRect = pNode.getBoundingClientRect();
                            var pTxt = (pNode.textContent || '').trim();
                            if (pNode.tagName === 'HR' || (pTxt === '' && pRect.height <= 4 && pRect.width >= 16)) {
                                pNode.setAttribute('data-vtsolar-header-divider', '1');
                            } else if (pNode.children.length === 0 && /^-?\d+(?:[.,]\d+)?\s*(?:W|kW)$/i.test(pTxt)) {
                                pNode.setAttribute('data-vtsolar-power-val', '1');
                            } else if (pNode.children.length === 0 && hasWattUnit && /^-?\d+(?:[.,]\d+)?$/.test(pTxt)) {
                                pNode.setAttribute('data-vtsolar-power-val', '1');
                                if (pNode.parentElement && pNode.parentElement !== powerCol) {
                                    pNode.parentElement.setAttribute('data-vtsolar-power-row', '1');
                                }
                            } else if (pNode.children.length === 0 && /^(?:W|kW)$/i.test(pTxt)) {
                                pNode.setAttribute('data-vtsolar-power-unit', '1');
                                if (pNode.parentElement && pNode.parentElement !== powerCol) {
                                    pNode.parentElement.setAttribute('data-vtsolar-power-row', '1');
                                }
                            }
                        }

                        var headerDividers = headerRow.querySelectorAll('hr, div, span');
                        for (var hd = 0; hd < headerDividers.length; hd++) {
                            var hdEl = headerDividers[hd];
                            if (!hdEl || hdEl === powerCol || hdEl.contains(powerCol) || isInverterSvgSubtree(hdEl)) continue;
                            var hdTxt = (hdEl.textContent || '').trim();
                            var hdRect = hdEl.getBoundingClientRect();
                            if (hdEl.tagName === 'HR' ||
                                (hdTxt === '' && hdEl.children.length === 0 && hdRect.height > 0 && hdRect.height <= 3 && hdRect.width >= 32)) {
                                hdEl.setAttribute('data-vtsolar-header-divider', '1');
                            }
                        }

                        var nextSib = headerRow.nextElementSibling;
                        if (nextSib) {
                            var nsTxt = (nextSib.textContent || '').trim();
                            var nsRect = nextSib.getBoundingClientRect();
                            if (nextSib.tagName === 'HR' ||
                                (nsTxt === '' && nextSib.children.length === 0 && nsRect.height > 0 && nsRect.height <= 3 && nsRect.width >= winW * 0.4)) {
                                nextSib.setAttribute('data-vtsolar-header-divider', '1');
                            }
                        }

                        // Tag & replace left device thumbnail with Modern Solar Inverter SVG Icon
                        var imgs = headerRow.querySelectorAll('img');
                        for (var i = 0; i < imgs.length; i++) {
                            var img = imgs[i];
                            if (!img || powerCol.contains(img)) continue;
                            var alreadyReplaced = img.getAttribute('data-vtsolar-inverter-img') === '1';
                            var ir = img.getBoundingClientRect();
                            if (alreadyReplaced || (ir.width >= 16 && ir.width <= 120 && ir.height >= 16 && ir.height <= 120)) {
                                img.setAttribute('data-vtsolar-device-thumb', '1');
                                mountInverterSvgForImage(img, 'card');
                                var wrap = img.parentElement;
                                if (wrap && wrap !== headerRow && (wrap.children.length <= 2)) {
                                    var wrapTxt = (wrap.textContent || '').trim();
                                    if (wrapTxt === '') {
                                        wrap.setAttribute('data-vtsolar-device-thumb-wrap', '1');
                                        wrap.removeAttribute('data-vtsolar-card');
                                        wrap.removeAttribute('data-vtsolar-subcard');
                                        wrap.removeAttribute('data-vtsolar-orange-btn');
                                    }
                                }
                            }
                        }

                        var rowKids = headerRow.children;
                        for (var c = 0; c < rowKids.length; c++) {
                            var kid = rowKids[c];
                            if (!kid || kid === powerCol) continue;
                            if (kid.hasAttribute('data-vtsolar-device-thumb') ||
                                kid.hasAttribute('data-vtsolar-device-thumb-wrap') ||
                                kid.hasAttribute('data-vtsolar-inverter-icon') ||
                                kid.hasAttribute('data-vtsolar-header-divider')) continue;
                            kid.removeAttribute('data-vtsolar-card');
                            kid.removeAttribute('data-vtsolar-subcard');
                            if (kid.querySelector && kid.querySelector('[data-vtsolar-device-thumb="1"], [data-vtsolar-inverter-icon="1"]')) {
                                kid.setAttribute('data-vtsolar-header-left', '1');
                                var innerKids = kid.children;
                                for (var k = 0; k < innerKids.length; k++) {
                                    var ik = innerKids[k];
                                    if (ik && !ik.hasAttribute('data-vtsolar-device-thumb') &&
                                        !ik.hasAttribute('data-vtsolar-device-thumb-wrap') &&
                                        !ik.hasAttribute('data-vtsolar-inverter-icon') &&
                                        !(ik.querySelector && ik.querySelector('[data-vtsolar-device-thumb="1"], [data-vtsolar-inverter-icon="1"]'))) {
                                        ik.setAttribute('data-vtsolar-header-mid', '1');
                                        ik.removeAttribute('data-vtsolar-card');
                                        ik.removeAttribute('data-vtsolar-subcard');
                                    }
                                }
                            } else {
                                kid.setAttribute('data-vtsolar-header-mid', '1');
                            }
                        }
                    }

                    function tagStatusPill(el) {
                        var pill = el;
                        var p = el.parentElement;
                        if (p && p.tagName !== 'BODY' && p.tagName !== 'HTML') {
                            var pr = p.getBoundingClientRect();
                            var pTxt = (p.textContent || '').trim().toUpperCase();
                            var eTxt = (el.textContent || '').trim().toUpperCase();
                            if (pTxt === eTxt && pr.height <= 46 && pr.width <= 260) {
                                pill = p;
                            }
                        }
                        pill.setAttribute('data-vtsolar-status-pill', '1');
                        pill.removeAttribute('data-vtsolar-orange-btn');
                        pill.removeAttribute('data-vtsolar-card');
                        pill.removeAttribute('data-vtsolar-subcard');
                        pill.removeAttribute('data-vtsolar-active');

                        // Walk up 1-2 levels to find the metadata row holding status pill + °C + % chips
                        var rowCandidate = pill.parentElement;
                        var matchedRow = null;
                        for (var d = 0; d < 2 && rowCandidate; d++) {
                            if (rowCandidate.tagName === 'BODY' || rowCandidate.tagName === 'HTML' ||
                                rowCandidate.hasAttribute('data-vtsolar-device-header')) break;
                            var rpRect = rowCandidate.getBoundingClientRect();
                            var rpTxt = (rowCandidate.textContent || '').trim();
                            if (rpRect.height <= 96 && rowCandidate.children.length >= 2 &&
                                rpTxt.toUpperCase().indexOf('CÔNG SUẤT') === -1 &&
                                (rpTxt.indexOf('°C') !== -1 || rpTxt.indexOf('%') !== -1 || rpTxt.indexOf('•') !== -1)) {
                                matchedRow = rowCandidate;
                                break;
                            }
                            rowCandidate = rowCandidate.parentElement;
                        }

                        if (matchedRow) {
                            matchedRow.setAttribute('data-vtsolar-status-row', '1');
                            matchedRow.removeAttribute('data-vtsolar-card');
                            matchedRow.removeAttribute('data-vtsolar-subcard');
                            if (matchedRow.parentElement && matchedRow.parentElement.tagName !== 'BODY' &&
                                !matchedRow.parentElement.hasAttribute('data-vtsolar-device-header')) {
                                matchedRow.parentElement.setAttribute('data-vtsolar-header-mid', '1');
                                matchedRow.parentElement.removeAttribute('data-vtsolar-card');
                                matchedRow.parentElement.removeAttribute('data-vtsolar-subcard');
                            }
                        } else if (pill.parentElement && pill.parentElement.tagName !== 'BODY' &&
                            !pill.parentElement.hasAttribute('data-vtsolar-device-header')) {
                            pill.parentElement.setAttribute('data-vtsolar-header-mid', '1');
                            pill.parentElement.removeAttribute('data-vtsolar-card');
                            pill.parentElement.removeAttribute('data-vtsolar-subcard');
                        }
                    }

                    function alignVoltAmpLabelRow(leafEl) {
                        leafEl.setAttribute('data-vtsolar-volt-amp-leaf', '1');
                        var cur = leafEl.parentElement;
                        for (var depth = 0; depth < 3 && cur; depth++) {
                            if (cur.tagName === 'BODY' || cur.tagName === 'MAIN' || cur.tagName === 'HTML') break;
                            var cTxt = (cur.textContent || '').trim();
                            if (/\bvolt\b/i.test(cTxt) && /\bamp\b/i.test(cTxt)) {
                                var r = cur.getBoundingClientRect();
                                if (r.height > 0 && r.height <= 110 && cur.children.length >= 2 && cur.children.length <= 4) {
                                    if (!/\d/.test(cTxt)) {
                                        cur.setAttribute('data-vtsolar-volt-amp-labels', '1');
                                    } else {
                                        cur.setAttribute('data-vtsolar-va-columns', '1');
                                    }
                                    break;
                                }
                            }
                            cur = cur.parentElement;
                        }
                    }

                    function fixVoltAmpSpacing(container) {
                        if (!container) return;
                        var elems = container.querySelectorAll('span, div, p, strong, b, small, label');
                        for (var i = 0; i < elems.length; i++) {
                            var node = elems[i];
                            if (!node || node.children.length > 0) continue;
                            var t = (node.textContent || '').trim();
                            if (/^(volt|amp)$/i.test(t)) {
                                alignVoltAmpLabelRow(node);
                            } else if (/^-?\d+(?:[.,]\d+)?\s*V$/i.test(t)) {
                                node.setAttribute('data-vtsolar-va-volt', '1');
                                node.setAttribute('data-vtsolar-va-value', '1');
                                if (node.parentElement) {
                                    node.parentElement.setAttribute('data-vtsolar-va-row', '1');
                                }
                            } else if (/^-?\d+(?:[.,]\d+)?\s*A$/i.test(t)) {
                                node.setAttribute('data-vtsolar-va-amp', '1');
                                node.setAttribute('data-vtsolar-va-value', '1');
                                if (node.parentElement) {
                                    node.parentElement.setAttribute('data-vtsolar-va-row', '1');
                                }
                            } else if (/\d+(?:[.,]\d+)?\s*[Vv]\s*-?\d+(?:[.,]\d+)?\s*[Aa]/.test(t)) {
                                node.setAttribute('data-vtsolar-va-combined', '1');
                                node.setAttribute('data-vtsolar-va-value', '1');
                            }
                        }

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
                                if (textNode.parentElement) {
                                    textNode.parentElement.setAttribute('data-vtsolar-va-combined', '1');
                                    textNode.parentElement.setAttribute('data-vtsolar-va-value', '1');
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

                    function applyLightContrastIfNeeded(el, tag, style, textRgb) {
                        if (window.__vtsolarThemeMode !== 'light') return;
                        if (isInverterSvgSubtree(el)) return;
                        if (el.hasAttribute('data-vtsolar-light-text') || el.hasAttribute('data-vtsolar-light-icon')) return;
                        if (el.hasAttribute('data-vtsolar-stat-label') || el.hasAttribute('data-vtsolar-active') ||
                            el.hasAttribute('data-vtsolar-green-accent') || el.hasAttribute('data-vtsolar-orange-btn') ||
                            el.hasAttribute('data-vtsolar-fab-plus') || el.hasAttribute('data-vtsolar-mq-badge') ||
                            el.hasAttribute('data-vtsolar-vt-brand') || el.hasAttribute('data-vtsolar-status-pill') ||
                            el.hasAttribute('data-vtsolar-savings-label') || el.hasAttribute('data-vtsolar-savings-value') ||
                            (el.closest && el.closest('[data-vtsolar-mq-badge="1"], [data-vtsolar-vt-brand="1"], [data-vtsolar-status-pill="1"]'))) return;

                        if (tag === 'SVG' || tag === 'PATH') {
                            if (isChartSubtree(el)) return;
                            var strokeRgb = parseSingleRgb(style.stroke);
                            var targetRgb = strokeRgb || textRgb;
                            if (targetRgb) {
                                var iconSat = Math.max(targetRgb.r, targetRgb.g, targetRgb.b) - Math.min(targetRgb.r, targetRgb.g, targetRgb.b);
                                var iconLum = 0.299 * targetRgb.r + 0.587 * targetRgb.g + 0.114 * targetRgb.b;
                                if (iconSat < 34 && iconLum >= 175) {
                                    el.setAttribute('data-vtsolar-light-icon', '1');
                                }
                            }
                            return;
                        }

                        if (!textRgb) return;
                        var maxC = Math.max(textRgb.r, textRgb.g, textRgb.b);
                        var minC = Math.min(textRgb.r, textRgb.g, textRgb.b);
                        var sat = maxC - minC;
                        var lum = 0.299 * textRgb.r + 0.587 * textRgb.g + 0.114 * textRgb.b;

                        if (sat < 36) {
                            if (lum >= 182) {
                                el.setAttribute('data-vtsolar-light-text', 'primary');
                            } else if (lum >= 115) {
                                el.setAttribute('data-vtsolar-light-text', 'secondary');
                            }
                        } else if (textRgb.g >= 95 && (textRgb.g - textRgb.r) >= 16 && lum > 78) {
                            el.setAttribute('data-vtsolar-light-text', 'teal');
                        } else if (lum > 112) {
                            if (textRgb.r >= 170 && textRgb.g >= 85 && textRgb.b < 145) {
                                el.setAttribute('data-vtsolar-light-text', 'orange');
                            } else if (textRgb.b >= 135 && (textRgb.b - textRgb.r) >= 20) {
                                el.setAttribute('data-vtsolar-light-text', 'blue');
                            } else if (textRgb.r >= 180 && (textRgb.r - textRgb.g) >= 55) {
                                el.setAttribute('data-vtsolar-light-text', 'red');
                            }
                        }
                    }

                    function applyAshContrastIfNeeded(el, tag, style, textRgb) {
                        if (window.__vtsolarThemeMode !== 'ash') return;
                        if (isInverterSvgSubtree(el)) return;
                        if (el.hasAttribute('data-vtsolar-ash-text') || el.hasAttribute('data-vtsolar-ash-icon')) return;
                        if (el.hasAttribute('data-vtsolar-stat-label') || el.hasAttribute('data-vtsolar-active') ||
                            el.hasAttribute('data-vtsolar-green-accent') || el.hasAttribute('data-vtsolar-orange-btn') ||
                            el.hasAttribute('data-vtsolar-fab-plus') || el.hasAttribute('data-vtsolar-mq-badge') ||
                            el.hasAttribute('data-vtsolar-vt-brand') || el.hasAttribute('data-vtsolar-status-pill') ||
                            el.hasAttribute('data-vtsolar-savings-label') || el.hasAttribute('data-vtsolar-savings-value') ||
                            (el.closest && el.closest('[data-vtsolar-mq-badge="1"], [data-vtsolar-vt-brand="1"], [data-vtsolar-status-pill="1"]'))) return;

                        if (tag === 'SVG' || tag === 'PATH') {
                            if (isChartSubtree(el)) return;
                            var strokeRgb = parseSingleRgb(style.stroke);
                            var targetRgb = strokeRgb || textRgb;
                            if (targetRgb) {
                                var iconSat = Math.max(targetRgb.r, targetRgb.g, targetRgb.b) - Math.min(targetRgb.r, targetRgb.g, targetRgb.b);
                                var iconLum = 0.299 * targetRgb.r + 0.587 * targetRgb.g + 0.114 * targetRgb.b;
                                if (iconSat < 34 && iconLum <= 115) {
                                    el.setAttribute('data-vtsolar-ash-icon', '1');
                                }
                            }
                            return;
                        }

                        if (!textRgb) return;
                        var maxC = Math.max(textRgb.r, textRgb.g, textRgb.b);
                        var minC = Math.min(textRgb.r, textRgb.g, textRgb.b);
                        var sat = maxC - minC;
                        var lum = 0.299 * textRgb.r + 0.587 * textRgb.g + 0.114 * textRgb.b;

                        if (sat < 36) {
                            // Dark charcoal/black text on #32363D -> Bright Silver White #F1F5F9 or Silver Gray #94A3B8
                            if (lum <= 85) {
                                el.setAttribute('data-vtsolar-ash-text', 'primary');
                            } else if (lum <= 135) {
                                el.setAttribute('data-vtsolar-ash-text', 'secondary');
                            }
                        } else if (textRgb.g >= 65 && (textRgb.g - textRgb.r) >= 16) {
                            // Green / Emerald / Teal accents -> Luminous Emerald #34D399
                            el.setAttribute('data-vtsolar-ash-text', 'emerald');
                        } else if (textRgb.r >= 150 && textRgb.g >= 70 && textRgb.b < 120) {
                            // Orange / Amber / Solar PV accents -> Warm Amber Gold #FBBF24
                            el.setAttribute('data-vtsolar-ash-text', 'amber');
                        } else if (textRgb.b >= 110 && (textRgb.b - textRgb.r) >= 20 && lum < 145) {
                            // Dark blue readings -> Crisp Sky Blue #60A5FA
                            el.setAttribute('data-vtsolar-ash-text', 'blue');
                        } else if (textRgb.r >= 150 && (textRgb.r - textRgb.g) >= 55 && lum < 145) {
                            // Dark red readings -> Crisp Coral Red #F87171
                            el.setAttribute('data-vtsolar-ash-text', 'red');
                        }
                    }

                    function applyIceContrastIfNeeded(el, tag, style, textRgb) {
                        if (window.__vtsolarThemeMode !== 'ice') return;
                        if (isInverterSvgSubtree(el)) return;
                        if (el.hasAttribute('data-vtsolar-ice-text') || el.hasAttribute('data-vtsolar-ice-icon')) return;
                        if (el.hasAttribute('data-vtsolar-stat-label') || el.hasAttribute('data-vtsolar-active') ||
                            el.hasAttribute('data-vtsolar-green-accent') || el.hasAttribute('data-vtsolar-orange-btn') ||
                            el.hasAttribute('data-vtsolar-fab-plus') || el.hasAttribute('data-vtsolar-mq-badge') ||
                            el.hasAttribute('data-vtsolar-vt-brand') || el.hasAttribute('data-vtsolar-status-pill') ||
                            el.hasAttribute('data-vtsolar-savings-label') || el.hasAttribute('data-vtsolar-savings-value') ||
                            (el.closest && el.closest('[data-vtsolar-mq-badge="1"], [data-vtsolar-vt-brand="1"], [data-vtsolar-status-pill="1"]'))) return;

                        if (tag === 'SVG' || tag === 'PATH') {
                            if (isChartSubtree(el)) return;
                            var strokeRgb = parseSingleRgb(style.stroke);
                            var targetRgb = strokeRgb || textRgb;
                            if (targetRgb) {
                                var iconSat = Math.max(targetRgb.r, targetRgb.g, targetRgb.b) - Math.min(targetRgb.r, targetRgb.g, targetRgb.b);
                                var iconLum = 0.299 * targetRgb.r + 0.587 * targetRgb.g + 0.114 * targetRgb.b;
                                if (iconSat < 34 && iconLum >= 175) {
                                    el.setAttribute('data-vtsolar-ice-icon', '1');
                                }
                            }
                            return;
                        }

                        if (!textRgb) return;
                        var maxC = Math.max(textRgb.r, textRgb.g, textRgb.b);
                        var minC = Math.min(textRgb.r, textRgb.g, textRgb.b);
                        var sat = maxC - minC;
                        var lum = 0.299 * textRgb.r + 0.587 * textRgb.g + 0.114 * textRgb.b;

                        if (sat < 36) {
                            if (lum >= 182) {
                                el.setAttribute('data-vtsolar-ice-text', 'primary');
                            } else if (lum >= 115) {
                                el.setAttribute('data-vtsolar-ice-text', 'secondary');
                            }
                        } else if (textRgb.g >= 95 && (textRgb.g - textRgb.r) >= 16 && lum > 78) {
                            el.setAttribute('data-vtsolar-ice-text', 'teal');
                        } else if (lum > 112) {
                            if (textRgb.r >= 170 && textRgb.g >= 85 && textRgb.b < 145) {
                                el.setAttribute('data-vtsolar-ice-text', 'ocean');
                            } else if (textRgb.b >= 135 && (textRgb.b - textRgb.r) >= 20) {
                                el.setAttribute('data-vtsolar-ice-text', 'ocean');
                            } else if (textRgb.r >= 180 && (textRgb.r - textRgb.g) >= 55) {
                                el.setAttribute('data-vtsolar-ice-text', 'red');
                            }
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
                            if (isInverterSvgSubtree(el)) continue;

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

                            // Ensure crisp contrast & vivid solar metrics in Light, Ash Gray 3D, and Ice Sky Blue 3D modes
                            applyLightContrastIfNeeded(el, tag, style, textRgb);
                            applyAshContrastIfNeeded(el, tag, style, textRgb);
                            applyIceContrastIfNeeded(el, tag, style, textRgb);

                            // A. Fixed/Sticky or Semantic Bottom Navigation Bar ("Home / Plants / Support / Profile")
                            var navKeywordHits = 0;
                            if (upperTxt.length >= 12 && upperTxt.length <= 80 && rect.height >= 36 && rect.height <= 140 && rect.width >= winW * 0.55) {
                                if (upperTxt.indexOf('HOME') !== -1 || upperTxt.indexOf('TRANG CHỦ') !== -1) navKeywordHits++;
                                if (upperTxt.indexOf('PLANTS') !== -1 || upperTxt.indexOf('THIẾT BỊ') !== -1) navKeywordHits++;
                                if (upperTxt.indexOf('SUPPORT') !== -1 || upperTxt.indexOf('HỖ TRỢ') !== -1) navKeywordHits++;
                                if (upperTxt.indexOf('PROFILE') !== -1 || upperTxt.indexOf('CÁ NHÂN') !== -1) navKeywordHits++;
                            }
                            var isSemanticBottomNav = navKeywordHits >= 3 && rect.top >= winH * 0.52;
                            var isFixedBottomNav = (position === 'fixed' || position === 'sticky') &&
                                rect.bottom >= winH * 0.72 &&
                                rect.top > winH * 0.55 &&
                                rect.height >= 36 && rect.height <= 135 &&
                                rect.width >= winW * 0.60;
                            if (isSemanticBottomNav || isFixedBottomNav) {
                                el.setAttribute('data-vtsolar-bottom-nav', '1');
                                var navParent = el.parentElement;
                                if (navParent && navParent.tagName !== 'BODY' && navParent.tagName !== 'HTML') {
                                    var npStyle = window.getComputedStyle(navParent);
                                    var npRect = navParent.getBoundingClientRect();
                                    if (npStyle && (npStyle.position === 'fixed' || npStyle.position === 'sticky') &&
                                        npRect.height >= 36 && npRect.height <= 155 && npRect.width >= winW * 0.60) {
                                        navParent.setAttribute('data-vtsolar-bottom-nav-host', '1');
                                    }
                                }
                                continue;
                            }

                            // B. Center Floating "+" Circular Button on Bottom Navigation Bar
                            var isNearBottom = rect.bottom >= winH * 0.76 && rect.top >= winH * 0.62;
                            var isCircularFab = Math.abs(rect.width - rect.height) <= 10 && rect.width >= 34 && rect.width <= 78;
                            if (isNearBottom && isCircularFab && (hasGreenBg || txt === '+' || el.querySelector('svg'))) {
                                if (rect.left > winW * 0.22 && rect.right < winW * 0.78) {
                                    markBottomFabAndCleanWrappers(el);
                                    continue;
                                }
                            }

                            // C. "MQ" -> "VT" Header Avatar / Circular Badge Button
                            if (el.getAttribute('data-vtsolar-vt-brand') === '1' && rect.width <= 84 && rect.height <= 84) {
                                el.setAttribute('data-vtsolar-mq-badge', '1');
                                el.removeAttribute('data-vtsolar-card');
                                el.removeAttribute('data-vtsolar-subcard');
                                el.removeAttribute('data-vtsolar-orange-btn');
                                continue;
                            }
                            if (upperTxt === 'MQ' && rect.width <= 84 && rect.height <= 84) {
                                if (typeof window.__vtsolarReplaceMqToVt === 'function') {
                                    window.__vtsolarReplaceMqToVt();
                                } else {
                                    el.setAttribute('data-vtsolar-vt-brand', '1');
                                    el.setAttribute('data-vtsolar-mq-badge', '1');
                                }
                                continue;
                            }

                            // D. Top 3 Summary Cards (THU PV, HÒA LƯỚI, TIỀN TIẾT KIỆM) -> Compact & Zero Clipping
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

                            // D2. Device Card Header: "CÔNG SUẤT" Column, Inverter SVG & "TRỰC TUYẾN / ĐANG HOẠT ĐỘNG" Pill
                            if (el.children.length === 0 && (upperTxt === 'CÔNG SUẤT' || upperTxt === 'CONG SUAT') && rect.height <= 36) {
                                tagDeviceHeaderFromPowerLabel(el, winW);
                                continue;
                            }

                            if (upperTxt.length >= 6 && upperTxt.length <= 44 && rect.height <= 46 &&
                                isDeviceStatusPillText(upperTxt) && upperTxt.indexOf('CÔNG SUẤT') === -1) {
                                var hasInnerStatus = false;
                                for (var sc = 0; sc < el.children.length; sc++) {
                                    var scTxt = (el.children[sc].textContent || '').trim().toUpperCase();
                                    if (isDeviceStatusPillText(scTxt)) {
                                        hasInnerStatus = true;
                                        break;
                                    }
                                }
                                if (!hasInnerStatus) {
                                    tagStatusPill(el);
                                    continue;
                                }
                            }

                            // E. Home Device Sub-Cards ("Sản lượng hôm nay", "Tiền tiết kiệm") & Detail Sub-Cards
                            if (el.children.length <= 3 && upperTxt.length >= 4 && upperTxt.length <= 42 && isMetricSubcardLabel(upperTxt)) {
                                if (!el.closest || !el.closest('[data-vtsolar-top-stat="1"], [data-vtsolar-bottom-nav="1"]')) {
                                    var tile = findEnclosingTile(el, winW, 0.94);
                                    if (tile && !tile.hasAttribute('data-vtsolar-top-stat')) {
                                        tile.setAttribute('data-vtsolar-subcard', '1');
                                        propagateSubcardToSiblings(tile, winW);
                                        if (isDeviceFooterStatLabel(upperTxt)) {
                                            markFooterStatAndSiblings(tile, winW);
                                        }
                                        if (isVoltAmpCardLabel(upperTxt)) {
                                            tile.setAttribute('data-vtsolar-va-card', '1');
                                            fixVoltAmpSpacing(tile);
                                        }
                                    }
                                }
                            }

                            // F. Direct Volt/Amp label alignment & numeric sizing/spacing scan
                            if (el.children.length === 0 && /^(volt|amp)$/i.test(txt)) {
                                alignVoltAmpLabelRow(el);
                            } else if (el.children.length === 0 && /^-?\d+(?:[.,]\d+)?\s*V$/i.test(txt)) {
                                el.setAttribute('data-vtsolar-va-volt', '1');
                                el.setAttribute('data-vtsolar-va-value', '1');
                                if (el.parentElement) {
                                    el.parentElement.setAttribute('data-vtsolar-va-row', '1');
                                }
                            } else if (el.children.length === 0 && /^-?\d+(?:[.,]\d+)?\s*A$/i.test(txt)) {
                                el.setAttribute('data-vtsolar-va-amp', '1');
                                el.setAttribute('data-vtsolar-va-value', '1');
                                if (el.parentElement) {
                                    el.parentElement.setAttribute('data-vtsolar-va-row', '1');
                                }
                            } else if (el.children.length === 0 && /\d+(?:[.,]\d+)?\s*[Vv]\s*-?\d+(?:[.,]\d+)?\s*[Aa]/.test(txt)) {
                                el.setAttribute('data-vtsolar-va-combined', '1');
                                el.setAttribute('data-vtsolar-va-value', '1');
                                fixVoltAmpSpacing(el);
                            } else if (el.children.length === 0 && /^-?[\d.,]+\s*đ$/i.test(txt) &&
                                (!el.closest || !el.closest('[data-vtsolar-top-stat="1"]'))) {
                                el.setAttribute('data-vtsolar-savings-value', '1');
                            }

                            // G. "+ Thêm thiết bị" and Green Action Buttons
                            var isInteractive = tag === 'BUTTON' || tag === 'A' || el.getAttribute('role') === 'button' || style.cursor === 'pointer';
                            if (isInteractive && !el.hasAttribute('data-vtsolar-fab-plus') && !el.hasAttribute('data-vtsolar-fab-wrapper') &&
                                !el.hasAttribute('data-vtsolar-status-pill') && !el.hasAttribute('data-vtsolar-power-col') && (
                                upperTxt.indexOf('THÊM THIẾT BỊ') !== -1 ||
                                upperTxt.indexOf('THEM THIET BI') !== -1 ||
                                (hasGreenBg && rect.height <= 68 && rect.width <= winW * 0.85)
                            )) {
                                el.setAttribute('data-vtsolar-orange-btn', '1');
                                continue;
                            }

                            // H. Active Bottom Nav Tabs & Green Selected Icons/Labels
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

                            // I. Replace Remaining Green/Emerald/Teal Surfaces
                            if (hasGreenBg && !isChartSubtree(el) &&
                                !el.hasAttribute('data-vtsolar-status-pill') &&
                                !(el.closest && el.closest('[data-vtsolar-status-pill="1"]'))) {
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

                            // J. Convert Green Active Filter/Tab Text Outside Charts to Accent
                            if (isInteractive && isGreenOrTealRgb(textRgb) && !isChartSubtree(el)) {
                                el.setAttribute('data-vtsolar-green-accent', '1');
                            }

                            // K. Outer Page Backgrounds & Rounded Metric Cards (both Dark & Light source cards)
                            if (bgRgb && !isAlreadyThemedSurface(bgRgb) && !isChartSubtree(el)) {
                                var isBackdropColor = isDarkOrBlackBg(bgRgb) ||
                                    ((window.__vtsolarThemeMode === 'ash' || window.__vtsolarThemeMode === 'ice') && isLightOrWhiteBg(bgRgb));
                                if (isBackdropColor) {
                                    var isFullBackdrop = rect.width >= winW * 0.84 && (rect.height >= winH * 0.42 || tag === 'BODY' || tag === 'MAIN');
                                    var isScroller = (style.overflowY === 'auto' || style.overflowY === 'scroll') && rect.height >= winH * 0.42;
                                    if (isFullBackdrop || isScroller) {
                                        el.setAttribute('data-vtsolar-bg', '1');
                                        continue;
                                    }
                                }

                                var radius = parseFloat(style.borderTopLeftRadius) || 0;
                                var hasBorder = (parseFloat(style.borderTopWidth) || 0) > 0;
                                var isCardColor = isDarkOrBlackBg(bgRgb) || isTintedTileBg(bgRgb) ||
                                    ((window.__vtsolarThemeMode === 'ash' || window.__vtsolarThemeMode === 'ice') && isLightOrWhiteBg(bgRgb));
                                if (!isInteractive && rect.width >= 72 && rect.height >= 40 && rect.width <= winW * 0.96 &&
                                    (radius >= 8 || hasBorder || style.boxShadow !== 'none') &&
                                    isCardColor) {
                                    if (!el.hasAttribute('data-vtsolar-top-stat') &&
                                        !el.hasAttribute('data-vtsolar-subcard') &&
                                        !el.hasAttribute('data-vtsolar-fab-wrapper') &&
                                        !el.hasAttribute('data-vtsolar-status-pill') &&
                                        !el.hasAttribute('data-vtsolar-status-row') &&
                                        !el.hasAttribute('data-vtsolar-power-col') &&
                                        !el.hasAttribute('data-vtsolar-device-header') &&
                                        !el.hasAttribute('data-vtsolar-header-left') &&
                                        !el.hasAttribute('data-vtsolar-header-mid') &&
                                        !el.hasAttribute('data-vtsolar-header-divider') &&
                                        !el.hasAttribute('data-vtsolar-device-thumb-wrap') &&
                                        !el.hasAttribute('data-vtsolar-inverter-host') &&
                                        !el.hasAttribute('data-vtsolar-inverter-icon')) {
                                        el.setAttribute('data-vtsolar-card', '1');
                                        propagateSubcardToSiblings(el, winW);
                                    }
                                }
                            }
                        }

                        // L. Replace Inverter / MPPT device photos (Home cards + ENERGY FLOW) with themed SVG icon
                        detectAndReplaceInverterImages(winW);

                        // M. Clamp excessive (>90px) bottom padding on main scroll containers to 72px
                        var scrollTargets = document.querySelectorAll('main, #root, #app, #root > div, #app > div, #root > div > div');
                        for (var stIdx = 0; stIdx < scrollTargets.length; stIdx++) {
                            var scEl = scrollTargets[stIdx];
                            if (!scEl || scEl.hasAttribute('data-vtsolar-bottom-nav') || scEl.hasAttribute('data-vtsolar-bottom-nav-host')) continue;
                            var scStyle = window.getComputedStyle(scEl);
                            if (!scStyle) continue;
                            var pbVal = parseFloat(scStyle.paddingBottom) || 0;
                            if (pbVal > 90) {
                                scEl.setAttribute('data-vtsolar-compact-bottom', '1');
                            }
                        }
                        var mainEl = document.querySelector('main');
                        if (mainEl && document.querySelector('[data-vtsolar-bottom-nav="1"]')) {
                            var mStyle = window.getComputedStyle(mainEl);
                            var mPb = mStyle ? (parseFloat(mStyle.paddingBottom) || 0) : 0;
                            if (mPb > 82 || mPb < 60) {
                                mainEl.setAttribute('data-vtsolar-compact-bottom', '1');
                            }
                        }
                    }

                    window.__vtsolarScanDom = scanDom;

                    function scheduleScan() {
                        if (!window.__vtsolarThemeEnabled) return;
                        if (window.__vtsolarScanRaf) return;
                        window.__vtsolarScanRaf = window.requestAnimationFrame(function() {
                            window.__vtsolarScanRaf = null;
                            if (window.__vtsolarScanDom) {
                                window.__vtsolarScanDom();
                            }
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
                            if (window.__vtsolarThemeEnabled && window.__vtsolarScanDom) {
                                window.__vtsolarScanDom();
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
                    window.__vtsolarThemeMode = null;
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
                    // Restore original inverter images by removing injected SVG overlays
                    var svgIcons = document.querySelectorAll('[data-vtsolar-inverter-icon="1"]');
                    for (var s = 0; s < svgIcons.length; s++) {
                        if (svgIcons[s] && svgIcons[s].parentNode) {
                            svgIcons[s].parentNode.removeChild(svgIcons[s]);
                        }
                    }
                    document.documentElement.removeAttribute('data-vtsolar-theme');
                    document.documentElement.removeAttribute('data-vtsolar-themed');
                    var attrs = [
                        'data-vtsolar-bg',
                        'data-vtsolar-card',
                        'data-vtsolar-subcard',
                        'data-vtsolar-footer-row',
                        'data-vtsolar-footer-stat',
                        'data-vtsolar-footer-label',
                        'data-vtsolar-savings-card',
                        'data-vtsolar-savings-label',
                        'data-vtsolar-savings-value',
                        'data-vtsolar-device-header',
                        'data-vtsolar-header-left',
                        'data-vtsolar-header-mid',
                        'data-vtsolar-header-divider',
                        'data-vtsolar-status-row',
                        'data-vtsolar-device-thumb',
                        'data-vtsolar-device-thumb-wrap',
                        'data-vtsolar-inverter-img',
                        'data-vtsolar-inverter-host',
                        'data-vtsolar-status-pill',
                        'data-vtsolar-power-col',
                        'data-vtsolar-power-row',
                        'data-vtsolar-power-val',
                        'data-vtsolar-power-unit',
                        'data-vtsolar-hero',
                        'data-vtsolar-top-stat',
                        'data-vtsolar-top-stat-grid',
                        'data-vtsolar-stat-label',
                        'data-vtsolar-stat-value',
                        'data-vtsolar-va-card',
                        'data-vtsolar-va-columns',
                        'data-vtsolar-volt-amp-labels',
                        'data-vtsolar-volt-amp-leaf',
                        'data-vtsolar-va-row',
                        'data-vtsolar-va-volt',
                        'data-vtsolar-va-amp',
                        'data-vtsolar-va-value',
                        'data-vtsolar-va-combined',
                        'data-vtsolar-bottom-nav',
                        'data-vtsolar-fab-plus',
                        'data-vtsolar-fab-wrapper',
                        'data-vtsolar-orange-btn',
                        'data-vtsolar-mq-badge',
                        'data-vtsolar-active',
                        'data-vtsolar-green-accent',
                        'data-vtsolar-orange-dot',
                        'data-vtsolar-light-text',
                        'data-vtsolar-light-icon',
                        'data-vtsolar-ash-text',
                        'data-vtsolar-ash-icon',
                        'data-vtsolar-ice-text',
                        'data-vtsolar-ice-icon'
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
                            if (!el || isProtectedRoot(el) ||
                                el.getAttribute('data-vtsolar-promo-hidden') === '1' ||
                                el.getAttribute('data-vtsolar-vt-brand') === '1') continue;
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

    /**
     * Continuously replaces exact "MQ" (case-insensitive) header badge text with crisp bold "VT"
     * across ALL 3 theme modes (Xám sáng nổi, Xám tro 3D, and Web gốc).
     */
    fun replaceMqBadgeWithVt(webView: WebView) {
        val quotedBrandCss = JSONObject.quote(SolarThemeCss.VT_BRAND_BADGE_CSS)
        val script = """
            (function() {
                try {
                    var BRAND_STYLE_ID = 'vtsolar-vt-brand-style';
                    var BRAND_CSS = $quotedBrandCss;

                    function ensureBrandStyleTag() {
                        var head = document.head || document.documentElement;
                        if (!head) return;
                        var styleEl = document.getElementById(BRAND_STYLE_ID);
                        if (!styleEl) {
                            styleEl = document.createElement('style');
                            styleEl.id = BRAND_STYLE_ID;
                            styleEl.type = 'text/css';
                            head.appendChild(styleEl);
                        }
                        if (styleEl.textContent !== BRAND_CSS) {
                            styleEl.textContent = BRAND_CSS;
                        }
                    }

                    function isIgnoredTag(tag) {
                        return tag === 'HTML' || tag === 'HEAD' || tag === 'BODY' ||
                            tag === 'SCRIPT' || tag === 'STYLE' || tag === 'NOSCRIPT' ||
                            tag === 'META' || tag === 'LINK' || tag === 'TITLE' ||
                            tag === 'TEXTAREA' || tag === 'INPUT' || tag === 'OPTION' ||
                            tag === 'CANVAS' || tag === 'IMG';
                    }

                    function hasDescendantExactMq(el) {
                        var children = el.children;
                        if (!children || children.length === 0) return false;
                        for (var i = 0; i < children.length; i++) {
                            var child = children[i];
                            if (!child || child.nodeType !== 1) continue;
                            var cTxt = (child.textContent || '').trim().toUpperCase();
                            if (cTxt === 'MQ') return true;
                        }
                        return false;
                    }

                    function findCircularBadgeHost(el) {
                        var cur = el;
                        var best = el;
                        for (var depth = 0; depth < 4 && cur; depth++) {
                            var tag = cur.tagName;
                            if (tag === 'BODY' || tag === 'HTML' || tag === 'HEADER' || tag === 'NAV' || tag === 'MAIN') {
                                break;
                            }
                            var t = (cur.textContent || '').trim().toUpperCase();
                            if (t !== 'MQ' && t !== 'VT') break;

                            var rect = cur.getBoundingClientRect();
                            var style = window.getComputedStyle(cur);
                            if (rect.width > 0 && rect.height > 0 && rect.width <= 84 && rect.height <= 84) {
                                var radius = parseFloat(style.borderTopLeftRadius) || 0;
                                var hasBg = !!(style.backgroundColor &&
                                    style.backgroundColor !== 'transparent' &&
                                    style.backgroundColor !== 'rgba(0, 0, 0, 0)');
                                var hasBgImg = !!(style.backgroundImage && style.backgroundImage !== 'none');
                                var hasBorder = (parseFloat(style.borderTopWidth) || 0) > 0;
                                var isRounded = radius >= Math.min(rect.width, rect.height) * 0.35;
                                if (isRounded || hasBg || hasBgImg || hasBorder || tag === 'BUTTON' || tag === 'A') {
                                    best = cur;
                                }
                            }
                            cur = cur.parentElement;
                        }
                        return best;
                    }

                    function replaceNodeTextMqToVt(el) {
                        var replaced = false;
                        var walker = document.createTreeWalker(el, NodeFilter.SHOW_TEXT, null, false);
                        var tn;
                        while ((tn = walker.nextNode())) {
                            var raw = tn.nodeValue || '';
                            if (raw.trim().toUpperCase() === 'MQ') {
                                tn.nodeValue = raw.replace(/mq/i, 'VT');
                                replaced = true;
                            }
                        }
                        if (!replaced && (el.textContent || '').trim().toUpperCase() === 'MQ') {
                            el.textContent = 'VT';
                            replaced = true;
                        }
                        return replaced;
                    }

                    function scanAndReplaceMq() {
                        ensureBrandStyleTag();
                        if (!document.body) return;

                        // Re-tag previously converted VT badge hosts when switching between themes
                        var existingBranded = document.querySelectorAll('[data-vtsolar-vt-brand="1"]');
                        for (var b = 0; b < existingBranded.length; b++) {
                            var brandedEl = existingBranded[b];
                            if (!brandedEl || brandedEl.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            var bTxt = (brandedEl.textContent || '').trim().toUpperCase();
                            if (bTxt === 'MQ') {
                                replaceNodeTextMqToVt(brandedEl);
                            }
                            var rectB = brandedEl.getBoundingClientRect();
                            if (rectB.width > 0 && rectB.height > 0 && rectB.width <= 84 && rectB.height <= 84) {
                                if (window.__vtsolarThemeEnabled) {
                                    brandedEl.setAttribute('data-vtsolar-mq-badge', '1');
                                }
                            }
                        }

                        // Find any element whose trimmed textContent is strictly "MQ" (case-insensitive)
                        var nodes = document.querySelectorAll('*');
                        for (var i = 0; i < nodes.length; i++) {
                            var el = nodes[i];
                            if (!el || el.nodeType !== 1) continue;
                            if (isIgnoredTag(el.tagName)) continue;
                            if (el.getAttribute('data-vtsolar-promo-hidden') === '1') continue;

                            var txt = (el.textContent || '').trim();
                            if (txt.length !== 2 || txt.toUpperCase() !== 'MQ') continue;
                            if (hasDescendantExactMq(el)) continue;

                            var badgeHost = findCircularBadgeHost(el);
                            replaceNodeTextMqToVt(el);

                            if (badgeHost) {
                                badgeHost.setAttribute('data-vtsolar-vt-brand', '1');
                                if (el !== badgeHost) {
                                    el.setAttribute('data-vtsolar-vt-text', '1');
                                    el.removeAttribute('data-vtsolar-mq-badge');
                                }
                                var hostRect = badgeHost.getBoundingClientRect();
                                if (window.__vtsolarThemeEnabled && hostRect.width <= 84 && hostRect.height <= 84) {
                                    badgeHost.setAttribute('data-vtsolar-mq-badge', '1');
                                    badgeHost.removeAttribute('data-vtsolar-card');
                                    badgeHost.removeAttribute('data-vtsolar-subcard');
                                    badgeHost.removeAttribute('data-vtsolar-orange-btn');
                                }
                            } else {
                                el.setAttribute('data-vtsolar-vt-brand', '1');
                            }
                        }

                        // Universal v3.2 bottom-bar pin & scroll-container bottom-padding cleanup (all 4 themes)
                        var winW2 = window.innerWidth || 360;
                        var winH2 = window.innerHeight || 640;
                        var navCandidates = document.querySelectorAll('nav, footer, div');
                        var foundBottomNav = null;
                        for (var nc = 0; nc < navCandidates.length; nc++) {
                            var cand = navCandidates[nc];
                            if (!cand || cand.nodeType !== 1 || cand.getAttribute('data-vtsolar-promo-hidden') === '1') continue;
                            var cRect = cand.getBoundingClientRect();
                            if (cRect.width < winW2 * 0.55 || cRect.height < 36 || cRect.height > 140 || cRect.top < winH2 * 0.52) continue;
                            var cUpper = (cand.textContent || '').trim().toUpperCase();
                            var hits = 0;
                            if (cUpper.length >= 12 && cUpper.length <= 80) {
                                if (cUpper.indexOf('HOME') !== -1 || cUpper.indexOf('TRANG CHỦ') !== -1) hits++;
                                if (cUpper.indexOf('PLANTS') !== -1 || cUpper.indexOf('THIẾT BỊ') !== -1) hits++;
                                if (cUpper.indexOf('SUPPORT') !== -1 || cUpper.indexOf('HỖ TRỢ') !== -1) hits++;
                                if (cUpper.indexOf('PROFILE') !== -1 || cUpper.indexOf('CÁ NHÂN') !== -1) hits++;
                            }
                            if (hits >= 3) {
                                foundBottomNav = cand;
                                if (cand.tagName === 'NAV' || cand.tagName === 'FOOTER') break;
                            }
                        }
                        if (foundBottomNav) {
                            foundBottomNav.setAttribute('data-vtsolar-bottom-nav', '1');
                            var pNav = foundBottomNav.parentElement;
                            if (pNav && pNav.tagName !== 'BODY' && pNav.tagName !== 'HTML') {
                                var pNavStyle = window.getComputedStyle(pNav);
                                var pNavRect = pNav.getBoundingClientRect();
                                if (pNavStyle && (pNavStyle.position === 'fixed' || pNavStyle.position === 'sticky') &&
                                    pNavRect.height >= 36 && pNavRect.height <= 155 && pNavRect.width >= winW2 * 0.55) {
                                    pNav.setAttribute('data-vtsolar-bottom-nav-host', '1');
                                }
                            }
                        }

                        var layoutContainers = document.querySelectorAll('main, #root, #app, #root > div, #app > div, #root > div > div');
                        for (var lc = 0; lc < layoutContainers.length; lc++) {
                            var lcEl = layoutContainers[lc];
                            if (!lcEl || lcEl.hasAttribute('data-vtsolar-bottom-nav') || lcEl.hasAttribute('data-vtsolar-bottom-nav-host')) continue;
                            var lcStyle = window.getComputedStyle(lcEl);
                            if (lcStyle && (parseFloat(lcStyle.paddingBottom) || 0) > 90) {
                                lcEl.setAttribute('data-vtsolar-compact-bottom', '1');
                            }
                        }
                        var mainNode = document.querySelector('main');
                        if (mainNode && foundBottomNav) {
                            var mainStyle = window.getComputedStyle(mainNode);
                            var mainPb = mainStyle ? (parseFloat(mainStyle.paddingBottom) || 0) : 0;
                            if (mainPb > 82 || mainPb < 60) {
                                mainNode.setAttribute('data-vtsolar-compact-bottom', '1');
                            }
                        }
                    }

                    window.__vtsolarReplaceMqToVt = scanAndReplaceMq;

                    function scheduleMqScan() {
                        if (window.__vtsolarMqRaf) return;
                        window.__vtsolarMqRaf = window.requestAnimationFrame(function() {
                            window.__vtsolarMqRaf = null;
                            if (window.__vtsolarReplaceMqToVt) {
                                window.__vtsolarReplaceMqToVt();
                            }
                        });
                    }

                    scanAndReplaceMq();

                    if (!window.__vtsolarMqObserver) {
                        window.__vtsolarMqObserver = new MutationObserver(function() {
                            scheduleMqScan();
                        });
                        window.__vtsolarMqObserver.observe(document.documentElement, {
                            childList: true,
                            subtree: true,
                            characterData: true
                        });
                    }

                    if (!window.__vtsolarMqInterval) {
                        window.__vtsolarMqInterval = window.setInterval(function() {
                            if (window.__vtsolarReplaceMqToVt) {
                                window.__vtsolarReplaceMqToVt();
                            }
                        }, 400);
                    }
                } catch (e) {}
            })();
        """.trimIndent()

        webView.evaluateJavascript(script, null)
    }
}
