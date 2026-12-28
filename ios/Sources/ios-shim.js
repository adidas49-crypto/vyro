/* VYRO on iPhone/iPad: runs before the app's own scripts.
   1) window.NativePlayer: the same player interface the Android build has, backed by VLC's engine in the app
      (the video is drawn under the page; VYRO's own controls, progress, tracks and subtitles sit on top).
   2) Requests to other sites go through the app (like on Android and TVs, where pages are not limited by CORS). */
(function () {
  if (window.__vyroIOS) return; window.__vyroIOS = 1;
  var R = document.documentElement; R.classList.add('ios');
  var post = function (c, a) { try { window.webkit.messageHandlers.np.postMessage({ c: c, a: a === undefined ? null : a }); } catch (e) {} };
  var st = { p: 0, d: 0, s: '0x0', t: '[]' };
  window.__iosNP = function (o) { for (var k in o) st[k] = o[k]; };
  window.NativePlayer = {
    exo: function () { return true; }, setEngine: function () {}, setNet: function (t) { post('net', String(t || '')); },
    open: function (u, ms) { st = { p: 0, d: 0, s: '0x0', t: '[]' }; R.classList.add('npon'); post('open', { u: String(u), ms: +ms || 0 }); },
    play: function () { post('play'); }, pause: function () { post('pause'); },
    stop: function () { R.classList.remove('npon'); post('stop'); },
    seekTo: function (ms) { ms = Math.max(0, +ms || 0); st.p = ms; post('seek', ms); },
    position: function () { return st.p; }, duration: function () { return st.d; },
    tracks: function () { return st.t; }, size: function () { return st.s; },
    selectTrack: function (i) { post('sel', +i); }, deselectTrack: function (i) { post('desel', +i); },
    setMode: function (m) { post('mode', String(m)); }, setSpeed: function (r) { post('speed', +r || 1); },
    full: function () {}, mini: function () {}
  };
  // copying text and opening links in Safari (used by Google sign-in)
  window.IOSBridge = { copy: function (s) { post('copy', String(s)); }, openUrl: function (u) { post('openUrl', String(u)); } };
  // requests to other sites: through the app
  var P = 'vyro://app/__p?u=';
  var px = function (u) {
    try { var s = String(u); if (/^https?:\/\//i.test(s)) return P + encodeURIComponent(s); } catch (e) {}
    return u;
  };
  var O = XMLHttpRequest.prototype.open;
  XMLHttpRequest.prototype.open = function () { var a = [].slice.call(arguments); a[1] = px(a[1]); return O.apply(this, a); };
  if (window.fetch) {
    var F = window.fetch;
    window.fetch = function (r, o) {
      if (typeof r === 'string' || (r && r.href && !r.url)) return F.call(this, px(String(r)), o);
      try { if (r && r.url && /^https?:/i.test(r.url)) return F.call(this, new Request(px(r.url), r), o); } catch (e) {}
      return F.apply(this, arguments);
    };
  }
  // VYRO's phone and tablet design (the same sizing the Android build uses: 900 wide upright, wider sideways).
  // Done here, not in app.js, so it keeps working after VYRO updates itself.
  var orient = function () {
    var vp = document.querySelector('meta[name=viewport]'); if (!vp) return false;
    var land = window.matchMedia('(orientation: landscape)').matches;
    var sw = Math.max(1, screen.width || innerWidth), sh = Math.max(1, screen.height || innerHeight);
    var ratio = land ? Math.max(sw, sh) / Math.min(sw, sh) : 1;
    var C = R.classList; C.add('portrait'); C.remove('nvx'); C.remove('tvui'); C.toggle('land', land);
    var base = Math.round(900 * Math.sqrt(Math.max(1, Math.min(sw, sh) / 412)));
    var w = land ? Math.round(base * Math.min(ratio, 2.4)) : base;
    var c = 'width=' + w + ', user-scalable=no, viewport-fit=cover';
    if (vp.getAttribute('content') !== c) vp.setAttribute('content', c);
    try { if (window.__heroBg) window.__heroBg(); } catch (e) {}
    return true;
  };
  if (!orient()) {
    var mo = new MutationObserver(function () { if (orient()) mo.disconnect(); });
    mo.observe(R, { childList: true, subtree: true });
  }
  document.addEventListener('DOMContentLoaded', orient);
  window.addEventListener('orientationchange', function () { setTimeout(orient, 50); });
  try { window.matchMedia('(orientation: portrait)').addListener(function () { setTimeout(orient, 50); }); } catch (e) {}
  var css = function () {
    var s = document.createElement('style');
    s.textContent = 'html.npon, html.npon body, html.npon body.playing { background: transparent !important; }';
    (document.head || R).appendChild(s);
  };
  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', css); else css();
})();
