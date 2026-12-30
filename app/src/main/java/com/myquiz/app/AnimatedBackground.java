package com.myquiz.app;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.ActivityManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.PowerManager;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;

/**
 * QuizVerse navy background with gold dust with a very light layer of motion on top:
 * "?" marks drifting up in a zigzag, "?" marks that jump, words sliding in from the left / right side, a few sparkles,
 * and a faint QuizVerse watermark.
 * Kept light on purpose: the picture is decoded once and shared, every shader / paint / text size is built once,
 * only ~15 small items are drawn at ~30 fps, it runs only while the screen is visible,
 * and it becomes a still picture (picture + watermark only) on Battery Saver / low-RAM phones.
 */
public class AnimatedBackground extends View {
    private static final long CYCLE_MS = 60000L;
    private static final int STARS = 16;
    private static final String[] WORDS = {"QUIZ", "LEARN", "PRACTICE", "WIN", "SCORE", "GENIUS"};
    private static final int WORD_N = WORDS.length;
    private static final int Q_RISE = 6, Q_JUMP = 3;

    private static Bitmap picture;   // shared by every screen, decoded once

    private final Paint pic = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wmA = new Paint(Paint.ANTI_ALIAS_FLAG), wmB = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix fit = new Matrix();
    private final float dp;

    private final float[] sx = new float[STARS], sr = new float[STARS], so = new float[STARS];
    private final int[] ss = new int[STARS];
    private final float[] qx = new float[Q_RISE], qo = new float[Q_RISE], qsz = new float[Q_RISE];
    private final int[] qs = new int[Q_RISE];
    private final float[] jx = new float[Q_JUMP], jy = new float[Q_JUMP], jo = new float[Q_JUMP];
    private final float[] wy = new float[WORD_N], wo = new float[WORD_N];
    private final float[] ww = new float[WORD_N];

    private final Paint ringTxt = new Paint(Paint.ANTI_ALIAS_FLAG), ringLine = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ringPath = new Path();
    private String ringText = "";
    private float ringCx, ringCy;
    private float wmWidthA, wmWidthB;
    private float phase = 0.3f;
    private int tick = 0;
    private ValueAnimator anim;

    public AnimatedBackground(Context c) {
        super(c);
        dp = c.getResources().getDisplayMetrics().density;
        if (picture == null) picture = BitmapFactory.decodeResource(c.getResources(), R.drawable.bg_quizverse);
        java.util.Random rnd = new java.util.Random(11);
        for (int i = 0; i < STARS; i++) {
            sx[i] = rnd.nextFloat();
            sr[i] = (1.2f + rnd.nextFloat() * 2.4f) * dp;
            so[i] = rnd.nextFloat();
            ss[i] = 1 + rnd.nextInt(3);
        }
        for (int i = 0; i < Q_RISE; i++) {
            qx[i] = 0.08f + 0.84f * (i + rnd.nextFloat() * 0.6f) / Q_RISE;
            qo[i] = rnd.nextFloat();
            qsz[i] = (26 + rnd.nextInt(22)) * dp;
            qs[i] = 1 + (i % 2);
        }
        for (int i = 0; i < Q_JUMP; i++) {
            jx[i] = 0.15f + 0.35f * i + rnd.nextFloat() * 0.1f;
            jy[i] = 0.22f + 0.28f * i + rnd.nextFloat() * 0.06f;
            jo[i] = rnd.nextFloat();
        }
        for (int i = 0; i < WORD_N; i++) {
            wy[i] = 0.12f + 0.76f * (i + 0.5f) / WORD_N;
            wo[i] = i / (float) WORD_N;
        }
        star.setColor(0xFFF3D27A);
        txt.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        txt.setTextAlign(Paint.Align.CENTER);
        wmA.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        wmB.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        ringTxt.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        ringTxt.setColor(0xFFF3D27A);
        ringLine.setStyle(Paint.Style.STROKE);
        ringLine.setStrokeWidth(1.5f * dp);
        ringLine.setColor(0xFFF3D27A);
        wmA.setColor(0xFFFFFFFF);
        wmB.setColor(0xFFF3D27A);
    }

    /** Puts the background behind the screen's layout (inner pages: behind the content area above the Back/Home bar). */
    public static void attach(Activity a) {
        FrameLayout host = a.findViewById(R.id.baseContent);   // inner pages (BaseNavActivity)
        if (host == null) host = a.findViewById(android.R.id.content);
        if (host == null || host.getChildCount() == 0) return;
        for (int i = 0; i < host.getChildCount(); i++) if (host.getChildAt(i) instanceof AnimatedBackground) return;
        host.getChildAt(0).setBackground(null);
        host.addView(new AnimatedBackground(a), 0,
                new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        if (picture != null) {   // "centre-crop": fill the screen, keep the picture's shape
            float s = Math.max(w / (float) picture.getWidth(), h / (float) picture.getHeight());
            fit.setScale(s, s);
            fit.postTranslate((w - picture.getWidth() * s) / 2f, (h - picture.getHeight() * s) / 2f);
        }
        float sz = Math.min(w, h) * 0.17f;
        wmA.setTextSize(sz);
        wmB.setTextSize(sz);
        wmWidthA = wmA.measureText("Quiz");
        wmWidthB = wmB.measureText("Verse");
        // rotating ring of "QUIZVERSE" around the middle: the text is sized so 4 repeats fill the circle exactly
        ringCx = w / 2f;
        ringCy = h / 2f;
        float R = Math.min(w, h) * 0.40f;
        ringPath.reset();
        ringPath.addCircle(ringCx, ringCy, R, Path.Direction.CW);
        String unit = "QUIZVERSE  \u2022  ";
        ringTxt.setTextSize(100f);
        float unitW = ringTxt.measureText(unit);
        float circ = (float) (2 * Math.PI * R);
        ringTxt.setTextSize(100f * circ / (4 * unitW));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) sb.append(unit);
        ringText = sb.toString();
        txt.setTextSize(15 * dp);
        for (int i = 0; i < WORD_N; i++) ww[i] = txt.measureText(WORDS[i]);
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        if (picture != null) c.drawBitmap(picture, fit, pic); else c.drawColor(0xFF0B0907);

        // watermark: QuizVerse ring that slowly turns round, and the name in the middle
        c.save();
        c.rotate(phase * 360f, ringCx, ringCy);
        ringTxt.setAlpha(34);
        c.drawTextOnPath(ringText, ringPath, 0, 0, ringTxt);
        c.restore();
        ringLine.setAlpha(26);
        c.drawCircle(ringCx, ringCy, Math.min(w, h) * 0.40f - 8 * dp, ringLine);
        float x0 = (w - wmWidthA - wmWidthB) / 2f, y0 = h / 2f + wmA.getTextSize() * 0.3f;
        c.save();
        c.rotate((float) Math.sin(2 * Math.PI * phase * 3) * 6f, w / 2f, h / 2f);   // gentle sway
        wmA.setAlpha(34);
        wmB.setAlpha(44);
        c.drawText("Quiz", x0, y0, wmA);
        c.drawText("Verse", x0 + wmWidthA, y0, wmB);
        c.restore();

        if (anim == null) return;   // still picture (Battery Saver / low RAM): no motion

        // sparkles
        for (int i = 0; i < STARS; i++) {
            float p = (phase * ss[i] + so[i]) % 1f;
            float y = h + sr[i] - p * (h + 2 * sr[i]);
            float x = sx[i] * w + (float) Math.sin(2 * Math.PI * phase * ss[i] + i) * 8 * dp;
            float fade = Math.min(1f, Math.min(p, 1f - p) * 6f);
            float tw = 0.55f + 0.45f * (float) Math.sin(2 * Math.PI * phase * (ss[i] + 1) + i * 1.7f);
            star.setAlpha((int) (150 * tw * fade));
            c.drawCircle(x, y, sr[i], star);
            if (sr[i] > 2.4f * dp) { star.setAlpha((int) (36 * tw * fade)); c.drawCircle(x, y, sr[i] * 2.6f, star); }   // soft bokeh halo
        }

        txt.setColor(0xFFFFFFFF);
        // "?" marks drifting up in a zigzag
        for (int i = 0; i < Q_RISE; i++) {
            float p = (phase * qs[i] * 2 + qo[i]) % 1f;
            float y = h + qsz[i] - p * (h + 2 * qsz[i]);
            float zig = (float) Math.sin(2 * Math.PI * p * 3) * 26 * dp;           // zigzag left / right
            float fade = Math.min(1f, Math.min(p, 1f - p) * 5f);
            txt.setTextSize(qsz[i]);
            txt.setAlpha((int) (70 * fade));
            c.save();
            c.rotate(zig * 0.9f, qx[i] * w + zig, y);
            c.drawText("?", qx[i] * w + zig, y, txt);
            c.restore();
        }
        // "?" marks that jump
        for (int i = 0; i < Q_JUMP; i++) {
            float t = (phase * 20 + jo[i]) % 1f;                                    // one hop every 3 s
            float hop = t < 0.45f ? (float) Math.abs(Math.sin(Math.PI * t / 0.45f)) : 0f;
            txt.setTextSize(30 * dp);
            txt.setAlpha(64);
            c.drawText("?", jx[i] * w, jy[i] * h - hop * 34 * dp, txt);
        }
        // words sliding in from the left / right side
        txt.setTextSize(15 * dp);
        for (int i = 0; i < WORD_N; i++) {
            float p = (phase * 4 + wo[i]) % 1f;                                     // one pass every 15 s
            boolean fromLeft = (i & 1) == 0;
            float span = w + ww[i];
            float x = fromLeft ? -ww[i] / 2f + p * span : w + ww[i] / 2f - p * span;
            float y = wy[i] * h + (float) Math.sin(2 * Math.PI * p * 4) * 14 * dp;  // zigzag
            float fade = Math.min(1f, Math.min(p, 1f - p) * 8f);
            txt.setAlpha((int) (58 * fade));
            c.drawText(WORDS[i], x, y, txt);
        }
    }

    private boolean still() {
        PowerManager pm = (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
        ActivityManager am = (ActivityManager) getContext().getSystemService(Context.ACTIVITY_SERVICE);
        return (pm != null && pm.isPowerSaveMode()) || (am != null && am.isLowRamDevice());
    }

    private void start() {
        if (anim != null) return;
        if (still()) { invalidate(); return; }
        anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(CYCLE_MS);
        anim.setInterpolator(new LinearInterpolator());
        anim.setRepeatCount(ValueAnimator.INFINITE);
        anim.addUpdateListener(a -> {
            phase = (float) a.getAnimatedValue();
            if ((++tick & 1) == 0) invalidate();   // every 2nd frame (~30 fps) is plenty for slow motion
        });
        anim.start();
    }

    private void stop() {
        if (anim != null) { anim.cancel(); anim = null; invalidate(); }
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (getWindowVisibility() == VISIBLE) start();
    }
    @Override protected void onDetachedFromWindow() { stop(); super.onDetachedFromWindow(); }
    @Override protected void onWindowVisibilityChanged(int v) {
        super.onWindowVisibilityChanged(v);
        if (v == VISIBLE) start(); else stop();
    }
}
