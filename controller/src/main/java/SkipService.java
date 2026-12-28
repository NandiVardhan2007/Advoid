package dev.adavoid.control;

import android.accessibilityservice.AccessibilityService;
import android.os.*;
import android.view.accessibility.*;

public class SkipService extends AccessibilityService {
    static final String YT = "com.google.android.youtube";
    static volatile boolean connected;
    private static final String[] BUTTONS = {
        "modern_skip_ad_button", "skip_ad_button", "modern_miniplayer_skip_ad_button",
        "modern_miniplayer_icon_only_skip_ad_button", "modern_skip_ad_button_container",
        "skip_ad_button_container"
    };
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long nextClick;
    private boolean queued;
    private void schedule(long delay) {
        if (queued) return;
        queued = handler.postDelayed(scan, delay);
    }
    private final Runnable scan = new Runnable() {
        public void run() {
            queued = false;
            if (!getSharedPreferences("control",0).getBoolean("on",false)) return;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null || !YT.contentEquals(String.valueOf(root.getPackageName()))) return;
            boolean pending = false;
            for (String name : BUTTONS) {
                String id = YT + ":id/" + name;
                for (AccessibilityNodeInfo n : root.findAccessibilityNodeInfosByViewId(id)) {
                    if (!id.equals(n.getViewIdResourceName()) || !YT.equals(String.valueOf(n.getPackageName()))
                            || !n.isVisibleToUser()) continue;
                    pending = true;
                    if (n.isEnabled() && n.isClickable() && SystemClock.uptimeMillis() >= nextClick
                            && n.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                        android.util.Log.i("AdAvoidSkip", "Click accepted: " + name);
                        nextClick = SystemClock.uptimeMillis() + 1500;
                        return;
                    }
                }
            }
            if (pending) schedule(500);
        }
    };
    @Override protected void onServiceConnected() { connected = true; schedule(0); }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!YT.equals(String.valueOf(event.getPackageName()))) return;
        schedule(150);
    }
    @Override public void onInterrupt() { handler.removeCallbacks(scan); queued = false; }
    @Override public void onDestroy() { connected = false; onInterrupt(); super.onDestroy(); }
}


