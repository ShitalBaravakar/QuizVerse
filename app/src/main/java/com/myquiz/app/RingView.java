package com.myquiz.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Glowing gold progress ring: gradient arc + soft outer glow (a wider faint arc, no blur filter), fills up smoothly. */
public class RingView extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG),
            arc = new Paint(Paint.ANTI_ALIAS_FLAG), txt = new Paint(Paint.ANTI_ALIAS_FLAG), sub = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final float d;
    private float shown = 0f;      // 0..100 currently drawn
    private int target = 0;
    private String label = "";

    public RingView(Context c) {
        super(c);
        d = c.getResources().getDisplayMetrics().density;
        track.setStyle(Paint.Style.STROKE); track.setStrokeWidth(9 * d); track.setColor(0xFF332A20);
        glow.setStyle(Paint.Style.STROKE); glow.setStrokeWidth(15 * d); glow.setStrokeCap(Paint.Cap.ROUND); glow.setAlpha(55);
        arc.setStyle(Paint.Style.STROKE); arc.setStrokeWidth(9 * d); arc.setStrokeCap(Paint.Cap.ROUND);
        txt.setColor(0xFFFFFFFF); txt.setTextAlign(Paint.Align.CENTER); txt.setTextSize(22 * d);
        txt.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        sub.setColor(0xFFA3A3A3); sub.setTextAlign(Paint.Align.CENTER); sub.setTextSize(10 * d);
    }

    /** Bigger ring for the result screen: thicker arc and a larger number. */
    public void setBig() {
        track.setStrokeWidth(13 * d); arc.setStrokeWidth(13 * d); glow.setStrokeWidth(22 * d);
        txt.setTextSize(36 * d); sub.setTextSize(13 * d);
    }

    /** Small text under the number (e.g. "Average"). */
    public void setLabel(String s) { label = s == null ? "" : s; invalidate(); }

    /** Fills the ring from 0 to percent. */
    public void setPercent(int percent) {
        target = Math.max(0, Math.min(100, percent));
        ValueAnimator va = ValueAnimator.ofFloat(0, target);
        va.setDuration(1000);
        va.setInterpolator(new DecelerateInterpolator(1.6f));
        va.addUpdateListener(a -> { shown = (float) a.getAnimatedValue(); invalidate(); });
        va.start();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        float pad = glow.getStrokeWidth() / 2 + 1;
        box.set(pad, pad, w - pad, h - pad);
        SweepGradient g = new SweepGradient(w / 2f, h / 2f,
                new int[]{0xFFF6DC8E, 0xFFE8B84D, 0xFFD9A441, 0xFFF6DC8E}, new float[]{0f, 0.45f, 0.9f, 1f});
        arc.setShader(g);
        glow.setShader(g);
        glow.setAlpha(55);
    }

    @Override
    protected void onDraw(Canvas c) {
        float cx = getWidth() / 2f, cy = getHeight() / 2f;
        c.drawArc(box, 0, 360, false, track);
        if (shown > 0.5f) {
            float sweep = 360f * shown / 100f;
            c.save();
            c.rotate(-90, cx, cy);          // start at 12 o'clock
            c.drawArc(box, 0, sweep, false, glow);
            c.drawArc(box, 0, sweep, false, arc);
            c.restore();
        }
        boolean hasLabel = !label.isEmpty();
        float k = txt.getTextSize() / (22 * d);          // 1 for the small ring, bigger for setBig()
        c.drawText(Math.round(shown) + "%", cx, cy + (hasLabel ? 2 * d * k : txt.getTextSize() / 3f), txt);
        if (hasLabel) c.drawText(label, cx, cy + 15 * d * k, sub);
    }
}
