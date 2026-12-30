package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/**
 * Personal learning coach. It is rules based (no online AI): it reads the student's results and
 * Mistake Notebook, finds the strongest / weakest subject and writes a short revision plan.
 */
public class AiCoachActivity extends BaseNavActivity {
    private final List<DocumentSnapshot> unmastered = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_coach);
        setTitle("AI Coach");
        findViewById(R.id.btnOpenNotebook).setOnClickListener(v ->
                startActivity(new Intent(this, MistakeNotebookActivity.class)));

        findViewById(R.id.btnRevision).setOnClickListener(v -> startRevision());

        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { Nav.toLogin(this); return; }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("results").whereEqualTo("uid", u.getUid()).get().addOnSuccessListener(snap -> {
            List<ResultItem> items = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) items.add(ResultItem.from(d));
            Collections.sort(items, (x, y) -> Long.compare(y.time, x.time));
            db.collection("mistakes").whereEqualTo("uid", u.getUid()).get().addOnSuccessListener(ms -> {
                int pending = 0;
                for (DocumentSnapshot m : ms.getDocuments()) {
                    if (!Boolean.TRUE.equals(m.getBoolean("mastered"))) { pending++; unmastered.add(m); }
                }
                show(items, pending);
            }).addOnFailureListener(e -> show(items, 0));
        }).addOnFailureListener(e -> Toast.makeText(this, "Could not load: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    /** Revision quiz made from the unmastered questions of the Mistake Notebook. */
    private void startRevision() {
        List<Question> set = new ArrayList<>();
        for (DocumentSnapshot m : unmastered) {
            String text = m.getString("question"), cat = m.getString("category");
            if (text == null || cat == null) continue;
            for (Question q : QuestionBank.getAll(cat)) {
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
    }

    private void show(List<ResultItem> items, int pending) {
        TextView goal = findViewById(R.id.tvGoal);
        TextView roadmap = findViewById(R.id.tvRoadmap);
        if (items.isEmpty()) {
            goal.setText("Take your first quiz so the coach can analyse your performance.");
            ((TextView) findViewById(R.id.tvStrong)).setText("-");
            ((TextView) findViewById(R.id.tvWeak)).setText("-");
            roadmap.setText("📋 Rules-Based Learning Coach:\n\nNo quizzes taken yet.");
            return;
        }

        // average accuracy per subject
        Map<String, int[]> per = new LinkedHashMap<>(); // id -> {sumPercent, count}
        for (ResultItem r : items) {
            int[] a = per.get(r.category);
            if (a == null) { a = new int[2]; per.put(r.category, a); }
            a[0] += r.percent();
            a[1]++;
        }
        String best = null, worst = null;
        float bestAvg = -1, worstAvg = 101;
        for (Map.Entry<String, int[]> e : per.entrySet()) {
            float avg = e.getValue()[0] / (float) e.getValue()[1];
            if (avg > bestAvg) { bestAvg = avg; best = e.getKey(); }
            if (avg < worstAvg) { worstAvg = avg; worst = e.getKey(); }
        }
        String bestName = QuestionBank.nameOf(best), worstName = QuestionBank.nameOf(worst);

        goal.setText("Complete 1 targeted quiz or Mistake Notebook revision on " + worstName + " to raise mastery above 80%.");
        ((TextView) findViewById(R.id.tvStrong)).setText(bestName);
        ((TextView) findViewById(R.id.tvStrongAcc)).setText(String.format(Locale.US, "%.1f%% Accuracy", bestAvg));
        ((TextView) findViewById(R.id.tvWeak)).setText(worstName);
        ((TextView) findViewById(R.id.tvWeakAcc)).setText(String.format(Locale.US, "%.1f%% Accuracy", worstAvg));

        String progress;
        if (items.size() >= 2) {
            int diff = items.get(0).percent() - items.get(1).percent();
            progress = String.format(Locale.US, "%s%d%% compared to your previous attempt (%d%% vs %d%%).",
                    diff >= 0 ? "+" : "", diff, items.get(0).percent(), items.get(1).percent());
        } else {
            progress = "Take one more quiz to see your progress.";
        }
        int streak = streak(items);

        StringBuilder sb = new StringBuilder("📋 Rules-Based Learning Coach (works offline, no online AI):\n\n");
        sb.append("1. Priority Revision: Focus on ").append(worstName)
                .append(String.format(Locale.US, " (currently %.1f%%). Review missed questions in your Mistake Notebook.\n\n", worstAvg));
        sb.append("2. Recommended Next Step: Practice a targeted quiz covering ").append(worstName)
                .append(" until accuracy exceeds 80%.\n\n");
        sb.append("3. Strength Maintenance: Keep ").append(bestName).append(" sharp with regular practice.\n\n");
        sb.append("4. Recent Progress: ").append(progress).append("\n");
        sb.append("5. Mistakes waiting for revision: ").append(pending).append("\n");
        sb.append("6. Daily Goal: Complete 1 assessment today (Active streak: ").append(streak).append(" day(s)).");
        roadmap.setText(sb.toString());
    }

    /** Number of consecutive days (ending today or yesterday) with at least one quiz. */
    private int streak(List<ResultItem> items) {
        long off = TimeZone.getDefault().getRawOffset();
        long day = 86400000L;
        Set<Long> days = new HashSet<>();
        for (ResultItem r : items) days.add((r.time + off) / day);
        long today = (System.currentTimeMillis() + off) / day;
        long d = days.contains(today) ? today : today - 1;
        int n = 0;
        while (days.contains(d)) { n++; d--; }
        return n;
    }
}
