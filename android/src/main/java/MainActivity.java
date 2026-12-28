package dev.adavoid.web;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;
import java.io.*;
import java.util.*;
import org.json.JSONObject;

public class MainActivity extends Activity {
    private WebView web;
    private String asset(String file) {
        try (Scanner scanner = new Scanner(getAssets().open(file), "UTF-8")) {
            return scanner.useDelimiter("\\A").next();
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        FrameLayout frame = new FrameLayout(this);
        frame.setFitsSystemWindows(true);
        frame.addView(web);
        setContentView(frame);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setWebChromeClient(new WebChromeClient(){
            @Override public void onShowCustomView(android.view.View view, CustomViewCallback callback) {
                if (full != null) { callback.onCustomViewHidden(); return; }
                full = view;
                exitFull = callback;
                frame.addView(view,-1,-1);
                web.setVisibility(android.view.View.GONE);
            }
            @Override public void onHideCustomView() { leaveFull(); }
        });
        web.setBackgroundColor(0xff0c141b);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest r) {
                String h = r.getUrl().getHost();
                return r.isForMainFrame() && (!"https".equals(r.getUrl().getScheme()) ||
                    h == null || !(h.equals("youtube.com") || h.endsWith(".youtube.com")));
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest r) {
                if (!r.isForMainFrame() && Policy.block(r.getUrl().getHost(), r.getUrl().getPath()))
                    return new WebResourceResponse("text/plain", "utf-8", 204, "No Content",
                        Collections.emptyMap(), new ByteArrayInputStream(new byte[0]));
                return null;
            }
        });
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            String css = "document.addEventListener('DOMContentLoaded',()=>{const s=document.createElement('style');s.textContent="
                + JSONObject.quote(asset("slots.css")) + ";document.head.append(s)},{once:true});";
            WebViewCompat.addDocumentStartJavaScript(web, asset("player.js") + "\n" + css,
                new HashSet<>(Arrays.asList("https://m.youtube.com","https://www.youtube.com")));
        } else Toast.makeText(this,"Only network filtering available. Update Android System WebView.",Toast.LENGTH_LONG).show();
        web.loadUrl("https://m.youtube.com/");
    }
    @Override protected void onPause() {
        web.onPause();
        super.onPause();
    }
    @Override protected void onResume() {
        super.onResume();
        web.onResume();
    }
    private android.view.View full;
    private WebChromeClient.CustomViewCallback exitFull;
    private void leaveFull() {
        if (full == null) return;
        ((android.view.ViewGroup) full.getParent()).removeView(full);
        full = null;
        web.setVisibility(android.view.View.VISIBLE);
        WebChromeClient.CustomViewCallback callback = exitFull;
        exitFull = null;
        callback.onCustomViewHidden();
    }
    @Override public void onBackPressed() {
        if (full != null) { leaveFull(); return; }
        if (web.canGoBack()) web.goBack(); else finish();
    }
    @Override protected void onDestroy() {

        leaveFull();
        web.destroy();
        super.onDestroy();
    }
}



