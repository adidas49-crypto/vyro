package com.vyro.streambrowser;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure-Java media rules (no Android classes, so they are unit tested on the build machine):
 * which addresses are video sources, how duplicates are recognised, and what an HLS / DASH manifest advertises.
 * Nothing here downloads anything or changes a request.
 */
public final class MediaDetector {

    public static final String HLS = "HLS", DASH = "DASH", MP4 = "MP4", WEBM = "WebM";

    private static final Pattern EXT = Pattern.compile("\\.(m3u8|mpd|mp4|m4v|webm)(?:$|[?#;])", Pattern.CASE_INSENSITIVE);
    private static final Pattern SEGMENT = Pattern.compile("\\.(ts|m4s|aac|vtt|webvtt|key|cmfv|cmfa)(?:$|[?#;])", Pattern.CASE_INSENSITIVE);

    private MediaDetector() { }

    /** The format of a media address (from its path, or the server's / element's MIME type), or null when it is not a video source. */
    public static String classify(String url, String mime) {
        if (url == null || url.length() > 4096) return null;
        String u = url.trim();
        String lower = u.toLowerCase(Locale.ROOT);
        if (!(lower.startsWith("https://") || lower.startsWith("http://"))) return null;
        String m = mime == null ? "" : mime.toLowerCase(Locale.ROOT);
        if (m.contains("mpegurl")) return HLS;
        if (m.contains("dash+xml")) return DASH;
        if (m.startsWith("video/mp4") || m.startsWith("video/x-m4v")) return MP4;
        if (m.startsWith("video/webm")) return WEBM;
        String path = pathOf(u);
        if (SEGMENT.matcher(path).find()) return null;          // pieces of a stream, not a source
        Matcher x = EXT.matcher(path);
        if (!x.find()) return null;
        String e = x.group(1).toLowerCase(Locale.ROOT);
        switch (e) {
            case "m3u8": return HLS;
            case "mpd": return DASH;
            case "webm": return WEBM;
            default: return MP4;
        }
    }

    /** Path only (no query or fragment), so a "?file=x.mp4" tracking parameter does not count as a video. */
    static String pathOf(String url) {
        int s = url.indexOf("://");
        int p = url.indexOf('/', s < 0 ? 0 : s + 3);
        if (p < 0) return "/";
        int q = url.length();
        int qi = url.indexOf('?', p), hi = url.indexOf('#', p);
        if (qi >= 0) q = Math.min(q, qi);
        if (hi >= 0) q = Math.min(q, hi);
        return url.substring(p, q);
    }

    /**
     * Duplicate key: host + path, lower-case host, no query or fragment. The same file asked for again with a new
     * time-limited token, or the same playlist reloaded, is one source.
     */
    public static String key(String url) {
        if (url == null) return "";
        String u = url.trim();
        int s = u.indexOf("://");
        if (s < 0) return u;
        int hostEnd = u.length();
        for (int i = s + 3; i < u.length(); i++) {
            char c = u.charAt(i);
            if (c == '/' || c == '?' || c == '#') { hostEnd = i; break; }
        }
        String host = u.substring(s + 3, hostEnd).toLowerCase(Locale.ROOT);
        int at = host.lastIndexOf('@');
        if (at >= 0) host = host.substring(at + 1);                  // never keep user:password in a key
        if (host.endsWith(":443")) host = host.substring(0, host.length() - 4);
        return host + pathOf(u);
    }

    /** Address shown on screen: host and file name, query hidden (signed links often carry a key there). */
    public static String display(String url) {
        String k = key(url);
        int slash = k.indexOf('/');
        String host = slash < 0 ? k : k.substring(0, slash);
        String path = slash < 0 ? "" : k.substring(slash);
        String file = path.substring(path.lastIndexOf('/') + 1);
        boolean hasQuery = url != null && url.indexOf('?') >= 0;
        return host + (path.length() > file.length() + 1 ? "/…/" : "/") + file + (hasQuery ? " ?…" : "");
    }

    public static String resolve(String base, String ref) {
        try { return URI.create(base).resolve(ref.trim()).toString(); }
        catch (Exception e) { return null; }
    }

    public static String mimeOf(String format) {
        if (HLS.equals(format)) return "application/x-mpegURL";
        if (DASH.equals(format)) return "application/dash+xml";
        if (WEBM.equals(format)) return "video/webm";
        return "video/mp4";
    }

    /** One quality a manifest advertises. url == null means it cannot be chosen by address (DASH: the player picks). */
    public static final class Variant {
        public final int height; public final long bandwidth; public final String url;
        Variant(int h, long bw, String u) { height = h; bandwidth = bw; url = u; }
        public String label() { return height >= 2000 ? "4K (" + height + "p)" : height + "p"; }
    }

    /** What a manifest says about itself. */
    public static final class Manifest {
        public boolean valid;          // really an HLS playlist / DASH manifest
        public boolean master;         // HLS: lists other playlists
        public boolean drm;            // protected: VYRO and other players cannot play it, so it is not offered
        public final List<Variant> variants = new ArrayList<>();
        public final List<String> children = new ArrayList<>();   // HLS: every playlist the master points to (audio too)
    }

    private static final Pattern RES = Pattern.compile("RESOLUTION=(\\d+)x(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BW = Pattern.compile("(?:^|[:,])BANDWIDTH=(\\d+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern URI_ATTR = Pattern.compile("URI=\"([^\"]+)\"", Pattern.CASE_INSENSITIVE);

    public static Manifest parseHls(String base, String text) {
        Manifest m = new Manifest();
        if (text == null || !text.trim().startsWith("#EXTM3U")) return m;
        m.valid = true;
        String up = text.toUpperCase(Locale.ROOT);
        // SAMPLE-AES / FairPlay / Widevine key systems mean DRM; plain AES-128 is ordinary encryption players handle
        if (up.contains("METHOD=SAMPLE-AES") || up.contains("COM.APPLE.STREAMINGKEYDELIVERY") || up.contains("KEYFORMAT=\"URN:UUID:")) m.drm = true;
        String[] lines = text.split("\\r?\\n");
        Map<Integer, Variant> byHeight = new LinkedHashMap<>();
        for (int i = 0; i < lines.length; i++) {
            String l = lines[i].trim();
            if (l.startsWith("#EXT-X-MEDIA:") || l.startsWith("#EXT-X-I-FRAME-STREAM-INF:")) {
                Matcher u = URI_ATTR.matcher(l);
                if (u.find()) { String r = resolve(base, u.group(1)); if (r != null) m.children.add(r); }
                continue;
            }
            if (!l.startsWith("#EXT-X-STREAM-INF:")) continue;
            m.master = true;
            int j = i + 1;
            while (j < lines.length && (lines[j].trim().isEmpty() || lines[j].trim().startsWith("#"))) j++;
            if (j >= lines.length) continue;
            String r = resolve(base, lines[j].trim());
            if (r == null) continue;
            m.children.add(r);
            Matcher rm = RES.matcher(l), bm = BW.matcher(l);
            int h = rm.find() ? Integer.parseInt(rm.group(2)) : 0;
            long bw = bm.find() ? Long.parseLong(bm.group(1)) : 0;
            if (h <= 0) continue;                                       // no advertised resolution: not invented
            Variant old = byHeight.get(h);
            if (old == null || old.bandwidth < bw) byHeight.put(h, new Variant(h, bw, r));
        }
        m.variants.addAll(byHeight.values());
        Collections.sort(m.variants, (a, b) -> b.height - a.height);
        return m;
    }

    private static final Pattern REP_HEIGHT = Pattern.compile("<Representation\\b[^>]*\\bheight=\"(\\d+)\"", Pattern.CASE_INSENSITIVE);
    private static final Pattern SET_HEIGHT = Pattern.compile("<AdaptationSet\\b[^>]*\\bmaxHeight=\"(\\d+)\"", Pattern.CASE_INSENSITIVE);

    public static Manifest parseDash(String text) {
        Manifest m = new Manifest();
        if (text == null || !Pattern.compile("<MPD[\\s>/]").matcher(text).find()) return m;
        m.valid = true;
        if (Pattern.compile("<ContentProtection[\\s>/]", Pattern.CASE_INSENSITIVE).matcher(text).find()) m.drm = true;
        TreeSet<Integer> hs = new TreeSet<>(Collections.reverseOrder());
        Matcher r = REP_HEIGHT.matcher(text);
        while (r.find()) hs.add(Integer.parseInt(r.group(1)));
        if (hs.isEmpty()) { Matcher s = SET_HEIGHT.matcher(text); while (s.find()) hs.add(Integer.parseInt(s.group(1))); }
        for (int h : hs) if (h > 0) m.variants.add(new Variant(h, 0, null));
        return m;
    }
}
