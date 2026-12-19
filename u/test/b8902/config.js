/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [119,152,73,229], b = [153,145,38,71], c = [81,62,182,198], e = [96,193,105,171];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("bsqu73.=cUvWF8NiXeVJD0/u9GB/7QON92489CJa8YrUnxHHgNF"), omdb: d("kci913.=UMitbgUxu8p"), firebase: { apiKey: d("ifsarh.ljsGiMOcC5uLEguHtEnyPMBU7CoGBMHnYIrGqTyINfdHfLdeyX8j"), projectId: d("1jy7l9.xsQfrhqhB0hX") }, opensubs: { key: d("9bwe2c.=IWWLFTkYFaRIWTjW5keCDJ0SajFK7zBkmaOaCODZNYC"), user: d("p7slol.==A0GgbADNIA"), pass: d("9i3xry.BOcJgHR5Ugh25X8oN/Dx") }, football: d("e4wiun.=gcK4ur7NbeRMT8ybJsYtvlvPTzrGl7ZEe3roow5R7il"), apifootball: d("2buc9m.=w5Z/U4bPmsf3/XNzahgxjdzWa5TndTTz1TSsIbr1+j9"), trakt: d("xqktzz.==g6J6bmKe6D33IUzo5A+M3qxLKHPT0F5xmEmLwhO5xF3T/vEcgMQE96Y8xd"), youtube: d("w7975e.Xxp/aS8zqsH7q5kuBS7p2B1MK/1WiGMaETeFznfPtIEJJeQ3qH2l"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("r85nl5.Et9ExSjsiVEtyI3HTUzmZnruohzI28lVgqPjW3K81OWAAdVQrgkLuisxxJYW6bt/6PkNtQFiPZeqS1Q6j89uMNNCYeKRISdx"), clientSecret: d("45clfb.=UPAqCei8EwkRGGEjLBkuzVeB9NT7gktgxwjhJxS7a2jhcwY") } };
})();
