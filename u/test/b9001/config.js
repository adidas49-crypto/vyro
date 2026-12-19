/* VYRO build configuration. Keys are stored scrambled and only put back together in memory. */
(function () {
  var a = [218,201,190,184], b = [143,128,137,1], c = [145,231,99,195], e = [121,249,148,38];
  function u(p, i) { return (p[i] | (p[i + 1] << 8) | (p[i + 2] << 16) | (p[i + 3] << 24)) >>> 0; }
  function d(v) {
    try {
      var at = v.indexOf('.'), salt = parseInt(v.slice(0, at), 36), raw = atob(v.slice(at + 1).split('').reverse().join(''));
      var x = (u(b, 0) ^ salt) >>> 0, y = u(e, 0), z = u(a, 0), w = u(c, 0), o = [];
      for (var i = 0; i < raw.length; i++) { var t = (x ^ (x << 11)) >>> 0; x = y; y = z; z = w; w = (w ^ (w >>> 19) ^ t ^ (t >>> 8)) >>> 0; o.push(String.fromCharCode(raw.charCodeAt(i) ^ (w & 255))); }
      return decodeURIComponent(escape(o.join('')));
    } catch (er) { return ''; }
  }
  window.MYTV_CONFIG = { tmdb: d("80ox57.=s9evCZ94SYXqxVJJnoyB0KF0GItpVFgvhGk15cwWg38"), omdb: d("g1g033.=AUrZ/i7NkQ7"), firebase: { apiKey: d("mxyzrl.e4Pc2/SstygxyDQ0OjC1dzvEA+mKUz9JYfIDsUYGb/1RREGybqAE"), projectId: d("dr6lvf.Or//thnTuu6B") }, opensubs: { key: d("isfoem.=EwKOBMmVwQzfUf+lO2DhZ0tMlmOQVMV35kC1Yi07MSn"), user: d("hzgtr2.==wo5JM9djAa"), pass: d("3527w6.8v2oUUVhPx6aeXkL4w8x") }, football: d("igbiqc.=0ggMwa1OI7KJi9nbl4astlnYdHa4PdDY0F5PiH9hOEE"), apifootball: d("uh5kxb.=45HyA71zj8sV3Sndre/gYevq4jTgao49KZJvU8O9eNC"), trakt: d("lg8zbu.==AognRGI5Sd53BA13pqLaEW20lSwYIpEIOGhcl5fcpOeK36CsL1xJlb0SeL"), youtube: d("rv7ric.oIuTtrx1/ikHf3ULszSZmxEyoxZdg2VILehMA0fILHZtMo2N2Ufv"), trailerFeed: "", trailerPage: "https://adidas49-crypto.github.io/vyro/yt.html", updBase: "https://adidas49-crypto.github.io/vyro/u/", google: { clientId: d("v8t9yl.kpmJKRGrHy4cFpdCLyJIEAA5C7MaIZFvp7glZA4muBsVKfiJEk0CwfWOzA62qTHrQgpPjAlyLbG6zEupmFswNOqlyMVD2Nez"), clientSecret: d("eylutf.=wBWbumCl7y52GgaCk5QVF8jmRkKMZjTRQ6UkCe1TSJRLL7f") } };
})();
