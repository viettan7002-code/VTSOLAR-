package com.example.webview

import android.webkit.WebView

/**
 * Targeted, height-bounded JS/CSS helper exclusively for `solariot.net` pages:
 * 1. Hides ONLY the small "Số liệu ước lượng" notice card using strict safety guards:
 *    - Scans `div, p, span` containing `"Số liệu ước lượng"` with short text (`innerText.length < 350`).
 *    - Climbs at most 2 parent levels (`parentElement`) and applies `display: none !important`
 *      ONLY when the candidate box strictly satisfies `offsetHeight > 40 && offsetHeight < 220`
 *      and `innerText.length < 350` (never touches Energy Flow or Statistics containers).
 * 2. Conceals the small top-left SolarIOT round icon (`visibility: hidden`) underneath the native
 *    46dp circular `VT` button without shifting the header title or touching dashboard content.
 */
object SolarIotPageInjector {

    fun installAndClean(webView: WebView) {
        webView.evaluateJavascript(SOLAR_IOT_SAFE_SCRIPT, null)
    }

    private const val SOLAR_IOT_SAFE_SCRIPT = """
(function() {
  try {
    var host = (window.location && window.location.hostname || '').toLowerCase();
    if (host !== 'solariot.net' && !host.endsWith('.solariot.net')) {
      return;
    }

    var STYLE_ID = 'vtsolar-solariot-safe-style';
    var styleEl = document.getElementById(STYLE_ID);
    if (!styleEl) {
      styleEl = document.createElement('style');
      styleEl.id = STYLE_ID;
      styleEl.textContent = [
        '[data-vtsolar-hidden-iot-logo="1"] {',
        '  visibility: hidden !important;',
        '  opacity: 0 !important;',
        '  pointer-events: none !important;',
        '}',
        '[data-vtsolar-safe-notice-hidden="1"] {',
        '  display: none !important;',
        '}'
      ].join('\n');
      (document.head || document.documentElement).appendChild(styleEl);
    }

    function normalizeText(str) {
      return (str || '').replace(/\s+/g, ' ').trim();
    }

    function isProtectedContainer(el) {
      if (!el || el.nodeType !== 1) return true;
      var tag = (el.tagName || '').toLowerCase();
      if (tag === 'body' || tag === 'html' || tag === 'main' || tag === 'header' || tag === 'nav' ||
          el.id === 'root' || el.id === 'app') {
        return true;
      }
      if (el.querySelector && el.querySelector('canvas')) return true;
      var lower = normalizeText(el.innerText || '').toLowerCase();
      if (lower.indexOf('tiết kiệm') !== -1 ||
          lower.indexOf('sản xuất') !== -1 ||
          lower.indexOf('tiêu thụ') !== -1 ||
          lower.indexOf('bật sạc ac') !== -1 ||
          lower.indexOf('khối pin') !== -1 ||
          lower.indexOf('trực tiếp') !== -1 ||
          lower.indexOf('solar iot') !== -1) {
        return true;
      }
      return false;
    }

    function isSafeNoticeCard(el) {
      if (!el || el.nodeType !== 1) return false;
      if (isProtectedContainer(el)) return false;
      var text = normalizeText(el.innerText || '');
      if (text.length === 0 || text.length >= 350) return false;
      if (text.toLowerCase().indexOf('số liệu ước lượng') === -1) return false;
      var h = el.offsetHeight;
      return h > 40 && h < 220;
    }

    function hasDeeperMatchingElement(el) {
      if (!el || !el.querySelectorAll) return false;
      var children = el.querySelectorAll('div, p, span');
      for (var i = 0; i < children.length; i++) {
        var ch = children[i];
        var txt = normalizeText(ch.innerText || '');
        if (txt.length > 0 && txt.length < 350 && txt.toLowerCase().indexOf('số liệu ước lượng') !== -1) {
          return true;
        }
      }
      return false;
    }

    function hideSmallEstimatedNoticeCard() {
      var nodes = document.querySelectorAll('div, p, span');
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        if (!el || el.getAttribute('data-vtsolar-safe-notice-hidden') === '1') continue;

        var rawText = normalizeText(el.innerText || '');
        if (rawText.length === 0 || rawText.length >= 350) continue;
        if (rawText.toLowerCase().indexOf('số liệu ước lượng') === -1) continue;

        // Start from the deepest matching div/p/span so climbing <= 2 levels hits the exact notice box
        if (hasDeeperMatchingElement(el)) continue;

        // Check self (level 0), parent (level 1), and grandparent (level 2) with strict height < 220px guard
        var bestTarget = null;
        var cursor = el;
        for (var depth = 0; depth <= 2 && cursor; depth++) {
          if (isSafeNoticeCard(cursor)) {
            bestTarget = cursor;
          }
          cursor = cursor.parentElement;
        }

        if (bestTarget && bestTarget.getAttribute('data-vtsolar-safe-notice-hidden') !== '1') {
          bestTarget.setAttribute('data-vtsolar-safe-notice-hidden', '1');
          bestTarget.style.setProperty('display', 'none', 'important');
        }
      }
    }

    function concealTopLeftSolarIotLogo() {
      var bodyText = normalizeText(document.body ? document.body.innerText : '').toLowerCase();
      if (bodyText.indexOf('solar iot') === -1) return;

      var nodes = document.querySelectorAll('header img, header svg, header div, div img, div svg');
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        if (!el || !el.getBoundingClientRect) continue;
        if (el.getAttribute('data-vtsolar-hidden-iot-logo') === '1') continue;

        var rect = el.getBoundingClientRect();
        if (rect.width < 28 || rect.width > 66 || rect.height < 28 || rect.height > 66) continue;
        if (rect.top < 0 || rect.top > 95 || rect.left < 0 || rect.left > 42) continue;

        var txt = normalizeText(el.innerText || el.textContent || '');
        if (txt.length > 4) continue;

        var tag = (el.tagName || '').toLowerCase();
        if (tag === 'button') continue;
        if (el.closest && el.closest('button')) continue;

        var isGraphic = (tag === 'img' || tag === 'svg') ||
          (el.querySelector && (el.querySelector('img') || el.querySelector('svg')));
        if (!isGraphic) continue;

        el.setAttribute('data-vtsolar-hidden-iot-logo', '1');
      }
    }

    function runSafeSolarIotCleanup() {
      hideSmallEstimatedNoticeCard();
      concealTopLeftSolarIotLogo();
    }

    runSafeSolarIotCleanup();
    setTimeout(runSafeSolarIotCleanup, 250);
    setTimeout(runSafeSolarIotCleanup, 900);

    if (!window.__vtsolarIotSafeObserverInstalled && document.body && typeof MutationObserver !== 'undefined') {
      window.__vtsolarIotSafeObserverInstalled = true;
      var debounceTimer = null;
      var observer = new MutationObserver(function() {
        if (debounceTimer) clearTimeout(debounceTimer);
        debounceTimer = setTimeout(runSafeSolarIotCleanup, 100);
      });
      observer.observe(document.body, { childList: true, subtree: true });
    }
  } catch (e) {}
})();
"""
}
