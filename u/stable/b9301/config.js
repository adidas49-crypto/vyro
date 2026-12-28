/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [62,100,35,144], b = [16,152,28,163], c = [167,56,166,56], e = [82,181,120,189];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("vzusbs.=80r7pZvFlLHNHM/kq7EPiJUMOgLlMFr9PDH6hMvwNZ7"), omdb: d("gfuip.=MJdIy7GHo2n"), firebase: { apiKey: d("85v7sl.ZhS/f73W65se9Vqa/1dxB7QD1Q0wLC/8zrsE3qD+D9rH4ZmDqrVG"), projectId: d("p2y1j.y6IFBmNH5+Ga") }, opensubs: { key: d("jxd5it.=gSOjSzCn7d7Czx+W+toUxrRzp1E7kJ2qTuCb6uXWnDC"), user: d("3v7arv.==Q9cPqkViPW"), pass: d("2txavb.g5CMvVRd9FL0mtZFXFG0") }, football: d("ay2je9.=sRfjODZgBvOO1WGkw+nt0E5ofdsDClKn3Xo02v82O9f"), apifootball: d("90tslx.=QtikvzJSO/kZquUlPBZL9RNZ2ZInjmKyR0xrt2yGE7y"), trakt: d("3sxwti.==AxCMLEe7gQ4dpFnwhY7PSkTUS8X6CRgV2HeR65V0DjY3c5DeGbcwIlljIB"), youtube: d("mkmmad.WrFo/LIptfyU6l1GPVM/iUUzxARY3/isD81mwMuKuD35vzO8yQaw"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("vl87dl.vSTji7/g3rkAq3+Xu1Z6mzAR1AIP/02X5dLZpcZmK7En6Ov6Q2J3W63HwdaM1IaizPM7559DhB1NTIXjMapBFAVRmCC24A6+"), clientSecret: d("tc8aru.=4Jqbxe9wbwWEeR33zasuDdZJNaVy2YE2ft8ygHRWPg+irpL") } };
})();
