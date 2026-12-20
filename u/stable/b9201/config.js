/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [144,138,139,4], b = [208,35,19,44], c = [193,121,210,114], e = [80,132,24,102];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("25sp07.=4EQCvkfr8KtAEpIvSwJuN9QyrW040i9rqejdu2giruK"), omdb: d("j8lagk.=ExIDI+fYjUF"), firebase: { apiKey: d("8om8ye.rUfkAfBr9LKhSMV8SnyirpwZVI0gxcOCnuB82w66M3NQiwhinhZw"), projectId: d("v1yqa0.k1V0ugXK/zxe") }, opensubs: { key: d("fay4fe.=Uz5l+WGOIjqgQGt6OujYsaGvoR3o8q7dFR82EUTNymB"), user: d("q5g2lc.==gc5bY7DE8m"), pass: d("f7r6up.I+Im8k9ayRXohYnNzSQY") }, football: d("8twv02.=IKA5HETHIM9UntDRbvF1BdvwWwXz4oqP+ud8wihyGuL"), apifootball: d("h6bjiz.=wDEJsrMb+Y4/Ilm1B90dgvxvqTV/ipun0czlzHpljZf"), trakt: d("c8rczm.==AKqXUPogebooB9xg1W+4ECE5JjwGlX/0qr8KLoosmXwVNQ5rlyrp2T5WRD"), youtube: d("482qph.e8v5Nje8x/kEf/nccljdcKY6LWECo7uvGQWl0LFBe64Rh9C6Zq/P"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("xl63do.6PCu4nSLGsfO3yRw6sylxusDwVRVDsHeoRVl0QIX1gAiTGbWBVll5FzXJc9JJsV3zw1vSDGkf4avEmM5GqgB+hGwq8hBUijA"), clientSecret: d("la25qe.=wLzQGOiD3FG8QjDkQxb5CbrzxdEyu4uo2AMxQ29DnKAHbiX") } };
})();
