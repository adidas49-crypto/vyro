/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [215,72,139,62], b = [159,193,26,181], c = [90,210,245,160], e = [150,132,227,174];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("6l05v0.=sWZpdv63lbtEPhQT7WM+tvDKVdFnlZI7gmC2Ugzte3M"), omdb: d("jwx6i8.=owZWq+qXwEj"), firebase: { apiKey: d("ugdjb1./8Dg8Vm4CUycSczm/boyR/6XhirQ/uNK3BCj4FiRCHYMZtZGsuNX"), projectId: d("lqkg6u.7t472lAMHVdl") }, opensubs: { key: d("wjnw4e.=M2WFPOgEcV2CZtc6y9/VZ6fCxIGT6BOvszPHkEqAmVX"), user: d("bo56q2.==wlL0o7OKBQ"), pass: d("7607mk.Iqq7LsGwAim1DnS5cdA2") }, football: d("p1pbf8.=sjQHBy9bsCMwX6xIni+fSxIVNjbwWlm+tOxSsXTSpPm"), apifootball: d("m34x4n.=I6pbTqxH5I8FDUniGVP0T4rsmT4T9xR/L6JodLBvheo"), trakt: d("u3ld9d.==w/aOcSDi20tY3T8VCgyyvXjXDqkY/YwpU2pZtrEWlqCuC/hdctYmbH9d5n"), youtube: d("3anee3.+gxWFn+tMVHZ3vD3w0p5VrMlK6F+4e80HVcDI5yTaxyym6QhOfkP"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("8ofa3m.8a7by6atnnzBcRka2pt4s00VFmnakccdMT3CmuUGdo4jk3ClgHpwflngYgE0AzFpEf90JAQv5zm2yAEWbH+aWe1p33k9xjRM"), clientSecret: d("4y8ejo.=IMUACMufAEh5foR+BncnBvSAPbvvGGr62f+bmoFyhsIDQNz") } };
})();
