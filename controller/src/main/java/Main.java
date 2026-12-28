package dev.adavoid.control;

import android.app.Activity;
import android.content.Intent;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;

import android.view.*;
import android.widget.*;

public class Main extends Activity {
    static final int MINT=0xff64f3c1, NIGHT=0xff0c141b, WHITE=0xfff4f8fa, MUTED=0xffadc0cb;
    private TextView status;
    private Switch toggle;
    private Setup setup;
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private GradientDrawable box(int color,int radius){
        GradientDrawable d=new GradientDrawable();
        d.setCornerRadius(dp(radius)); d.setColor(color); return d;
    }
    private LinearLayout group(LinearLayout parent,boolean row){
        LinearLayout l=new LinearLayout(this);
        l.setOrientation(row?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);
        if(row) l.setGravity(Gravity.CENTER_VERTICAL);
        if(parent!=null) parent.addView(l,-1,-2);
        return l;
    }
    private TextView text(LinearLayout parent,String value,int size,int color,boolean bold){
        TextView t=new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create(bold?"sans-serif-medium":"sans-serif",0));
        t.setLineSpacing(dp(2),1);
        parent.addView(t); return t;
    }
    private void gap(LinearLayout l,int height){l.addView(new View(this),1,dp(height));}
    private void button(LinearLayout l,String name,boolean primary,View.OnClickListener click){
        Button b=new Button(this);
        b.setText(name); b.setAllCaps(false); b.setTextSize(16);
        b.setTextColor(primary?NIGHT:WHITE);
        b.setBackground(new android.graphics.drawable.RippleDrawable(
            android.content.res.ColorStateList.valueOf(0x40889999),box(primary?MINT:0xff22323e,16),null));
        b.setOnClickListener(click); l.addView(b,-1,dp(54));
    }
    private static final String PATCHED=Route.PATCHED, ORIGINAL=Route.ORIGINAL;
    private TextView detail, routing, iconStatus;
    private Button launch;
    private Intent selected() {
        return Route.home(this,toggle.isChecked()?PATCHED:ORIGINAL);
    }
    private void refresh(){
        setup.refresh();
        boolean on=toggle.isChecked();
        boolean ready=selected()!=null;
        String message=on?"Patched YouTube":"Original YouTube";
        if (!ready) message+=" is missing";
        if(on && ready) {
            try { getPackageManager().getApplicationInfo("app.morphe.android.gms",0); }
            catch(android.content.pm.PackageManager.NameNotFoundException e){ ready=false;message="MicroG is missing"; }
        }
        routing.setText(!on?"Original icon opens Google YouTube":LaunchService.active?"Original icon routing enabled":"Enable AdVoid YouTube routing in Accessibility");
        Intent icons=new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        int stock=getPackageManager().queryIntentActivities(icons.setPackage(ORIGINAL),0).size();
        int extra=getPackageManager().queryIntentActivities(icons.setPackage(PATCHED),0).size();
        boolean one=stock==1 && extra==0 && Route.home(this,PATCHED)!=null;
        iconStatus.setText(one?"One YouTube launcher entry":"Check YouTube installation · original entries " + stock + " · patched entries " + extra);
        iconStatus.setTextColor(one?MUTED:0xffffcc86);
        status.setText(message);
        status.setTextColor(ready?MINT:0xffffcc86);
        detail.setText(on?"Uses the native ad filter for video ads and sponsored placements. Some ads may still appear.":"Opens the Google Play version with its normal ad settings.");
        launch.setEnabled(ready);
        launch.setAlpha(ready?1f:.45f);
        launch.setText(on?"Open patched YouTube  →":"Open original YouTube  →");
    }
    @Override protected void onResume(){super.onResume();refresh();}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout root=group(null,false);
        root.setBackgroundColor(NIGHT); root.setFitsSystemWindows(true);
        ScrollView scroll=new ScrollView(this);
        root.addView(scroll,-1,-1); setContentView(root);
        LinearLayout page=group(null,false); scroll.addView(page);
        page.setPadding(dp(22),dp(20),dp(22),dp(24));
        LinearLayout header=group(page,true);
        ImageView icon=new ImageView(this);
        icon.setImageResource(R.drawable.mark); icon.setScaleX(1.65f); icon.setScaleY(1.65f);
        header.addView(icon,dp(43),dp(43));
        text(header," AdVoid",27,WHITE,true);
        gap(page,26);
        LinearLayout setupCard=group(page,false);
        TextView step=text(setupCard,"",22,WHITE,true);
        gap(setupCard,8);
        TextView description=text(setupCard,"",15,MUTED,false);
        gap(setupCard,14);
        button(setupCard,"Start setup",true,v->{});
        setup=new Setup(this,setupCard,step,description,(Button)setupCard.getChildAt(setupCard.getChildCount()-1));
        gap(setupCard,24);
        LinearLayout hero=group(page,false);
        hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xff163d38,0xff15232f}){{setCornerRadius(dp(24));}});
        hero.setPadding(dp(20),dp(22),dp(20),dp(20));
        text(hero,"NATIVE YOUTUBE",12,MINT,true).setLetterSpacing(.14f);
        gap(hero,12);
        LinearLayout row=group(hero,true);
        TextView title=text(row,"Ad filtering",25,WHITE,true);
        title.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));
        toggle=new Switch(this);
        toggle.setContentDescription("Use patched YouTube");
        toggle.setMinHeight(dp(48));
        toggle.setChecked(getSharedPreferences("control",0).getBoolean("native_filter",true));
        toggle.setThumbTintList(new android.content.res.ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{MINT,MUTED}));
        row.addView(toggle);
        status=text(hero,"",15,MINT,true);
        gap(hero,12);
        detail=text(hero,"",15,0xffc5d9d9,false);
        gap(hero,22);
        button(hero,"Open YouTube",true,v->{
            Intent intent=selected();
            if(intent!=null) startActivity(intent); else refresh();
        });
        launch=(Button)hero.getChildAt(hero.getChildCount()-1);
        toggle.setOnCheckedChangeListener((v,on)->{
            getSharedPreferences("control",0).edit().putBoolean("native_filter",on).apply();
            refresh();
        });
        gap(page,24);
        text(page,"Original YouTube icon",19,WHITE,true);
        gap(page,8);
        routing=text(page,"",15,MINT,false);
        iconStatus=text(page,"",14,MUTED,false);
        gap(page,8);
        text(page,getString(R.string.disclosure),14,MUTED,false);
        gap(page,12);
        button(page,"Accessibility settings",false,v->startActivity(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        gap(page,22);
        text(page,"YouTube links",19,WHITE,true);
        gap(page,8);
        text(page,"First disable supported links for the original YouTube app. Then select youtube.com, www.youtube.com, m.youtube.com and youtu.be for AdVoid. Some apps open their own links.",15,MUTED,false);
        gap(page,12);
        button(page,"YouTube link settings",false,v->startActivity(new Intent(
            android.os.Build.VERSION.SDK_INT>=31?"android.settings.APP_OPEN_BY_DEFAULT_SETTINGS":"android.settings.APPLICATION_DETAILS_SETTINGS",
            android.net.Uri.parse("package:"+ORIGINAL))));
        gap(page,10);
        button(page,"AdVoid link settings",false,v->startActivity(new Intent(
            android.os.Build.VERSION.SDK_INT>=31?"android.settings.APP_OPEN_BY_DEFAULT_SETTINGS":"android.settings.APPLICATION_DETAILS_SETTINGS",
            android.net.Uri.parse("package:"+getPackageName()))));
        refresh();
    }
}





