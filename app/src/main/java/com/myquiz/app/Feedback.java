package com.myquiz.app;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;

/** Small vibration + beep for right / wrong answers. Never crashes the app if the phone refuses. */
public class Feedback {
    public static void correct(Context c) {
        buzz(c, new long[]{0, 40});
        tone(ToneGenerator.TONE_PROP_ACK);
    }

    public static void wrong(Context c) {
        buzz(c, new long[]{0, 70, 60, 70});
        tone(ToneGenerator.TONE_PROP_NACK);
    }

    private static void buzz(Context c, long[] pattern) {
        try {
            Vibrator v = (Vibrator) c.getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) v.vibrate(VibrationEffect.createWaveform(pattern, -1));
        } catch (Exception ignored) { }
    }

    private static void tone(int type) {
        try {
            final ToneGenerator tg = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
            tg.startTone(type, 150);
            new Handler(Looper.getMainLooper()).postDelayed(tg::release, 500);
        } catch (Exception ignored) { }
    }
}
