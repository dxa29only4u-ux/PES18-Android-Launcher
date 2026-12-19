package com.pes18.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private LinearLayout root, body;
    private SharedPreferences prefs;
    private final int bg=0xff101827, panel=0xff1c293b, accent=0xff35d6e8;
    private int page=0;
    private final String[] pages={"Home","Graphics","Performance","Controls","HUD"};
    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("launcher",0);getWindow().getDecorView().setSystemUiVisibility(5894);show();}
    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setGravity(19);return t;}
    GradientDrawable shape(int color){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(12));return d;}
    TextView button(String s,boolean active){TextView t=label(s,16);t.setPadding(dp(16),dp(10),dp(16),dp(10));t.setBackground(shape(active?0xff116779:panel));return t;}
    void show(){
      root=new LinearLayout(this);root.setOrientation(0);root.setBackgroundColor(bg);root.setPadding(dp(16),dp(16),dp(16),dp(16));setContentView(root);
      LinearLayout nav=new LinearLayout(this);nav.setOrientation(1);root.addView(nav,new LinearLayout.LayoutParams(dp(160),-1));
      TextView brand=label("PES 18",24);brand.setTextColor(accent);brand.setTypeface(null,Typeface.BOLD);nav.addView(brand);
      for(int i=0;i<pages.length;i++){final int n=i;TextView t=button(pages[i],i==page);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.topMargin=dp(5);nav.addView(t,p);t.setOnClickListener(v->{page=n;show();});}
      body=new LinearLayout(this);body.setOrientation(1);body.setPadding(dp(24),dp(8),dp(8),dp(8));root.addView(body,new LinearLayout.LayoutParams(0,-1,1));
      TextView title=label(pages[page],28);title.setTypeface(null,Typeface.BOLD);body.addView(title);
      if(page==0){body.addView(label("PES 2018 • Custom Launcher",17));TextView play=button("Play game",true);body.addView(play,new LinearLayout.LayoutParams(dp(190),dp(52)));play.setOnClickListener(v->{Intent intent=getPackageManager().getLaunchIntentForPackage("com.pes2018.port");if(intent!=null)startActivity(intent);else Toast.makeText(this,"Game belum terpasang",0).show();});}
      else {body.addView(label("Launcher preferences • runtime integration pending",15));
        if(page==1){toggle("Show FPS preference","fps");toggle("Glare preference","glare");}
        if(page==2){toggle("Performance profile preference","performance");}
        if(page==3){toggle("Fixed analog preference","fixed_analog");}
        if(page==4){toggle("HUD visible preference","hud");}
      }
    }
    void toggle(String title,String key){Switch s=new Switch(this);s.setText(title);s.setTextColor(Color.WHITE);s.setChecked(prefs.getBoolean(key,false));body.addView(s);s.setOnCheckedChangeListener((v,b)->prefs.edit().putBoolean(key,b).apply());}
}
