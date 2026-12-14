package com.vyro.streambrowser;

/**
 * 1.3.0: what to do when a page is about to go somewhere else. A server redirect, or a page jumping by itself (no tap), to a
 * DIFFERENT site is asked about first (Follow / Stay), one step at a time, so you see each address before anything plays or
 * downloads. Links you tap, addresses you type and moves within the same site go ahead. Magnet links are never opened.
 */
final class Redirects {
    static final String GO = "go", ASK = "ask", MAGNET = "magnet";

    private Redirects() { }

    static String decide(String from, String to, boolean isRedirect, boolean gesture, boolean askOn) {
        if (to == null) return GO;
        if (to.regionMatches(true, 0, "magnet:", 0, 7)) return MAGNET;
        if (!askOn) return GO;
        if (!to.startsWith("http://") && !to.startsWith("https://")) return GO;      // other schemes are handled as before
        if (from == null || !(from.startsWith("http://") || from.startsWith("https://"))) return isRedirect ? ASK : GO;
        if (gesture && !isRedirect) return GO;                                         // you tapped a link
        String a = Filters.site(AdBlock.hostOf(from)), b = Filters.site(AdBlock.hostOf(to));
        return a.equals(b) ? GO : ASK;
    }
}
