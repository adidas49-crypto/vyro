/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [123,219,213,28], b = [141,100,251,85], c = [164,82,73,223], e = [228,75,217,109];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("n3xi4b.=AEXXaXFdt724EEaJVjUlvnouBfl3PnWSL0Qbe15m3Eo"), omdb: d("ylgc0d.=8jyuDYnCmWw"), firebase: { apiKey: d("9y0yeo.RHnbnzrdG80g9EX5Pexv9fy6Chj0d4hE2AhVCReNJoL74dcIBDf6"), projectId: d("per7np.ffZDSp1L3kdP") }, opensubs: { key: d("95osgr.=43HEjOleVMaV7wHxKrbu/+GeGWpJiLLwiZOm3IChrO5"), user: d("tj8pjy.==Q4h0KAj+et"), pass: d("xev376.t+AXyalmqUhN8i1mPr2k") }, football: d("f1tlxj.=EmsSUTxO7fhXtHDS1XoVT4vxBTA1q9B6nfRilAXVi/h"), apifootball: d("wyppab.=45M4RSk0KIQKXi0Y/uGcElfqVVWD0Rj1/YQACoKYWtj"), trakt: d("r276cd.==AUjqEdKgUjsvlQ3k5U0hCJuyeflpgKYRQPVU4AYiIzy/huXknVvlIovkTF"), youtube: d("nu9kf7.PwF0KzwYMUkCuYfUhup/tdjChA6W12SFXdkAtiUa+K1L3UI+3lyX"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("guya30.O3rlKvS4OAzD4OglTlYfcL+Oe8ZEsXHEVL0Au3eBRL1TKMZRwZxLOv0gO9RH7Bf/MyMPyxzOfdwjw+DoQifqeknwQa+2EaCn"), clientSecret: d("cxdpcj.=QAml0jOqZoVXtYaamvFOMijEG0NX2BEHM2NymKDneaAlSus") } };
})();
