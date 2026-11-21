/* VYRO Stream Browser: looks at the page's own video elements and the media files it has loaded.
   Read-only: it changes nothing on the page, and nothing is sent anywhere. The app reads the list with
   evaluateJavascript (there is no JavaScript bridge a website could call). */
(function () {
  var K = '__vyroStreamBrowser';
  if (!window[K]) {
    var found = {}, mse = false, n = 0;
    var add = function (u, how, h) {
      try {
        if (!u || typeof u !== 'string') return;
        if (u.indexOf('blob:') === 0) { mse = true; return; }     // Media Source Extensions: the real addresses come from requests
        var a = document.createElement('a'); a.href = u; u = a.href;
        if (!/^https?:\/\//i.test(u) || u.length > 4096) return;
        if (!found[u]) { if (n >= 300) return; n++; found[u] = { how: how, h: 0 }; }
        if (h > found[u].h) found[u].h = h;
      } catch (e) {}
    };
    var scan = function () {
      try {
        var vs = document.querySelectorAll('video, video source');
        for (var i = 0; i < vs.length; i++) {
          var v = vs[i], h = v.videoHeight || 0, how = v.tagName === 'VIDEO' && !v.paused ? 'playing' : 'element';
          add(v.currentSrc, how, h); add(v.getAttribute('src'), 'element', h);
        }
      } catch (e) {}
      try {
        var es = performance.getEntriesByType('resource');
        for (var j = 0; j < es.length; j++) if (/\.(m3u8|mpd|mp4|m4v|webm)(\?|#|;|$)/i.test(es[j].name)) add(es[j].name, 'page timing', 0);
      } catch (e) {}
    };
    window[K] = {
      list: function () { scan(); var o = []; for (var k in found) o.push([k, found[k].how, found[k].h]); return JSON.stringify({ mse: mse, items: o }); }
    };
    try {
      var t = 0;
      new MutationObserver(function () { clearTimeout(t); t = setTimeout(scan, 400); })
        .observe(document.documentElement, { childList: true, subtree: true, attributes: true, attributeFilter: ['src'] });
    } catch (e) {}
    try { document.addEventListener('playing', function (e) { var v = e.target; if (v && v.tagName === 'VIDEO') add(v.currentSrc, 'playing', v.videoHeight || 0); }, true); } catch (e) {}
  }
  return window[K].list();
})();
