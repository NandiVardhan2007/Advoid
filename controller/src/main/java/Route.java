package dev.adavoid.control;

import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import java.util.Arrays;

public final class Route extends Activity {
    static final String ORIGINAL="com.google.android.youtube", PATCHED="app.morphe.android.youtube";
    static final String PIN="dev.adavoid.control.OPEN_YOUTUBE";
    static final String[] HOSTS={"youtube.com","www.youtube.com","m.youtube.com","youtu.be"};

    // The patched build exposes a second home alias without a launcher icon.
    static Intent home(Context context, String target) {
        PackageManager pm=context.getPackageManager();
        if(PATCHED.equals(target)) {
            Intent home=new Intent(Intent.ACTION_MAIN)
                .setClassName(PATCHED,"com.google.android.youtube.app.application.Shell$HomeActivity")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ActivityInfo info=home.resolveActivityInfo(pm,0);
            if(info!=null && info.exported && info.enabled) return home;
        }
        return pm.getLaunchIntentForPackage(target);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            Intent input=getIntent();
            String target=getSharedPreferences("control",0).getBoolean("native_filter",true)?PATCHED:ORIGINAL;
            Intent out;
            if (PIN.equals(input.getAction())) {
                out=home(this,target);
            } else {
                Uri u=input.getData();
                if (!Intent.ACTION_VIEW.equals(input.getAction()) || u==null ||
                    !("https".equals(u.getScheme()) || "http".equals(u.getScheme())) ||
                    !Arrays.asList(HOSTS).contains(u.getHost()) || u.getUserInfo()!=null ||
                    (u.getPort()!=-1 && u.getPort()!=443 && u.getPort()!=80)) return;
                out=new Intent(Intent.ACTION_VIEW,u).setPackage(target)
                    .addCategory(Intent.CATEGORY_BROWSABLE).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            if(out==null) throw new ActivityNotFoundException();
            startActivity(out);
        } catch(ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this,"The selected YouTube app cannot open this. Check AdVoid.",Toast.LENGTH_LONG).show();
        } finally { finish(); }
    }

    static void pin(Activity activity) {
        ShortcutManager manager=activity.getSystemService(ShortcutManager.class);
        if(manager!=null && manager.isRequestPinShortcutSupported()) {
            try {
                Drawable icon=activity.getPackageManager().getApplicationIcon(ORIGINAL);
                Bitmap image=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);
                icon.setBounds(0,0,192,192);
                icon.draw(new Canvas(image));
                ShortcutInfo entry=new ShortcutInfo.Builder(activity,"youtube-switch")
                    .setShortLabel("YouTube").setLongLabel("YouTube via AdVoid")
                    .setIcon(Icon.createWithBitmap(image))
                    .setIntent(new Intent(activity,Route.class).setAction(PIN)).build();
                if(manager.requestPinShortcut(entry,null)) return;
            } catch(PackageManager.NameNotFoundException | IllegalStateException | SecurityException ignored) {}
        }
        Toast.makeText(activity,"Could not add the shortcut on this launcher.",Toast.LENGTH_LONG).show();
    }
}

