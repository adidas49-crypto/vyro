package com.vyro.streambrowser;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class RedirectsTest {
    private static String d(String from, String to, boolean redirect, boolean tap) { return Redirects.decide(from, to, redirect, tap, true); }

    @Test public void serverRedirectToAnotherSiteIsAsked() { assertEquals(Redirects.ASK, d("https://short.example/x", "https://files.other.net/f.mp4", true, false)); }
    @Test public void tapOnLinkThatRedirectsElsewhereIsAsked() { assertEquals(Redirects.ASK, d("https://a.com/page", "https://b.org/go", true, true)); }
    @Test public void pageJumpingByItselfIsAsked() { assertEquals(Redirects.ASK, d("https://a.com/page", "https://ads.b.net/", false, false)); }
    @Test public void tappedLinkGoesAhead() { assertEquals(Redirects.GO, d("https://a.com/page", "https://b.org/", false, true)); }
    @Test public void sameSiteRedirectGoesAhead() { assertEquals(Redirects.GO, d("http://www.a.com/x", "https://m.a.com/y", true, false)); }
    @Test public void sameSiteCountryDomain() { assertEquals(Redirects.GO, d("https://news.site.co.uk/a", "https://www.site.co.uk/b", true, false)); }
    @Test public void firstPageRedirectFromNothingIsAsked() { assertEquals(Redirects.ASK, d("", "https://final.example/", true, false)); }
    @Test public void magnetNeverOpened() { assertEquals(Redirects.MAGNET, d("https://a.com/", "magnet:?xt=urn:btih:abc", false, true)); assertEquals(Redirects.MAGNET, Redirects.decide("https://a.com/", "MAGNET:?xt=1", false, true, false)); }
    @Test public void switchedOffGoesAhead() { assertEquals(Redirects.GO, Redirects.decide("https://a.com/", "https://b.com/", true, false, false)); }
    @Test public void otherSchemesUnchanged() { assertEquals(Redirects.GO, d("https://a.com/", "intent://x#Intent;end", true, false)); }
}
