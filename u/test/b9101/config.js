/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [243,125,1,113], b = [162,186,56,52], c = [112,190,45,246], e = [82,32,43,96];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("wej69j.=AtWVSkXbk1QDtqffJ/PuHh+ONjpjZIfhbn8KdD1y0Ys"), omdb: d("fp9vkg.=ALp5fVFDLRR"), firebase: { apiKey: d("mqv5co.X0fq7mVl7KTfoGDtK5KB9X0Ei9rvtbxVykoRVeBNpn37D6c5Xese"), projectId: d("wv43nw.GfUig0E+Z0v1") }, opensubs: { key: d("p04e9k.=0+Y+TaQj55NhmD8jzcFz0Q1k7RHaNswe7/EWOZaEjHB"), user: d("nqmwlh.==woMIyzKPdG"), pass: d("vnu2qg.Ft6ae/hKa35futGFuYxt") }, football: d("jahfzh.=Qw4AuGtkJqGSxBSYyyAPgz1S5Q64QHc18I9gteLrqHf"), apifootball: d("cwqput.=YLJ1OMUmVB5mFANroY9cigXYHaiCbZlc4r3HtNHBDhE"), trakt: d("k9ikno.==wLDypDONFAKSFo3dbjg2KTd3X5RwuSq0bgEINoegpY60yid68/xLDEBon/"), youtube: d("j0a8jd.Oh9z+NVKikVyzk83EVB+il9hHgipqSphxHTA6fBsMfpB91hOVgB+"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("egsf3n.C3UL/1wpXqUf0NmwIcf9ECqz7G+TpxCm8hesIc6huH/h/WWn9hWvVDzSe80bivf7bMdUMDWYLX7odvPTAEQ3+4Eel626xXOL"), clientSecret: d("oz637c.=sNhV9KXvj1KlKaH76dZ5yTVE8RxWovJSaUXhiXiuZx1oHsO") } };
})();
