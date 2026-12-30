package com.arena.panel;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class Main extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 96, 48, 48);
        add(l, "1. Overlay permission", () -> open(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, true));
        add(l, "2. Brightness permission", () -> open(Settings.ACTION_MANAGE_WRITE_SETTINGS, true));
        add(l, "3. Do Not Disturb permission", () -> open(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS, false));
        add(l, "Panel start karo", () -> {
            if (Settings.canDrawOverlays(this)) startForegroundService(new Intent(this, Panel.class));
            else Toast.makeText(this, "Pehle overlay permission do", Toast.LENGTH_SHORT).show();
        });
        add(l, "Panel band karo", () -> stopService(new Intent(this, Panel.class)));
        l.setBackgroundColor(0xFF010810);
        setContentView(l);
    }
    void add(LinearLayout l, String text, Runnable r) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setTextColor(0xFF67E8F9);
        btn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF0B3447));
        btn.setOnClickListener(v -> r.run());
        l.addView(btn);
    }
    void open(String action, boolean own) {
        Intent i = new Intent(action);
        if (own) i.setData(Uri.parse("package:" + getPackageName()));
        startActivity(i);
    }
}
