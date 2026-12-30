package com.myquiz.app;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;

/** Applies the saved light / dark choice when the app starts. */
public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);   // black + yellow theme

        // Screenshots / screen recording are blocked ONLY for a scheduled exam (the exam itself and its result page).
        // Practice quizzes, results, Mistake Notebook, AI Coach etc. can be screenshotted normally.
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override public void onActivityCreated(android.app.Activity a, android.os.Bundle b) {
                if (a instanceof QuizActivity || a instanceof ResultActivity) {
                    String ex = a.getIntent() == null ? null : a.getIntent().getStringExtra("examId");
                    if (ex != null && !ex.isEmpty()) {
                        a.getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE,
                                android.view.WindowManager.LayoutParams.FLAG_SECURE);
                    }
                }
            }
            @Override public void onActivityStarted(android.app.Activity a) {
                // the QuizVerse cap logo sits before the title in the top bar of every page
                if (a instanceof androidx.appcompat.app.AppCompatActivity) {
                    androidx.appcompat.app.ActionBar ab = ((androidx.appcompat.app.AppCompatActivity) a).getSupportActionBar();
                    if (ab != null) {
                        ab.setDisplayShowHomeEnabled(true);
                        ab.setDisplayUseLogoEnabled(true);
                        ab.setLogo(R.drawable.ic_tab_cap);
                    }
                }
            }
            @Override public void onActivityResumed(android.app.Activity a) { }
            @Override public void onActivityPaused(android.app.Activity a) { }
            @Override public void onActivityStopped(android.app.Activity a) { }
            @Override public void onActivitySaveInstanceState(android.app.Activity a, android.os.Bundle b) { }
            @Override public void onActivityDestroyed(android.app.Activity a) { }
        });
    }
}
