package com.myquiz.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Shared bits of the three study screens (Doubt Solver, Audio Learning, Offline Study). */
public class StudyUi {
    public static boolean online(Context c) {
        try {
            ConnectivityManager cm = (ConnectivityManager) c.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return false;
            Network n = cm.getActiveNetwork();
            if (n == null) return false;
            NetworkCapabilities nc = cm.getNetworkCapabilities(n);
            return nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
        } catch (Exception e) {
            return false;
        }
    }

    /** "Online" / "Offline" label. */
    public static TextView netChip(Context c) {
        boolean on = online(c);
        return Ui.chip(c, on ? "\uD83D\uDFE2  Online" : "\uD83D\uDCF4  Offline - saved content still works",
                on ? 0x2210B981 : 0x22E8B84D, on ? 0xFF34D399 : 0xFFF6DC8E);
    }

    public static LinearLayout.LayoutParams wrap(Context c, int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = Ui.dp(c, topDp);
        return p;
    }

    public static String letter(int i) { return String.valueOf((char) ('A' + i)); }

    static String initials(String name) {
        StringBuilder sb = new StringBuilder();
        for (String w : name.split(" ")) {
            if (!w.isEmpty() && Character.isLetter(w.charAt(0))) sb.append(Character.toUpperCase(w.charAt(0)));
            if (sb.length() == 2) break;
        }
        if (sb.length() < 2 && name.length() >= 2) return name.substring(0, 2).toUpperCase();
        return sb.toString();
    }

    /** A tappable subject card with a coloured badge (same look as the Home screen). */
    public static LinearLayout subjectRow(Context c, QuestionBank.Category cat, String sub, Runnable onClick) {
        LinearLayout card = Ui.card(c);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = new TextView(c);
        badge.setText(Ui.subjectIcon(cat.id, cat.name));
        badge.setTextColor(Color.BLACK);
        badge.setTextSize(22);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(Ui.subjectColor(cat.id));
        badge.setBackground(g);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(Ui.dp(c, 46), Ui.dp(c, 46));
        bp.setMarginEnd(Ui.dp(c, 14));
        card.addView(badge, bp);
        LinearLayout col = new LinearLayout(c);
        col.setOrientation(LinearLayout.VERTICAL);
        col.addView(Ui.text(c, cat.name, 16, true, R.color.text_primary));
        col.addView(Ui.text(c, sub, 12, false, R.color.text_secondary));
        card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        card.addView(Ui.text(c, "\u203A", 22, true, R.color.text_secondary));
        card.setOnClickListener(v -> onClick.run());
        return card;
    }

    /** What the voice reads for one question. */
    public static String script(Question q, boolean withOptions) {
        StringBuilder sb = new StringBuilder("Question. ").append(q.text).append(". ");
        if (withOptions) {
            for (int i = 0; i < q.options.length; i++) {
                sb.append("Option ").append(letter(i)).append(". ").append(q.options[i]).append(". ");
            }
        }
        sb.append("The answer is. ").append(q.options[q.correct]).append(". ");
        if (q.explanation != null && !q.explanation.isEmpty()) sb.append("Explanation. ").append(q.explanation);
        return sb.toString();
    }
}
