package com.myquiz.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

/**
 * Party-popper confetti: paper shoots out of the two bottom corners, then a big burst explodes in the middle,
 * pieces flutter and fall with gravity and fade out. ~5 seconds, removes itself, touches pass through.
 * Drawn from the clock (not an Animator), so it also works when the device's animation scale is 0.
 */
public class ConfettiView extends View {
    private static final float DURATION = 5.0f;     // seconds
    private static final int[] COLORS = {0xFFE8B84D, 0xFFF6DC8E, 0xFFD9A441, 0xFFFFFFFF, 0xFFD9A441, 0xFF10B981};

    private final int N;                                            // number of paper pieces
    private final float[] fx, fy;                                   // origin as fraction of screen
    private final float[] vx, vy;                                   // launch speed (px/s)
    private final float[] delay, size, rot, spin;
    private final boolean[] round;
    private final int[] col;
    private final boolean fireworks;
    private final float[] fwX = new float[5], fwY = new float[5], fwT = new float[5];
    private final int[] fwCol = new int[5];
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private long startMs;

    public ConfettiView(Context c, int count, boolean fireworks) {
        super(c);
        N = count;
        this.fireworks = fireworks;
        fx = new float[N]; fy = new float[N]; vx = new float[N]; vy = new float[N];
        delay = new float[N]; size = new float[N]; rot = new float[N]; spin = new float[N];
        round = new boolean[N]; col = new int[N];
        setClickable(false);
        density = c.getResources().getDisplayMetrics().density;
        java.util.Random r = new java.util.Random();
        for (int k = 0; k < 5; k++) {          // firework bursts: where / when / colour
            fwX[k] = 0.15f + r.nextFloat() * 0.7f;
            fwY[k] = 0.12f + r.nextFloat() * 0.38f;
            fwT[k] = 0.9f + k * 0.5f;
            fwCol[k] = COLORS[r.nextInt(COLORS.length)];
        }
        for (int i = 0; i < N; i++) {
            int group = i % 3;
            double angle;
            float speed = (650 + r.nextFloat() * 950) * density;
            if (group == 0) {            // left-bottom corner, shoots up-right
                fx[i] = 0f; fy[i] = 1f; delay[i] = r.nextFloat() * 0.15f;
                angle = Math.toRadians(-(35 + r.nextFloat() * 45));
                speed *= 1.35f;
            } else if (group == 1) {     // right-bottom corner, shoots up-left
                fx[i] = 1f; fy[i] = 1f; delay[i] = 0.12f + r.nextFloat() * 0.15f;
                angle = Math.toRadians(-(100 + r.nextFloat() * 45));
                speed *= 1.35f;
            } else {                     // big explosion in the middle, all directions
                fx[i] = 0.5f; fy[i] = 0.38f; delay[i] = 0.55f + r.nextFloat() * 0.1f;
                angle = r.nextFloat() * Math.PI * 2;
            }
            vx[i] = (float) (Math.cos(angle) * speed);
            vy[i] = (float) (Math.sin(angle) * speed);
            size[i] = (8 + r.nextInt(9)) * density;
            rot[i] = r.nextFloat() * 360f;
            spin[i] = 250f + r.nextFloat() * 700f;
            round[i] = r.nextInt(5) == 0;
            col[i] = COLORS[r.nextInt(COLORS.length)];
        }
    }

    /** Every result gets the same full celebration: big confetti burst + fireworks (percent is not used for size). */
    public static void show(Activity a, int percent) {
        FrameLayout content = a.findViewById(android.R.id.content);
        if (content == null) return;
        final int count = 90;       // light burst: fast on every phone
        final boolean fw = false;
        content.post(() -> content.addView(new ConfettiView(a, count, fw), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)));
    }

    /** Gold particles for the certificate (small, no fireworks). */
    public static void showGold(Activity a) {
        FrameLayout content = a.findViewById(android.R.id.content);
        if (content == null) return;
        content.post(() -> content.addView(new ConfettiView(a, 70, false), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)));
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startMs = SystemClock.uptimeMillis();
        postInvalidateOnAnimation();
    }

    @Override
    protected void onDraw(Canvas c) {
        float t = (SystemClock.uptimeMillis() - startMs) / 1000f;
        if (t >= DURATION) {
            ViewGroup p = (ViewGroup) getParent();
            if (p != null) p.post(() -> p.removeView(ConfettiView.this));
            return;
        }
        int w = getWidth(), h = getHeight();
        final float k = 1.7f;                    // air drag: the burst slows down quickly
        final float g = 1100f * density;         // gravity (px/s^2)
        float fade = Math.min(1f, (DURATION - t) / 1.0f);
        if (fireworks) {
            for (int f = 0; f < 5; f++) {
                float s2 = t - fwT[f];
                if (s2 < 0 || s2 > 1.4f) continue;
                float radius = (1f - (float) Math.exp(-3.2f * s2)) * 120f * density;
                float alpha = Math.max(0f, 1f - s2 / 1.4f);
                paint.setColor(fwCol[f]);
                paint.setAlpha((int) (255 * alpha));
                float cx = fwX[f] * w, cy = fwY[f] * h + 30f * density * s2 * s2;   // sparks sink a little
                for (int a = 0; a < 18; a++) {
                    double ang = a * Math.PI * 2 / 18;
                    c.drawCircle(cx + (float) Math.cos(ang) * radius, cy + (float) Math.sin(ang) * radius,
                            (4f - 2f * s2) * density, paint);
                    c.drawCircle(cx + (float) Math.cos(ang) * radius * 0.6f, cy + (float) Math.sin(ang) * radius * 0.6f,
                            2.5f * density, paint);
                }
            }
        }
        for (int i = 0; i < N; i++) {
            float s = t - delay[i];
            if (s < 0) continue;
            float travel = (1f - (float) Math.exp(-k * s)) / k;
            float x = fx[i] * w + vx[i] * travel;
            float y = fy[i] * h + vy[i] * travel + 0.5f * g * s * s * 0.45f;
            if (y > h + size[i] * 2 || x < -size[i] * 2 || x > w + size[i] * 2) continue;
            paint.setColor(col[i]);
            paint.setAlpha((int) (255 * fade));
            if (round[i]) {
                c.drawCircle(x, y, size[i] / 3f, paint);
            } else {
                float flutter = Math.abs((float) Math.cos(Math.toRadians(spin[i] * s * 0.6f)));   // paper flips while falling
                c.save();
                c.rotate(rot[i] + spin[i] * s * 0.5f, x, y);
                c.drawRect(x - size[i] / 2, y - size[i] / 4 * flutter, x + size[i] / 2, y + size[i] / 4 * flutter, paint);
                c.restore();
            }
        }
        postInvalidateOnAnimation();
    }
}
