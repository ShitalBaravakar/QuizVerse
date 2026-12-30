package com.myquiz.app;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

/** Mistake Notebook: every wrong answer is saved here until the student marks it as mastered. */
public class MistakeNotebookActivity extends BaseNavActivity {
    private final List<DocumentSnapshot> all = new ArrayList<>();
    private final List<String> topics = new ArrayList<>();
    private String filter = null; // null = All Topics
    private LinearLayout list;
    private TextView counts;
    private float d;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_mistakes);
        setTitle("Mistake Notebook");
        d = getResources().getDisplayMetrics().density;
        list = findViewById(R.id.llMistakes);
        counts = findViewById(R.id.tvCounts);
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { Nav.toLogin(this); return; }

        findViewById(R.id.btnRevision).setOnClickListener(v -> startRevision());
        FirebaseFirestore.getInstance().collection("mistakes").whereEqualTo("uid", u.getUid()).get()
                .addOnSuccessListener(snap -> {
                    all.addAll(snap.getDocuments());
                    setupSpinner();
                    render();
                })
                .addOnFailureListener(e -> {
                    counts.setText("Could not load");
                    Toast.makeText(this, "Could not load: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setupSpinner() {
        topics.clear();
        topics.add("All Topics");
        for (DocumentSnapshot m : all) {
            String t = str(m.getString("category"));
            String n = QuestionBank.nameOf(t);
            if (!topics.contains(n)) topics.add(n);
        }
        Spinner sp = findViewById(R.id.spTopic);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, topics));
        sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                filter = pos == 0 ? null : topics.get(pos);
                render();
            }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });
    }

    private void render() {
        int un = 0, ma = 0;
        for (DocumentSnapshot m : all) { if (Boolean.TRUE.equals(m.getBoolean("mastered"))) ma++; else un++; }
        counts.setText(un + " Unmastered • " + ma + " Mastered");
        list.removeAllViews();
        int shown = 0;
        for (DocumentSnapshot m : all) {
            String catName = QuestionBank.nameOf(str(m.getString("category")));
            if (filter != null && !filter.equals(catName)) continue;
            list.addView(card(m, catName));
            shown++;
        }
        Spinner sp = findViewById(R.id.spTopic);
        sp.setVisibility(all.isEmpty() ? View.GONE : View.VISIBLE);
        if (all.isEmpty()) {
            // nothing saved yet: friendly empty page instead of a blank screen
            LinearLayout empty = new LinearLayout(this);
            empty.setOrientation(LinearLayout.VERTICAL);
            empty.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            empty.setPadding((int) (16 * d), (int) (36 * d), (int) (16 * d), 0);
            int sec = androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary);
            int pri = androidx.core.content.ContextCompat.getColor(this, R.color.text_primary);
            TextView icon = text("\uD83D\uDCD3", 56, pri, false);
            icon.setGravity(android.view.Gravity.CENTER);
            empty.addView(icon);
            TextView t = text("No mistakes yet", 22, pri, true);
            t.setPadding(0, (int) (12 * d), 0, (int) (6 * d));
            empty.addView(t);
            TextView sub = text("Questions you answer wrong in a quiz are saved here, so you can revise them later.", 15, sec, false);
            sub.setGravity(android.view.Gravity.CENTER);
            empty.addView(sub);
            list.addView(empty);
        } else if (shown == 0) {
            TextView empty = text("No mistakes in this topic. Great job! \uD83C\uDF89", 16,
                    androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary), false);
            empty.setPadding((int) (8 * d), (int) (24 * d), 0, 0);
            list.addView(empty);
        }
    }

    private View card(DocumentSnapshot m, String catName) {
        boolean mastered = Boolean.TRUE.equals(m.getBoolean("mastered"));
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(R.drawable.bg_card_tint);
        int p = (int) (16 * d);
        c.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (12 * d);
        c.setLayoutParams(lp);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        TextView chip = text(catName, 13, 0xFFE8B84D, true);
        chip.setBackgroundResource(R.drawable.bg_chip_topic);
        chip.setPadding((int) (12 * d), (int) (4 * d), (int) (12 * d), (int) (4 * d));
        head.addView(chip, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(text(mastered ? "Mastered ✓" : str(m.getString("topic")), 13, mastered ? 0xFF10B981 : androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary), false));
        c.addView(head);

        TextView q = text(str(m.getString("question")), 17, androidx.core.content.ContextCompat.getColor(this, R.color.text_primary), true);
        q.setPadding(0, (int) (10 * d), 0, (int) (6 * d));
        c.addView(q);
        c.addView(text("❌ Your Answer: " + str(m.getString("yourAnswer")), 15, 0xFFEF4444, false));
        c.addView(text("✓ Correct Answer: " + str(m.getString("correctAnswer")), 15, 0xFF10B981, false));
        TextView ex = text("💡 " + str(m.getString("explanation")), 14, androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary), false);
        android.graphics.drawable.GradientDrawable exBg = new android.graphics.drawable.GradientDrawable();   // wrong answers: red explanation box
        exBg.setColor(0xFF3A1620);
        exBg.setCornerRadius(16 * d);
        exBg.setStroke((int) (2 * d), 0xFFEF4444);
        ex.setBackground(exBg);
        ex.setPadding(p, (int) (10 * d), p, (int) (10 * d));
        LinearLayout.LayoutParams ep = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ep.topMargin = (int) (10 * d);
        c.addView(ex, ep);

        if (!mastered) {
            Button done = Ui.button(this, "Mark Concept as Mastered ✓", true);
            done.setTextColor(0xFFE8B84D);
            done.setOnClickListener(v -> m.getReference().update("mastered", true).addOnSuccessListener(x -> {
                m.getReference().get().addOnSuccessListener(fresh -> {
                    int i = all.indexOf(m);
                    if (i >= 0) all.set(i, fresh);
                    render();
                });
            }));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bp.gravity = android.view.Gravity.END;
            c.addView(done, bp);
        }
        return c;
    }

    /** Builds a quiz from the unmastered mistakes (looking the original questions up in the question bank). */
    private void startRevision() {
        List<Question> set = new ArrayList<>();
        for (DocumentSnapshot m : all) {
            if (Boolean.TRUE.equals(m.getBoolean("mastered"))) continue;
            String text = str(m.getString("question"));
            for (Question q : QuestionBank.getAll(str(m.getString("category")))) {
                if (q.text.equals(text)) { set.add(q); break; }
            }
        }
        if (set.isEmpty()) {
            Toast.makeText(this, "No unmastered mistakes to revise", Toast.LENGTH_SHORT).show();
            return;
        }
        QuestionBank.revisionSet = set;
        Intent i = new Intent(this, QuizActivity.class);
        i.putExtra("category", QuestionBank.REVISION);
        startActivity(i);
        finish();
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private static String str(String s) { return s == null ? "" : s; }
}
