package com.myquiz.app;

import android.animation.ObjectAnimator;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

/** Small reusable animations: list items slide in one after another, buttons / cards squeeze when pressed, shake, pop. */
public class Anim {
    /** One item fades in and slides up a little. index = position in the list (later items start a bit later). */
    public static void enter(View v, int index) {
        float d = v.getResources().getDisplayMetrics().density;
        v.setAlpha(0f);
        v.setTranslationY(18 * d);
        v.animate().alpha(1f).translationY(0f)
                .setStartDelay(Math.min(index, 10) * 45L)
                .setDuration(320)
                .setInterpolator(new DecelerateInterpolator(1.6f))
                .start();
    }

    /** Every child of the container enters one after another. */
    public static void stagger(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) enter(g.getChildAt(i), i);
    }

    /** Runs enter() when the view is first put on the screen (index taken from its place in the parent). */
    public static void enterOnAttach(final View v) {
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                int idx = view.getParent() instanceof ViewGroup ? ((ViewGroup) view.getParent()).indexOfChild(view) : 0;
                enter(view, idx);
            }
            @Override public void onViewDetachedFromWindow(View view) { }
        });
    }

    /** The view shrinks a little while the finger is on it and springs back (the click still works normally). */
    @android.annotation.SuppressLint("ClickableViewAccessibility")
    public static void pressEffect(View v) {
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    view.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    view.animate().scaleX(1f).scaleY(1f).setDuration(160)
                            .setInterpolator(new OvershootInterpolator(2.5f)).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /** Quick horizontal shake (wrong answer, bad input). */
    public static void shake(View v) {
        float d = v.getResources().getDisplayMetrics().density;
        ObjectAnimator a = ObjectAnimator.ofFloat(v, "translationX", 0, -8 * d, 8 * d, -6 * d, 6 * d, -3 * d, 3 * d, 0);
        a.setDuration(380);
        a.start();
    }

    /** Small bounce (right answer, selected option). */
    public static void bounce(View v) {
        v.animate().cancel();
        v.setScaleX(0.94f);
        v.setScaleY(0.94f);
        v.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(new OvershootInterpolator(3f)).start();
    }

    /** New question: the content slides in from the right (forward) or from the left (back). */
    public static void slideIn(View v, boolean forward) {
        float d = v.getResources().getDisplayMetrics().density;
        v.animate().cancel();
        v.setAlpha(0f);
        v.setTranslationX((forward ? 48 : -48) * d);
        v.animate().alpha(1f).translationX(0f).setDuration(240).setStartDelay(0)
                .setInterpolator(new DecelerateInterpolator(1.8f)).start();
    }

    /** Slides down from above while fading in (logo, top buttons). */
    public static void dropIn(View v, long delay) {
        float d = v.getResources().getDisplayMetrics().density;
        v.setAlpha(0f);
        v.setTranslationY(-24 * d);
        v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(420)
                .setInterpolator(new DecelerateInterpolator(1.8f)).start();
    }

    /** Pops in from small to full size with a little bounce (logo, big numbers). */
    public static void popIn(View v, long delay) {
        v.setAlpha(0f);
        v.setScaleX(0.7f);
        v.setScaleY(0.7f);
        v.animate().alpha(1f).scaleX(1f).scaleY(1f).setStartDelay(delay).setDuration(520)
                .setInterpolator(new OvershootInterpolator(1.8f)).start();
    }

    /** Plain fade in. */
    public static void fadeIn(View v, long delay) {
        v.setAlpha(0f);
        v.animate().alpha(1f).setStartDelay(delay).setDuration(400).start();
    }

    /** Endless soft blinking (LIVE dot, last minute of the timer). Stops by itself when the view leaves the screen. */
    public static void pulse(final View v) {
        final ObjectAnimator a = ObjectAnimator.ofFloat(v, "alpha", 1f, 0.35f, 1f);
        a.setDuration(1100);
        a.setRepeatCount(ObjectAnimator.INFINITE);
        a.start();
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) { }
            @Override public void onViewDetachedFromWindow(View view) { a.cancel(); view.setAlpha(1f); }
        });
    }

    /** Counts a number up from 0 (statistics). */
    public static void countUp(final android.widget.TextView t, int to, final String suffix) {
        android.animation.ValueAnimator va = android.animation.ValueAnimator.ofInt(0, to);
        va.setDuration(800);
        va.addUpdateListener(x -> t.setText(x.getAnimatedValue() + suffix));
        va.start();
    }
}
