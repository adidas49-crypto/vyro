/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [218,235,79,97], b = [241,42,39,188], c = [108,245,35,141], e = [247,213,2,219];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("e2ptrl.=soio1r6US6L4tBAh13pwJWi0GcAvrsTCN/5DU9xL3US"), omdb: d("ykemg1.=UWO9EvVFLoQ"), firebase: { apiKey: d("dj18av.WLFu6lWXuRQD9L/UnJj7fPlkZ7Xc2jxE2Z2ecWEyio8VEePwuFjg"), projectId: d("w6e4yc.jDcnSTQ6a9Dl") }, opensubs: { key: d("7vx54l.=sY/NdGyt5YP/lBb2VOjOyPVtLpF/z/UouKjfimqwgW8"), user: d("t1xu9t.==ARD/0Ihz+M"), pass: d("10vlck.ClVFFpzk+BKrqPyv45G4") }, football: d("22b3g6.=g0J2lTTChfAll5w8QSPQnfl7rSE2wFBssu5yDz3evFC"), apifootball: d("4zvx74.=4EEYszd5fCc2ixusR3MwjbVjoU3IsRRDfNoW9/4ixDs"), trakt: d("ayz8m2.==wuW5eXxYpMsyRw6t4Gus7V2fyFPHtIXQ2fSicxD6lG6yuNajM6gzBgKlDt"), youtube: d("wiquq7.CZ55TMlRiFDIYRVjvOxX8CLLQ1BCM6x7AretZLrXVNFFQRNaxmZX"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("g7y0xq.f08ojPX6KeZUVhmU4k7JfARHLOikoXWxkIeS0Q+kmLTGtjJEycuH6MstE69TmOMCRoAl2s+UAXWFFGWbagos6EFpbWqYQ9Lj"), clientSecret: d("xseua9.=8kIRYhKMpj/5WNkHJKNJHa3wI7pSHsmtdaJEHsfSIA+G0T1") } };
})();
