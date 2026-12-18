/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [105,207,148,41], b = [46,245,96,206], c = [211,10,13,238], e = [83,193,188,247];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("o4p981.=04wf/3YyZYpz9Rok/pLlCb77nQLJETrt3emVCInsyYK"), omdb: d("z8oy05.=IbGB9Mx3o4t"), firebase: { apiKey: d("ta5liu.MMUEdcQS1YjtZNRLscgxpRx6sLDRfDS4lGMEH74b+1Y/kllwPlKp"), projectId: d("v90jk0.WExmHwbf1HDP") }, opensubs: { key: d("o4v4pa.=QWe5rbmH6Xq48IksKI7zyDXrqEGZdOT5Wh81lfUongL"), user: d("pms06f.==QhxRcLXgnw"), pass: d("6t7pn3.lPAjLbVDxz8XfXjlt1t8") }, football: d("awzaf6.=crhbHnHiXvLWHyaX69MvVfBslvhc2LRj5WVK/5H4EQ6"), apifootball: d("oqzdi3.=M5xUoOMmuCA1IxiZnrKIH0UsPIrJgl4k1a5bbP3xlJp"), trakt: d("q0j0xq.==Qb9rxFu7Y3IW+5120X4hjfkLHZhGtNGFvC96nfcq+QokKInQhnvwdG4qTQ"), youtube: d("titjfd.qQ4Dw4zD9qVQ/cmq4UCpYew0KSm+CfRcF08LIEpHuiB09XkZv2AR"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("dvk82d.sXn24+DTJBD3SHpgbOIsLMS4cIwuezT/XERs6yxgKknKvedY44Vel2yn44oyjYdIQOBYUnNE0ShaKxuhK2T2P2GwFZ5GewVx"), clientSecret: d("6nmces.=saPIidahsxN03oL0BwuGKbIiwJhmZ7MOqBmZpitHHkVpnQP") } };
})();
