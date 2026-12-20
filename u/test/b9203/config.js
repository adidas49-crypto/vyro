/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [32,72,22,20], b = [238,153,31,162], c = [240,139,208,74], e = [235,224,117,200];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("ky0ues.=85sYUy4ydr5KBu/ElDuRmvLWS7MBnprQxLNH5bIJ+TB"), omdb: d("xrxuvo.=EYsI39GcsVl"), firebase: { apiKey: d("19qkgr.Sf9uxSRoc/jYE/C4LB43/4OqPU2Y8otmcIKAlf7Jg8LS6mAH6nHG"), projectId: d("6qaaaw.lwyUOSNrs5Or") }, opensubs: { key: d("ydy8on.=4Z5In1Uo3iWCatTZcSScKjRFi1DVm83IVFzpXR/cu6U"), user: d("lm441k.==gDtkpVT2wT"), pass: d("f7p2rz.dK99tsF+l/x+cRcq/zea") }, football: d("144ia7.=4E0I1QNoTCo/MivLn1MB2N9ZcC9BqiIqPrnabpL66jY"), apifootball: d("k62hm7.=sh5/YeQsSvTJ2KhEt8QE0CNJLYfUgQbtyU1HPS0KrpF"), trakt: d("ufg1ie.==Qp5u4ZDKQYELozyVclCnE2YON3GC2Hf1wjY7WVaFXmWYxP7sMXLKnKceAb"), youtube: d("2p8wg4.tV8len2NF68mjkTs83llhanE3gdfhp216GjNY/ow9X4HnN4F9I33"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("rw8lf2.aEbsrM+add/Oca+zT3VanKYdLCIMwrAjA+glm+toBFgu9t2vzawC9Ig44z5rIrYc97AJQlB7SBf3WMU6GUtvNqxT4uIgSnMA"), clientSecret: d("ejg9oj.=sO4ofwlbnLSvaT56eZo7/NwGaI5Reb7gTbgG0WrS6U/syac") } };
})();
