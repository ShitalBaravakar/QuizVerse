package com.myquiz.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Donut chart with a legend on the right (teacher analytics). Plain canvas arcs, no libraries, very light. */
public class PieChartView extends View {
    private final Paint arc = new Paint(Paint.ANTI_ALIAS_FLAG), center = new Paint(Paint.ANTI_ALIAS_FLAG),
            centerSub = new Paint(Paint.ANTI_ALIAS_FLAG), dot = new Paint(Paint.ANTI_ALIAS_FLAG),
            legL = new Paint(Paint.ANTI_ALIAS_FLAG), legR = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final float d;
    private String[] labels = new String[0];
    private float[] values = new float[0];
    private int[] colors = new int[0];
    private float total = 0f, grow = 1f;

    public PieChartView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        arc.setStyle(Paint.Style.STROKE);
        center.setColor(0xFFFFFFFF); center.setTextAlign(Paint.Align.CENTER); center.setTextSize(22 * d);
        center.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        centerSub.setColor(0xFFA3A3A3); centerSub.setTextAlign(Paint.Align.CENTER); centerSub.setTextSize(10 * d);
        legL.setColor(0xFFF5F5F5); legL.setTextSize(13 * d);
        legR.setTextAlign(Paint.Align.RIGHT); legR.setTextSize(13 * d); legR.setTypeface(Typeface.DEFAULT_BOLD);
    }

    public void setData(String[] labels, float[] values, int[] colors) {
        this.labels = labels; this.values = values; this.colors = colors;
        total = 0f;
        for (float v : values) total += v;
        ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
        va.setDuration(800);
        va.setInterpolator(new DecelerateInterpolator(1.8f));
        va.addUpdateListener(a -> { grow = (float) a.getAnimatedValue(); invalidate(); });
        va.start();
    }

    @Override
    protected void onMeasure(int w, int h) {
        setMeasuredDimension(getDefaultSize(0, w), (int) (150 * d));
    }

    @Override
    protected void onDraw(Canvas c) {
        if (total <= 0f) return;
        float size = getHeight() - 16 * d;
        float cx = 8 * d + size / 2f, cy = getHeight() / 2f;
        float stroke = size * 0.2f;
        arc.setStrokeWidth(stroke);
        box.set(cx - size / 2f + stroke / 2f, cy - size / 2f + stroke / 2f, cx + size / 2f - stroke / 2f, cy + size / 2f - stroke / 2f);
        float start = -90f;
        for (int i = 0; i < values.length; i++) {
            float sweep = 360f * values[i] / total * grow;
            if (values[i] > 0f) {
                arc.setColor(colors[i]);
                c.drawArc(box, start, Math.max(0f, sweep - 1.5f), false, arc);   // 1.5 degree gap between slices
            }
            start += sweep;
        }
        c.drawText(String.valueOf(Math.round(total)), cx, cy + 4 * d, center);
        c.drawText("results", cx, cy + 17 * d, centerSub);

        float x0 = 8 * d + size + 18 * d, rowH = 40 * d;
        float avail = getWidth() - x0 - 18 * d - 4 * d;   // room for the text next to the dot
        float y = cy - rowH * values.length / 2f + rowH * 0.45f;
        for (int i = 0; i < values.length; i++) {
            dot.setColor(colors[i]);
            c.drawCircle(x0 + 5 * d, y - 4.5f * d, 5 * d, dot);
            // line 1: name (cut with ... if the card is narrow), line 2: percentage - never on top of each other
            String name = labels[i];
            while (name.length() > 3 && legL.measureText(name) > avail) name = name.substring(0, name.length() - 2).trim() + "\u2026";
            c.drawText(name, x0 + 18 * d, y, legL);
            legR.setTextAlign(Paint.Align.LEFT);
            legR.setColor(colors[i]);
            c.drawText(Math.round(values[i] * 100f / total) + "%", x0 + 18 * d, y + 17 * d, legR);
            y += rowH;
        }
    }
}
