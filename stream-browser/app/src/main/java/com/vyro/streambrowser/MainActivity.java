package com.vyro.streambrowser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Message;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.net.http.SslError;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.PermissionRequest;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebViewDatabase;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.GZIPInputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * VYRO Stream Browser: a WebView browser that lists the video sources a page loads (WebView request interception,
 * the page's own video elements and its resource timing), with Copy / Play externally / Send to VYRO.
 * It never reads past DRM, sign-ins or other site protections, adds no ads, and sends nothing anywhere except where you send a link
 * yourself. Its ad blocker (on by default, off for any site you choose) stops requests to listed ad / tracker / malware domains,
 * pop-ups, and redirects to listed domains.
 */
public class MainActivity extends Activity {

    static final String HOME = "file:///android_asset/home.html";
    static final String VYRO_PACKAGE = "com.mhs.mytv";
    static final String EXTRA_STREAM_URL = "com.vyro.extra.STREAM_URL";
    static final String EXTRA_STREAM_TYPE = "com.vyro.extra.STREAM_TYPE";
    static final int MAX_MANIFEST_CHECKS = 30;   // per page

    static final int BG = Color.parseColor("#0B0B0F"), BAR = Color.parseColor("#141419"), CARD = Color.parseColor("#1C1C25"),
            RED = Color.parseColor("#E50914"), TXT = Color.parseColor("#ECECF2"), DIM = Color.parseColor("#9A9AAA");

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService pool = Executors.newFixedThreadPool(2);
    private final LinkedHashMap<String, MediaSource> found = new LinkedHashMap<>();
    private final Set<String> children = new HashSet<>();

    // ad blocker
    final AdBlock ads = new AdBlock();
    final AtomicInteger blockedHere = new AtomicInteger();
    volatile boolean adOn = true;
    volatile String siteNow = "";
    private volatile Set<String> adAllow = new HashSet<>();   // replaced whole, never edited (read on network threads)
    private SharedPreferences prefs;
    final Filters filters = new Filters();                  // EasyList + EasyPrivacy
    private volatile boolean filtersReady;
    private String hideSite, hideJs;                         // the element-hiding script, built once per site
    // common ad boxes the lists' generic rules leave out
    static final String EXTRA_HIDE = "ins.adsbygoogle,.adsbygoogle,[id^=\"google_ads_\"],[id^=\"div-gpt-ad\"],iframe[src*=\"doubleclick.net\"],"
            + "iframe[src*=\"googlesyndication\"],[data-ad-slot],[data-adunit],.ad-banner,.ad-container,.ad-slot,.adbox,.ads-box{display:none!important}\n";

    private FrameLayout root;
    private LinearLayout content, panel, panelList;
    private WebView web;
    private EditText address;
    private TextView mediaButton, errorBar, panelTitle;
    private ProgressBar progress;
    private View fullView;
    private WebChromeClient.CustomViewCallback fullCallback;

    private String detectJs = "";
    private volatile String pageUrl = "";
    private boolean mse, polling;
    private int checks;

    // ------------------------------------------------------------------ setup

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        detectJs = asset("detect.js");
        prefs = getSharedPreferences("browser", MODE_PRIVATE);
        adOn = prefs.getBoolean("adblock", true);
        adAllow = new HashSet<>(prefs.getStringSet("adAllow", new HashSet<String>()));
        askRedirects = prefs.getBoolean("askRedirects", true);
        pool.execute(() -> {
            try (InputStream in = new GZIPInputStream(getAssets().open("blocklist.txt.gz"))) { ads.load(in); } catch (Exception ignored) { }
            try {
                Filters f = filters;
                for (String n : new String[] { "easylist.txt.gz", "easyprivacy.txt.gz" })
                    try (InputStream in = new GZIPInputStream(getAssets().open(n))) { f.load(in); }
                filtersReady = true;
            } catch (Exception ignored) { }
        });
        buildUi();
        setupWebView();
        if (!handle(getIntent())) web.loadUrl(HOME);
    }

    private int dp(float v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    private TextView text(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    private GradientDrawable round(int color, float r) {
        GradientDrawable g = new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(r)); return g;
    }

    private TextView navButton(String label, String desc, View.OnClickListener l) {
        TextView b = text(label, 20, TXT, false);
        b.setGravity(Gravity.CENTER); b.setContentDescription(desc);
        b.setMinWidth(dp(40)); b.setMinHeight(dp(44)); b.setPadding(dp(6), 0, dp(6), 0);
        b.setOnClickListener(l);
        b.setBackgroundResource(android.R.drawable.list_selector_background);
        return b;
    }

    private void buildUi() {
        root = new FrameLayout(this);
        root.setBackgroundColor(BG);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content, new FrameLayout.LayoutParams(-1, -1));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(BAR);
        bar.setPadding(dp(4), dp(4), dp(4), dp(4));
        bar.addView(navButton("‹", "Back", v -> { if (web.canGoBack()) web.goBack(); }));
        bar.addView(navButton("›", "Forward", v -> { if (web.canGoForward()) web.goForward(); }));
        bar.addView(navButton("⟳", "Refresh", v -> web.reload()));
        bar.addView(navButton("⌂", "Home", v -> web.loadUrl(HOME)));

        address = new EditText(this);
        address.setSingleLine(true);
        address.setHint("Search or type a web address");
        address.setHintTextColor(DIM); address.setTextColor(TXT);
        address.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        address.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        address.setImeOptions(EditorInfo.IME_ACTION_GO);
        address.setSelectAllOnFocus(true);
        address.setBackground(round(CARD, 20));
        address.setPadding(dp(14), dp(8), dp(14), dp(8));
        address.setOnEditorActionListener((v, id, ev) -> {
            if (id == EditorInfo.IME_ACTION_GO || (ev != null && ev.getKeyCode() == KeyEvent.KEYCODE_ENTER && ev.getAction() == KeyEvent.ACTION_DOWN)) { go(address.getText().toString()); return true; }
            return false;
        });
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(0, dp(40), 1f);
        alp.setMargins(dp(4), 0, dp(4), 0);
        bar.addView(address, alp);

        mediaButton = navButton("▶ 0", "Detected media", v -> togglePanel());
        mediaButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        mediaButton.setTypeface(Typeface.DEFAULT_BOLD);
        bar.addView(mediaButton);
        bar.addView(navButton("⋮", "Menu", this::menu));
        content.addView(bar, new LinearLayout.LayoutParams(-1, -2));

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(RED));
        content.addView(progress, new LinearLayout.LayoutParams(-1, dp(3)));

        errorBar = text("", 14, TXT, false);
        errorBar.setBackgroundColor(Color.parseColor("#5A1016"));
        errorBar.setPadding(dp(14), dp(10), dp(14), dp(10));
        errorBar.setVisibility(View.GONE);
        errorBar.setOnClickListener(v -> { errorBar.setVisibility(View.GONE); web.reload(); });
        content.addView(errorBar, new LinearLayout.LayoutParams(-1, -2));

        web = new WebView(this);
        web.setBackgroundColor(BG);
        content.addView(web, new LinearLayout.LayoutParams(-1, 0, 1f));

        // the detected-media panel: a sheet over the lower part of the screen
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(round(BAR, 18));
        panel.setPadding(dp(14), dp(12), dp(14), dp(8));
        panel.setVisibility(View.GONE);
        panel.setElevation(dp(12));
        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        panelTitle = text("Detected media", 18, TXT, true);
        head.addView(panelTitle, new LinearLayout.LayoutParams(0, -2, 1f));
        head.addView(navButton("✕", "Close", v -> panel.setVisibility(View.GONE)));
        panel.addView(head);
        ScrollView sv = new ScrollView(this);
        panelList = new LinearLayout(this);
        panelList.setOrientation(LinearLayout.VERTICAL);
        sv.addView(panelList);
        panel.addView(sv, new LinearLayout.LayoutParams(-1, 0, 1f));
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(-1, (int) (getResources().getDisplayMetrics().heightPixels * 0.62f), Gravity.BOTTOM);
        root.addView(panel, plp);

        setContentView(root);
    }

    private void setupWebView() {
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setSupportMultipleWindows(true);                  // pop-ups come to onCreateWindow: blocked, or opened in this tab
        s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setAllowFileAccess(false);                        // websites cannot read the phone's files (the app's own home page is an asset)
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSafeBrowsingEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false);
        // no addJavascriptInterface: nothing in the app can be called from a website

        web.setWebViewClient(new Client(this));

        web.setWebChromeClient(new Chrome(this));

        // a link the site offers as a video download: listed like any other source (nothing is downloaded)
        web.setDownloadListener((url, ua, cd, mime, len) -> {
            if (MediaDetector.classify(url, mime) != null) { add(url, mime, "download link", 0); toast("Video added to the detected media"); }
            else toast("Downloads are not supported in VYRO Stream Browser");
        });
    }


    /* the WebView's clients and the poll timer are static nested classes holding the activity (no inner-class constructors) */
    static final class Client extends WebViewClient {
        private final MainActivity a;
        Client(MainActivity a) { this.a = a; }
        @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
            String to = r.getUrl().toString();
            // 1.3.0: magnet links are not opened; redirects to another site are asked about first (Follow / Stay)
            if (to.regionMatches(true, 0, "magnet:", 0, 7)) { a.magnetNotice(); return true; }
            if (r.isForMainFrame() && !(a.adActive() && a.ads.blocked(to))) {
                String d = Redirects.decide(a.pageUrl, to, r.isRedirect(), r.hasGesture(), a.askRedirects);
                if (Redirects.ASK.equals(d)) { a.askRedirect(a.pageUrl, to); return true; }
            }
            if (a.adActive() && r.isForMainFrame()) {
                // a page sending you to a listed ad / malware site (an address you type is never stopped)
                if (a.ads.blocked(to)) { a.blockedHere.incrementAndGet(); a.toast("Ad blocker stopped a redirect to an ad site"); return true; }
                // a page jumping to another site by itself (no tap, not a server redirect): the usual pop-under / click-jack trick
                String from = a.pageUrl;
                if (!r.hasGesture() && !r.isRedirect() && from.startsWith("http") && to.startsWith("http")
                        && !Filters.site(AdBlock.hostOf(to)).equals(Filters.site(AdBlock.hostOf(from)))) {
                    a.blockedHere.incrementAndGet();
                    a.toast("Blocked an automatic jump to " + AdBlock.hostOf(to) + " (allow ads on this site to permit it)");
                    return true;
                }
            }
            return a.external(r.getUrl());
        }

        @Override public void onPageStarted(WebView v, String url, Bitmap fav) {
            if (!sameDocument(url, a.pageUrl)) a.newPage(url);
            a.showAddress(url);
            a.errorBar.setVisibility(View.GONE);
        }

        @Override public void onPageFinished(WebView v, String url) { a.showAddress(url); a.poll(); a.hideAds(); }

        @Override public void onPageCommitVisible(WebView v, String url) { a.hideAds(); }

        @Override public void doUpdateVisitedHistory(WebView v, String url, boolean reload) { a.showAddress(url); }

        // detection 1: every request the WebView makes (read only; null = load it normally, unchanged)
        @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
            final String u = r.getUrl().toString();
            if (!r.isForMainFrame() && a.adActive() && (a.ads.blocked(u)
                    || a.filtersReady && a.filters.blocks(u, a.pageUrl, Filters.typeOf(u, r.getRequestHeaders().get("Accept"), false)))) {
                a.blockedHere.incrementAndGet();
                return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream(new byte[0]));
            }
            if (MediaDetector.classify(u, null) != null) a.seenRequest(u);
            return null;
        }

        @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
            if (r.isForMainFrame()) a.showError("This page could not be loaded: " + e.getDescription() + ". Tap to try again.");
        }

        @Override public void onReceivedHttpError(WebView v, WebResourceRequest r, WebResourceResponse e) {
            if (r.isForMainFrame() && e.getStatusCode() >= 400) a.showError("The site answered with error " + e.getStatusCode() + ". Tap to try again.");
        }

        @Override public void onReceivedSslError(WebView v, SslErrorHandler h, SslError e) {
            h.cancel();   // never continue past an invalid certificate
            a.showError("This site's security certificate is not valid, so the page was not opened.");
        }
    }

    /** a pop-up allowed on this site: its address is opened in this tab, the extra window is thrown away */
    static final class PopupCatcher extends WebViewClient {
        private final MainActivity a;
        PopupCatcher(MainActivity a) { this.a = a; }
        @Override public boolean shouldOverrideUrlLoading(WebView t, WebResourceRequest r) { a.open(r.getUrl().toString()); t.destroy(); return true; }
    }

    static final class Chrome extends WebChromeClient {
        private final MainActivity a;
        Chrome(MainActivity a) { this.a = a; }
        @Override public void onProgressChanged(WebView v, int p) {
            a.progress.setProgress(p);
            a.progress.setVisibility(p >= 100 ? View.INVISIBLE : View.VISIBLE);
        }

        @Override public void onShowCustomView(View view, CustomViewCallback cb) { a.enterFullscreen(view, cb); }

        @Override public void onHideCustomView() { a.exitFullscreen(); }

        @Override public void onPermissionRequest(PermissionRequest r) { r.deny(); }   // no camera / microphone for websites

        // pop-ups: blocked while the ad blocker is on for this site; otherwise opened in this tab
        @Override public boolean onCreateWindow(WebView view, boolean dialog, boolean gesture, Message result) {
            if (a.adActive()) { a.blockedHere.incrementAndGet(); a.toast("Pop-up blocked"); return false; }
            final WebView tmp = new WebView(view.getContext());
            tmp.setWebViewClient(new PopupCatcher(a));
            ((WebView.WebViewTransport) result.obj).setWebView(tmp);
            result.sendToTarget();
            return true;
        }
    }

    // ------------------------------------------------------------------ navigation

    static boolean sameDocument(String a, String b) {
        if (a == null || b == null) return false;
        int i = a.indexOf('#'), j = b.indexOf('#');
        return (i < 0 ? a : a.substring(0, i)).equals(j < 0 ? b : b.substring(0, j));
    }

    private void go(String in) {
        String t = in == null ? "" : in.trim();
        if (t.isEmpty()) return;
        String low = t.toLowerCase();
        String url;
        if (low.startsWith("https://") || low.startsWith("http://")) url = t;
        else if (!t.contains(" ") && t.contains(".") && !t.startsWith(".")) url = "https://" + t;
        else { try { url = "https://duckduckgo.com/?q=" + URLEncoder.encode(t, "UTF-8"); } catch (Exception e) { return; } }   // (String, Charset) needs Android 13
        hideKeyboard();
        web.loadUrl(url);
    }

    /** Links that are not web pages (mail, phone, app links) go to the app that handles them; intent: links only use their web fallback. */
    // ------------------------------------------------------------------ 1.3.0: redirects and magnet links

    boolean askRedirects = true;
    private AlertDialog redirectDlg;

    /** a page wants to send you to another site: where it goes, and Follow or Stay (asked again at each further step) */
    void askRedirect(final String from, final String to) {
        ui.post(() -> {
            if (redirectDlg != null && redirectDlg.isShowing()) redirectDlg.dismiss();
            String fh = AdBlock.hostOf(from), th = AdBlock.hostOf(to);
            redirectDlg = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Go to " + (th.isEmpty() ? "another site" : th) + "?")
                    .setMessage((fh.isEmpty() ? "This link" : fh) + " wants to send you to:\n\n" + (to.length() > 400 ? to.substring(0, 400) + "…" : to)
                            + "\n\nFollow it, or stay where you are. If it goes on to another site, you'll be asked again.")
                    .setPositiveButton("Follow", (d, w) -> web.loadUrl(to))
                    .setNegativeButton("Stay", null)
                    .setNeutralButton("Copy address", (d, w) -> {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Address", to));
                        toast("Address copied");
                    })
                    .show();
        });
    }

    void magnetNotice() {
        ui.post(() -> new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Magnet link not opened")
                .setMessage("This is a torrent (magnet) link. VYRO Stream Browser doesn't open or download torrents.")
                .setPositiveButton("OK", null).show());
    }

    private boolean external(Uri u) {
        String sc = u.getScheme() == null ? "" : u.getScheme().toLowerCase();
        if (sc.equals("magnet")) { magnetNotice(); return true; }
        if (sc.equals("http") || sc.equals("https")) return false;
        if (sc.equals("intent")) {
            try {
                Intent i = Intent.parseUri(u.toString(), Intent.URI_INTENT_SCHEME);
                String fb = i.getStringExtra("browser_fallback_url");
                if (fb != null && (fb.startsWith("https://") || fb.startsWith("http://"))) web.loadUrl(fb);
            } catch (Exception ignored) { }
            return true;
        }
        if (sc.equals("mailto") || sc.equals("tel") || sc.equals("market") || sc.equals("geo")) {
            try { startActivity(new Intent(Intent.ACTION_VIEW, u).addCategory(Intent.CATEGORY_BROWSABLE)); } catch (ActivityNotFoundException ignored) { }
        }
        return true;   // anything else (javascript:, file:, content:, data: from a link) is not opened
    }

    private void showAddress(String url) {
        if (address.hasFocus()) return;
        address.setText(url == null || url.startsWith("file:") ? "" : url);
    }

    private void showError(String m) { errorBar.setText(m); errorBar.setVisibility(View.VISIBLE); }

    private void hideKeyboard() {
        address.clearFocus();
        InputMethodManager im = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (im != null) im.hideSoftInputFromWindow(address.getWindowToken(), 0);
        web.requestFocus();
    }

    /** Links opened with, or shared to, VYRO Stream Browser. */
    private boolean handle(Intent i) {
        if (i == null) return false;
        String a = i.getAction();
        if (Intent.ACTION_VIEW.equals(a) && i.getData() != null) {
            String sc = i.getData().getScheme();
            if ("https".equalsIgnoreCase(sc) || "http".equalsIgnoreCase(sc)) { web.loadUrl(i.getData().toString()); return true; }
        } else if (Intent.ACTION_SEND.equals(a)) {
            CharSequence cs = i.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (cs != null) {
                Matcher m = Pattern.compile("https?://[^\\s\"'<>]+").matcher(cs);
                if (m.find()) web.loadUrl(m.group());
                else go(cs.toString());
                return true;
            }
        }
        return false;
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); handle(i); }

    // ------------------------------------------------------------------ detection

    private void newPage(String url) {
        pageUrl = url == null ? "" : url;
        siteNow = AdBlock.siteKey(pageUrl);
        blockedHere.set(0);
        found.clear(); children.clear(); mse = false; checks = 0;
        refresh();
    }

    /** detection 2 and 3: the page's video elements (also ones its scripts add later) and its resource timing, read every 2 s */
    private final Runnable pollTask = new PollTask(this);

    static final class PollTask implements Runnable {
        private final MainActivity a;
        PollTask(MainActivity a) { this.a = a; }
        @Override public void run() { a.poll(); if (a.polling) a.ui.postDelayed(this, 2000); }
    }

    private void poll() {
        String u = web.getUrl();
        if (u == null || !(u.startsWith("https://") || u.startsWith("http://")) || detectJs.isEmpty()) return;
        hideAds();
        web.evaluateJavascript(detectJs, value -> {
            try {
                Object o = new JSONTokener(value).nextValue();
                if (!(o instanceof String)) return;
                JSONObject j = new JSONObject((String) o);
                if (j.optBoolean("mse") && !mse) { mse = true; refresh(); }
                JSONArray items = j.optJSONArray("items");
                if (items == null) return;
                for (int k = 0; k < items.length() && k < 300; k++) {
                    JSONArray e = items.optJSONArray(k);
                    if (e != null) add(e.optString(0), null, e.optString(1, "element"), e.optInt(2));
                }
            } catch (Exception ignored) { }
        });
    }

    /** detection 1, from the WebView's network thread: handled on the UI thread */
    void seenRequest(final String u) { ui.post(() -> add(u, null, "request", 0)); }

    /** One sighting of a media address; duplicates (same host + path) are merged. */
    void add(String url, String mime, String how, int height) {
        String fmt = MediaDetector.classify(url, mime);
        if (fmt == null) return;
        if (adActive() && (ads.blocked(url) || filtersReady && filters.blocks(url, pageUrl, Filters.MEDIA))) return;   // video ads are not "detected media"
        String k = MediaDetector.key(url);
        if (children.contains(k)) return;                  // a quality / audio playlist of a master already listed
        MediaSource s = found.get(k);
        boolean isNew = s == null;
        if (isNew) {
            if (found.size() >= 100) return;
            s = new MediaSource(k, url, fmt, pageUrl);
            found.put(k, s);
        } else s.url = url;
        if (how != null && !s.how.contains(how)) s.how.add(how);
        if (height > s.elementHeight) s.elementHeight = height;
        if (isNew && s.isManifest()) check(s);
        refresh();
    }

    /** Reads an HLS / DASH manifest once, to list the qualities it advertises (and whether it is DRM-protected). */
    private void check(final MediaSource s) {
        if (checks >= MAX_MANIFEST_CHECKS || s.checking) return;
        checks++;
        s.checking = true;
        final String ua = web.getSettings().getUserAgentString(), page = pageUrl, url = s.url;
        final String cookies = CookieManager.getInstance().getCookie(url);
        pool.execute(() -> {
            final ManifestFetcher.Result r = ManifestFetcher.fetch(url, ua, page, cookies);
            ui.post(() -> {
                s.checking = false; s.checked = true;
                if (!sameDocument(page, pageUrl)) return;      // the page changed meanwhile
                if (r.error != null) { s.checkError = r.error; refresh(); return; }
                String base = r.finalUrl != null ? r.finalUrl : url;
                s.manifest = MediaDetector.HLS.equals(s.format) ? MediaDetector.parseHls(base, r.text) : MediaDetector.parseDash(r.text);
                if (s.manifest.master) {
                    for (String c : s.manifest.children) children.add(MediaDetector.key(c));
                    Iterator<Map.Entry<String, MediaSource>> it = found.entrySet().iterator();
                    while (it.hasNext()) { MediaSource o = it.next().getValue(); if (o != s && children.contains(o.key)) it.remove(); }
                }
                refresh();
            });
        });
    }

    // ------------------------------------------------------------------ panel

    private void togglePanel() {
        if (panel.getVisibility() == View.VISIBLE) { panel.setVisibility(View.GONE); return; }
        hideKeyboard();
        poll();
        panel.setVisibility(View.VISIBLE);
        refresh();
    }

    private List<MediaSource> visible() {
        List<MediaSource> l = new ArrayList<>();
        for (MediaSource s : found.values()) if (!children.contains(s.key)) l.add(s);
        return l;
    }

    private void refresh() {
        List<MediaSource> l = visible();
        mediaButton.setText("▶ " + l.size());
        mediaButton.setTextColor(l.isEmpty() ? TXT : RED);
        if (panel.getVisibility() != View.VISIBLE) return;
        panelTitle.setText("Detected media (" + l.size() + ")");
        panelList.removeAllViews();
        if (l.isEmpty()) {
            note(web.getUrl() != null && web.getUrl().startsWith("file:") ? "Open a website first." :
                    "No video found yet. Start the video on the page: sources appear here as the page loads them. Videos inside some embedded players cannot be seen from here.");
        }
        if (mse) note("This page streams through Media Source Extensions. Its playlist is listed here only when the page requested one this browser could see.");
        for (MediaSource s : l) panelList.addView(row(s));
        if (!l.isEmpty()) note("Sending passes the address only. Some sites allow their videos only on their own pages, or only for a signed-in browser; those will not play in VYRO or on a TV.");
    }

    private void note(String m) {
        TextView t = text(m, 13, DIM, false);
        t.setPadding(0, dp(8), 0, dp(8));
        panelList.addView(t);
    }

    private View row(final MediaSource s) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(round(CARD, 12));
        c.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(6), 0, dp(6));
        c.setLayoutParams(lp);

        TextView f = text(s.format, 13, RED, true);
        c.addView(f);
        TextView u = text(MediaDetector.display(s.url), 14, TXT, false);
        u.setSingleLine(true); u.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        c.addView(u);
        c.addView(text(s.qualityText(), 13, DIM, false));
        c.addView(text("Found by: " + TextUtils.join(", ", s.how), 12, DIM, false));

        if (s.canChoose()) {
            TextView q = pill("Quality: " + s.chosenLabel() + " ▾", false);
            q.setOnClickListener(v -> chooseQuality(s));
            LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(-2, -2);
            qp.setMargins(0, dp(8), 0, 0);
            c.addView(q, qp);
        }

        LinearLayout acts = new LinearLayout(this);
        acts.setPadding(0, dp(8), 0, 0);
        boolean blocked = s.drm();
        acts.addView(action(pill("Copy URL", false), v -> copy(s)));
        acts.addView(action(pill("Play externally", false), blocked ? null : v -> playExternally(s)));
        acts.addView(action(pill("Send to VYRO", true), blocked ? null : v -> sendToVyro(s)));
        c.addView(acts);
        return c;
    }

    private TextView pill(String label, boolean primary) {
        TextView b = text(label, 13, Color.WHITE, true);
        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setBackground(round(primary ? RED : Color.parseColor("#2C2C38"), 16));
        return b;
    }

    private View action(TextView b, View.OnClickListener l) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1f);
        p.setMargins(0, 0, dp(6), 0);
        b.setLayoutParams(p);
        if (l == null) { b.setAlpha(0.35f); b.setEnabled(false); } else b.setOnClickListener(l);
        return b;
    }

    private void chooseQuality(final MediaSource s) {
        final List<MediaDetector.Variant> vs = s.manifest.variants;
        String[] names = new String[vs.size() + 1];
        names[0] = "Auto";
        for (int i = 0; i < vs.size(); i++) names[i + 1] = vs.get(i).label();
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Quality")
                .setSingleChoiceItems(names, s.chosen + 1, (d, which) -> { s.chosen = which - 1; d.dismiss(); refresh(); })
                .show();
    }

    // ------------------------------------------------------------------ actions

    private void copy(MediaSource s) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Media URL", s.target()));
        toast("Address copied");
    }

    private void playExternally(MediaSource s) {
        Intent i = new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(Uri.parse(s.target()), MediaDetector.mimeOf(s.format));
        try { startActivity(Intent.createChooser(i, "Play with")); }
        catch (ActivityNotFoundException e) { toast("No video player on this phone can open it"); }
    }

    /** The share contract: ACTION_SEND, text/plain, EXTRA_TEXT + com.vyro.extra.STREAM_URL / STREAM_TYPE. VYRO first, else the share sheet. */
    static Intent vyroIntent(String url, String format, String title) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, url);
        i.putExtra(EXTRA_STREAM_URL, url);
        i.putExtra(EXTRA_STREAM_TYPE, format);
        if (title != null && !title.isEmpty()) i.putExtra(Intent.EXTRA_SUBJECT, title.length() > 200 ? title.substring(0, 200) : title);
        return i;
    }

    private void sendToVyro(MediaSource s) {
        Intent i = vyroIntent(s.target(), s.format, web.getTitle());
        Intent direct = new Intent(i).setPackage(VYRO_PACKAGE);
        try {
            if (direct.resolveActivity(getPackageManager()) != null) { startActivity(direct); return; }
            startActivity(Intent.createChooser(i, "Send to VYRO"));
            toast("VYRO is not installed on this phone: choose an app");
        } catch (ActivityNotFoundException e) { toast("No app can receive the link"); }
    }

    // ------------------------------------------------------------------ menu, full screen, lifecycle

    private void menu(View anchor) {
        PopupMenu m = new PopupMenu(this, anchor);
        String site = siteNow;
        boolean web0 = web.getUrl() != null && web.getUrl().startsWith("http");
        m.getMenu().add(0, 3, 0, adOn ? "Ad blocker: On (" + blockedHere.get() + " blocked on this page) · turn off" : "Ad blocker: Off · turn on");
        if (adOn && web0 && !site.isEmpty())
            m.getMenu().add(0, 4, 1, adAllow.contains(site) ? "Block ads on " + site + " again" : "Allow ads on " + site);
        m.getMenu().add(0, 5, 2, askRedirects ? "Ask before going to another site: On · turn off" : "Ask before going to another site: Off · turn on");
        m.getMenu().add(0, 1, 2, "Clear browsing data");
        m.getMenu().add(0, 2, 3, "About");
        m.setOnMenuItemClickListener(it -> {
            if (it.getItemId() == 3) { adOn = !adOn; prefs.edit().putBoolean("adblock", adOn).apply(); toast(adOn ? "Ad blocker on" : "Ad blocker off"); web.reload(); }
            else if (it.getItemId() == 4) {
                Set<String> n = new HashSet<>(adAllow);
                if (!n.remove(site)) n.add(site);
                adAllow = n;
                prefs.edit().putStringSet("adAllow", new HashSet<>(n)).apply();
                toast(adAllow.contains(site) ? "Ads allowed on " + site : "Ads blocked on " + site);
                web.reload();
            }
            else if (it.getItemId() == 5) { askRedirects = !askRedirects; prefs.edit().putBoolean("askRedirects", askRedirects).apply(); toast(askRedirects ? "You'll be asked before a page sends you to another site" : "Pages may send you to other sites without asking"); }
            else if (it.getItemId() == 1) clearData();
            else new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle(R.string.app_name)
                    .setMessage("Version " + versionName() + "\n\nLists the video sources a page loads and sends them to VYRO. No ads, analytics or tracking. Protected (DRM) streams and site sign-ins are never bypassed."
                            + "\n\nAd blocker: " + filters.networkRules() + " blocking rules and " + filters.hidingRules() + " hiding rules from EasyList and EasyPrivacy"
                            + " (easylist.to; GPLv3 / CC BY-SA 3.0), " + ads.size() + " ad, tracker and malware domains from StevenBlack/hosts (MIT licence, © Steven Black),"
                            + " plus pop-up and automatic-redirect blocking.")
                    .setPositiveButton("OK", null).show();
            return true;
        });
        m.show();
    }

    private String versionName() {
        try { return getPackageManager().getPackageInfo(getPackageName(), 0).versionName; } catch (Exception e) { return ""; }
    }

    private void clearData() {
        web.clearCache(true);
        web.clearHistory();
        web.clearFormData();
        CookieManager.getInstance().removeAllCookies(null);
        CookieManager.getInstance().flush();
        WebStorage.getInstance().deleteAllData();
        WebViewDatabase.getInstance(this).clearHttpAuthUsernamePassword();
        newPage(pageUrl);
        web.loadUrl(HOME);
        toast("Browsing data cleared");
    }

    private void enterFullscreen(View v, WebChromeClient.CustomViewCallback cb) {
        if (fullView != null) { cb.onCustomViewHidden(); return; }
        fullView = v; fullCallback = cb;
        root.addView(v, new FrameLayout.LayoutParams(-1, -1));
        content.setVisibility(View.GONE); panel.setVisibility(View.GONE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
    }

    private void exitFullscreen() {
        if (fullView == null) return;
        root.removeView(fullView);
        fullView = null;
        content.setVisibility(View.VISIBLE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        if (fullCallback != null) { fullCallback.onCustomViewHidden(); fullCallback = null; }
    }

    @Override public void onBackPressed() {
        if (fullView != null) { exitFullscreen(); return; }
        if (panel.getVisibility() == View.VISIBLE) { panel.setVisibility(View.GONE); return; }
        if (web.canGoBack()) { web.goBack(); return; }
        super.onBackPressed();
    }

    @Override protected void onResume() {
        super.onResume();
        web.onResume();
        if (!polling) { polling = true; ui.postDelayed(pollTask, 2000); }
    }

    @Override protected void onPause() {
        polling = false;
        ui.removeCallbacks(pollTask);
        web.onPause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        polling = false;
        ui.removeCallbacksAndMessages(null);
        pool.shutdownNow();
        if (web != null) { ((ViewGroup) web.getParent()).removeView(web); web.destroy(); }
        super.onDestroy();
    }

    void toast(final String m) { ui.post(() -> Toast.makeText(this, m, Toast.LENGTH_SHORT).show()); }

    boolean adActive() { return adOn && (ads.size() > 0 || filtersReady) && !adAllow.contains(siteNow); }

    /** element hiding: the lists' style sheet for this site, added once per page (checked cheaply first, as pages are polled) */
    void hideAds() {
        if (!adActive() || !filtersReady) return;
        final String page = pageUrl;
        if (!page.startsWith("http")) return;
        web.evaluateJavascript("!!document.getElementById('__vyroAdCss')", v -> {
            if ("true".equals(v) || !sameDocument(page, pageUrl)) return;
            pool.execute(() -> {
                final String js = hideScript(page);
                if (js != null) ui.post(() -> { if (sameDocument(page, pageUrl) && adActive()) web.evaluateJavascript(js, null); });
            });
        });
    }

    private synchronized String hideScript(String page) {
        String site = AdBlock.siteKey(page);
        if (site.equals(hideSite)) return hideJs;
        String css = filters.pageAllowed(page, Filters.DOCUMENT) ? "" : filters.css(page) + EXTRA_HIDE;
        hideSite = site;
        hideJs = css.isEmpty() ? null : "(function(){if(document.getElementById('__vyroAdCss'))return;var s=document.createElement('style');s.id='__vyroAdCss';s.textContent="
                + JSONObject.quote(css) + ";(document.head||document.documentElement).appendChild(s);})();";
        return hideJs;
    }

    void open(String url) { if (url != null && (url.startsWith("https://") || url.startsWith("http://"))) web.loadUrl(url); }

    private String asset(String name) {
        try (InputStream in = getAssets().open(name)) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            byte[] b = new byte[4096]; int n;
            while ((n = in.read(b)) > 0) o.write(b, 0, n);
            return new String(o.toByteArray(), StandardCharsets.UTF_8);
        } catch (Exception e) { return ""; }
    }
}
