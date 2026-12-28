package dev.adavoid.control;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

public final class LaunchService extends AccessibilityService {
    static volatile boolean active;
    private long nextAllowed;
    @Override protected void onServiceConnected() { active=true; }
    @Override public void onDestroy() { active=false; super.onDestroy(); }
    @Override public void onInterrupt() {}
    private boolean isCurrentHome(String name) {
        Intent home=getPackageManager().getLaunchIntentForPackage(Route.ORIGINAL);
        if (home==null) return false;
        android.content.pm.ActivityInfo info=home.resolveActivityInfo(getPackageManager(),0);
        return info!=null && (name.equals(info.name) || name.equals(info.targetActivity));
    }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType()!=AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
            !Route.ORIGINAL.contentEquals(String.valueOf(event.getPackageName())) ||
            !getSharedPreferences("control",0).getBoolean("native_filter",true)) return;
        String name=String.valueOf(event.getClassName());
        if (!(name.endsWith("Shell$HomeActivity") || name.endsWith(".WatchWhileActivity") ||
              name.equals("com.google.android.apps.youtube.app.watchwhile.MainActivity") || isCurrentHome(name))) return;
        long now=SystemClock.elapsedRealtime();
        if(now<nextAllowed) return;
        Intent open=Route.home(this,Route.PATCHED);
        if(open==null) return;
        nextAllowed=now+1500;
        try { startActivity(open.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); }
        catch(ActivityNotFoundException | SecurityException ignored) { /* Keep stock YouTube open. */ }
    }
}



