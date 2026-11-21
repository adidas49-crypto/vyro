package com.vyro.streambrowser;

import java.util.ArrayList;
import java.util.List;

/** One detected video source on the current page. */
final class MediaSource {
    final String key;
    String url;                 // the last address the page used for it
    final String format;        // MediaDetector.HLS / DASH / MP4 / WebM
    final String pageUrl;       // the page it was found on (sent as Referer when its manifest is read)
    final List<String> how = new ArrayList<>();   // "request", "element", "playing", "page timing"
    int elementHeight;          // a <video> element's decoded height, when the page reported one
    boolean checked;            // manifest read (HLS / DASH)
    boolean checking;
    String checkError;          // why the manifest could not be read
    MediaDetector.Manifest manifest;
    int chosen = -1;            // -1 = Auto, else index into manifest.variants (HLS only)

    MediaSource(String key, String url, String format, String pageUrl) {
        this.key = key; this.url = url; this.format = format; this.pageUrl = pageUrl;
    }

    boolean drm() { return manifest != null && manifest.drm; }

    boolean isManifest() { return MediaDetector.HLS.equals(format) || MediaDetector.DASH.equals(format); }

    /** The address the actions use: the chosen HLS quality, else the source itself. */
    String target() {
        if (chosen >= 0 && manifest != null && chosen < manifest.variants.size()) {
            String u = manifest.variants.get(chosen).url;
            if (u != null) return u;
        }
        return url;
    }

    /** Only qualities the source itself advertises; otherwise "Quality unavailable". */
    String qualityText() {
        if (isManifest()) {
            if (checking) return "Checking quality…";
            if (checkError != null) return "Quality unavailable (" + checkError + ")";
            if (manifest == null || !manifest.valid) return checked ? "Quality unavailable" : "Quality not checked yet";
            if (manifest.drm) return "Protected (DRM): cannot be played outside the site";
            if (manifest.variants.isEmpty()) return "Quality unavailable";
            StringBuilder b = new StringBuilder(MediaDetector.DASH.equals(format) ? "Auto (adaptive): " : "Auto, ");
            for (int i = 0; i < manifest.variants.size(); i++) { if (i > 0) b.append(", "); b.append(manifest.variants.get(i).label()); }
            return b.toString();
        }
        if (elementHeight > 0) return elementHeight + "p (as played on the page)";
        return "Quality unavailable";
    }

    String chosenLabel() {
        if (chosen < 0 || manifest == null || chosen >= manifest.variants.size()) return "Auto";
        return manifest.variants.get(chosen).label();
    }

    /** HLS quality can be chosen by address; DASH qualities are picked by the player. */
    boolean canChoose() {
        return MediaDetector.HLS.equals(format) && manifest != null && !manifest.drm && manifest.variants.size() > 1;
    }
}
