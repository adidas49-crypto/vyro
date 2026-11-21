# VYRO Stream Browser

A small Android browser (package `com.vyro.streambrowser`, Android 8.0+) that lists the video sources a web page loads
and hands them to VYRO Mobile, which plays them on the phone or sends them to a TV with its existing Play on TV link.

## How sources are found
1. **WebView requests**: `shouldInterceptRequest` sees the addresses the page asks for (read only: every request is loaded unchanged).
2. **Video elements**: `video` / `source` elements, including ones scripts add later (MutationObserver), and the playing element's decoded height.
3. **Resource timing**: media files the page has loaded (`performance.getEntriesByType('resource')`).

The page script (`assets/detect.js`) is read with `evaluateJavascript`. There is **no JavaScript bridge**: websites cannot call into the app.
Duplicates are merged by host + path (tokens in the query do not create new entries). Quality and audio playlists of an HLS master are
folded into it. HLS / DASH manifests are read once (with the page's cookies and the page as Referer, as the page itself would) to list the
qualities they advertise; when none are advertised the app says **Quality unavailable**. DRM-protected manifests (SAMPLE-AES / FairPlay /
Widevine / PlayReady, DASH `ContentProtection`) are shown as protected and cannot be sent or played externally.

## Ad blocker (1.2.0)
On by default; menu → "Ad blocker" turns it off, "Allow ads on <site>" makes an exception for one site.
- **EasyList + EasyPrivacy** (`assets/easylist.txt.gz`, `assets/easyprivacy.txt.gz`, ~107,000 blocking and ~24,000 hiding rules;
  GPLv3 / CC BY-SA 3.0), run by `Filters.java`: `||host^`, path patterns, `*` / `^` / `|`, the options script, image, stylesheet,
  subdocument, media, font, xmlhttprequest, other, third-party, domain=, match-case, `@@` exceptions including `$document`,
  `$elemhide`, `$generichide`, and element hiding (`##`, `site##`, `#@#`). Rules it cannot follow exactly (regular expressions,
  `$redirect`, `$csp`, `$removeparam`, scriptlets, extended CSS) are left out rather than guessed.
- **StevenBlack/hosts** (`assets/blocklist.txt.gz`, ~76,000 ad / tracker / malware domains, MIT).
- Pop-ups are blocked; a page cannot jump to another site by itself (no tap, not a server redirect) or redirect to a listed domain.
- Video ads from blocked servers are not shown as detected media. An address you type yourself is never blocked.
- Not done: no anti-ad-blocker evasion. Sites that refuse ad blockers need "Allow ads on <site>".
Licences: `assets/blocklist-LICENSE.txt`. Update the lists by replacing the three `.gz` files.

Not done: no DRM, sign-in or access-control bypass; no site-specific extraction; no downloads; no analytics or tracking.
Cross-origin embedded players are only visible through their requests; pages that build streams from `blob:` addresses are only visible
when their playlist request is.

## Send to VYRO: the share contract
```
action   android.intent.action.SEND
type     text/plain
extras   android.intent.extra.TEXT        the media address
         com.vyro.extra.STREAM_URL        the media address
         com.vyro.extra.STREAM_TYPE       HLS | DASH | MP4 | WebM
         android.intent.extra.SUBJECT     the page title (optional)
```
The intent goes straight to VYRO Mobile (`com.mhs.mytv`) when it is installed, otherwise to the Android share sheet.

### Receiver side (VYRO Mobile)
VYRO Mobile is not in this repository. Its receiver is in VYRO Mobile integrated test build 61 and later (`MainActivity.linkFrom`):
an `ACTION_SEND` `text/plain` intent filter; `EXTRA_TEXT` (build 61) and `com.vyro.extra.STREAM_URL` / `STREAM_TYPE` (build 62) are read,
the link is checked again (direct MP4 / MKV / WebM, HLS, DASH; web pages, DRM and magnet links refused), then played with
"Play on this phone" or sent with "Send to TV" through VYRO's existing Play on TV command. Each TV checks the link again before playing;
from build 63 the TV reports to the phone when it received the link, and why it could not play it.

Whether a link plays on Android TV / Google TV, Samsung Tizen or LG webOS depends on that platform's player and on the site:
links that only work with the site's cookies or Referer will be refused by the server when the TV asks for them.

## Build
GitHub Actions: `.github/workflows/vyro-browser-apk.yml` (Java 17, Android SDK 34, Gradle 8.7, `testDebugUnitTest`, `assembleDebug`),
artifact `vyro-stream-browser-debug-apk` → `app-debug.apk` (debug-signed).
Update the blocklist: download StevenBlack/hosts, keep the domain column, gzip it into `app/src/main/assets/blocklist.txt.gz`.
