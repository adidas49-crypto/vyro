/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [239,220,177,131], b = [70,145,16,217], c = [198,80,18,119], e = [49,46,137,51];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("mxkqv5.=c+s6w8lrIC3May05uoQjpoK6EG5WuYlklFlLZrL6uzY"), omdb: d("kifvuv.=ogZGfsekFDu"), firebase: { apiKey: d("tbsymz.hnK8ymmtEfOxH2xfP38ravYLfu77WuHUOXJb86bu9uMb3ZsgryOH"), projectId: d("rs0e2g.j7jRxfOVs3Re") }, opensubs: { key: d("dnbyrs.=MHRGvjH9CUP5DBffthXwRp8QYDypSW5NUcz2X9h6rNY"), user: d("f0on2j.==AiprUfS2yG"), pass: d("3hi7xs.H1Yb8vHWKnM39/clLuNS") }, football: d("gnn2r0.=Ea6U9LVZ0EAEPBb2hKRk3FTjP5AoqmOagBXUK+bDTnT"), apifootball: d("proq8h.=Y17yKmq9v1bj/f16N4N4lL559OaS6iSxid4c38r9+ON"), trakt: d("bfgegx.==giW4JxTaauoLJKTQa5Ohp1AjYfehZlV4XFjGahGAj2e8XXE8Q+HUNBCJy5"), youtube: d("qdldsf.JwYDT1/X+yWXamQm22pfTRFuTS1KEDIxjoeyEPITC4NVeXnpMh8+"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("41oxiz.XVdiB6+zVmKBjeVh5zsI0t7sTrwNZw5AwYQNLQ2RAM5maRfBL1Gn3Iyhuns9kM/Udas40nHtpnGg4Qmskfb2b8qeRu23u3Za"), clientSecret: d("t7k4ph.=cFY9VnJWiqrmJyETnH7fBMQpAaDtKXz6WqyM/DtjYeR+8ht") } };
})();
