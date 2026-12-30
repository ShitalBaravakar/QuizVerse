package com.myquiz.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * One place that turns a Firebase error into something the teacher can act on.
 * PERMISSION_DENIED almost always means: the new firestore.rules were not published in Firebase Console.
 * The dialog explains the 5 steps and has a "Copy rules" button (rules text is in res/raw/firestore_rules.txt).
 */
public class FirebaseErr {

    public static boolean isPermission(String msg) {
        return msg != null && (msg.contains("PERMISSION_DENIED") || msg.toLowerCase().contains("insufficient permissions"));
    }

    /** what = short text like "Could not add subject". Shows the rules help for permission errors, a Toast otherwise. */
    public static void show(Activity a, String what, String msg) {
        if (a == null || a.isFinishing()) return;
        if (isPermission(msg)) { rulesDialog(a, what); return; }
        Toast.makeText(a, what + (msg == null ? "" : ": " + msg), Toast.LENGTH_LONG).show();
    }

    public static void rulesDialog(Activity a, String what) {
        new AlertDialog.Builder(a)
                .setTitle("\u26A0  Firebase rules need an update")
                .setMessage(what + " - Firebase said PERMISSION_DENIED.\n\n"
                        + "This happens when the latest security rules are not published yet. Fix (one time, 1 minute):\n\n"
                        + "1.  Tap \"Copy rules\" below\n"
                        + "2.  Firebase Console > Firestore Database > Rules tab\n"
                        + "3.  Select everything there, paste, press Publish\n"
                        + "4.  Come back here and try again\n\n"
                        + "Also make sure this account's role is \"teacher\" in Firestore > users.")
                .setPositiveButton("Copy rules", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("firestore.rules", rulesText(a)));
                    Toast.makeText(a, "Rules copied. Paste them in Firebase Console > Firestore > Rules", Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private static String rulesText(Context c) {
        try (InputStream is = c.getResources().openRawResource(R.raw.firestore_rules)) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            return bo.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }
}
