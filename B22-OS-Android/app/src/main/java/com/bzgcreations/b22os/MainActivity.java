package com.bzgcreations.b22os;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.app.role.RoleManager;
import android.os.Build;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** B22 OS first Android launcher milestone. */
public class MainActivity extends Activity {
    private FrameLayout root;
    private TextView clockText, dateText;
    private boolean drawerOpen = false;
    private final Handler handler = new Handler();
    private final Runnable clockTick = new Runnable() {
        @Override public void run() {
            if (clockText != null) clockText.setText(new SimpleDateFormat("h:mm", Locale.getDefault()).format(new Date()));
            if (dateText != null) dateText.setText(new SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(new Date()));
            handler.postDelayed(this, 1000);
        }
    };

    private boolean dark;
    private int bg, surface, surfaceAlt, ink, muted, accent, outline;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        applyPalette();
        buildHome();
    }

    @Override protected void onResume() {
        super.onResume();
        applyPalette();
        if (root != null) buildHome();
    }

    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        applyPalette();
        buildHome();
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(clockTick);
        super.onDestroy();
    }

    private void applyPalette() {
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        dark = night == Configuration.UI_MODE_NIGHT_YES;
        bg = Color.rgb(dark ? 17 : 244, dark ? 20 : 246, dark ? 29 : 251);
        surface = dark ? Color.rgb(29, 34, 46) : Color.WHITE;
        surfaceAlt = dark ? Color.rgb(42, 49, 64) : Color.rgb(232, 237, 247);
        ink = dark ? Color.rgb(241, 243, 250) : Color.rgb(28, 35, 49);
        muted = dark ? Color.rgb(167, 177, 195) : Color.rgb(105, 116, 137);
        accent = dark ? Color.rgb(165, 180, 255) : Color.rgb(75, 94, 205);
        outline = dark ? Color.rgb(57, 65, 82) : Color.rgb(222, 228, 239);
        Window w = getWindow();
        w.setStatusBarColor(bg);
        w.setNavigationBarColor(bg);
        w.getDecorView().setSystemUiVisibility(dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientShape shape(int color, int radius, int stroke) {
        GradientShape d = new GradientShape(color, dp(radius));
        if (stroke != 0) d.setStroke(dp(1), outline);
        return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }
    private LinearLayout column() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout row() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }
    private void pad(View v, int a, int b, int c, int d) { v.setPadding(dp(a),dp(b),dp(c),dp(d)); }

    private void buildHome() {
        root = new FrameLayout(this);
        root.setBackgroundColor(bg);
        LinearLayout page = column();
        pad(page, 22, 22, 22, 12);
        root.addView(page,new FrameLayout.LayoutParams(-1,-1));

        LinearLayout top = row();
        TextView brand = text("B22", 20, ink, true);
        top.addView(brand, new LinearLayout.LayoutParams(0,dp(42),1));
        TextView status = text(isDefaultLauncher() ? "●  DEFAULT" : "SET DEFAULT  ↗", 11, isDefaultLauncher() ? muted : accent, true);
        status.setOnClickListener(v -> requestDefaultLauncher());
        top.addView(status, lp(-2,42));
        page.addView(top,lp(-1,42));

        View spacer = new View(this); page.addView(spacer,lp(1,32));
        clockText = text("9:41", 58, ink, false);
        clockText.setGravity(Gravity.CENTER);
        clockText.setLetterSpacing(-0.04f);
        page.addView(clockText,lp(-1,70));
        dateText = text("Monday, January 1", 15, muted, false);
        dateText.setGravity(Gravity.CENTER);
        page.addView(dateText,lp(-1,30));

        View gap = new View(this); page.addView(gap,lp(1,28));
        LinearLayout search = row();
        search.setBackground(shape(surface,24,1)); pad(search,18,0,18,0);
        TextView magnify = text("⌕",27,muted,false); search.addView(magnify,lp(32,54));
        TextView searchLabel = text("Search apps",15,muted,false); search.addView(searchLabel,new LinearLayout.LayoutParams(0,dp(54),1));
        TextView searchArrow = text("⌘",17,muted,false); search.addView(searchArrow,lp(28,54));
        search.setOnClickListener(v -> showDrawer());
        page.addView(search,lp(-1,54));

        View gap2 = new View(this); page.addView(gap2,lp(1,24));
        LinearLayout section = row();
        section.addView(text("FAVORITES",11,muted,true),new LinearLayout.LayoutParams(0,dp(26),1));
        TextView all = text("ALL APPS  →",11,accent,true); all.setOnClickListener(v -> showDrawer()); section.addView(all,lp(-2,26));
        page.addView(section,lp(-1,26));

        LinearLayout favoritesRow = row();
        String[] favorites = {"Phone","Messages","Camera","Settings"};
        for (String f : favorites) favoritesRow.addView(favoriteTile(f), new LinearLayout.LayoutParams(0, dp(100), 1));
        page.addView(favoritesRow,lp(-1,100));

        View fill = new View(this); page.addView(fill,new LinearLayout.LayoutParams(1,0,1));
        LinearLayout dock = row(); dock.setGravity(Gravity.CENTER); dock.setBackground(shape(surface,30,1)); pad(dock,10,8,10,8);
        String[] dockApps = {"Apps","Settings","Files"};
        for (String name : dockApps) {
            TextView item = text(iconFor(name) + "  " + name,13,ink,true);
            item.setGravity(Gravity.CENTER); item.setBackground(shape(surfaceAlt,22,0));
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(0,dp(48),1); ilp.setMargins(dp(4),0,dp(4),0);
            dock.addView(item,ilp);
            item.setOnClickListener(v -> { if (name.equals("Apps")) showDrawer(); else launchNamed(name); });
        }
        page.addView(dock,lp(-1,64));
        setContentView(root);
        handler.removeCallbacks(clockTick);
        clockTick.run();
    }

    private View favoriteTile(String label) {
        LinearLayout tile = column(); tile.setGravity(Gravity.CENTER);
        TextView icon = text(iconFor(label),24,accent,true); icon.setGravity(Gravity.CENTER);
        icon.setBackground(shape(surfaceAlt,20,0));
        tile.addView(icon,lp(54,54));
        TextView name = text(label,11,muted,false); name.setGravity(Gravity.CENTER);
        tile.addView(name,lp(-1,28));
        tile.setOnClickListener(v -> launchNamed(label));
        return tile;
    }

    private String iconFor(String name) {
        switch(name) {
            case "Phone": return "☎"; case "Messages": return "●"; case "Camera": return "◉";
            case "Settings": return "⚙"; case "Files": return "▣"; default: return "▦";
        }
    }

    private void launchNamed(String name) {
        String[] candidates;
        switch(name) {
            case "Phone": candidates = new String[]{"com.google.android.dialer","com.android.dialer"}; break;
            case "Messages": candidates = new String[]{"com.google.android.apps.messaging","com.samsung.android.messaging"}; break;
            case "Camera": candidates = new String[]{"com.sec.android.app.camera","com.android.camera2"}; break;
            case "Settings": startActivity(new Intent(Settings.ACTION_SETTINGS)); return;
            case "Files": startActivity(new Intent(Intent.ACTION_GET_CONTENT).setType("*/*")); return;
            default: showDrawer(); return;
        }
        for(String pkg : candidates) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if(i != null) { startActivity(i); return; }
        }
        Toast.makeText(this, name + " app not found", Toast.LENGTH_SHORT).show();
    }

    private void showDrawer() {
        if (drawerOpen) return;
        drawerOpen = true;
        final FrameLayout overlay = new FrameLayout(this);
        overlay.setBackgroundColor(bg);
        LinearLayout panel = column(); pad(panel,20,24,20,10);
        TextView title = text("All apps",26,ink,true); panel.addView(title,lp(-1,48));
        EditText input = new EditText(this);
        input.setSingleLine(true); input.setTextSize(15); input.setTextColor(ink); input.setHintTextColor(muted);
        input.setHint("Search installed apps"); input.setBackground(shape(surface,22,1)); pad(input,16,0,16,0);
        panel.addView(input,lp(-1,52));
        ScrollView scroll = new ScrollView(this); LinearLayout list = column();
        scroll.addView(list); panel.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        TextView close = text("CLOSE  ×",13,accent,true); close.setGravity(Gravity.CENTER); panel.addView(close,lp(-1,48));
        close.setOnClickListener(v -> { root.removeView(overlay); drawerOpen=false; });
        overlay.addView(panel,new FrameLayout.LayoutParams(-1,-1));
        root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));
        Runnable refresh = () -> {
            list.removeAllViews();
            String q = input.getText().toString().toLowerCase(Locale.getDefault());
            Intent launcherQuery = new Intent(Intent.ACTION_MAIN);
            launcherQuery.addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> activities = getPackageManager().queryIntentActivities(launcherQuery, 0);
            Collections.sort(activities, new Comparator<ResolveInfo>() {
                public int compare(ResolveInfo a, ResolveInfo b) {
                    return a.loadLabel(getPackageManager()).toString().compareToIgnoreCase(b.loadLabel(getPackageManager()).toString());
                }
            });
            java.util.HashSet<String> seenPackages = new java.util.HashSet<>();
            for(ResolveInfo app : activities) {
                if(app.activityInfo == null || !seenPackages.add(app.activityInfo.packageName)) continue;
                String label = app.loadLabel(getPackageManager()).toString();
                if(!label.toLowerCase(Locale.getDefault()).contains(q)) continue;
                Intent launch = new Intent(Intent.ACTION_MAIN);
                launch.addCategory(Intent.CATEGORY_LAUNCHER);
                launch.setComponent(new ComponentName(app.activityInfo.packageName, app.activityInfo.name));
                LinearLayout item = row(); pad(item,8,5,8,5);
                ImageView icon = new ImageView(this); icon.setImageDrawable(app.loadIcon(getPackageManager()));
                item.addView(icon,lp(38,38));
                TextView name = text(label,15,ink,false); pad(name,14,0,0,0); item.addView(name,new LinearLayout.LayoutParams(0,dp(54),1));
                item.setOnClickListener(v -> { try { startActivity(launch); } catch(ActivityNotFoundException ignored){} root.removeView(overlay); drawerOpen=false; });
                list.addView(item,lp(-1,54));
                View line = new View(this); line.setBackgroundColor(outline); list.addView(line,lp(-1,1));
            }
        };
        input.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){refresh.run();}
            public void afterTextChanged(android.text.Editable e){}
        });
        refresh.run();
    }

    private boolean isDefaultLauncher() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager roles = getSystemService(RoleManager.class);
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roles.isRoleHeld(RoleManager.ROLE_HOME);
            }
        }
        Intent home = new Intent(Intent.ACTION_MAIN);
        home.addCategory(Intent.CATEGORY_HOME);
        ResolveInfo currentHome = getPackageManager().resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
        return currentHome != null && currentHome.activityInfo != null
                && getPackageName().equals(currentHome.activityInfo.packageName);
    }

    private void requestDefaultLauncher() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                RoleManager roles = getSystemService(RoleManager.class);
                if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), 2201);
                    return;
                }
            }
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Open Android Home app settings to select B22 OS", Toast.LENGTH_LONG).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2201) {
            applyPalette();
            buildHome();
            Toast.makeText(this, isDefaultLauncher() ? "B22 OS is now your default launcher" : "B22 OS was not selected as the default launcher", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onBackPressed() {
        if(drawerOpen && root.getChildCount()>1) { root.removeViewAt(root.getChildCount()-1); drawerOpen=false; }
        else super.onBackPressed();
    }
}