/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [126,136,72,33], b = [62,56,1,137], c = [204,4,214,93], e = [179,102,140,230];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("gptsq3.=4U+2cMigpO9ThHeCbPGCq6OsxKjQg55dmk2K33NSf2a"), omdb: d("ctmlcq.=86nnNj1Bhd/"), firebase: { apiKey: d("6a3fd9.QejeAWPdkQG2wK2l8Mg85tayTTIy7T5aDJXZhAKcVw2g/cMLhdgt"), projectId: d("922tr5.yVl1CDiN4oTz") }, opensubs: { key: d("4xshmr.=QN8+oZXlrk1qdfBE45tDD/v81v8oxwDKziRkJyZc/nJ"), user: d("zhkyfx.==AOQ8DW52EU"), pass: d("8kzh00.jk+IYfDnBfccYpskpmpC") }, football: d("44nxfj.=gjDZQ9H11fQZZo9uDC+m9WKOu4cibaBn8rtDvewT8p/"), apifootball: d("6u33jp.=wNfIJi83IDGp+FhCFh/qSKqVtZiWOtuxtDMwndRpCEQ"), trakt: d("s6rznc.==QlTkaNz7GAzUTMacCtp18Zipchn3Y/hXaEux5YZm326Ae3OhhnQIqGblnn"), youtube: d("3u6nmb.bCAOLVO5cq4rByqEAMQak0NABJ+dSEf8blBUP0GThnUL1FCOaMRz"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("2eabd0.MVD9ob+YgrR2Pl1pIDY/KYQ8ojmu0zlFY4PrCk75n3MpZnQiuY0Xk5vFSiAh0ovAkH42Lrar/PEWR8kMRGilaWA+E/BfUs38"), clientSecret: d("66gxig.=kQeskEeEfd/mHhsHk/f6odpIvBMJhVYQkHfYtXTwsFCsdBh") } };
})();
