/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [111,43,233,231], b = [250,43,61,234], c = [91,243,231,37], e = [56,37,41,15];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("ji6j03.=wWdqwwbo8QV9zToxmVKgwT1XXhLzENaGvoeVZdtlmW2"), omdb: d("q2jacd.=wjtOmTB6f4g"), firebase: { apiKey: d("7ljy2o.G9yokMi0bImq+SEAfAnhT5qsAVJ9+TiMhaAdSOcEPhyHozJKR84A"), projectId: d("t4bedw.gUg5sRqJ6aqi") }, opensubs: { key: d("n2zh5g.=E8K+YD1OrgndrAr+EFXwlhE+TPYmv6erGlGzQhW26ci"), user: d("iit7db.==AbIg5p07D2"), pass: d("ic7s5j.AP43+jfikODZCkjJPFaK") }, football: d("ydi8mi.=k8KJ8fCjZ+vBRhK6qV//2sk6oTSqPMnTXTW9r+CgkNC"), apifootball: d("ycnylm.=kOnDupydviNiL0/BPYJ9tv42QC06mVn3mKDGS1ll4RC"), trakt: d("93vfop.==wy9EUAgdLa+hwWK56qJD+ubUZi3zIjDKN+v+e/Ix5Dk6Yoh33A1a6PKDty"), youtube: d("l4sjgw.QdpgoK3fg4hjXfbpr/zDVFl0OYctaU9D8WdAHhDaAL60893ksTj/"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("uy0xyi.XjRe5B5uRLaTmsEvIbyFoAqFYk0BJndkJ50Nx1eGvIl+Q/lNk3xHsJ/3r6A8FqliBt9bF3MjB7QnRUGjBMnVo8CGwxjFC0JI"), clientSecret: d("47b4d3.=c12lRSiQfmf1HZdzIAyr9J3ASpk+lucHhvwls4Y6nBuCsyL") } };
})();
