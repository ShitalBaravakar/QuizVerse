package com.myquiz.app;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

/** Top 20 students by total points (1 point per correct answer), shown as a standard table.
 *  Data comes from the "leaderboard" collection. */
public class LeaderboardActivity extends BaseNavActivity {
    private float d;

    private int dp(int v) { return (int) (v * d + 0.5f); }

    private int color(int res) { return ContextCompat.getColor(this, res); }

    private TextView cell(String text, float weight, int gravity, boolean bold, int textColor) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(textColor);
        t.setGravity(gravity);
        t.setSingleLine(true);
        t.setEllipsize(TextUtils.TruncateAt.END);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        t.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight));
        return t;
    }

    /** One table row: Rank | Student | Quizzes | Avg | Points */
    private LinearLayout row(String rank, String name, String quizzes, String avg, String pts,
                             boolean header, boolean me) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(12), dp(12), dp(12), dp(12));
        int c = color(header ? R.color.primary_dark : R.color.text_primary);
        boolean bold = header || me;
        r.addView(cell(rank, 0.8f, Gravity.CENTER, bold, c));
        r.addView(cell(name, 2.2f, Gravity.START | Gravity.CENTER_VERTICAL, bold, c));
        r.addView(cell(quizzes, 1.2f, Gravity.CENTER, bold, c));
        r.addView(cell(avg, 1.0f, Gravity.CENTER, bold, c));
        r.addView(cell(pts, 1.2f, Gravity.END | Gravity.CENTER_VERTICAL, true,
                color(header ? R.color.primary_dark : R.color.primary)));
        if (header || me) r.setBackgroundColor(color(R.color.tint_bg));
        return r;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(color(R.color.border));
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        return v;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Leaderboard");
        d = getResources().getDisplayMetrics().density;

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        setContentView(root);
        AnimatedBackground.attach(this);

        TextView head = new TextView(this);
        head.setText("Leaderboard");
        android.graphics.drawable.Drawable cup = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_trophy);
        if (cup != null) { cup.setBounds(0, 0, dp(36), dp(36)); head.setCompoundDrawables(cup, null, null, null); head.setCompoundDrawablePadding(dp(8)); }
        head.setTextSize(22);
        head.setTypeface(null, Typeface.BOLD);
        head.setTextColor(color(R.color.text_primary));
        root.addView(head);

        TextView sub = new TextView(this);
        sub.setText("Top 20 students  \u2022  1 point for every correct answer");
        sub.setTextSize(13);
        sub.setTextColor(color(R.color.text_secondary));
        sub.setPadding(0, dp(2), 0, dp(12));
        root.addView(sub);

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
        card.addView(row("Rank", "Student", "Quizzes", "Avg", "Points", true, false));
        card.addView(divider());

        ScrollView scroll = new ScrollView(this);
        scroll.addView(card, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setVisibility(View.GONE);
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView empty = new TextView(this);
        empty.setText("\uD83C\uDFC6\n\nNo scores yet\nFinish a quiz to appear here.");
        empty.setTextSize(15);
        empty.setGravity(Gravity.CENTER);
        empty.setTextColor(color(R.color.text_secondary));
        empty.setVisibility(View.GONE);
        root.addView(empty, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
        String myUid = me == null ? "" : me.getUid();
        String[] medals = {"\uD83E\uDD47", "\uD83E\uDD48", "\uD83E\uDD49"};

        FirebaseFirestore.getInstance().collection("leaderboard")
                .orderBy("points", Query.Direction.DESCENDING).limit(20).get()
                .addOnSuccessListener(snap -> {
                    int rank = 0;
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        String name = doc.getString("name");
                        if (name == null || name.isEmpty()) name = "Student";
                        Long pts = doc.getLong("points"), att = doc.getLong("attempts"), ps = doc.getLong("percentSum");
                        long a = att == null ? 0 : att;
                        int avg = a == 0 || ps == null ? 0 : Math.round(ps / (float) a);
                        boolean mine = doc.getId().equals(myUid);
                        card.addView(row(rank < 3 ? medals[rank] : String.valueOf(rank + 1),
                                mine ? name + " (You)" : name,
                                String.valueOf(a), avg + "%",
                                String.valueOf(pts == null ? 0 : pts), false, mine));
                        card.addView(divider());
                        rank++;
                    }
                    boolean none = rank == 0;
                    scroll.setVisibility(none ? View.GONE : View.VISIBLE);
                    empty.setVisibility(none ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Could not load leaderboard: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
