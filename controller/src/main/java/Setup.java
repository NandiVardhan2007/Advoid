package dev.adavoid.control;

import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.*;
import androidx.core.content.FileProvider;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

final class Setup {
    private static final String GMS="app.morphe.android.gms";
    private static final String URL_GMS="https://github.com/MorpheApp/MicroG-RE/releases/download/8.0.0/microg-8.0.0-icon-arm64-v8a.apk";
    private static final String HASH_GMS="c4f621ba9f347b08ce48faa278972d05abdbdb242b84fd68c90f4689835597ff";
    private static final String HASH_PLAYER="655818a1cbc8b4c18c6ea6636f189470edc161cfa963c840a805e1721d0acb8a";
    private static final ExecutorService IO=Executors.newSingleThreadExecutor();
    private final Activity screen;
    private final TextView title, info;
    private final Button action;
    private final LinearLayout card;
    private boolean busy;
    private boolean needsGms;

    Setup(Activity screen, LinearLayout card, TextView title, TextView info, Button action) {
        this.screen=screen;
        this.card=card;
        this.title=title;
        this.info=info;
        this.action=action;
        action.setOnClickListener(v->begin());
    }

    private boolean installed(String pkg){
        try { return screen.getPackageManager().getApplicationInfo(pkg,0).enabled; }
        catch(PackageManager.NameNotFoundException e){return false;}
    }

    void refresh(){
        if(busy) return;
        needsGms=!installed(GMS);
        boolean player=installed(Route.PATCHED);
        boolean stock=installed(Route.ORIGINAL);
        boolean ready=player && !needsGms && stock;
        card.setVisibility(ready?android.view.View.GONE:android.view.View.VISIBLE);
        if(ready) return;
        boolean supported=Build.VERSION.SDK_INT>=32 && Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a");
        boolean canInstall=screen.getPackageManager().canRequestPackageInstalls();
        action.setEnabled(supported);
        if(!supported){
            title.setText("Device not supported");
            info.setText("This YouTube build requires Android 12L or later and ARM64 support.");
            action.setText("Unavailable");
        } else if(!stock){
            title.setText("Original YouTube required");
            info.setText("Install or enable Google’s YouTube app to use its icon.");
            action.setText("Find YouTube on Google Play");
        } else {
            title.setText(needsGms?"Install MicroG":"Install patched YouTube");
            String source=needsGms?"MicroG 8.0.0 provides Google services for patched YouTube. Download 47 MB from Morphe on GitHub.":"AdVoid includes an experimental YouTube 21.51.370 build with Morphe filtering. It keeps the original app and uses its icon through optional accessibility routing.";
            info.setText(source+(canInstall?" Confirm installation in Android, then return here.":" Allow installs from AdVoid in Android settings, then return here."));
            action.setText(!canInstall?"Allow app installations":needsGms?"Download MicroG":"Install bundled app");
        }
    }

    private void begin(){
        if(busy) return;
        try {
            if(!installed(Route.ORIGINAL)){
                screen.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://play.google.com/store/apps/details?id="+Route.ORIGINAL)));
                return;
            }
            if(!screen.getPackageManager().canRequestPackageInstalls()){
                screen.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+screen.getPackageName())));
                return;
            }
        } catch(ActivityNotFoundException | SecurityException e){
            info.setText("Open Android settings and allow AdVoid to install apps.");
            return;
        }
        boolean gms=needsGms;
        busy=true;
        action.setEnabled(false);
        action.setText(gms?"Downloading…":"Preparing…");
        IO.execute(()->{
            try {
                File apk=prepare(gms);
                screen.runOnUiThread(()->{
                    busy=false;
                    if(screen.isDestroyed() || screen.isFinishing()) return;
                    refresh();
                    if(!screen.hasWindowFocus()) return;
                    try{
                        Uri uri=FileProvider.getUriForFile(screen,"dev.adavoid.control.setup",apk);
                        screen.startActivity(new Intent(Intent.ACTION_VIEW)
                            .setDataAndType(uri,"application/vnd.android.package-archive")
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
                    }catch(ActivityNotFoundException | SecurityException e){
                        info.setText("Android blocked the installer. Check device installation settings.");
                    }
                });
            } catch(Exception e) {
                screen.runOnUiThread(()->{
                    busy=false;
                    if(screen.isDestroyed())return;
                    refresh();
                    info.setText(e instanceof SecurityException?"Package verification failed. Installation stopped.":gms?"Download failed. Check GitHub connectivity and storage, then retry.":"Could not prepare the bundled app. Check free space and retry.");
                });
            }
        });
    }

    private File prepare(boolean gms) throws Exception {
        File dir=new File(screen.getCacheDir(),"packages");
        if(!dir.isDirectory() && !dir.mkdirs())throw new IOException();
        File file=new File(dir,gms?"microg.apk":"youtube.apk");
        String expected=gms?HASH_GMS:HASH_PLAYER;
        if(file.isFile() && verified(file,expected))return file;
        File tmp=File.createTempFile("setup",".part",dir);
        HttpURLConnection conn=null;
        try {
            if(gms){
                conn=(HttpURLConnection)new URL(URL_GMS).openConnection();
                conn.setConnectTimeout(20000);
                conn.setReadTimeout(45000);
                if(conn.getResponseCode()!=200)throw new IOException();
            }
            try(InputStream in=gms?conn.getInputStream():screen.getAssets().open("player.bin");
                OutputStream out=new FileOutputStream(tmp)){
                byte[] bytes=new byte[65536];
                long total=0, limit=gms?47358705L:137484805L;
                int last=-1;
                for(int n;(n=in.read(bytes))!=-1;){
                    total+=n;
                    if(total>limit)throw new SecurityException();
                    out.write(bytes,0,n);
                    int percent=(int)(100*total/limit);
                    if(percent!=last){
                        last=percent;
                        screen.runOnUiThread(()->action.setText(percent==100?"Verifying…":(gms?"Downloading  ":"Preparing  ")+percent+"%"));
                    }
                }
            }
            if(!verified(tmp,expected))throw new SecurityException();
            if(!tmp.renameTo(file))throw new IOException();
            return file;
        } finally {
            if(conn!=null)conn.disconnect();
            tmp.delete();
        }
    }

    private static boolean verified(File file,String expected) throws Exception {
        MessageDigest md=MessageDigest.getInstance("SHA-256");
        try(InputStream in=new FileInputStream(file)){
            byte[] buffer=new byte[65536];
            for(int n;(n=in.read(buffer))!=-1;)md.update(buffer,0,n);
        }
        StringBuilder hex=new StringBuilder();
        for(byte b:md.digest())hex.append(String.format(Locale.ROOT,"%02x",b & 255));
        return expected.contentEquals(hex);
    }
}
