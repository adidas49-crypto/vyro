package com.vyro.streambrowser;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Ad, tracker and malware blocking by domain (pure Java, unit tested).
 * The list is StevenBlack/hosts (unified: adware + malware, MIT licence), stored as assets/blocklist.txt.gz.
 * A host is blocked when it, or any parent domain of it, is on the list.
 */
public final class AdBlock {
    private volatile Set<String> domains = Collections.emptySet();

    public int size() { return domains.size(); }

    public void load(InputStream in) throws Exception {
        Set<String> s = new HashSet<>(100000);
        BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String l;
        while ((l = r.readLine()) != null) {
            l = l.trim().toLowerCase(Locale.ROOT);
            if (!l.isEmpty() && l.charAt(0) != '#') s.add(l);
        }
        domains = s;   // swapped in whole: readers on the WebView's network threads never see a half-built set
    }

    public static String hostOf(String url) {
        if (url == null) return "";
        String low = url.length() > 8 ? url.substring(0, 8).toLowerCase(Locale.ROOT) : url.toLowerCase(Locale.ROOT);
        if (!(low.startsWith("https://") || low.startsWith("http://"))) return "";   // blob:, data:, about: never reach the network
        int s = url.indexOf("://");
        if (s < 0) return "";
        int b = s + 3, e = url.length();
        for (int i = b; i < url.length(); i++) {
            char c = url.charAt(i);
            if (c == '/' || c == '?' || c == '#') { e = i; break; }
        }
        String h = url.substring(b, e);
        int at = h.lastIndexOf('@'); if (at >= 0) h = h.substring(at + 1);
        if (h.startsWith("[")) return "";                 // IPv6 literal
        int colon = h.lastIndexOf(':'); if (colon >= 0) h = h.substring(0, colon);
        return h.toLowerCase(Locale.ROOT);
    }

    /** The host or one of its parent domains is listed (ads.example.com is blocked by example.com). */
    public boolean blockedHost(String host) {
        Set<String> d = domains;
        if (host == null || host.isEmpty() || d.isEmpty()) return false;
        String h = host;
        while (true) {
            if (d.contains(h)) return true;
            int dot = h.indexOf('.');
            if (dot < 0 || h.indexOf('.', dot + 1) < 0) return false;   // stop at the last two labels (never "com")
            h = h.substring(dot + 1);
        }
    }

    public boolean blocked(String url) { return blockedHost(hostOf(url)); }

    /** "www.site.com" and "site.com" share one site exception. */
    public static String siteKey(String url) {
        String h = hostOf(url);
        return h.startsWith("www.") ? h.substring(4) : h;
    }
}
