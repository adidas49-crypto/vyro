/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [161,255,145,207], b = [159,246,25,27], c = [240,95,225,50], e = [6,191,50,1];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("g9mwe3.=UYea5/dwgfiFrHEzKM8rOl40iCHMAYiyd2mq6Q3eK/n"), omdb: d("jpiyjv.=Ak31Aa/bx4X"), firebase: { apiKey: d("gaez.9T7lN995ekfUOtAgXj6f7VDhwQ9GIRqar1YT/p4vKc5Z5j2Eof0h"), projectId: d("exls7g.DhAE4m6rKx9B") }, opensubs: { key: d("856tfl.=AE1W59MkOsF8k9vLoSlLQQ0p+lafqfvBjN2/lzVNCzz"), user: d("jc9pue.==wY7hocEgRV"), pass: d("bx0jbk.y8RYn376uzPlqCYb2lRb") }, football: d("uac309.=wRrrSEjjKPIhSC8U+1tCSxubSrskkFZmUpzroyLg7Qt"), apifootball: d("9d737i.=4sgVr+0f1xkVhlk2fk4n6j0u+hN1b6LoMa1OPeGpOG+"), trakt: d("rwehr3.==wVBqRS0KarGoFN7JZjPxPkSnaMugUuRsa1LAQsIDxBUvLYJ3dhjj+GfcgY"), youtube: d("hetef2.1ztAuijUUjotog4LzPp5g0J9fc3qNlYzu2C+98S3m6do+/9a99jE"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("871jbc.Ge/r3Vr0Ku+JYMIcEOSHEaGIwBUbSqJiFF5dkVV4k4eAmlKnPScaaguFgI5n2NjmoAl+xohb/j0344NbIgpcjfW0smk2MK60"), clientSecret: d("cbeih1.=wOGVazdIqXunzAdXuGTTpPiMyd1dzi5Dn9FKgldh7+73/4p") } };
})();
