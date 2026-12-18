/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [66,238,200,37], b = [156,211,50,112], c = [190,129,24,194], e = [162,191,68,143];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("60h41p.=It0Tfwe5x7BN1/C7TW5m3uaPvIzB4+b1aANULLJQ+lN"), omdb: d("8g1j19.=QEW6pXY3TEV"), firebase: { apiKey: d("qltm4d.uCkNY5eS63xaRwrOTARPlnYf/o77M5S8XaNFYdi2XFqdYnWv83LN"), projectId: d("f3575t.befVsHFyu9Oh") }, opensubs: { key: d("1vpz4z.=Mp1nFsMXUAw4POV4N2COzPfqaZBBI8JUlncPjpbJ1Fr"), user: d("885l4m.==w5y0xrtF5m"), pass: d("8q9gwh.kGI3SDXbzgTBjsVMuGhE") }, football: d("p69u8y.=Ey60JcJT7+/NGUDZ0jQDUFS2TbYXs7gf4YqHrKr8ltj"), apifootball: d("ko7hvb.=o07UJZvzXSXTOn2Tcc02JCKablFt3+ZPmTs6DyGiUD1"), trakt: d("6mb15.==QU5TxWJ1k1wGwaRxy+GRsjDjHpE7D5kWX9HuKpHlTnZU4ULlxHIE1R7/QI"), youtube: d("31kecs.8KBmWULMcy8Bgk92BeS2ID6fYKjynoXc+JbSkcPgBsDKBatFFYRz"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("3dm4vy.wTObmmQwPpQPAlp/XnkkHiGP8S5ChnoaH/cUoqxXn1DGb5+3hLh9bBxM5mGzHDlOQ5vGNMelCkGkbCg6VH8mpy6Mh7SiGWqf"), clientSecret: d("1pfu1d.=cpBrzLT6gKRZyCWog+YAiy/RkPY2ubAr/7meqx1QgfNZEg7") } };
})();
