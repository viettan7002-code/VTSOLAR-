package com.example.webview

import android.webkit.WebView

/**
 * Targeted DOM/CSS cleanup exclusively for `solariot.net` pages:
 * 1. Hides the large estimated-metrics disclaimer card ("Số liệu ước lượng...",
 *    "Biến tần không có CT...", "Biến tần này không có bộ đếm điện năng...",
 *    "Không dùng để đối soát hoá đơn") with `display: none !important; margin: 0 !important; padding: 0 !important;`
 *    so the Energy Flow card slides cleanly upward directly under the `TECH 3KW` status bar.
 * 2. Conceals the original top-left SolarIOT round icon (`visibility: hidden`) while keeping
 *    its flex slot so the native 46dp circular `VT` button covers it cleanly without shifting
 *    the "Solar IOT" title or "Giám sát điện mặt trời thông minh" subtitle.
 */
object SolarIotPageInjector {

    fun installAndClean(webView: WebView) {
        webView.evaluateJavascript(SOLAR_IOT_CLEANUP_SCRIPT, null)
    }

    private const val SOLAR_IOT_CLEANUP_SCRIPT = """
(function() {
  try {
    var host = (window.location && window.location.hostname || '').toLowerCase();
    if (host !== 'solariot.net' && !host.endsWith('.solariot.net')) {
      return;
    }

    var STYLE_ID = 'vtsolar-solariot-cleanup-style';
    var styleEl = document.getElementById(STYLE_ID);
    if (!styleEl) {
      styleEl = document.createElement('style');
      styleEl.id = STYLE_ID;
      styleEl.textContent = [
        '[data-vtsolar-hidden-notice="1"] {',
        '  display: none !important;',
        '  margin: 0 !important;',
        '  padding: 0 !important;',
        '  height: 0 !important;',
        '  min-height: 0 !important;',
        '  max-height: 0 !important;',
        '  border: 0 !important;',
        '  overflow: hidden !important;',
        '}',
        '[data-vtsolar-hidden-iot-logo="1"] {',
        '  visibility: hidden !important;',
        '  opacity: 0 !important;',
        '  pointer-events: none !important;',
        '}'
      ].join('\n');
      (document.head || document.documentElement).appendChild(styleEl);
    }

    var NOTICE_PATTERNS = [
      'số liệu ước lượng',
      'so lieu uoc luong',
      'biến tần không có ct',
      'bien tan khong co ct',
      'biến tần này không có',
      'bien tan nay khong co',
      'không có bộ đếm điện năng',
      'khong co bo dem dien nang',
      'không báo công suất lưới',
      'khong bao cong suat luoi',
      'không dùng để đối soát hoá đơn',
      'không dùng để đối soát hóa đơn',
      'khong dung de doi soat hoa don'
    ];

    function normalizeText(str) {
      return (str || '').replace(/\s+/g, ' ').trim().toLowerCase();
    }

    function matchesNoticeText(text) {
      if (!text || text.length < 14 || text.length > 650) return false;
      for (var i = 0; i < NOTICE_PATTERNS.length; i++) {
        if (text.indexOf(NOTICE_PATTERNS[i]) !== -1) return true;
      }
      return false;
    }

    function containsProtectedSection(el) {
      if (!el) return true;
      var tag = (el.tagName || '').toLowerCase();
      if (tag === 'body' || tag === 'html' || tag === 'main' || el.id === 'root' || el.id === 'app') {
        return true;
      }
      var txt = normalizeText(el.innerText || el.textContent || '');
      if (txt.length > 650) return true;
      if (txt.indexOf('bật sạc ac') !== -1 ||
          txt.indexOf('điện áp lưới') !== -1 ||
          txt.indexOf('công suất sử dụng') !== -1 ||
          txt.indexOf('tổng dung lượng') !== -1 ||
          txt.indexOf('trực tiếp') !== -1 ||
          txt.indexOf('solar iot') !== -1) {
        return true;
      }
      if (el.querySelector && el.querySelector('canvas')) return true;
      return false;
    }

    function hideNodeHard(el) {
      if (!el || el.nodeType !== 1) return;
      el.setAttribute('data-vtsolar-hidden-notice', '1');
      el.style.setProperty('display', 'none', 'important');
      el.style.setProperty('margin', '0', 'important');
      el.style.setProperty('padding', '0', 'important');
    }

    function hideEstimatedNoticeBoxes() {
      var candidates = document.querySelectorAll('div, section, aside, article, p');
      for (var i = 0; i < candidates.length; i++) {
        var el = candidates[i];
        if (!el || el.getAttribute('data-vtsolar-hidden-notice') === '1') continue;
        if (containsProtectedSection(el)) continue;

        var text = normalizeText(el.innerText || el.textContent || '');
        if (!matchesNoticeText(text)) continue;

        // Climb to the outermost disclaimer card container without touching the TECH 3KW bar or Energy Flow diagram
        var target = el;
        var parent = target.parentElement;
        while (parent && !containsProtectedSection(parent)) {
          var parentText = normalizeText(parent.innerText || parent.textContent || '');
          if (!matchesNoticeText(parentText)) break;
          // Ensure parent does not wrap unrelated sibling widgets
          var rect = parent.getBoundingClientRect ? parent.getBoundingClientRect() : null;
          if (rect && rect.height > 320) break;
          target = parent;
          parent = target.parentElement;
        }

        hideNodeHard(target);

        // If the immediate wrapper only held this notice box (leaving empty padding/gap), hide it too
        var wrap = target.parentElement;
        if (wrap && !containsProtectedSection(wrap)) {
          var hasOtherVisibleChild = false;
          for (var c = 0; c < wrap.children.length; c++) {
            var ch = wrap.children[c];
            if (ch !== target && ch.getAttribute('data-vtsolar-hidden-notice') !== '1') {
              var cs = window.getComputedStyle ? window.getComputedStyle(ch) : null;
              if (!cs || (cs.display !== 'none' && cs.visibility !== 'hidden')) {
                hasOtherVisibleChild = true;
                break;
              }
            }
          }
          if (!hasOtherVisibleChild) {
            hideNodeHard(wrap);
          }
        }
      }
    }

    function concealTopLeftSolarIotLogo() {
      // Only conceal the small top-left brand icon next to "Solar IOT" (never on login form if absent)
      var bodyText = normalizeText(document.body ? document.body.innerText : '');
      if (bodyText.indexOf('solar iot') === -1) return;

      var nodes = document.querySelectorAll('header img, header svg, header div, div img, div svg, div');
      for (var i = 0; i < nodes.length; i++) {
        var el = nodes[i];
        if (!el || !el.getBoundingClientRect) continue;
        if (el.getAttribute('data-vtsolar-hidden-iot-logo') === '1') continue;
        var rect = el.getBoundingClientRect();
        if (rect.width < 28 || rect.width > 66 || rect.height < 28 || rect.height > 66) continue;
        if (rect.top < 0 || rect.top > 95 || rect.left < 0 || rect.left > 42) continue;

        var txt = normalizeText(el.innerText || el.textContent || '');
        if (txt.length > 4) continue;

        // Avoid hiding buttons that contain settings/back controls
        var tag = (el.tagName || '').toLowerCase();
        if (tag === 'button') continue;
        if (el.closest && el.closest('button')) continue;

        // Target the rounded logo box (img, svg, or icon container holding img/svg)
        var isGraphic = (tag === 'img' || tag === 'svg') ||
          (el.querySelector && (el.querySelector('img') || el.querySelector('svg')));
        if (!isGraphic) continue;

        el.setAttribute('data-vtsolar-hidden-iot-logo', '1');
      }
    }

    function runCleanup() {
      hideEstimatedNoticeBoxes();
      concealTopLeftSolarIotLogo();
    }

    runCleanup();
    setTimeout(runCleanup, 250);
    setTimeout(runCleanup, 900);

    if (!window.__vtsolarIotCleanerInstalled && document.body && typeof MutationObserver !== 'undefined') {
      window.__vtsolarIotCleanerInstalled = true;
      var debounceTimer = null;
      var observer = new MutationObserver(function() {
        if (debounceTimer) clearTimeout(debounceTimer);
        debounceTimer = setTimeout(runCleanup, 80);
      });
      observer.observe(document.body, { childList: true, subtree: true, characterData: true });
    }
  } catch (e) {}
})();
"""
}
