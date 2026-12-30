package com.myquiz.app;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Base for the inner pages (AI Coach, Mistake Notebook, My Results, Teacher Dashboard, Leaderboard, Weak Topics):
 * adds a bottom bar with "Back" and "Home" and a back arrow in the top bar.
 */
public abstract class BaseNavActivity extends AppCompatActivity {

    @Override
    public void setContentView(int layoutResID) {
        FrameLayout c = installBar();
        getLayoutInflater().inflate(layoutResID, c, true);
    }

    @Override
    public void setContentView(View view) {
        FrameLayout c = installBar();
        c.addView(view, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private FrameLayout installBar() {
        super.setContentView(R.layout.base_nav);
        findViewById(R.id.navBack).setOnClickListener(v -> onBackPressed());
        findViewById(R.id.navHome).setOnClickListener(v -> {
            Nav.toHome(this);
        });
        View bar = (View) findViewById(R.id.navBack).getParent();
        float dd = getResources().getDisplayMetrics().density;
        bar.setTranslationY(70 * dd);
        bar.animate().translationY(0f).setStartDelay(150).setDuration(350)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
        StudentTabs.install(this, (ViewGroup) findViewById(R.id.tabSlot), bar);
        Anim.pressEffect(findViewById(R.id.navBack));
        Anim.pressEffect(findViewById(R.id.navHome));
        ActionBar ab = getSupportActionBar();
        if (ab != null) ab.setDisplayHomeAsUpEnabled(true);
        return findViewById(R.id.baseContent);
    }

    /** Session ended (signed out / expired): go to Login instead of showing an empty page. */
    @Override
    protected void onStart() {
        super.onStart();
        if (!Nav.signedIn()) Nav.toLogin(this);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
