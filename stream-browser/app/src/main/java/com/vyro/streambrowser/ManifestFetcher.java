package com.vyro.streambrowser;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Reads a small HLS / DASH manifest the way the page itself would (same cookies, browser user agent, the page as Referer),
 * so its qualities can be listed. A refusal (401 / 403 / anything else) is reported as it is: there is no retry another way.
 * Only manifests are read; a video file is never downloaded.
 */
final class ManifestFetcher {
    static final int MAX = 2 * 1024 * 1024;

    static final class Result { String text; String finalUrl; String error; }

    static Result fetch(String url, String userAgent, String referer, String cookies) {
        Result r = new Result();
        HttpURLConnection c = null;
        try {
            String low = url.toLowerCase();
            if (!(low.startsWith("https://") || low.startsWith("http://"))) { r.error = "not a web address"; return r; }
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setConnectTimeout(10000); c.setReadTimeout(10000);
            c.setInstanceFollowRedirects(true);
            if (userAgent != null) c.setRequestProperty("User-Agent", userAgent);
            if (referer != null && (referer.startsWith("https://") || referer.startsWith("http://"))) c.setRequestProperty("Referer", referer);
            if (cookies != null && !cookies.isEmpty()) c.setRequestProperty("Cookie", cookies);
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) { r.error = "server answered " + code; return r; }
            int len = c.getContentLength();
            if (len > MAX) { r.error = "too large to be a manifest"; return r; }
            InputStream in = c.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192]; int n, total = 0;
            while ((n = in.read(buf)) > 0) { total += n; if (total > MAX) { r.error = "too large to be a manifest"; return r; } out.write(buf, 0, n); }
            in.close();
            r.text = new String(out.toByteArray(), StandardCharsets.UTF_8);
            r.finalUrl = c.getURL().toString();
        } catch (Exception e) {
            r.error = "could not be read";
        } finally {
            if (c != null) c.disconnect();
        }
        return r;
    }
}
