/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [160,69,142,99], b = [112,108,78,44], c = [125,241,250,236], e = [25,63,50,11];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("o5a86a.=46y7eL/xmxBX3LFFntZuI4S/KlmotJxjxd4Yu+fjt5d"), omdb: d("m7ivye.=E79brYFd/Kz"), firebase: { apiKey: d("5pafqc.dsnt3oTgS019jCDm85Chau+PQnKzjG/0yVTIWefztCj62WRraIDY"), projectId: d("8es530.udAzGDQuhHQu") }, opensubs: { key: d("hz6y39.=MRmnNQ7t1E/7NJc/fRUJo5kbV9XHDjVWERP6f5hpsif"), user: d("jpl3qu.==wMcAYV6Qvf"), pass: d("rgwew2.EhrhuZ/GT5qubskJDlZT") }, football: d("bbl3d1.=cBouw4JwGscjbhKdArNY9AyAn/Of09uszutGf9TNXaj"), apifootball: d("mpm66l.=82oxnDaARiDDSx51vnjNCWBy8x87JZbpoEOACa6xgVd"), trakt: d("z9c61n.==Q05jGYbogXRtzWXxHFErsAiLJBl4Afavwt9lsKYtzsP+M0+MgyU8I3uugx"), youtube: d("de9sdw.7v0K/KvigQaTIby/Ec0fVmzP8IxwONmW+IevI/2i5jMvrSJZIsvc"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("n6402z.yfjn2gEJ1ihlTeBIPs3Lzf2kmlFCsWsFZwX87WZ4d7azYEzxxN/OdLL/4XvpczjQBSiMtEKLNjQJ656PiAjaShoA+pLLl95L"), clientSecret: d("dtjkb3.=0Harmng/ccW6DIcMs9RuKZK0H3UQCywgezJkzWcbSrw1nGs") } };
})();
