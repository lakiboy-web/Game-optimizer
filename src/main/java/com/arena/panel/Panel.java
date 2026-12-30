package com.arena.panel;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.content.pm.ApplicationInfo;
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
        public void run() {
            if (inGame()) {
                if (handle == null && panel == null) showHandle();
                if (panel != null) update();
                readFps();
            } else hideAll();
            h.postDelayed(this, 2000);
        }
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
        h.post(tick);
    }

    @Override public int onStartCommand(Intent i, int flags, int id) { return START_STICKY; }

    String front = "";
    long seen = System.currentTimeMillis() - 3600000;

    boolean inGame() {
        AppOpsManager ops = getSystemService(AppOpsManager.class);
        if (ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), getPackageName())
                != AppOpsManager.MODE_ALLOWED) return true;
        long now = System.currentTimeMillis();
        UsageEvents events = getSystemService(UsageStatsManager.class).queryEvents(seen, now);
        UsageEvents.Event e = new UsageEvents.Event();
        while (events.getNextEvent(e))
            if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) front = e.getPackageName();
        seen = now - 1000;
        return front.equals("com.garena.game.ffi") || front.startsWith("com.dts.freefire");
    }

    void hideAll() {
        if (handle != null) { wm.removeView(handle); handle = null; }
        if (panel != null) { wm.removeView(panel); panel = null; }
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
        // patli line, lekin touch area chauda
        handle.setBackground(new android.graphics.drawable.InsetDrawable(box(0xAAFFFFFF, 3), dp(3), 0, dp(13), 0));
        final float[] startX = {0};
        handle.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) startX[0] = e.getRawX();
            if (e.getAction() == MotionEvent.ACTION_UP && e.getRawX() - startX[0] >= 0) showPanel();
            return true;
        });
        if (Build.VERSION.SDK_INT >= 29)
            handle.setSystemGestureExclusionRects(java.util.Collections.singletonList(
                    new android.graphics.Rect(0, 0, dp(20), dp(90))));
        wm.addView(handle, params(dp(20), dp(90)));
    }

    void showPanel() {
        wm.removeView(handle);
        handle = null;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout extra = row(root);
        button(extra, "❄\nCool", () -> gameMode("cmd game set --downscale 0.7 ", "Cool mode"));
        button(extra, "⚡\nPerform", () -> gameMode("cmd game mode performance ", "Performance mode"));
        button(extra, "↺\nNormal", () -> gameMode("cmd game reset ", "Normal"));

        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xF2202124, 0xF2141517, 0xF2202124});
        bg.setCornerRadius(dp(26));
        bg.setStroke(dp(1), 0x33FFFFFF);
        root.setBackground(bg);

        info = new TextView(this);
        info.setTextColor(0xFFE5E7EB);
        info.setGravity(Gravity.CENTER);
        info.setLetterSpacing(0.1f);
        info.setTypeface(android.graphics.Typeface.MONOSPACE);
        root.addView(info, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout stats = row(root);
        temp = gauge(stats, "TEMP");
        ping = gauge(stats, "PING");
        ram = gauge(stats, "RAM");
        hz = gauge(stats, "FPS");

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
        button(tools, "🌙\nDND", this::toggleDnd);
        button(tools, "📶\nWi-Fi", () -> {
            startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            close();
        });
        button(tools, "🧹\nClean", this::clean);
        button(tools, "🎮\nPlay", this::openGame);
        button(tools, "✕\nBand", this::close);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        panel = scroll;
        wm.addView(panel, params(dp(320), -2));
        root.setAlpha(0f);
        root.setTranslationX(-dp(120));
        root.animate().alpha(1f).translationX(0).setDuration(220).start();
        update();
    }

    void close() {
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
        TextView t = cell(r, 0xFF2C2E33);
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
                    && !a.packageName.startsWith("com.dts.freefire") && !a.packageName.equals("com.garena.game.ffi"))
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
        ram.set((100 - m.availMem * 100 / m.totalMem) + "%", 1f - (float) m.availMem / m.totalMem, 0xFF4ADE80);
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
    String gamePackage() {
        for (String pkg : new String[]{"com.garena.game.ffi", "com.dts.freefiremax", "com.dts.freefireth"})
            if (getPackageManager().getLaunchIntentForPackage(pkg) != null) return pkg;
        return null;
    }

    void readFps() {
        String game = gamePackage();
        if (game == null || !Sh.ready()) { showFps(-1); return; }
        new Thread(() -> {
            String out = Sh.run("dumpsys SurfaceFlinger --timestats -dump; dumpsys SurfaceFlinger --timestats -clear -enable");
            boolean mine = false;
            float best = -1;
            for (String line : out.split("\n")) {
                line = line.trim();
                if (line.startsWith("layerName")) mine = line.contains(game);
                else if (mine && line.startsWith("averageFPS")) {
                    try { best = Math.max(best, Float.parseFloat(line.substring(line.indexOf('=') + 1).trim())); }
                    catch (NumberFormatException ignored) {}
                }
            }
            final float fps = best;
            h.post(() -> showFps(fps));
        }).start();
    }

    void showFps(float fps) {
        String v = fps < 0 ? "--" : String.valueOf(Math.round(fps));
        if (hz != null) hz.set(v, fps / 90f, 0xFF4ADE80);
    }

    void gameMode(String command, String name) {
        String game = gamePackage();
        if (game == null) { toast("Free Fire nahi mila"); return; }
        if (!Sh.ready()) { toast("Pehle Shizuku chalu karke permission do"); return; }
        new Thread(() -> {
            String out = Sh.run(command + game).trim();
            h.post(() -> toast(name + ": " + (out.isEmpty() ? "command bhej di, game dobara kholo" : out)));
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
        for (String pkg : new String[]{"com.garena.game.ffi", "com.dts.freefiremax", "com.dts.freefireth"}) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i != null) { startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); close(); return; }
        }
        toast("Free Fire nahi mila");
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
