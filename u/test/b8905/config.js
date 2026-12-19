/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [113,19,172,245], b = [229,71,199,247], c = [196,186,161,37], e = [162,119,132,21];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("27xsyb.=sqxwu/QOowbGW4u3SjrjPTlLEZmAITIwcvngwAUCOQO"), omdb: d("2852yj.=4lpnrg/8Nvw"), firebase: { apiKey: d("x1t37b.ahZ1mA3LzxStYOHVj6wY3X62rIlBPKEMWSivEe0OTo+B7U7cbvlD"), projectId: d("ef7dzg.W6mprjD1lst0") }, opensubs: { key: d("ai365h.=MUZeUiHh172pfcQT+KoqYC2vORBlsVKQM6kaIXMQpCq"), user: d("ecd7jb.==gKbkqdID2I"), pass: d("6mr4te.A7JWJJoqdXw10xei4GYG") }, football: d("yzjjdn.=IImSUFZ8YlXYMfuRAAMuhFj2ynieYxaHiTPK1xnAL8L"), apifootball: d("ct7r6e.=oAwKirhegftKSwv2qbPURI90opni9DN3Hpw0qqNyCTW"), trakt: d("getbp1.==wVkQvVdngcgO6W/LbRxjsl5JpJruQ8aTO+SD5TiAzdJ0kKoonIv2boLFMj"), youtube: d("9lohhl.+cwaQpyP/A2FAOdPoMtrUmEvn6MO+fFIvfECoJdgClWlJkawIneH"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("7ie7u3.rkeceRH3p2ewi97EkURaW/FHPg4r5Yedtx+V8POVauI7alGK40fLYUXt+0DZ+43wYyb6w2WssoNyco3fR1WEQzbjt0EH4iRX"), clientSecret: d("du2zvs.=sHL4T/V6Oq9PbLrpMhcGoZ+RaiKe3GruEG6fwJzsrpNrpSg") } };
})();
