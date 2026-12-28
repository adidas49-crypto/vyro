/* VYRO start-up (build 87): runs the newest VERIFIED update of VYRO's web part when one is stored on this device, otherwise
   the version that came with the app. Updates are downloaded, signature-checked and stored by the app itself (Settings → Check
   for updates); this file only chooses between them. A stored version that fails to start twice is dropped, and the previous
   one (or the built-in one) runs instead. Plain ES5. */
(function () {
  var SEQ = 9302;   // the built-in version's number (set by the build)
  var JS = ['qrcode.js', 'avatars.js', 'prayer.js', 'config.js', 'i18n.js', 'sources.js', 'app.js'], CSS = 'style.css';
  var done = false, ls = window.localStorage;
  window.VYRO_BUILTIN_SEQ = SEQ;
  function load(srcOf, cssHref, seq) {
    window.VYRO_SEQ = seq;
    var link = document.getElementById('mainCss'); if (link && cssHref) link.href = cssHref;
    var i = 0;
    (function next() {
      if (i >= JS.length) return;
      var s = document.createElement('script'); s.src = srcOf(JS[i++]); s.async = false;
      s.onload = next; s.onerror = next; document.body.appendChild(s);
    })();
  }
  function builtin() { if (done) return; done = true; load(function (n) { return n; }, '', SEQ); }
  function stored(b) {
    if (done) return; done = true;
    var url = function (n) { return URL.createObjectURL(new Blob([b.files[n] || ''], { type: n === CSS ? 'text/css' : 'application/javascript' })); };
    try { ls.setItem('vyro.bootTry', JSON.stringify({ seq: b.seq, n: ((JSON.parse(ls.getItem('vyro.bootTry') || 'null') || {}).seq === b.seq ? ((JSON.parse(ls.getItem('vyro.bootTry')) || {}).n || 0) : 0) + 1 })); } catch (e) {}
    load(url, url(CSS), b.seq);
  }
  // the app says it started properly
  window.__vyroBootOk = function () { try { ls.removeItem('vyro.bootTry'); } catch (e) {} };
  // build 88.1: slow TVs need longer than 0.9 s to read the stored update (Samsung lost that race on every start). Wait up to
  // 4 s; and if the timer still wins, a waiting update is promoted anyway, so the next start runs it.
  setTimeout(builtin, 4000);   // storage that doesn't answer never holds up the start for long
  try {
    var rq = indexedDB.open('vyro-upd', 1);
    rq.onupgradeneeded = function () { rq.result.createObjectStore('s'); };
    rq.onerror = builtin;
    rq.onsuccess = function () {
      var db = rq.result, tx, g;
      try { tx = db.transaction('s', 'readwrite'); g = tx.objectStore('s').get('state'); } catch (e) { return builtin(); }
      g.onerror = builtin;
      g.onsuccess = function () {
        var st = g.result, late = done; if (!st) return builtin();
        var bad = st.bad || {}, ch = false, tr = null;
        try { tr = JSON.parse(ls.getItem('vyro.bootTry') || 'null'); } catch (e) {}
        // the last stored version did not finish starting twice: it is dropped
        if (tr && st.act && tr.seq === st.act.seq && tr.n >= 2) { bad[st.act.seq] = 1; st.act = st.prev || null; st.prev = null; ch = true; try { ls.removeItem('vyro.bootTry'); } catch (e) {} }
        // a downloaded update starts now (a fresh start of the app)
        if (st.pend && !bad[st.pend.seq] && (!st.act || st.pend.seq > st.act.seq)) { st.prev = st.act || null; st.act = st.pend; st.pend = null; ch = true; }
        // the app itself was updated to something newer than what is stored: the stored copies are not needed any more
        if (st.act && st.act.seq <= SEQ) { st.act = null; st.prev = null; ch = true; }
        st.bad = bad;
        if (ch) { try { tx.objectStore('s').put(st, 'state'); } catch (e) {} }
        if (late) return;   // the built-in version already started; the change above takes effect next time
        if (st.act && st.act.files && st.act.files['app.js'] && !bad[st.act.seq]) stored(st.act); else builtin();
      };
    };
  } catch (e) { builtin(); }
})();
