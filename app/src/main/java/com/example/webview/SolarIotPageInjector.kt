package com.example.webview

import android.webkit.WebView

/**
 * Ultra-lightweight helper exclusively for `solariot.net` pages:
 * - NEVER applies `display: none` to any content `div`, card, Energy Flow diagram, or chart.
 * - Only conceals the small top-left SolarIOT round brand graphic (`visibility: hidden`)
 *   underneath the native 46dp circular `VT` button so the button covers it cleanly without
 *   shifting the "Solar IOT" title or touching any dashboard content.
 */
object SolarIotPageInjector {

    fun installAndClean(webView: WebView) {
        webView.evaluateJavascript(SOLAR_IOT_VT_LOGO_SCRIPT, null)
    }

    private const val SOLAR_IOT_VT_LOGO_SCRIPT = """
(function() {
  try {
    var host = (window.location && window.location.hostname || '').toLowerCase();
    if (host !== 'solariot.net' && !host.endsWith('.solariot.net')) {
      return;
    }

    var STYLE_ID = 'vtsolar-solariot-vt-logo-style';
    var styleEl = document.getElementById(STYLE_ID);
    if (!styleEl) {
      styleEl = document.createElement('style');
      styleEl.id = STYLE_ID;
      styleEl.textContent = [
        '[data-vtsolar-hidden-iot-logo="1"] {',
        '  visibility: hidden !important;',
        '  opacity: 0 !important;',
        '  pointer-events: none !important;',
        '}'
      ].join('\n');
      (document.head || document.documentElement).appendChild(styleEl);
    }

    function normalizeText(str) {
      return (str || '').replace(/\s+/g, ' ').trim().toLowerCase();
    }

    function concealTopLeftSolarIotLogo() {
      var bodyText = normalizeText(document.body ? document.body.innerText : '');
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

    concealTopLeftSolarIotLogo();
    setTimeout(concealTopLeftSolarIotLogo, 250);
    setTimeout(concealTopLeftSolarIotLogo, 900);

    if (!window.__vtsolarIotLogoObserverInstalled && document.body && typeof MutationObserver !== 'undefined') {
      window.__vtsolarIotLogoObserverInstalled = true;
      var debounceTimer = null;
      var observer = new MutationObserver(function() {
        if (debounceTimer) clearTimeout(debounceTimer);
        debounceTimer = setTimeout(concealTopLeftSolarIotLogo, 100);
      });
      observer.observe(document.body, { childList: true, subtree: true });
    }
  } catch (e) {}
})();
"""
}
