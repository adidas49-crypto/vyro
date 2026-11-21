package com.vyro.streambrowser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adblock Plus / EasyList filter rules (the common subset): blocking and exception rules ("||host^", "/path*",
 * "|start", "end|", "*" and "^"), the options script, image, stylesheet, subdocument, media, font, xmlhttprequest,
 * other, third-party, domain=, match-case, document / elemhide / generichide exceptions, and element hiding
 * ("##selector", "site##selector", "#@#" exceptions). Pure Java, unit tested on the build machine.
 * Rules this engine cannot follow exactly (regular expressions, $redirect, $csp, $removeparam, scriptlets, extended
 * CSS) are left out instead of being guessed at, so a page is never broken by a half-understood rule.
 */
public final class Filters {

    public static final int SCRIPT = 1, IMAGE = 2, STYLESHEET = 4, SUBDOCUMENT = 8, MEDIA = 16, FONT = 32, XHR = 64,
            OTHER = 128, OBJECT = 256, PING = 512, WEBSOCKET = 1024, DOCUMENT = 2048;
    /** what an XHR / fetch / script with an unhelpful Accept header might be */
    public static final int UNKNOWN = SCRIPT | XHR | OTHER | PING | WEBSOCKET | OBJECT;
    private static final int ALL = 4095;

    static final class Rule {
        boolean exc, hostAnchor, startAnchor, endAnchor, matchCase, docExc, elemhide, generichide;
        String host;            // ||host part
        String rest;            // the pattern after the host (or the whole pattern)
        int types = ALL;        // types the rule applies to
        int party;              // 0 any, 1 third-party only, 2 first-party only
        String[] inc, exc2;     // domain= / ~domain=
        Pattern re;             // compiled on first use
        boolean simple;         // ||host^ with nothing after: no pattern to test
    }

    private final Map<String, List<Rule>> byHost = new HashMap<>(), excByHost = new HashMap<>();
    private final Map<String, List<Rule>> byToken = new HashMap<>(), excByToken = new HashMap<>();
    private final List<Rule> untokened = new ArrayList<>(), excUntokened = new ArrayList<>();
    private final List<Rule> pageExc = new ArrayList<>();          // $document / $elemhide / $generichide exceptions
    private final List<String> genericHide = new ArrayList<>();
    private final Set<String> genericHideExc = new HashSet<>();
    private final Map<String, List<String>> siteHide = new HashMap<>();
    private final Map<String, List<String>> siteHideNot = new HashMap<>();   // ~site##sel: not on that site
    private final Map<String, Set<String>> siteHideExc = new HashMap<>();
    private int netRules, hideRules, skipped;
    private String genericCss;

    public int networkRules() { return netRules; }
    public int hidingRules() { return hideRules; }
    public int skippedRules() { return skipped; }

    // ------------------------------------------------------------------ parsing

    public void load(InputStream in) throws Exception {
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String l;
        while ((l = r.readLine()) != null) add(l);
        genericCss = null;
    }

    private static final Pattern OPT_START = Pattern.compile("~?[a-z0-9-]+(=|,|$)");
    private static final Pattern OPT_OK = Pattern.compile("^[a-z0-9~,=|._\\-*]+$");
    private static final Set<String> UNSUPPORTED = new HashSet<>(java.util.Arrays.asList(
            "csp", "rewrite", "redirect", "redirect-rule", "removeparam", "queryprune", "header", "badfilter", "denyallow", "to",
            "method", "permissions", "replace", "urltransform", "uritransform", "cname", "empty", "mp4", "inline-script", "inline-font",
            "sitekey", "genericblock", "webrtc", "strict1p", "strict3p", "popunder", "ipaddress", "urlskip", "requestheader", "responseheader"));
    // extended CSS that a browser stylesheet does not understand (one bad selector would void its whole group)
    private static final Pattern EXT_CSS = Pattern.compile(":-abp-|:has-text|:xpath|:upward|:remove|:style\\(|:matches-|:min-text-length|:watch-attr|:others|:contains\\(|:if\\(|:nth-ancestor|:matches-path|\\[-ext-");

    public void add(String line) {
        String l = line.trim();
        if (l.isEmpty() || l.charAt(0) == '!' || l.charAt(0) == '[') return;
        int hx = l.indexOf("##"), he = l.indexOf("#@#");
        if (l.contains("#?#") || l.contains("#$#") || l.contains("#%#") || l.contains("#$?#") || l.contains("#@$#") || l.contains("#@?#")) { skipped++; return; }
        if (he >= 0) { hideExc(l.substring(0, he), l.substring(he + 3)); return; }
        if (hx >= 0) { hide(l.substring(0, hx), l.substring(hx + 2)); return; }
        net(l);
    }

    private void hide(String domains, String sel) {
        if (sel.isEmpty() || EXT_CSS.matcher(sel).find() || sel.contains("{")) { skipped++; return; }
        hideRules++;
        if (domains.isEmpty()) { genericHide.add(sel); return; }
        boolean any = false;
        for (String d : domains.split(",")) {
            d = d.trim().toLowerCase(Locale.ROOT); if (d.isEmpty()) continue;
            if (d.startsWith("~")) list(siteHideNot, d.substring(1)).add(sel);
            else { list(siteHide, d).add(sel); any = true; }
        }
        if (!any) genericHide.add(sel);   // "~site##sel": everywhere except there
    }

    private void hideExc(String domains, String sel) {
        if (domains.isEmpty()) { genericHideExc.add(sel); return; }
        for (String d : domains.split(",")) {
            d = d.trim().toLowerCase(Locale.ROOT);
            if (!d.isEmpty() && !d.startsWith("~")) { Set<String> s = siteHideExc.get(d); if (s == null) siteHideExc.put(d, s = new HashSet<>()); s.add(sel); }
        }
    }

    private static <T> List<T> list(Map<String, List<T>> m, String k) { List<T> l = m.get(k); if (l == null) m.put(k, l = new ArrayList<>()); return l; }

    private void net(String l) {
        Rule r = new Rule();
        if (l.startsWith("@@")) { r.exc = true; l = l.substring(2); }
        if (l.length() > 1 && l.startsWith("/") && l.endsWith("/")) { skipped++; return; }   // regular expression rules
        int dollar = l.lastIndexOf('$');
        if (dollar >= 0 && dollar < l.length() - 1 && OPT_START.matcher(l.substring(dollar + 1)).lookingAt()) {
            String o = l.substring(dollar + 1);
            if (!OPT_OK.matcher(o).matches() || !options(r, o)) { skipped++; return; }   // options this engine cannot read: rule left out
            l = l.substring(0, dollar);
        }
        if (l.startsWith("||")) { r.hostAnchor = true; l = l.substring(2); }
        else if (l.startsWith("|")) { r.startAnchor = true; l = l.substring(1); }
        if (l.endsWith("|")) { r.endAnchor = true; l = l.substring(0, l.length() - 1); }
        if (!r.matchCase) l = l.toLowerCase(Locale.ROOT);
        if (r.hostAnchor) {
            int e = 0;
            while (e < l.length() && "/^*|:?".indexOf(l.charAt(e)) < 0) e++;
            String h = l.substring(0, e);
            if (h.isEmpty() || (e < l.length() && l.charAt(e) == '*')) { r.hostAnchor = false; r.rest = "*://*" + l; }   // host with a wildcard: matched as a plain pattern
            else { r.host = h.endsWith(".") ? h.substring(0, h.length() - 1) : h; r.rest = l.substring(e); r.simple = (r.rest.isEmpty() || r.rest.equals("^")) && !r.endAnchor; }
        } else r.rest = l;
        if (!r.hostAnchor && (r.rest.isEmpty() || r.rest.equals("*"))) {
            if (!(r.exc && (r.docExc || r.elemhide || r.generichide)) && r.inc == null) { skipped++; return; }   // "matches everything" without a domain: too broad
        }
        netRules++;
        if (r.exc && (r.docExc || r.elemhide || r.generichide)) { pageExc.add(r); if (r.types == DOCUMENT) return; }
        if (r.types == 0) return;   // a page-only exception (elemhide / generichide) does not apply to requests
        if (r.hostAnchor) list(r.exc ? excByHost : byHost, r.host).add(r);
        else {
            String tok = token(r.rest, r.startAnchor);
            if (tok == null) (r.exc ? excUntokened : untokened).add(r);
            else list(r.exc ? excByToken : byToken, tok).add(r);
        }
    }

    /** false = a rule this engine should not follow */
    private static boolean options(Rule r, String opts) {
        int inc = 0, neg = 0;
        for (String o : opts.split(",")) {
            boolean not = o.startsWith("~"); String n = not ? o.substring(1) : o;
            int t = 0;
            switch (n) {
                case "script": t = SCRIPT; break;
                case "image": t = IMAGE; break;
                case "stylesheet": case "css": t = STYLESHEET; break;
                case "subdocument": case "frame": t = SUBDOCUMENT; break;
                case "media": t = MEDIA; break;
                case "font": t = FONT; break;
                case "xmlhttprequest": case "xhr": t = XHR; break;
                case "other": t = OTHER; break;
                case "object": case "object-subrequest": t = OBJECT; break;
                case "ping": case "beacon": t = PING; break;
                case "websocket": t = WEBSOCKET; break;
                case "document": case "doc": if (r.exc) { r.docExc = true; t = DOCUMENT; } else return false; break;
                case "all": t = ALL; break;
                case "popup": return false;                         // pop-ups are all blocked anyway
                case "elemhide": case "ehide": if (!r.exc) return false; r.elemhide = true; break;
                case "generichide": case "ghide": if (!r.exc) return false; r.generichide = true; break;
                case "third-party": case "3p": r.party = not ? 2 : 1; break;
                case "first-party": case "1p": r.party = not ? 1 : 2; break;
                case "match-case": r.matchCase = true; break;
                case "important": break;
                default:
                    if (n.startsWith("domain=") || n.startsWith("from=")) {
                        List<String> a = new ArrayList<>(), b = new ArrayList<>();
                        for (String d : n.substring(n.indexOf('=') + 1).split("\\|")) { if (d.isEmpty()) continue; if (d.startsWith("~")) b.add(d.substring(1)); else a.add(d); }
                        if (!a.isEmpty()) r.inc = a.toArray(new String[0]);
                        if (!b.isEmpty()) r.exc2 = b.toArray(new String[0]);
                        break;
                    }
                    String base = n.contains("=") ? n.substring(0, n.indexOf('=')) : n;
                    if (UNSUPPORTED.contains(base)) return false;
                    return false;                                   // anything unknown: leave the rule out
            }
            if (t != 0) { if (not) neg |= t; else inc |= t; }
        }
        boolean pageOnly = (r.elemhide || r.generichide) && inc == 0 && neg == 0;
        r.types = pageOnly ? 0 : (inc != 0 ? inc : ALL & ~DOCUMENT) & ~neg;
        if (r.docExc) r.types = r.types | DOCUMENT;
        return true;
    }

    private static final Pattern TOKEN = Pattern.compile("[a-z0-9%]{3,}");

    /** a run of letters / digits that must appear whole in any URL the rule matches (for fast lookup) */
    static String token(String p, boolean startAnchor) {
        Matcher m = TOKEN.matcher(p);
        String best = null;
        while (m.find()) {
            int s = m.start(), e = m.end();
            boolean leftOk = s > 0 ? p.charAt(s - 1) != '*' : startAnchor;
            boolean rightOk = e < p.length() && p.charAt(e) != '*';
            if (leftOk && rightOk && (best == null || e - s > best.length()) && !COMMON.contains(m.group())) best = m.group();
        }
        return best;
    }
    private static final Set<String> COMMON = new HashSet<>(java.util.Arrays.asList("http", "https", "com", "www", "net", "org", "html", "php"));

    // ------------------------------------------------------------------ matching

    /** A request: should it be blocked? url = full address, page = the page's address, type = SCRIPT / IMAGE / … / UNKNOWN. */
    public boolean blocks(String url, String page, int type) {
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) return false;
        String lower = url.toLowerCase(Locale.ROOT);
        String host = AdBlock.hostOf(url), pageHost = AdBlock.hostOf(page);
        boolean third = !site(host).equals(site(pageHost)) || pageHost.isEmpty();
        Rule hit = find(byHost, byToken, untokened, url, lower, host, pageHost, third, type);
        if (hit == null) return false;
        if (find(excByHost, excByToken, excUntokened, url, lower, host, pageHost, third, type) != null) return false;
        return !pageAllowed(page, DOCUMENT);
    }

    /** a $document exception for this page (whole site allowed by the list) */
    public boolean pageAllowed(String page, int flag) {
        if (page == null || !page.startsWith("http")) return false;
        String lower = page.toLowerCase(Locale.ROOT), host = AdBlock.hostOf(page);
        for (Rule r : pageExc) {
            boolean f = flag == DOCUMENT ? r.docExc : flag == 1 ? r.elemhide : r.generichide;
            if (f && matches(r, page, lower, host, host, false, -1)) return true;
        }
        return false;
    }

    private Rule find(Map<String, List<Rule>> hosts, Map<String, List<Rule>> toks, List<Rule> rest, String url, String lower, String host, String pageHost, boolean third, int type) {
        String h = host;
        while (h != null) {
            List<Rule> l = hosts.get(h);
            if (l != null) for (Rule r : l) if (matches(r, url, lower, host, pageHost, third, type)) return r;
            int d = h.indexOf('.');
            h = d < 0 ? null : h.substring(d + 1);
        }
        Matcher m = TOKEN.matcher(lower);
        while (m.find()) {
            List<Rule> l = toks.get(m.group());
            if (l != null) for (Rule r : l) if (matches(r, url, lower, host, pageHost, third, type)) return r;
        }
        for (Rule r : rest) if (matches(r, url, lower, host, pageHost, third, type)) return r;
        return null;
    }

    private static boolean matches(Rule r, String url, String lower, String host, String pageHost, boolean third, int type) {
        if (type != -1 && (r.types & type) == 0) return false;   // -1: a page check, any type
        if (r.party == 1 && !third) return false;
        if (r.party == 2 && third) return false;
        if (r.inc != null && !anyDomain(r.inc, pageHost)) return false;
        if (r.exc2 != null && anyDomain(r.exc2, pageHost)) return false;
        String u = r.matchCase ? url : lower;
        if (r.hostAnchor) {
            if (!(host.equals(r.host) || host.endsWith("." + r.host))) return false;
            if (r.simple) return true;
            int at = u.indexOf(host, u.indexOf("://") + 3);
            if (at < 0) return false;
            String after = u.substring(at + host.length());
            return regex(r, true).matcher(after).lookingAt();
        }
        Pattern p = regex(r, false);
        return r.startAnchor ? p.matcher(u).lookingAt() : p.matcher(u).find();
    }

    private static boolean anyDomain(String[] ds, String host) {
        for (String d : ds) if (host.equals(d) || host.endsWith("." + d)) return true;
        return false;
    }

    private static Pattern regex(Rule r, boolean afterHost) {
        Pattern p = r.re;
        if (p != null) return p;
        StringBuilder b = new StringBuilder();
        String s = r.rest;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '*') b.append(".*");
            else if (c == '^') b.append("(?:[^\\w\\-.%]|$)");
            else if ("\\.+?()[]{}|$".indexOf(c) >= 0) b.append('\\').append(c);
            else b.append(c);
        }
        if (r.endAnchor) b.append('$');
        p = Pattern.compile(b.toString(), Pattern.DOTALL);
        r.re = p;
        return p;
    }

    /** "a.b.example.co.uk" -> "example.co.uk" (close enough for first / third party) */
    static String site(String host) {
        if (host == null || host.isEmpty()) return "";
        String[] p = host.split("\\.");
        if (p.length <= 2) return host;
        String sld = p[p.length - 2];
        int keep = p[p.length - 1].length() == 2 && (sld.equals("co") || sld.equals("com") || sld.equals("net") || sld.equals("org") || sld.equals("gov")
                || sld.equals("edu") || sld.equals("ac") || sld.equals("or") || sld.equals("ne") || sld.equals("go")) ? 3 : 2;
        StringBuilder b = new StringBuilder();
        for (int i = p.length - keep; i < p.length; i++) { if (b.length() > 0) b.append('.'); b.append(p[i]); }
        return b.toString();
    }

    /** request type from what WebView tells us: the Accept header and the file extension */
    public static int typeOf(String url, String accept, boolean mainFrame) {
        if (mainFrame) return DOCUMENT;
        String a = accept == null ? "" : accept.toLowerCase(Locale.ROOT);
        if (a.startsWith("text/html")) return SUBDOCUMENT;
        if (a.startsWith("text/css")) return STYLESHEET;
        if (a.startsWith("image/")) return IMAGE;
        String path = MediaDetector.pathOf(url == null ? "" : url).toLowerCase(Locale.ROOT);
        int dot = path.lastIndexOf('.');
        String ext = dot >= 0 && dot > path.lastIndexOf('/') ? path.substring(dot + 1) : "";
        switch (ext) {
            case "js": case "mjs": return SCRIPT;
            case "css": return STYLESHEET;
            case "png": case "jpg": case "jpeg": case "gif": case "webp": case "svg": case "ico": case "avif": case "bmp": return IMAGE;
            case "woff": case "woff2": case "ttf": case "otf": case "eot": return FONT;
            case "mp4": case "webm": case "m3u8": case "mpd": case "ts": case "m4s": case "mp3": case "aac": case "vtt": return MEDIA;
            case "html": case "htm": return SUBDOCUMENT;
            default: return UNKNOWN;
        }
    }

    // ------------------------------------------------------------------ element hiding

    /** The style sheet that hides ad elements on a page (generic + this site's rules, minus exceptions), or "" for none. */
    public String css(String page) {
        String host = AdBlock.hostOf(page);
        if (host.isEmpty() || pageAllowed(page, DOCUMENT) || pageAllowed(page, 1)) return "";
        Set<String> exc = new HashSet<>();
        List<String> site = new ArrayList<>();
        Set<String> notHere = new HashSet<>();
        String h = host;
        while (h != null) {
            List<String> l = siteHide.get(h); if (l != null) site.addAll(l);
            Set<String> e = siteHideExc.get(h); if (e != null) exc.addAll(e);
            List<String> n = siteHideNot.get(h); if (n != null) notHere.addAll(n);
            int d = h.indexOf('.'); h = d < 0 ? null : h.substring(d + 1);
        }
        StringBuilder b = new StringBuilder();
        if (!pageAllowed(page, 2)) {
            if (exc.isEmpty() && notHere.isEmpty()) b.append(generic());
            else { List<String> g = new ArrayList<>(); for (String s : genericHide) if (!exc.contains(s) && !genericHideExc.contains(s) && !notHere.contains(s)) g.add(s); group(b, g); }
        }
        List<String> s2 = new ArrayList<>(); for (String s : site) if (!exc.contains(s)) s2.add(s);
        group(b, s2);
        return b.toString();
    }

    private String generic() {
        String g = genericCss;
        if (g == null) {
            List<String> l = new ArrayList<>(); for (String s : genericHide) if (!genericHideExc.contains(s)) l.add(s);
            StringBuilder b = new StringBuilder(); group(b, l); genericCss = g = b.toString();
        }
        return g;
    }

    /** small groups: a selector the browser rejects only voids its own group */
    private static void group(StringBuilder b, List<String> sels) {
        for (int i = 0; i < sels.size(); i += 40) {
            for (int j = i; j < Math.min(i + 40, sels.size()); j++) { if (j > i) b.append(','); b.append(sels.get(j)); }
            b.append("{display:none!important}\n");
        }
    }
}
