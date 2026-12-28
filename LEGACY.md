# AdAvoid

Experimental YouTube web viewer for Android 8+ and a separate Manifest V3 extension. Both operate locally. No device-wide VPN, account automation or native YouTube integration. Use an updated Android System WebView. The viewer restricts top-level navigation to YouTube, so external links and Google sign-in may fail. Fullscreen, background playback and downloads have no dedicated support.

## Reproduce

From the project root with JDK 17, Android SDK 35, Gradle 8.11.1 and Node 22+ installed, run

    node build.cjs
    node test.cjs
    gradle -p android assembleDebug
    javac -d android/build/tests android/src/main/java/Policy.java PolicyTest.java
    java -ea -cp android/build/tests dev.adavoid.web.PolicyTest

The debug APK is under android/build/outputs/apk/debug. For desktop Chromium, enable developer mode on the extensions page and load the unpacked extension directory. The extension blocks four URL patterns across sites, including some ad click links. Disable it if a site breaks. The Android implementation mirrors these host checks separately in Policy.java. Update both when changing network rules.

## Investigation ledger

High confidence in the following static observations. REA 7.2 CLI ran offline analysis of local artifacts. The PE record identifies the executable. It does not establish runtime behavior.

* brave-pe.json, ev_f271b20dff8e0eff1710b5ad1cd2aa2ba07e693c16dcea19a729013129a54bbb. Brave Windows 159.1.101.68, x86-64, SHA-256 eab5638920189751a6900b1d255304efe1b30af6a5fe046a22ebbae93d83d914.
* Installed Brave Default Adblock Filters 1.0.24703, SHA-256 6fa215f25e3e6b03435853a33d23e32a70cc92f6c3cc02a35cb6c273650a4eb9. Lines 26–31 target initial and parsed player ad arrays. Lines 37–40 address Shorts sequences and mobile feed items. Line 128897 matches YouTube pagead requests. Lines 138769–138784 hide desktop and mobile ad containers. Presence on disk does not establish which rules fired.
* Installed resources.json 1.0.174, SHA-256 3d2b8748fbaaff9f5937570a52910dffa3eeab50040eb21c7865e132afc8e8988. Parsed 271 entries. Decoded three scriptlets for static analysis. brave-js.json points to the local REA bundle, parent ev_b7f9a98af20818ab1d47263c1ae53fd107d2f2fb9493d360656e358ceafce6cc. json-prune.js hooks JSON.parse, json-prune-fetch-response.js proxies fetch, set-constant.js delegates to a helper. Dependencies outside these files were not traced.

## Interpretation and limits

[Brave's Rust engine](https://github.com/brave/adblock-rust) supports network filtering, cosmetic rules and scriptlets. Network rules can stop distinct requests. CSS removes visible slots. Page code handles ads described inside otherwise essential player responses. Blocking the entire video host risks breaking playback.

This prototype uses a small fixed policy and original page hooks. It intercepts Response.json and JSON.parse, leaving raw response streams alone. It misses some XHR, worker, embedded and dynamically assigned data. Global hooks can conflict with site code. No full list parser, automatic updates, per-site exceptions or server-stitched video separation. Android [WebView interception](https://developer.android.com/reference/android/webkit/WebViewClient#shouldInterceptRequest(android.webkit.WebView,android.webkit.WebResourceRequest)) also has redirect and scheme limits.

The focused mechanism is explained. Full Chromium and Brave internals, exact live rule selection, iOS, native apps and sustained ad suppression remain unresolved. Validate with matched controls on ad-supported playback, including prerolls, midrolls, Shorts, seeking and next-video navigation. A single ad-free play cannot establish effectiveness.
Verification included 7 Java policy assertions and 7 Node fixture checks, APK signature verification and a cold launch on a temporary Pixel 8 emulator. The YouTube home, search and Shorts controls appeared. No video ad comparison was performed. Desktop extension installation was not tested.
