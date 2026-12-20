/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [78,106,52,239], b = [63,235,221,90], c = [16,65,28,33], e = [154,132,75,38];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("jobcco.=4EJNn4JFszZuhIz4VZ40VP0JjEjYulPqcd1SK9t6T+d"), omdb: d("awp15a.=c4LbEL4G2uD"), firebase: { apiKey: d("s1fbyo.3s501OvBTJGfjE154JK+OYCGRj5QNJs/qPMLi/J77hR0B3nRW4W9"), projectId: d("82ziji.zdpIMvn63Vut") }, opensubs: { key: d("s7yi0.=sPG8BuI5ptGcm0ZMyPakz3Ru2F0ZQLvoehbyqpQbnVF"), user: d("xjgtgx.==gKfgZmG842"), pass: d("tepvmt.fV9vldtw6PhI39BWlAls") }, football: d("1jf3a4.=EZXLbJL0QKLNi0qsHmLzOJIzGZWWwO/bDVPTCLMK12k"), apifootball: d("twei0.=sWmHXKwCu60yzCME2rYGvwfr+R2dEp+2yGdb6NDTqgT"), trakt: d("onadff.==QmRZRK4mLXIvvJVZ+O07lkRx6Kf0/j2DwxQ8rE20uhaEiRLnNZtDQxxUKw"), youtube: d("8bkta1.e6EgibfJpnppD/czA4VytV4PtQl1hU7qzxis+K7r5pg2grWZQ20c"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("5d8kpe.oCLh/4jfc6ouB12BejcwStfuh33nsAh7ABP74KXTNs+rJsJNpa2tZJlR9BBdozDeyqeHQvtUNd3mwGi2hx2dtLDqK4cVMH1H"), clientSecret: d("hoq4am.=E7T0YvsLLcjeEEI0exqOgjwCsuA4OlQXKXXfrkKhL6JevjA") } };
})();
