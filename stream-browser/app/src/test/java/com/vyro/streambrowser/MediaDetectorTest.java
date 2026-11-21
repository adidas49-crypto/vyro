package com.vyro.streambrowser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MediaDetectorTest {

    @Test public void classifiesVideoSources() {
        assertEquals(MediaDetector.HLS, MediaDetector.classify("https://cdn.test/a/master.m3u8?token=1", null));
        assertEquals(MediaDetector.DASH, MediaDetector.classify("https://cdn.test/a/stream.mpd", null));
        assertEquals(MediaDetector.MP4, MediaDetector.classify("https://cdn.test/film.MP4", null));
        assertEquals(MediaDetector.MP4, MediaDetector.classify("https://cdn.test/film.m4v#t=10", null));
        assertEquals(MediaDetector.WEBM, MediaDetector.classify("http://cdn.test/clip.webm", null));
        assertEquals(MediaDetector.HLS, MediaDetector.classify("https://cdn.test/play", "application/vnd.apple.mpegurl"));
        assertEquals(MediaDetector.DASH, MediaDetector.classify("https://cdn.test/play", "application/dash+xml"));
        assertEquals(MediaDetector.MP4, MediaDetector.classify("https://cdn.test/dl", "video/mp4"));
    }

    @Test public void ignoresNonSources() {
        assertNull(MediaDetector.classify("https://cdn.test/seg_001.ts", null));
        assertNull(MediaDetector.classify("https://cdn.test/chunk-5.m4s", null));
        assertNull(MediaDetector.classify("https://cdn.test/subs.vtt", null));
        assertNull(MediaDetector.classify("https://site.test/watch?file=movie.mp4", null));   // only in the query
        assertNull(MediaDetector.classify("https://site.test/page.html", null));
        assertNull(MediaDetector.classify("blob:https://site.test/abc", null));
        assertNull(MediaDetector.classify("magnet:?xt=urn:btih:abc", null));
        assertNull(MediaDetector.classify("file:///sdcard/a.mp4", null));
        assertNull(MediaDetector.classify("javascript:alert(1)//.mp4", null));
        assertNull(MediaDetector.classify("data:video/mp4;base64,AAAA", null));
    }

    @Test public void duplicatesShareOneKey() {
        String a = MediaDetector.key("https://CDN.test/v/film.mp4?token=1");
        String b = MediaDetector.key("https://cdn.test/v/film.mp4?token=2#t=5");
        String c = MediaDetector.key("https://cdn.test:443/v/film.mp4");
        assertEquals(a, b);
        assertEquals(a, c);
        assertFalse(a.equals(MediaDetector.key("https://cdn.test/v/other.mp4")));
        assertFalse(MediaDetector.key("https://user:secret@cdn.test/v/film.mp4").contains("secret"));
    }

    @Test public void displayHidesQueryAndCredentials() {
        String d = MediaDetector.display("https://user:pw@cdn.test/a/b/film.mp4?sig=SECRET");
        assertFalse(d.contains("SECRET"));
        assertFalse(d.contains("pw"));
        assertTrue(d.contains("film.mp4"));
    }

    static final String MASTER = "#EXTM3U\n"
            + "#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID=\"a\",NAME=\"en\",URI=\"audio/en.m3u8\"\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=800000,RESOLUTION=854x480\nv480/index.m3u8\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=5000000,RESOLUTION=1920x1080\n/abs/v1080.m3u8?sig=1\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=2500000,RESOLUTION=1280x720\nhttps://cdn2.test/v720.m3u8\n"
            + "#EXT-X-STREAM-INF:BANDWIDTH=2000000,RESOLUTION=1280x720\nv720-low.m3u8\n";

    @Test public void hlsMasterListsAdvertisedQualitiesOnly() {
        MediaDetector.Manifest m = MediaDetector.parseHls("https://cdn.test/show/master.m3u8", MASTER);
        assertTrue(m.valid); assertTrue(m.master); assertFalse(m.drm);
        assertEquals(3, m.variants.size());                                   // two 720p entries become one (the better one)
        assertEquals(1080, m.variants.get(0).height);
        assertEquals("https://cdn.test/abs/v1080.m3u8?sig=1", m.variants.get(0).url);
        assertEquals("https://cdn2.test/v720.m3u8", m.variants.get(1).url);
        assertEquals("https://cdn.test/show/v480/index.m3u8", m.variants.get(2).url);
        assertTrue(m.children.contains("https://cdn.test/show/audio/en.m3u8"));  // hidden from the list as a separate source
        assertEquals(5, m.children.size());
    }

    @Test public void hlsWithoutResolutionsInventsNothing() {
        MediaDetector.Manifest m = MediaDetector.parseHls("https://cdn.test/x.m3u8", "#EXTM3U\n#EXT-X-STREAM-INF:BANDWIDTH=1\na.m3u8\n");
        assertTrue(m.master);
        assertEquals(0, m.variants.size());
        MediaSource s = new MediaSource("k", "https://cdn.test/x.m3u8", MediaDetector.HLS, "https://site.test/");
        s.manifest = m; s.checked = true;
        assertEquals("Quality unavailable", s.qualityText());
        assertFalse(s.canChoose());
    }

    @Test public void drmIsRecognisedNotPlayed() {
        assertTrue(MediaDetector.parseHls("https://c.test/a.m3u8", "#EXTM3U\n#EXT-X-KEY:METHOD=SAMPLE-AES,URI=\"skd://k\",KEYFORMAT=\"com.apple.streamingkeydelivery\"\n").drm);
        assertFalse(MediaDetector.parseHls("https://c.test/a.m3u8", "#EXTM3U\n#EXT-X-KEY:METHOD=AES-128,URI=\"k.key\"\n").drm);
        assertTrue(MediaDetector.parseDash("<MPD><Period><AdaptationSet><ContentProtection schemeIdUri=\"urn:uuid:x\"/></AdaptationSet></Period></MPD>").drm);
        MediaSource s = new MediaSource("k", "https://c.test/a.mpd", MediaDetector.DASH, "https://site.test/");
        s.manifest = MediaDetector.parseDash("<MPD><ContentProtection/></MPD>"); s.checked = true;
        assertTrue(s.drm());
    }

    @Test public void dashListsHeightsButQualityIsAuto() {
        MediaDetector.Manifest m = MediaDetector.parseDash("<?xml version=\"1.0\"?><MPD><Period><AdaptationSet>"
                + "<Representation id=\"1\" height=\"720\"/><Representation id=\"2\" height=\"1080\"/><Representation id=\"3\" height=\"720\"/>"
                + "</AdaptationSet></Period></MPD>");
        assertTrue(m.valid); assertFalse(m.drm);
        assertEquals(2, m.variants.size());
        assertEquals(1080, m.variants.get(0).height);
        MediaSource s = new MediaSource("k", "https://c.test/a.mpd", MediaDetector.DASH, "https://site.test/");
        s.manifest = m; s.checked = true;
        assertEquals("Auto (adaptive): 1080p, 720p", s.qualityText());
        assertFalse(s.canChoose());                                            // DASH: the player chooses
    }

    @Test public void chosenHlsQualityIsTheTarget() {
        MediaSource s = new MediaSource("k", "https://cdn.test/show/master.m3u8", MediaDetector.HLS, "https://site.test/");
        s.manifest = MediaDetector.parseHls(s.url, MASTER); s.checked = true;
        assertTrue(s.canChoose());
        assertEquals(s.url, s.target());
        s.chosen = 1;
        assertEquals("https://cdn2.test/v720.m3u8", s.target());
        assertEquals("720p", s.chosenLabel());
    }

    @Test public void notAManifest() {
        assertFalse(MediaDetector.parseHls("https://c.test/a.m3u8", "<html>").valid);
        assertFalse(MediaDetector.parseDash("<html><body>MPD</body></html>").valid);
        MediaSource s = new MediaSource("k", "https://c.test/a.mp4", MediaDetector.MP4, "https://site.test/");
        assertEquals("Quality unavailable", s.qualityText());
        s.elementHeight = 720;
        assertEquals("720p (as played on the page)", s.qualityText());
    }
}
