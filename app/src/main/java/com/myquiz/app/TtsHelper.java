package com.myquiz.app;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Small wrapper around Android's built-in Text-to-Speech (offline voices work without internet, no permission needed).
 * Callbacks always run on the main thread. Old callbacks are ignored once stop() or a new speak() happens.
 */
public class TtsHelper {
    public interface Listener {
        void done();    // everything was spoken
        void error();   // no TTS engine / voice on this phone
    }

    private final Handler main = new Handler(Looper.getMainLooper());
    private TextToSpeech tts;
    private boolean ready = false, failed = false;
    private float rate = 1f;
    private Runnable pending;
    private int token = 0;
    private String lastId = "";
    private Listener current;

    public TtsHelper(Context c) {
        tts = new TextToSpeech(c.getApplicationContext(), status -> {
            if (status != TextToSpeech.SUCCESS) { failed = true; flushPending(); return; }
            int r = tts.setLanguage(new Locale("en", "IN"));
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) r = tts.setLanguage(Locale.US);
            failed = (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED);
            tts.setSpeechRate(rate);
            tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { }
                @Override public void onDone(String id) { finish(id, true); }
                @Override public void onError(String id) { finish(id, false); }
            });
            ready = true;
            flushPending();
        });
    }

    private void flushPending() {
        if (pending != null) { Runnable p = pending; pending = null; p.run(); }
    }

    private void finish(final String id, final boolean ok) {
        main.post(() -> {
            if (!id.equals(lastId) || current == null) return;   // not the last piece of the current text
            Listener l = current;
            current = null;
            if (ok) l.done(); else l.error();
        });
    }

    public void setRate(float r) {
        rate = r;
        if (ready && tts != null) tts.setSpeechRate(r);   // applies from the next sentence / question
    }

    public boolean isFailed() { return failed; }

    public void speak(final String text, final Listener l) {
        if (failed) { if (l != null) l.error(); return; }
        if (!ready) { pending = () -> speak(text, l); return; }
        final int my = ++token;
        tts.stop();
        current = l;
        List<String> parts = split(text);
        for (int i = 0; i < parts.size(); i++) {
            String id = my + "_" + i;
            if (i == parts.size() - 1) lastId = id;
            tts.speak(parts.get(i), i == 0 ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD, new Bundle(), id);
        }
    }

    public void stop() {
        token++;
        pending = null;
        current = null;
        if (tts != null && ready) tts.stop();
    }

    public void shutdown() {
        stop();
        if (tts != null) { tts.shutdown(); tts = null; }
    }

    /** The engine refuses very long texts (about 4000 characters): cut at sentence ends. */
    private static List<String> split(String text) {
        List<String> out = new ArrayList<>();
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) t = ".";
        while (t.length() > 3000) {
            int cut = t.lastIndexOf(". ", 3000);
            if (cut < 500) cut = 3000;
            out.add(t.substring(0, cut + 1));
            t = t.substring(cut + 1).trim();
        }
        out.add(t);
        return out;
    }
}
