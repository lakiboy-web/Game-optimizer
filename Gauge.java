package com.arena.panel;

import android.content.Context;
import android.graphics.*;
import android.view.View;

public class Gauge extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final String label;
    private String value = "--";
    private float part;
    private int color = 0xFFA855F7;

    public Gauge(Context c, String label) { super(c); this.label = label; }

    public void set(String value, float part, int color) {
        this.value = value;
        this.part = Math.max(0, Math.min(1, part));
        this.color = color;
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float x = getWidth() / 2f, y = getHeight() / 2f, r = Math.min(x, y) * 0.86f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(r * 0.14f);
        p.setColor(0x33FFFFFF);
        c.drawArc(x - r, y - r, x + r, y + r, 135, 270, false, p);
        p.setColor(color);
        c.drawArc(x - r, y - r, x + r, y + r, 135, 270 * part, false, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setColor(Color.WHITE);
        p.setTextSize(r * 0.45f);
        c.drawText(value, x, y + r * 0.12f, p);
        p.setColor(0xFFC4B5FD);
        p.setTextSize(r * 0.25f);
        c.drawText(label, x, y + r * 0.62f, p);
    }
}
