/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [90,178,133,200], b = [160,129,31,233], c = [17,153,74,221], e = [31,164,221,208];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("indkkf.=A4XmY/CSVUeRmOpNzrGaIX1vPzBisSCuOyHhDVv3gWo"), omdb: d("23z9el.=UaUsXMPPfLX"), firebase: { apiKey: d("9687s4.VhxCaWvTqegtd1D3Gb9k39vQE/DQh5GFcCUyfkQLspPr9fgWHQ//"), projectId: d("lmmtgs.vjMqCj2SqJMs") }, opensubs: { key: d("uabehs.=MN7/zPQmFEq49p6iWM6qcttGJLoUKi/EfQkmjOroGTf"), user: d("btu95f.==wM3z/Krubb"), pass: d("rqf3k1.9CzIHD1YzGSw7qNlXqxG") }, football: d("b92vnv.=s4MCX9aC6K5pQYlH39V5EjPavbH1d8mDTS9IPousFmr"), apifootball: d("1ifuu0.=w/n67TAYWZ4wt7EQJeunN0fu3e+RvWsD9VhfUUwPFUi"), trakt: d("tb466a.==wcBgjywcleYeC9PcShBnJ2TZI1GRFfF4jbm5tam+velUSgHrOm5jBCT4e+"), youtube: d("l5hmkq.ChOIM30I5et+4IFcsy0pZgPKea7qv5lz7PopQaMH51+kKUPffL9J"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("oihkew./Kopop7nl4HMQICIF5vq1HAGjbDM97VuVXXPV6AfD7Fp/Rv+Nd2J918cm0VbASST+P8IrrQFtp/4UPej9NQgP8ro8fmJDQ6y"), clientSecret: d("3cnizk.=4GfGSkkgNPT+TGGhET5EC6u8G9avH3suFOmIJOHO9UcOveC") } };
})();
