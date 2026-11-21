package com.vyro.streambrowser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.zip.GZIPInputStream;

import org.junit.Test;

public class FiltersTest {

    private static Filters of(String... rules) { Filters f = new Filters(); for (String r : rules) f.add(r); return f; }
    private static final String PAGE = "https://news.test/article";
    private static final int U = Filters.UNKNOWN;

    @Test public void hostAnchoredRules() {
        Filters f = of("||adserver.test^", "||cdn.test/ads/*");
        assertTrue(f.blocks("https://adserver.test/x.js", PAGE, Filters.SCRIPT));
        assertTrue(f.blocks("https://a.b.adserver.test:8443/x", PAGE, U));
        assertFalse(f.blocks("https://notadserver.test/x", PAGE, U));
        assertTrue(f.blocks("https://cdn.test/ads/banner.png", PAGE, Filters.IMAGE));
        assertFalse(f.blocks("https://cdn.test/video/ads.mp4", PAGE, Filters.MEDIA));
    }

    @Test public void plainPatternsWildcardsAndSeparators() {
        Filters f = of("/banner/*/img^", "-ad-300x250.", "|https://track.", ".swf|", "&ad_type=");
        assertTrue(f.blocks("https://site.test/banner/foo/img?x", PAGE, Filters.IMAGE));
        assertTrue(f.blocks("https://site.test/banner/foo/img", PAGE, Filters.IMAGE));
        assertFalse(f.blocks("https://site.test/banner/foo/imgx", PAGE, Filters.IMAGE));
        assertTrue(f.blocks("https://site.test/x-ad-300x250.gif", PAGE, Filters.IMAGE));
        assertTrue(f.blocks("https://track.site.test/p", PAGE, U));
        assertFalse(f.blocks("https://site.test/?u=https://track.x", PAGE, U));
        assertTrue(f.blocks("https://site.test/movie.swf", PAGE, U));
        assertFalse(f.blocks("https://site.test/movie.swf?x=1", PAGE, U));
        assertTrue(f.blocks("https://site.test/q?a=1&ad_type=video", PAGE, U));
    }

    @Test public void options() {
        Filters f = of("||cdn.test/lib.js$script,third-party", "||img.test^$image", "||own.test/track$~third-party", "/promo.$domain=a.test|~b.a.test");
        assertTrue(f.blocks("https://cdn.test/lib.js", PAGE, Filters.SCRIPT));
        assertFalse(f.blocks("https://cdn.test/lib.js", "https://cdn.test/page", Filters.SCRIPT));     // first-party
        assertFalse(f.blocks("https://cdn.test/lib.js", PAGE, Filters.IMAGE));                          // not a script
        assertTrue(f.blocks("https://img.test/a.png", PAGE, Filters.IMAGE));
        assertFalse(f.blocks("https://img.test/a.js", PAGE, Filters.SCRIPT));
        assertTrue(f.blocks("https://own.test/track", "https://www.own.test/", U));
        assertFalse(f.blocks("https://own.test/track", PAGE, U));
        assertTrue(f.blocks("https://x.test/promo.js", "https://a.test/", U));
        assertFalse(f.blocks("https://x.test/promo.js", "https://b.a.test/", U));
        assertFalse(f.blocks("https://x.test/promo.js", PAGE, U));
    }

    @Test public void exceptionsWin() {
        Filters f = of("||ads.test^", "@@||ads.test/needed.js$script", "/adframe.", "@@||news.test^$document");
        assertTrue(f.blocks("https://ads.test/x.js", "https://other.test/", Filters.SCRIPT));
        assertFalse(f.blocks("https://ads.test/needed.js", "https://other.test/", Filters.SCRIPT));
        assertFalse(f.blocks("https://ads.test/x.js", PAGE, Filters.SCRIPT));        // the list allows news.test entirely
        assertEquals("", f.css(PAGE));
    }

    @Test public void unsupportedRulesAreLeftOut() {
        Filters f = of("||x.test^$redirect=noop.js", "/^https?:\\/\\/[a-z]+\\.test\\//", "||y.test^$popup", "||z.test^$csp=script-src 'none'", "*$third-party", "example.com#$#abort-on-property-read x");
        assertFalse(f.blocks("https://x.test/a.js", PAGE, Filters.SCRIPT));
        assertFalse(f.blocks("https://y.test/", PAGE, U));
        assertFalse(f.blocks("https://anything.test/", PAGE, U));
        assertEquals(0, f.networkRules());
    }

    @Test public void elementHiding() {
        Filters f = of("##.ad-box", "##.sponsor", "news.test##.promo-strip", "other.test##.never-here", "news.test#@#.sponsor",
                "example.com##div:-abp-has(.ad)", "@@||clean.test^$elemhide", "~shop.test##.deal-ad");
        String c = f.css(PAGE);
        assertTrue(c.contains(".ad-box"));
        assertTrue(c.contains(".promo-strip"));
        assertFalse(c.contains(".sponsor"));          // exception for news.test
        assertFalse(c.contains(".never-here"));
        assertFalse(c.contains("-abp-"));             // extended CSS a browser would reject
        assertTrue(c.contains(".deal-ad"));
        assertFalse(f.css("https://www.shop.test/").contains(".deal-ad"));
        assertEquals("", f.css("https://clean.test/"));
        assertTrue(c.contains("{display:none!important}"));
    }

    @Test public void requestTypes() {
        assertEquals(Filters.SCRIPT, Filters.typeOf("https://a.test/x.js?v=1", "*/*", false));
        assertEquals(Filters.IMAGE, Filters.typeOf("https://a.test/pixel", "image/avif,image/webp,*/*", false));
        assertEquals(Filters.STYLESHEET, Filters.typeOf("https://a.test/s", "text/css,*/*;q=0.1", false));
        assertEquals(Filters.SUBDOCUMENT, Filters.typeOf("https://a.test/frame", "text/html,application/xhtml+xml", false));
        assertEquals(Filters.UNKNOWN, Filters.typeOf("https://a.test/api/x", "*/*", false));
        assertEquals(Filters.DOCUMENT, Filters.typeOf("https://a.test/", "text/html", true));
        assertEquals("example.co.uk", Filters.site("a.b.example.co.uk"));
        assertEquals("example.com", Filters.site("cdn.example.com"));
    }

    private static Filters shipped() throws Exception {
        Filters f = new Filters();
        for (String n : new String[] { "easylist.txt.gz", "easyprivacy.txt.gz" })
            try (InputStream in = new GZIPInputStream(new FileInputStream(new File("src/main/assets/" + n)))) { f.load(in); }
        return f;
    }

    /** the lists shipped in the app: load, block well-known ads and trackers, leave ordinary sites alone, and are fast */
    @Test public void shippedLists() throws Exception {
        long t0 = System.nanoTime();
        Filters f = shipped();
        long loadMs = (System.nanoTime() - t0) / 1000000;
        assertTrue("network rules " + f.networkRules(), f.networkRules() > 80000);
        assertTrue("hiding rules " + f.hidingRules(), f.hidingRules() > 15000);
        assertTrue(f.blocks("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=ca-pub-1", PAGE, Filters.SCRIPT));
        assertTrue(f.blocks("https://securepubads.g.doubleclick.net/tag/js/gpt.js", PAGE, Filters.SCRIPT));
        assertTrue(f.blocks("https://www.google-analytics.com/analytics.js", PAGE, Filters.SCRIPT));
        assertTrue(f.blocks("https://static.ads-twitter.com/uwt.js", PAGE, Filters.SCRIPT));
        assertTrue(f.blocks("https://connect.facebook.net/en_US/fbevents.js", PAGE, Filters.SCRIPT));
        assertFalse(f.blocks("https://www.google.com/", PAGE, Filters.SUBDOCUMENT));
        assertFalse(f.blocks("https://news.test/static/app.js", PAGE, Filters.SCRIPT));
        assertFalse(f.blocks("https://archive.org/download/x/film.mp4", PAGE, Filters.MEDIA));
        assertFalse(f.blocks("https://cdnjs.cloudflare.com/ajax/libs/jquery/3.7.1/jquery.min.js", PAGE, Filters.SCRIPT));
        assertTrue(f.css(PAGE).contains("{display:none!important}"));
        // speed: 2,000 typical requests
        String[] urls = { "https://news.test/static/app.js", "https://cdn.test/img/photo123.jpg", "https://api.news.test/v1/items?page=2",
                "https://securepubads.g.doubleclick.net/tag/js/gpt.js", "https://fonts.gstatic.com/s/roboto/v30/x.woff2" };
        long t1 = System.nanoTime();
        for (int i = 0; i < 2000; i++) f.blocks(urls[i % urls.length], PAGE, Filters.UNKNOWN);
        long perReqUs = (System.nanoTime() - t1) / 2000 / 1000;
        System.out.println("load " + loadMs + " ms, " + f.networkRules() + " network + " + f.hidingRules() + " hiding rules, skipped " + f.skippedRules() + ", " + perReqUs + " µs per request");
        assertTrue("too slow: " + perReqUs + " µs", perReqUs < 2000);
    }
}
