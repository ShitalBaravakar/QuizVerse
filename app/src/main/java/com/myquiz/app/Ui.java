package com.myquiz.app;

import android.content.Context;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;

/** Tiny helpers to build screens in code (same look as the rest of the app). */
public class Ui {
    public static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static TextView text(Context c, String s, int sp, boolean bold, int colorRes) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(ContextCompat.getColor(c, colorRes));
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    public static MaterialButton button(Context c, String label, boolean outlined) {
        MaterialButton b = outlined
                ? new MaterialButton(c, null, com.google.android.material.R.attr.materialButtonOutlinedStyle)
                : new MaterialButton(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setCornerRadius(dp(c, 12));
        Anim.pressEffect(b);
        return b;
    }

    /** Red button (delete etc.). outlined = red text with a red border instead of a red fill. */
    public static MaterialButton dangerButton(Context c, String label, boolean outlined) {
        MaterialButton b = button(c, label, outlined);
        if (outlined) {
            b.setTextColor(Dlg.RED);
            b.setStrokeColor(android.content.res.ColorStateList.valueOf(Dlg.RED));
        } else {
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Dlg.RED));
            b.setTextColor(0xFFFFFFFF);
        }
        return b;
    }

    /** match_parent x wrap_content with a top margin in dp. */
    public static LinearLayout.LayoutParams lp(Context c, int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(c, topDp);
        return p;
    }

    /** White rounded card. */
    public static LinearLayout card(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundResource(R.drawable.bg_card);
        int p = dp(c, 14);
        l.setPadding(p, p, p, p);
        Anim.enterOnAttach(l);
        Anim.pressEffect(l);
        return l;
    }

    /** Small rounded label ("LIVE", "PASS", "Joined 5"). */
    public static TextView chip(Context c, String s, int bg, int fg) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(12);
        t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(fg);
        t.setPadding(dp(c, 10), dp(c, 4), dp(c, 10), dp(c, 4));
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(bg);
        g.setCornerRadius(dp(c, 20));
        t.setBackground(g);
        return t;
    }

    /** The orange summary card with big numbers (same look as My Results / Teacher Dashboard). stats = {value, label} pairs. */
    public static LinearLayout hero(Context c, String[][] stats) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setBackgroundResource(R.drawable.bg_hero);
        row.setElevation(dp(c, 4));
        row.setPadding(0, dp(c, 18), 0, dp(c, 18));
        for (String[] st : stats) {
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(android.view.Gravity.CENTER);
            TextView v = new TextView(c);
            v.setText(st[0]);
            v.setTextSize(28);
            v.setTypeface(null, Typeface.BOLD);
            v.setTextColor(0xFFFFFFFF);
            TextView l = new TextView(c);
            l.setText(st[1]);
            l.setTextSize(13);
            l.setTextColor(0xFFD4D4D4);
            col.addView(v);
            col.addView(l);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            // numbers count up (only plain numbers)
            if (st[0].matches("\\d+")) Anim.countUp(v, Integer.parseInt(st[0]), "");
        }
        Anim.enterOnAttach(row);
        return row;
    }

    // ===== colours for subjects / scores (same subject always gets the same colour) =====
    private static final int[] PALETTE = {0xFFC084FC, 0xFF2DD4BF, 0xFFFB923C, 0xFFD9A441, 0xFF4ADE80, 0xFFF472B6, 0xFFE8B84D};

    /** Emoji icon of a subject (by id, then by words in its name). Teacher-made subjects get one from their name too. */
    public static String subjectIcon(String id, String name) {
        String k = ((id == null ? "" : id) + " " + (name == null ? "" : name)).toLowerCase(java.util.Locale.ROOT);
        if (k.contains("apt") || k.contains("reason") || k.contains("logic")) return "\uD83E\uDDE9";   // puzzle
        if (k.contains("osy") || k.contains("operating") || k.contains("linux")) return "\uD83D\uDCBB";   // laptop
        if (k.contains("ste") || k.contains("software") || k.contains("testing")) return "\uD83D\uDEE0";   // tools
        if (k.contains("mgmt") || k.contains("manage")) return "\uD83D\uDCBC";   // briefcase
        if (k.contains("acn") || k.contains("network")) return "\uD83C\uDF10";   // globe
        if (k.contains("oop") || k.contains("object")) return "\uD83E\uDDF1";   // bricks
        if (k.contains("_ds") || k.contains("data struct") || k.contains("algorithm")) return "\uD83C\uDF33";   // tree
        if (k.contains("java")) return "\u2615";   // coffee
        if (k.contains("python") || k.contains("_py")) return "\uD83D\uDC0D";   // snake
        if (k.contains("dbms") || k.contains("database") || k.contains("sql")) return "\uD83D\uDDC4";   // cabinet
        if (k.contains("math")) return "\u2795";
        if (k.contains("physic")) return "\u269B";
        if (k.contains("chem")) return "\uD83E\uDDEA";
        if (k.contains("bio")) return "\uD83E\uDDEC";
        if (k.contains("english") || k.contains("grammar")) return "\uD83D\uDCD6";
        if (k.contains("history")) return "\uD83C\uDFDB";
        if (k.contains("geo")) return "\uD83D\uDDFA";
        if (k.contains("science")) return "\uD83D\uDD2C";
        if (k.contains("web") || k.contains("html") || k.contains("css")) return "\uD83C\uDF0D";
        if (k.contains("c++") || k.contains("code") || k.contains("program")) return "\uD83D\uDCBB";
        return "\uD83D\uDCDA";   // books
    }

    public static int subjectColor(String key) {
        int h = key == null ? 0 : key.hashCode();
        return PALETTE[(h & 0x7fffffff) % PALETTE.length];
    }

    /** green = good, gold = ok, red = needs work. */
    public static int scoreColor(int percent) {
        return percent >= 75 ? 0xFF10B981 : percent >= 50 ? 0xFFE8B84D : 0xFFEF4444;
    }

    /** One "Subject-wise Performance" card: coloured name + average %, a filling bar, attempts and best score. */
    public static LinearLayout subjectCard(Context c, String key, String name, int avg, int attempts, int best) {
        int col = subjectColor(key);
        LinearLayout card = card(c);
        LinearLayout top = new LinearLayout(c);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView n = text(c, name, 16, true, R.color.text_primary);
        n.setTextColor(col);
        n.setSingleLine(true);
        n.setEllipsize(android.text.TextUtils.TruncateAt.END);
        top.addView(n, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView pct = text(c, avg + "%", 16, true, R.color.text_primary);
        pct.setTextColor(col);
        top.addView(pct);
        card.addView(top);
        MiniBar bar = new MiniBar(c);
        bar.setProgress(avg, col);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 8));
        bp.topMargin = dp(c, 10);
        card.addView(bar, bp);
        card.addView(text(c, attempts + (attempts == 1 ? " attempt" : " attempts") + "  \u2022  Best " + best + "%",
                12, false, R.color.text_secondary), lp(c, 8));
        return card;
    }
}
