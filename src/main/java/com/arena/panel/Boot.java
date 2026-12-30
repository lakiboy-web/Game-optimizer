package com.arena.panel;

import android.content.*;
import android.provider.Settings;

public class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) && Settings.canDrawOverlays(c))
            c.startForegroundService(new Intent(c, Panel.class));
    }
}
