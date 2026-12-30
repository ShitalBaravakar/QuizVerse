package com.myquiz.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Small bar chart (teacher analytics): the bars grow from the bottom when shown. Plain canvas, very light. */
public class BarChartView extends View {
    private final Paint bar = new Paint(Paint.ANTI_ALIAS_FLAG), grid = new Paint(), txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float d;
    private float[] values = new float[0];     // 0..100
    private String[] labels = new String[0];
    private float grow = 1f;
    private float maxV = 100f;          // value that fills the full height
    private String suffix = "%";
    private int fixedColor = 0;         // 0 = colour by score (green/amber/red)

    public BarChartView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        bar.setColor(0xFFE8B84D);
        grid.setColor(0xFF2E261D); grid.setStrokeWidth(d);
        txt.setTextAlign(Paint.Align.CENTER); txt.setTextSize(11 * d);
    }

    public void setData(String[] labels, float[] values) {
        setData(labels, values, 100f, "%", 0);
    }

    /** Custom scale: max = value of a full-height bar, suffix after the number ("" for counts), colour 0 = colour by score. */
    public void setData(String[] labels, float[] values, float max, String suffix, int color) {
        this.labels = labels; this.values = values;
        this.maxV = Math.max(1f, max); this.suffix = suffix; this.fixedColor = color;
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(800);
        va.setInterpolator(new DecelerateInterpolator(1.8f));
        va.addUpdateListener(a -> { grow = (float) a.getAnimatedValue(); invalidate(); });
        va.start();
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(getDefaultSize(0, w), (int) (190 * d));
    }

    @Override
    protected void onDraw(Canvas c) {
        int n = values.length;
        if (n == 0) return;
        float left = 8 * d, right = getWidth() - 8 * d, top = 22 * d, bottom = getHeight() - 26 * d;
        for (int i = 0; i <= 4; i++) {
            float y = bottom - (bottom - top) * i / 4f;
            c.drawLine(left, y, right, y, grid);
        }
        float slot = (right - left) / n, bw = Math.min(slot * 0.55f, 46 * d);
        for (int i = 0; i < n; i++) {
            float cx = left + slot * (i + 0.5f);
            float h = (bottom - top) * Math.min(1f, values[i] / maxV) * grow;
            RectF r = new RectF(cx - bw / 2, bottom - h, cx + bw / 2, bottom);
            bar.setColor(fixedColor != 0 ? fixedColor : values[i] >= 75 ? 0xFF10B981 : values[i] >= 50 ? 0xFFE8B84D : 0xFFEF4444);
            c.drawRoundRect(r, 6 * d, 6 * d, bar);
            txt.setColor(0xFFFFFFFF);
            c.drawText(Math.round(values[i] * grow) + suffix, cx, bottom - h - 5 * d, txt);
            txt.setColor(0xFFA3A3A3);
            String l = labels[i].length() > 9 ? labels[i].substring(0, 8) + "\u2026" : labels[i];
            c.drawText(l, cx, getHeight() - 8 * d, txt);
        }
    }
}
