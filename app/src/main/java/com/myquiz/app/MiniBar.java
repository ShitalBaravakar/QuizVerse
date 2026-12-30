package com.myquiz.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/** Thin rounded progress bar that fills smoothly (subject-wise performance). Two rounded rectangles, nothing else. */
public class MiniBar extends View {
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG), fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private float shown = 0f;

    public MiniBar(Context c) {
        super(c);
        track.setColor(0xFF332A20);
    }

    public void setProgress(int percent, int color) {
        fill.setColor(color);
        ValueAnimator va = ValueAnimator.ofFloat(0f, Math.max(0, Math.min(100, percent)));
        va.setDuration(700);
        va.setInterpolator(new DecelerateInterpolator(1.6f));
        va.addUpdateListener(a -> { shown = (float) a.getAnimatedValue(); invalidate(); });
        va.start();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        r.set(0, 0, w, h);
        c.drawRoundRect(r, h / 2f, h / 2f, track);
        float fw = w * shown / 100f;
        if (fw > 0.5f) {
            r.set(0, 0, Math.max(fw, h), h);
            c.drawRoundRect(r, h / 2f, h / 2f, fill);
        }
    }
}
