/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [248,102,234,47], b = [30,191,174,47], c = [78,22,127,61], e = [44,5,215,82];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("vff7b8.=MrXs+qLXvKk/GtEbKC96SsjD+4b5KG2RJQOU3TB+Rrf"), omdb: d("id7khb.=oIDP/tiPWmi"), firebase: { apiKey: d("keusrp.Siqb2BBkNoX8KzWuMavzWxevgTEjX1qJoERfm7uO7q4F0w1sZk3d"), projectId: d("6qc5df.isjCIKSIizsr") }, opensubs: { key: d("5xbhbw.=A2OW74U5V1m+J2UMPIW7+vHycYPlUCXJ45aMhHrqUVa"), user: d("19bm3t.==g0NuX693Rr"), pass: d("n6hkr7.T9irQW7Hlwwi75CIKpMU") }, football: d("46c6l4.=cx03Enu/vbnUOsh3a0DOSEbHCEmEfGq7I+9quW5bo1T"), apifootball: d("4gtscr.=4+kdL8AOx+6+/+QX0lUKlYj5jVN0d4GdhkDvv2TQuKw"), trakt: d("ei920m.==QvqGMccUXaBZrgKxUffg3F7SH0BE9nenDuywCe2gn6WtibuhvIVR1gzHwj"), youtube: d("trdvto.RndIQmIPqyzEHYNyN6I7EVGkl1y0PZE9qBup9j753e0/fZzTSVIP"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("wubb7n.k6LMbhuV0jYqvuiHV3QVkM+SPFsgGK0Rk4bpWj1KS4SE2xGaAY1u6opXGVowzO28F1TWK/UmTs8yymn5cZDHQSIWFSJhnIWe"), clientSecret: d("q27r1c.=QG4AHaukTi+kx4tule4/k1Q41K3ni5ORZMcfeLhXIYvoNUO") } };
})();
