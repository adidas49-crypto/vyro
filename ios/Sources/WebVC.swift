import UIKit
import WebKit
import AVFoundation
import MobileVLCKit

/* VYRO's page in a web view, served from the app (vyro://app/...), with VLC's player drawn under it. */
final class WebVC: UIViewController, WKNavigationDelegate, WKUIDelegate {
    private var web: WKWebView!
    private let videoView = UIView()
    private var np: NP!
    private var scheme: SchemeHandler!

    override var preferredStatusBarStyle: UIStatusBarStyle { .lightContent }
    override var prefersHomeIndicatorAutoHidden: Bool { np?.active ?? false }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .black
        try? AVAudioSession.sharedInstance().setCategory(.playback, mode: .moviePlayback)

        videoView.backgroundColor = .black
        videoView.isHidden = true
        videoView.frame = view.bounds
        videoView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        view.addSubview(videoView)

        let root = Bundle.main.resourceURL!.appendingPathComponent("www")
        scheme = SchemeHandler(root: root)
        let cfg = WKWebViewConfiguration()
        cfg.setURLSchemeHandler(scheme, forURLScheme: "vyro")
        cfg.allowsInlineMediaPlayback = true
        cfg.mediaTypesRequiringUserActionForPlayback = []
        cfg.applicationNameForUserAgent = "VYRO-iOS"
        if let p = Bundle.main.path(forResource: "ios-shim", ofType: "js"), let src = try? String(contentsOfFile: p) {
            cfg.userContentController.addUserScript(WKUserScript(source: src, injectionTime: .atDocumentStart, forMainFrameOnly: true))
        }
        web = WKWebView(frame: .zero, configuration: cfg)
        np = NP(view: videoView, owner: self)
        web.configuration.userContentController.add(WeakMsg(np), name: "np")
        np.web = web
        web.isOpaque = false
        web.backgroundColor = .clear
        web.scrollView.backgroundColor = .clear
        web.scrollView.bounces = false
        web.scrollView.contentInsetAdjustmentBehavior = .never
        web.navigationDelegate = self
        web.uiDelegate = self
        if #available(iOS 16.4, *) { web.isInspectable = true }
        web.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(web)
        let g = view.safeAreaLayoutGuide
        NSLayoutConstraint.activate([
            web.topAnchor.constraint(equalTo: g.topAnchor),
            web.bottomAnchor.constraint(equalTo: g.bottomAnchor),
            web.leadingAnchor.constraint(equalTo: g.leadingAnchor),
            web.trailingAnchor.constraint(equalTo: g.trailingAnchor)
        ])
        web.load(URLRequest(url: URL(string: "vyro://app/index.html")!))
        // build check only (simulator, started with -vyroTestPlay <url>): plays a file through the player under the page
        let args = ProcessInfo.processInfo.arguments
        if let i = args.firstIndex(of: "-vyroTestPlay"), i + 1 < args.count {
            let u = args[i + 1].replacingOccurrences(of: "'", with: "")
            DispatchQueue.main.asyncAfter(deadline: .now() + 12) { [weak self] in
                self?.web.evaluateJavaScript("document.body.classList.add('playing');window.__np=window.__np||{onPrepared:function(){document.title='prepared'},onError:function(e){document.title='error '+e},onBuffering:function(){},onEnd:function(){},onSub:function(){}};NativePlayer.open('\(u)',0)", completionHandler: nil)
            }
        }
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        np?.relayout()
    }

    // links that leave VYRO open in Safari (or the matching app); frames inside the page (trailers) stay
    func webView(_ webView: WKWebView, decidePolicyFor a: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let u = a.request.url, let s = u.scheme?.lowercased() else { return decisionHandler(.allow) }
        if s == "vyro" || s == "about" || s == "blob" || s == "data" { return decisionHandler(.allow) }
        if a.targetFrame?.isMainFrame == false { return decisionHandler(.allow) }
        UIApplication.shared.open(u)
        decisionHandler(.cancel)
    }

    func webView(_ webView: WKWebView, createWebViewWith configuration: WKWebViewConfiguration, for a: WKNavigationAction, windowFeatures: WKWindowFeatures) -> WKWebView? {
        if let u = a.request.url { UIApplication.shared.open(u) }
        return nil
    }

    func webViewWebContentProcessDidTerminate(_ webView: WKWebView) { webView.reload() }

    func webView(_ webView: WKWebView, runJavaScriptAlertPanelWithMessage message: String, initiatedByFrame frame: WKFrameInfo, completionHandler: @escaping () -> Void) {
        let a = UIAlertController(title: nil, message: message, preferredStyle: .alert)
        a.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler() })
        present(a, animated: true)
    }

    func webView(_ webView: WKWebView, runJavaScriptConfirmPanelWithMessage message: String, initiatedByFrame frame: WKFrameInfo, completionHandler: @escaping (Bool) -> Void) {
        let a = UIAlertController(title: nil, message: message, preferredStyle: .alert)
        a.addAction(UIAlertAction(title: "Cancel", style: .cancel) { _ in completionHandler(false) })
        a.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler(true) })
        present(a, animated: true)
    }

    func webView(_ webView: WKWebView, runJavaScriptTextInputPanelWithPrompt prompt: String, defaultText: String?, initiatedByFrame frame: WKFrameInfo, completionHandler: @escaping (String?) -> Void) {
        let a = UIAlertController(title: nil, message: prompt, preferredStyle: .alert)
        a.addTextField { $0.text = defaultText }
        a.addAction(UIAlertAction(title: "Cancel", style: .cancel) { _ in completionHandler(nil) })
        a.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler(a.textFields?.first?.text) })
        present(a, animated: true)
    }

    func playerChanged() { setNeedsUpdateOfHomeIndicatorAutoHidden() }
}

/* keeps the page's message handler from holding the player forever */
final class WeakMsg: NSObject, WKScriptMessageHandler {
    weak var t: WKScriptMessageHandler?
    init(_ t: WKScriptMessageHandler) { self.t = t }
    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) { t?.userContentController(c, didReceive: m) }
}

/* ---------------------------------------------------------------- the app's own files, and requests to other sites */
final class SchemeHandler: NSObject, WKURLSchemeHandler {
    let root: URL
    private var live = Set<ObjectIdentifier>()
    private let session: URLSession

    init(root: URL) {
        self.root = root.standardizedFileURL
        let c = URLSessionConfiguration.default
        c.timeoutIntervalForRequest = 120
        c.timeoutIntervalForResource = 600
        c.httpMaximumConnectionsPerHost = 6
        session = URLSession(configuration: c)
        super.init()
    }

    private static let types: [String: String] = [
        "html": "text/html; charset=utf-8", "js": "text/javascript; charset=utf-8", "css": "text/css; charset=utf-8",
        "json": "application/json", "png": "image/png", "jpg": "image/jpeg", "jpeg": "image/jpeg", "webp": "image/webp",
        "gif": "image/gif", "svg": "image/svg+xml", "woff2": "font/woff2", "woff": "font/woff", "ttf": "font/ttf",
        "mp4": "video/mp4", "wav": "audio/wav", "mp3": "audio/mpeg", "txt": "text/plain; charset=utf-8"
    ]

    func webView(_ webView: WKWebView, start task: WKURLSchemeTask) {
        let id = ObjectIdentifier(task)
        live.insert(id)
        guard let url = task.request.url else { return fail(task, id, 400) }
        if url.path == "/__p" { return proxy(task, id, url) }

        var rel = url.path
        if rel.isEmpty || rel == "/" { rel = "/index.html" }
        let f = root.appendingPathComponent(String(rel.dropFirst())).standardizedFileURL
        guard f.path.hasPrefix(root.path), let data = try? Data(contentsOf: f, options: .mappedIfSafe) else { return fail(task, id, 404) }
        let type = SchemeHandler.types[f.pathExtension.lowercased()] ?? "application/octet-stream"
        var status = 200
        var body = data
        var h = ["Content-Type": type, "Cache-Control": "no-cache", "Accept-Ranges": "bytes"]
        if let r = task.request.value(forHTTPHeaderField: "Range"), let (a, b) = SchemeHandler.range(r, data.count) {
            status = 206
            body = data.subdata(in: a..<(b + 1))
            h["Content-Range"] = "bytes \(a)-\(b)/\(data.count)"
        }
        h["Content-Length"] = String(body.count)
        respond(task, id, url, status, h, body)
    }

    func webView(_ webView: WKWebView, stop task: WKURLSchemeTask) { live.remove(ObjectIdentifier(task)) }

    static func range(_ v: String, _ n: Int) -> (Int, Int)? {
        guard n > 0, v.hasPrefix("bytes=") else { return nil }
        let p = v.dropFirst(6).split(separator: ",").first?.split(separator: "-", omittingEmptySubsequences: false) ?? []
        guard p.count == 2 else { return nil }
        if p[0].isEmpty, let k = Int(p[1]) { return (max(0, n - k), n - 1) }
        guard let a = Int(p[0]), a < n else { return nil }
        let b = Int(p[1]).map { min($0, n - 1) } ?? (n - 1)
        return b >= a ? (a, b) : nil
    }

    private func proxy(_ task: WKURLSchemeTask, _ id: ObjectIdentifier, _ url: URL) {
        guard let q = URLComponents(url: url, resolvingAgainstBaseURL: false)?.queryItems?.first(where: { $0.name == "u" })?.value,
              let target = URL(string: q), let s = target.scheme?.lowercased(), s == "http" || s == "https" else { return fail(task, id, 400) }
        var r = URLRequest(url: target)
        r.httpMethod = task.request.httpMethod ?? "GET"
        r.httpBody = task.request.httpBody
        for (k, v) in task.request.allHTTPHeaderFields ?? [:] {
            let l = k.lowercased()
            if l == "origin" || l == "referer" || l == "host" || l == "accept-encoding" { continue }
            r.setValue(v, forHTTPHeaderField: k)
        }
        session.dataTask(with: r) { [weak self] data, resp, err in
            DispatchQueue.main.async {
                guard let self = self, self.live.contains(id) else { return }
                if let err = err { self.live.remove(id); task.didFailWithError(err); return }
                let hr = resp as? HTTPURLResponse
                var h: [String: String] = [:]
                for (k, v) in hr?.allHeaderFields ?? [:] {
                    guard let ks = k as? String else { continue }
                    let l = ks.lowercased()
                    if l == "content-encoding" || l == "content-length" || l == "transfer-encoding" || l.hasPrefix("access-control-") { continue }
                    h[ks] = "\(v)"
                }
                let body = data ?? Data()
                h["Content-Length"] = String(body.count)
                h["Access-Control-Allow-Origin"] = "*"
                if h["Content-Type"] == nil, let mt = resp?.mimeType { h["Content-Type"] = mt }
                self.respond(task, id, url, hr?.statusCode ?? 200, h, body)
            }
        }.resume()
    }

    private func respond(_ task: WKURLSchemeTask, _ id: ObjectIdentifier, _ url: URL, _ status: Int, _ h: [String: String], _ body: Data) {
        guard live.contains(id) else { return }
        live.remove(id)
        let r = HTTPURLResponse(url: url, statusCode: status, httpVersion: "HTTP/1.1", headerFields: h)!
        task.didReceive(r)
        if !body.isEmpty { task.didReceive(body) }
        task.didFinish()
    }

    private func fail(_ task: WKURLSchemeTask, _ id: ObjectIdentifier, _ status: Int) {
        respond(task, id, task.request.url ?? URL(string: "vyro://app/")!, status, ["Content-Type": "text/plain", "Content-Length": "0"], Data())
    }
}

/* ---------------------------------------------------------------- VLC's player, behaving like the Android build's NativePlayer */
final class NP: NSObject, WKScriptMessageHandler, VLCMediaPlayerDelegate {
    weak var web: WKWebView?
    weak var owner: WebVC?
    private let view: UIView
    private let p = VLCMediaPlayer()
    private var prepared = false
    private var buffering = false
    private var lastT: Int32 = -1
    private var stuckSince: Date?
    private var tick: Timer?
    private var tracksSent = ""
    private var mode = "fit"
    private var net = ""
    private var startMs = 0
    private var cStr: [UnsafeMutablePointer<CChar>] = []
    private(set) var active = false

    init(view: UIView, owner: WebVC) {
        self.view = view
        self.owner = owner
        super.init()
        p.drawable = view
        p.delegate = self
    }

    func userContentController(_ c: WKUserContentController, didReceive m: WKScriptMessage) {
        guard let d = m.body as? [String: Any], let cmd = d["c"] as? String else { return }
        let a = d["a"]
        switch cmd {
        case "open":
            if let o = a as? [String: Any], let u = o["u"] as? String { open(u, (o["ms"] as? NSNumber)?.intValue ?? 0) }
        case "play": p.play()
        case "pause": if p.canPause { p.pause() }
        case "stop": stop()
        case "seek":
            let ms = (a as? NSNumber)?.int32Value ?? 0
            if prepared { p.time = VLCTime(int: ms) } else { startMs = Int(ms) }
            lastT = -1; stuckSince = nil
        case "sel":
            let i = (a as? NSNumber)?.intValue ?? 0
            if i >= 100000 { p.currentVideoSubTitleIndex = Int32(i - 100000) } else { p.currentAudioTrackIndex = Int32(i) }
        case "desel":
            let i = (a as? NSNumber)?.intValue ?? 0
            if i >= 100000 { p.currentVideoSubTitleIndex = -1 }
        case "mode":
            mode = (a as? String) ?? "fit"; applyMode()
        case "speed":
            p.rate = (a as? NSNumber)?.floatValue ?? 1
        case "net":
            net = (a as? String) ?? ""
        case "copy":
            UIPasteboard.general.string = (a as? String) ?? ""
        case "openUrl":
            if let s = a as? String, let u = URL(string: s) { UIApplication.shared.open(u) }
        default: break
        }
    }

    private func open(_ u: String, _ ms: Int) {
        stop()
        guard let url = URL(string: u) else { return js("window.__np&&__np.onError('url')") }
        let media = VLCMedia(url: url)
        let live = u.contains("/live/") || u.hasSuffix(".ts") || u.contains(".m3u8")
        let slow = net.lowercased().contains("slow") || net.lowercased().contains("low")
        let cache = live ? (slow ? 4000 : 2500) : (slow ? 8000 : 4000)
        media.addOptions(["network-caching": cache, "http-reconnect": true])
        p.media = media
        startMs = ms
        prepared = false; buffering = false; lastT = -1; stuckSince = nil; tracksSent = ""
        active = true
        view.isHidden = false
        UIApplication.shared.isIdleTimerDisabled = true
        owner?.playerChanged()
        p.play()
        tick?.invalidate()
        tick = Timer.scheduledTimer(withTimeInterval: 0.25, repeats: true) { [weak self] _ in self?.onTick() }
    }

    private func stop() {
        tick?.invalidate(); tick = nil
        if p.media != nil { p.stop() }
        prepared = false; buffering = false
        active = false
        view.isHidden = true
        UIApplication.shared.isIdleTimerDisabled = false
        owner?.playerChanged()
    }

    private func becamePrepared() {
        guard !prepared else { return }
        prepared = true
        p.currentVideoSubTitleIndex = -1   // VYRO chooses the subtitles itself
        if startMs > 0 { p.time = VLCTime(int: Int32(startMs)); startMs = 0 }
        applyMode()
        js("window.__np&&__np.onPrepared()")
    }

    private func onTick() {
        guard active else { return }
        let t = p.time.intValue
        let d = p.media?.length.intValue ?? 0
        let sz = p.videoSize
        if p.isPlaying {
            if t != lastT { lastT = t; stuckSince = nil; if buffering { buffering = false; js("window.__np&&__np.onBuffering(false)") } }
            else if prepared {
                if stuckSince == nil { stuckSince = Date() }
                if !buffering, let s = stuckSince, Date().timeIntervalSince(s) > 1.2 { buffering = true; js("window.__np&&__np.onBuffering(true)") }
            }
        }
        var o = "{p:\(max(0, t)),d:\(max(0, d)),s:'\(Int(sz.width))x\(Int(sz.height))'"
        let tr = tracksJSON()
        if tr != tracksSent { tracksSent = tr; o += ",t:" + jsString(tr) }
        js("window.__iosNP&&__iosNP(" + o + "})")
    }

    private func lang(_ name: String) -> String {
        if let a = name.range(of: "["), let b = name.range(of: "]", range: a.upperBound..<name.endIndex) { return String(name[a.upperBound..<b.lowerBound]) }
        return name
    }

    private func tracksJSON() -> String {
        var out: [[String: Any]] = []
        let ai = (p.audioTrackIndexes as? [NSNumber]) ?? [], an = (p.audioTrackNames as? [String]) ?? []
        for (i, n) in ai.enumerated() where n.intValue >= 0 { out.append(["index": n.intValue, "type": "AUDIO", "lang": lang(i < an.count ? an[i] : "")]) }
        let si = (p.videoSubTitlesIndexes as? [NSNumber]) ?? [], sn = (p.videoSubTitlesNames as? [String]) ?? []
        for (i, n) in si.enumerated() where n.intValue >= 0 { out.append(["index": 100000 + n.intValue, "type": "TEXT", "lang": lang(i < sn.count ? sn[i] : "")]) }
        guard let d = try? JSONSerialization.data(withJSONObject: out), let s = String(data: d, encoding: .utf8) else { return "[]" }
        return s
    }

    private func jsString(_ s: String) -> String {
        guard let d = try? JSONSerialization.data(withJSONObject: [s]), let a = String(data: d, encoding: .utf8) else { return "'[]'" }
        return String(a.dropFirst().dropLast())
    }

    func relayout() { if active { applyMode() } }

    private func cstr(_ s: String) -> UnsafeMutablePointer<CChar>? {
        guard let c = strdup(s) else { return nil }
        cStr.append(c)
        if cStr.count > 8 { free(cStr.removeFirst()) }
        return c
    }

    private func applyMode() {
        let b = view.bounds.size
        let ratio = b.width > 0 && b.height > 0 ? "\(Int(b.width)):\(Int(b.height))" : nil
        switch mode {
        case "fill":
            p.videoCropGeometry = nil
            p.videoAspectRatio = ratio.flatMap { cstr($0) }
        case "zoom":
            p.videoAspectRatio = nil
            p.videoCropGeometry = ratio.flatMap { cstr($0) }
        default:
            p.videoAspectRatio = nil
            p.videoCropGeometry = nil
        }
        p.scaleFactor = 0
    }

    func mediaPlayerStateChanged(_ aNotification: Notification!) {
        switch p.state {
        case .playing: becamePrepared()
        case .error:
            js("window.__np&&__np.onError('vlc')")
        case .ended:
            if prepared { js("window.__np&&__np.onEnd()") } else { js("window.__np&&__np.onError('ended')") }
        default: break
        }
    }

    func mediaPlayerTimeChanged(_ aNotification: Notification!) { if !prepared && p.time.intValue > 0 { becamePrepared() } }

    private func js(_ s: String) { web?.evaluateJavaScript(s, completionHandler: nil) }
}
