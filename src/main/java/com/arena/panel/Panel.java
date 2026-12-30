package com.arena.panel;

import android.app.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
import android.hardware.display.DisplayManager;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.net.*;

public class Panel extends Service {
    WindowManager wm;
    View handle, panel;
    Gauge temp, ping, ram, hz;
    TextView info;
    final long started = SystemClock.elapsedRealtime();
    final Handler h = new Handler(Looper.getMainLooper());
    final Runnable tick = new Runnable() {
        public void run() { update(); h.postDelayed(this, 3000); }
    };

    public IBinder onBind(Intent i) { return null; }

    @Override public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("p", "Panel", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "p")
                .setContentTitle("Arena Panel chalu hai")
                .setSmallIcon(android.R.drawable.ic_menu_compass).build());
        wm = getSystemService(WindowManager.class);
        showHandle();
    }

    @Override public void onDestroy() {
        h.removeCallbacks(tick);
        if (handle != null) wm.removeView(handle);
        if (panel != null) wm.removeView(panel);
        super.onDestroy();
    }

    int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    GradientDrawable box(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }

    WindowManager.LayoutParams params(int w, int height) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(w, height,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        return p;
    }

    void showHandle() {
        handle = new View(this);
        handle.setBackground(box(0xDD22D3EE, 6));
        handle.setOnClickListener(v -> showPanel());
        wm.addView(handle, params(dp(10), dp(70)));
    }

    void showPanel() {
        wm.removeView(handle);
        handle = null;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(12));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xF2041826, 0xF2010810, 0xF2062A3A});
        bg.setCornerRadius(dp(26));
        bg.setStroke(dp(2), 0xFF22D3EE);
        root.setBackground(bg);

        info = new TextView(this);
        info.setTextColor(0xFF67E8F9);
        info.setGravity(Gravity.CENTER);
        info.setLetterSpacing(0.1f);
        info.setTypeface(android.graphics.Typeface.MONOSPACE);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout stats = row(root);
        temp = gauge(stats, "TEMP");
        ping = gauge(stats, "PING");
        ram = gauge(stats, "RAM");
        hz = gauge(stats, "SCREEN");

        SeekBar bar = new SeekBar(this);
        bar.setMax(255);
        bar.setProgress(Settings.System.getInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, 128));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                if (user && Settings.System.canWrite(Panel.this))
                    Settings.System.putInt(getContentResolver(), Settings.System.SCREEN_BRIGHTNESS, Math.max(v, 5));
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(bar, new LinearLayout.LayoutParams(-1, dp(40)));

        SeekBar vol = new SeekBar(this);
        AudioManager am = getSystemService(AudioManager.class);
        vol.setMax(am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        vol.setProgress(am.getStreamVolume(AudioManager.STREAM_MUSIC));
        vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                if (user) am.setStreamVolume(AudioManager.STREAM_MUSIC, v, 0);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(vol, new LinearLayout.LayoutParams(-1, dp(40)));

        LinearLayout media = row(root);
        button(media, "⏮", () -> key(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        button(media, "⏯", () -> key(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        button(media, "⏭", () -> key(KeyEvent.KEYCODE_MEDIA_NEXT));

        LinearLayout tools = row(root);
        button(tools, "DND", this::toggleDnd);
        button(tools, "Wi-Fi", () -> {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            close();
        });
        button(tools, "Clean", this::clean);
        button(tools, "Play", this::openGame);
        button(tools, "✕", this::close);

        panel = root;
        wm.addView(panel, params(dp(320), -2));
        root.setAlpha(0f);
        root.setTranslationX(-dp(120));
        root.animate().alpha(1f).translationX(0).setDuration(220).start();
        h.post(tick);
    }

    void close() {
        h.removeCallbacks(tick);
        wm.removeView(panel);
        panel = null;
        showHandle();
    }

    LinearLayout row(LinearLayout root) {
        LinearLayout r = new LinearLayout(this);
        root.addView(r, new LinearLayout.LayoutParams(-1, -2));
        return r;
    }

    TextView cell(LinearLayout r, int color) {
        TextView t = new TextView(this);
        t.setTextColor(0xFFFFFFFF);
        t.setTextSize(13);
        t.setTypeface(android.graphics.Typeface.MONOSPACE);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(color, 16));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(52), 1);
        p.setMargins(dp(3), dp(3), dp(3), dp(3));
        r.addView(t, p);
        return t;
    }

    void button(LinearLayout r, String label, Runnable action) {
        TextView t = cell(r, 0xFF0B3447);
        t.setText(label);
        t.setOnClickListener(v -> action.run());
    }

    Gauge gauge(LinearLayout row, String label) {
        Gauge g = new Gauge(this, label);
        row.addView(g, new LinearLayout.LayoutParams(0, dp(76), 1));
        return g;
    }

    void clean() {
        ActivityManager am = getSystemService(ActivityManager.class);
        for (ApplicationInfo a : getPackageManager().getInstalledApplications(0)) {
            if ((a.flags & ApplicationInfo.FLAG_SYSTEM) == 0 && !a.packageName.equals(getPackageName())
                    && !a.packageName.startsWith("com.dts.freefire"))
                am.killBackgroundProcesses(a.packageName);
        }
        toast("Background apps band karne ki request bhej di");
    }

    void update() {
        Intent b = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        float c = b == null ? 0 : b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
        int level = b == null ? 0 : b.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        temp.set(Math.round(c) + "°", c / 50f, c >= 42 ? 0xFFFF4D6D : 0xFF34D399);
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        getSystemService(ActivityManager.class).getMemoryInfo(m);
        ram.set((100 - m.availMem * 100 / m.totalMem) + "%", 1f - (float) m.availMem / m.totalMem, 0xFF22D3EE);
        float rate = getSystemService(DisplayManager.class).getDisplay(Display.DEFAULT_DISPLAY).getRefreshRate();
        hz.set(Math.round(rate) + "Hz", rate / 144f, 0xFF38BDF8);
        info.setText("◢ ARENA CORE ONLINE ◣\nPOWER " + level + "%  •  " + (SystemClock.elapsedRealtime() - started) / 60000 + " MIN");
        final Gauge target = ping;
        new Thread(() -> {
            long ms = -1;
            long start = System.nanoTime();
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress("1.1.1.1", 443), 2000);
                ms = (System.nanoTime() - start) / 1000000;
            } catch (Exception e) { ms = -1; }
            final long v = ms;
            h.post(() -> target.set(v < 0 ? "--" : v + "ms", v < 0 ? 0 : v / 300f, v > 100 ? 0xFFFBBF24 : 0xFF34D399));
        }).start();
    }
    void key(int code) {
        AudioManager a = getSystemService(AudioManager.class);
        a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, code));
        a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
    }

    void toggleDnd() {
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (!nm.isNotificationPolicyAccessGranted()) { toast("App mein DND permission do"); return; }
        boolean off = nm.getCurrentInterruptionFilter() == NotificationManager.INTERRUPTION_FILTER_ALL;
        nm.setInterruptionFilter(off ? NotificationManager.INTERRUPTION_FILTER_PRIORITY
                : NotificationManager.INTERRUPTION_FILTER_ALL);
        toast(off ? "DND on" : "DND off");
    }

    void openGame() {
        for (String pkg : new String[]{"com.dts.freefiremax", "com.dts.freefireth"}) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i != null) { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); close(); return; }
        }
        toast("Free Fire nahi mila");
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
