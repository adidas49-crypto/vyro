/* Prayer times, Egyptian General Authority of Survey method (Fajr 19.5, Isha 17.5, Shafi Asr).
   Plain ES5 for older Tizen browsers. */
var Prayer = (function () {
  function rad(d) { return d * Math.PI / 180; }
  function deg(r) { return r * 180 / Math.PI; }
  function fix(a, b) { a = a - b * Math.floor(a / b); return a < 0 ? a + b : a; }
  function sin(d) { return Math.sin(rad(d)); }
  function cos(d) { return Math.cos(rad(d)); }
  function tan(d) { return Math.tan(rad(d)); }
  function arcsin(x) { return deg(Math.asin(x)); }
  function arccos(x) { return deg(Math.acos(x)); }
  function arctan2(y, x) { return deg(Math.atan2(y, x)); }
  function arccot(x) { return deg(Math.atan(1 / x)); }

  function julian(y, m, d) {
    if (m <= 2) { y -= 1; m += 12; }
    var A = Math.floor(y / 100), B = 2 - A + Math.floor(A / 4);
    return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + B - 1524.5;
  }

  function sunPos(jd) {
    var D = jd - 2451545.0;
    var g = fix(357.529 + 0.98560028 * D, 360);
    var q = fix(280.459 + 0.98564736 * D, 360);
    var L = fix(q + 1.915 * sin(g) + 0.020 * sin(2 * g), 360);
    var e = 23.439 - 0.00000036 * D;
    var RA = arctan2(cos(e) * sin(L), cos(L)) / 15;
    var eqt = q / 15 - fix(RA, 24);
    var decl = arcsin(sin(e) * sin(L));
    return { decl: decl, eqt: eqt };
  }

  function compute(date, lat, lng, tz) {
    var jd = julian(date.getFullYear(), date.getMonth() + 1, date.getDate()) - lng / (15 * 24);
    function midDay(t) { var eqt = sunPos(jd + t).eqt; return fix(12 - eqt, 24); }
    function angleTime(angle, t, ccw) {
      var decl = sunPos(jd + t).decl, noon = midDay(t);
      var v = arccos((-sin(angle) - sin(decl) * sin(lat)) / (cos(decl) * cos(lat))) / 15;
      return noon + (ccw ? -v : v);
    }
    function asrTime(factor, t) {
      var decl = sunPos(jd + t).decl;
      var angle = -arccot(factor + tan(Math.abs(lat - decl)));
      return angleTime(angle, t);
    }
    var t = { fajr: 5, sunrise: 6, dhuhr: 12, asr: 13, maghrib: 18, isha: 18 };
    for (var i = 0; i < 2; i++) {
      var p = {};
      for (var k in t) p[k] = t[k] / 24;
      t = {
        fajr: angleTime(19.5, p.fajr, true),
        sunrise: angleTime(0.833, p.sunrise, true),
        dhuhr: midDay(p.dhuhr),
        asr: asrTime(1, p.asr),
        maghrib: angleTime(0.833, p.maghrib),
        isha: angleTime(17.5, p.isha)
      };
    }
    var out = {};
    for (var key in t) {
      var h = t[key] + tz - lng / 15;
      if (key === 'dhuhr') h += 1 / 60; // small safety margin
      out[key] = h;
    }
    return out;
  }

  return { compute: compute };
})();
