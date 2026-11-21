package com.vyro.streambrowser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import org.junit.Test;

public class AdBlockTest {

    private static AdBlock small() throws Exception {
        AdBlock a = new AdBlock();
        a.load(new ByteArrayInputStream("# test\ndoubleclick.net\npopads.net\nads.example.com\n".getBytes(StandardCharsets.UTF_8)));
        return a;
    }

    @Test public void blocksListedDomainsAndTheirSubdomains() throws Exception {
        AdBlock a = small();
        assertTrue(a.blocked("https://doubleclick.net/x.js"));
        assertTrue(a.blocked("https://securepubads.g.doubleclick.net/tag/js/gpt.js"));
        assertTrue(a.blocked("https://c1.popads.net:443/pop.js?x=1"));
        assertTrue(a.blocked("https://ADS.example.com/banner.png"));
        assertTrue(a.blocked("https://x.ads.example.com/a"));
    }

    @Test public void leavesOtherSitesAlone() throws Exception {
        AdBlock a = small();
        assertFalse(a.blocked("https://example.com/video.mp4"));                 // only ads.example.com is listed
        assertFalse(a.blocked("https://notdoubleclick.net/"));
        assertFalse(a.blocked("https://doubleclick.net.example.org/"));
        assertFalse(a.blocked("https://cdn.test/doubleclick.net/file.mp4"));    // in the path, not the host
        assertFalse(a.blocked("blob:https://doubleclick.net/abc"));
        assertFalse(a.blockedHost("net"));
    }

    @Test public void siteKeysIgnoreWww() {
        assertEquals("site.com", AdBlock.siteKey("https://www.site.com/watch?v=1"));
        assertEquals("m.site.com", AdBlock.siteKey("https://user:pw@m.site.com:8443/"));
    }

    /** the list shipped in the app: loads, is large, blocks the big ad networks, not ordinary sites */
    @Test public void shippedListWorks() throws Exception {
        File f = new File("src/main/assets/blocklist.txt.gz");
        AdBlock a = new AdBlock();
        try (InputStream in = new GZIPInputStream(new FileInputStream(f))) { a.load(in); }
        assertTrue(a.size() > 50000);
        assertTrue(a.blocked("https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js"));
        assertTrue(a.blocked("https://ad.doubleclick.net/x"));
        assertTrue(a.blocked("https://www.popads.net/"));
        assertFalse(a.blocked("https://www.google.com/"));
        assertFalse(a.blocked("https://github.com/"));
        assertFalse(a.blocked("https://archive.org/download/x/y.mp4"));
        assertFalse(a.blocked("https://www.dropbox.com/s/a/b.mp4"));
    }
}
