/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [125,105,240,43], b = [70,221,176,152], c = [92,240,66,67], e = [89,209,38,16];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("guq9zx.=UaZxrscpuIfJtzGOSECP0IKrSwwx4kaDe4+T2hg2Omj"), omdb: d("zdfr1r.=ANMeBh0P2ms"), firebase: { apiKey: d("sr8cg3.++m49VnVQoDh8yiDUhZFooda/Bljldn7I7wxkQyHlcXANhOTPZdG"), projectId: d("m10gcb.NFyM3MYOuTom") }, opensubs: { key: d("3x4vrh.=8xI8cdYzieTtYhHX2kMNXQfkV3XcnwY0uOK6Ax2DIHe"), user: d("jvauhc.==wmo/4Hpubw"), pass: d("hr7zqs.bfFGBgcqG8391YUUIsuK") }, football: d("4c5p4e.=YdIKk7CGjvyPEikYe6j2AKFBL2A93sP3SUIy2TQi6qz"), apifootball: d("6oejpa.=AJP6ui1RiRInNIHjPqWK0UE/h3Twu1skcimsuuIFZZL"), trakt: d("56k214.==gTk2SryGDMrBYk0J2EtNdEwa4taEp3aFYeAGgorpCgyd3VeHNk30JqXr3k"), youtube: d("rbxjhg.NMY79rn1uv8QAUrnFMqhWR/GM5xOWBKcEzOJxdZdb/zxcbcNb9aD"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("ml1j6x.v+/5Vc+9mnI8MOTodiVuJw7B9CA85s8W5dSqR9gaA4DL9sgWr4pcShILeCFmxEQkudgS61K3iYqh/kkIH+Uye+vYJQX/Fu04"), clientSecret: d("ftg2sh.=451Zw2Aoet08Ke9+YkDZsuao9SAa1RTiCnSAp5DdxlkTzju") } };
})();
