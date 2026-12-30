package com.myquiz.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.firebase.firestore.DocumentSnapshot;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * "Class exam": the teacher gets a 4-digit code and shows it on the board. Only students who type it can start the exam,
 * so students who are not in the class (at home) cannot take it. Only a hash of the code is stored in the exam,
 * so students cannot read the code from the database.
 */
public class ClassCode {
    public static final int LENGTH = 4;

    public static String newCode() {
        return String.format(java.util.Locale.US, "%0" + LENGTH + "d", new SecureRandom().nextInt((int) Math.pow(10, LENGTH)));
    }

    public static String hash(String code) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(("qv-class:" + code.trim()).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }

    public static boolean isClassExam(DocumentSnapshot d) {
        return Boolean.TRUE.equals(d.getBoolean("classOnly"));
    }

    public static boolean matches(DocumentSnapshot d, String typed) {
        String want = d.getString("classCodeHash");
        return want != null && !want.isEmpty() && typed != null && want.equals(hash(typed));
    }

    /** Big code on the teacher's screen (to write on the board). The code itself is never stored, so show it now. */
    public static void showToTeacher(Activity a, String examTitle, String code) {
        LinearLayout box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView big = new TextView(a);
        big.setText(spaced(code));
        big.setTextSize(48);
        big.setTypeface(null, android.graphics.Typeface.BOLD);
        big.setGravity(Gravity.CENTER);
        big.setTextColor(androidx.core.content.ContextCompat.getColor(a, R.color.primary));
        big.setBackgroundResource(R.drawable.bg_hero_tint);
        big.setPadding(0, Ui.dp(a, 14), 0, Ui.dp(a, 14));
        box.addView(big, new LinearLayout.LayoutParams(android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT));
        Dlg.form(a, "\uD83C\uDFEB  Class code",
                "Write this code on the board. Students must type it to start \"" + examTitle
                        + "\", so only students in the class can take the exam.\n\nThe code is not saved anywhere you can look it up later. "
                        + "If you lose it, choose \"New class code\" from the exam's menu.",
                box, new String[]{"Done", "Copy code"}, new int[]{Dlg.FILLED, Dlg.SOFT}, false, w -> {
                    if (w == 1) {
                        ClipboardManager cm = (ClipboardManager) a.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("class code", code));
                        Toast.makeText(a, "Code copied", Toast.LENGTH_SHORT).show();
                        return false;   // stay open
                    }
                    return true;
                }, null);
        Anim.bounce(big);
    }

    private static String spaced(String code) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < code.length(); i++) { if (i > 0) sb.append(' '); sb.append(code.charAt(i)); }
        return sb.toString();
    }
}
