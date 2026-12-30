package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_splash);
        // logo pops in and then breathes; the loader fades in under it
        final android.view.View logo = findViewById(R.id.ivWordmark);
        Anim.popIn(logo, 100);
        logo.postDelayed(() -> logo.animate().scaleX(1.04f).scaleY(1.04f).setDuration(700).withEndAction(
                () -> logo.animate().scaleX(1f).scaleY(1f).setDuration(700).start()).start(), 700);
        Anim.fadeIn(findViewById(R.id.pbSplash), 600);
        // opened from the "Join exam" link in the e-mail (quizverse://exam/<id>): open that exam after login
        android.net.Uri link = getIntent().getData();
        if (link != null && "quizverse".equals(link.getScheme()) && !link.getPathSegments().isEmpty()) {
            getSharedPreferences("qv", MODE_PRIVATE).edit().putString("pendingExam", link.getPathSegments().get(0)).apply();
        }
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Every time the app is opened, ask for login again (the saved session is signed out).
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(this, AuthActivity.class));
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 1800);
    }
}
