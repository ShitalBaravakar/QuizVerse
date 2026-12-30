package com.myquiz.app;

import android.animation.ObjectAnimator;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Teacher screen: the topics where students make the most mistakes (from the Mistake Notebook data), as a standard table. */
public class WeakTopicsActivity extends BaseNavActivity {
    private float d;

    private int dp(int v) { return (int) (v * d + 0.5f); }

    private int color(int res) { return ContextCompat.getColor(this, res); }

    private TextView cell(String text, float weight, int gravity, boolean bold, int textColor) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(textColor);
        t.setGravity(gravity);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight));
        return t;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(color(R.color.border));
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        return v;
    }

    /** Header row: Rank | Topic | Mistakes */
    private LinearLayout headerRow() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(12), dp(12), dp(12), dp(12));
        r.setBackgroundColor(color(R.color.tint_bg));
        int c = color(R.color.primary_dark);
        r.addView(cell("Rank", 0.8f, Gravity.CENTER, true, c));
        r.addView(cell("Topic", 3.0f, Gravity.START, true, c));
        r.addView(cell("Mistakes", 1.2f, Gravity.END, true, c));
        return r;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Weak topics");
        d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        setContentView(root);
        root.setBackgroundResource(R.drawable.bg_gradient);

        TextView head = new TextView(this);
        head.setText("Weak topics");
        head.setTextSize(22);
        head.setTypeface(null, Typeface.BOLD);
        head.setTextColor(color(R.color.text_primary));
        root.addView(head);

        TextView status = new TextView(this);
        status.setText("Loading\u2026");
        status.setTextSize(13);
        status.setTextColor(color(R.color.text_secondary));
        status.setPadding(0, dp(2), 0, dp(12));
        root.addView(status);

        // Table card (header + rows), rounded with a thin border
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color(R.color.card_bg));
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), color(R.color.border));
        card.setBackground(bg);
        card.setClipToOutline(true);
        card.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        card.addView(headerRow());
        card.addView(divider());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(card, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setVisibility(View.GONE);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView empty = new TextView(this);
        empty.setText("\uD83C\uDF89\n\nNo open mistakes yet\nGreat job!");
        empty.setTextSize(15);
        empty.setGravity(Gravity.CENTER);
        empty.setTextColor(color(R.color.text_secondary));
        empty.setVisibility(View.GONE);
        root.addView(empty, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FirebaseFirestore.getInstance().collection("mistakes").get().addOnSuccessListener(snap -> {
            Map<String, Integer> count = new HashMap<>();
            for (DocumentSnapshot doc : snap.getDocuments()) {
                if (Boolean.TRUE.equals(doc.getBoolean("mastered"))) continue;
                String t = doc.getString("topic");
                if (t == null || t.trim().isEmpty()) continue;
                Integer c = count.get(t);
                count.put(t, c == null ? 1 : c + 1);
            }
            List<Map.Entry<String, Integer>> sorted = new ArrayList<>(count.entrySet());
            java.util.Collections.sort(sorted, (x, y) -> y.getValue() - x.getValue());
            if (sorted.isEmpty()) {
                status.setText("Topics where students make the most mistakes");
                empty.setVisibility(View.VISIBLE);
                return;
            }
            int shown = Math.min(10, sorted.size());
            status.setText("Open (not yet mastered) mistakes  \u2022  top " + shown);
            scroll.setVisibility(View.VISIBLE);
            int max = sorted.get(0).getValue();
            int[] colors = {0xFFEF4444, 0xFFD9A441, 0xFFE8B84D};
            for (int i = 0; i < shown; i++) {
                Map.Entry<String, Integer> e = sorted.get(i);

                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(12), dp(12), dp(12), dp(12));
                row.addView(cell(String.valueOf(i + 1), 0.8f, Gravity.CENTER, i < 3, color(R.color.text_primary)));

                // topic name with a thin bar under it
                LinearLayout mid = new LinearLayout(this);
                mid.setOrientation(LinearLayout.VERTICAL);
                mid.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 3.0f));
                TextView name = new TextView(this);
                name.setText(e.getKey());
                name.setTextSize(14);
                name.setTextColor(color(R.color.text_primary));
                name.setMaxLines(2);
                name.setEllipsize(TextUtils.TruncateAt.END);
                mid.addView(name);
                ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                bar.setMax(max * 100);
                bar.setProgress(0);
                bar.setProgressTintList(ColorStateList.valueOf(i < 3 ? colors[i] : colors[2]));
                bar.setProgressBackgroundTintList(ColorStateList.valueOf(color(R.color.track)));
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
                bp.topMargin = dp(6);
                mid.addView(bar, bp);
                row.addView(mid);
                ObjectAnimator.ofInt(bar, "progress", 0, e.getValue() * 100).setDuration(700).start();

                row.addView(cell(String.valueOf(e.getValue()), 1.2f, Gravity.END | Gravity.CENTER_VERTICAL, true,
                        color(R.color.primary)));
                card.addView(row);
                card.addView(divider());
            }
        }).addOnFailureListener(ex -> {
            status.setText("");
            Toast.makeText(this, "Could not load: " + ex.getMessage(), Toast.LENGTH_LONG).show();
        });
    }
}
