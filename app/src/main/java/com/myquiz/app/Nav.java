package com.myquiz.app;

import android.app.Activity;
import android.content.Intent;

/** One place for the app's navigation: Login <-> Home (subject list) <-> inner pages. */
public class Nav {
    /** Home = "Choose a subject" screen. Everything above it in the stack is closed. */
    public static void toHome(Activity a) {
        Intent i = new Intent(a, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        a.startActivity(i);
        a.finish();
    }

    /** Login screen. All other screens are closed, so Back cannot return to a signed-out page. */
    public static void toLogin(Activity a) {
        Intent i = new Intent(a, AuthActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(i);
        a.overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        a.finish();
    }

    public static boolean signedIn() {
        return com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null;
    }
}
