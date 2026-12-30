package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Locale;

public class StudentDashboardActivity extends BaseNavActivity {
    private final List<ResultItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_student);
        setTitle("My Results");
        AnimatedBackground.attach(this);

        ListView list = findViewById(R.id.lvResults);
        // stats + headings scroll together with the list, so the whole page scrolls
        final View header = getLayoutInflater().inflate(R.layout.student_header, list, false);
        list.addHeaderView(header, null, false);
        // "Your Study Progress": a ring that fills up to the average score
        final RingView ring = new RingView(this);
        final LinearLayout ringCard = Ui.card(this);
        ringCard.setOrientation(LinearLayout.HORIZONTAL);
        ringCard.setGravity(android.view.Gravity.CENTER_VERTICAL);
        ringCard.addView(ring, new LinearLayout.LayoutParams(Ui.dp(this, 96), Ui.dp(this, 96)));
        LinearLayout rt = new LinearLayout(this);
        rt.setOrientation(LinearLayout.VERTICAL);
        rt.addView(Ui.text(this, "Your Study Progress", 17, true, R.color.text_primary));
        rt.addView(Ui.text(this, "Average of all your quizzes", 13, false, R.color.text_secondary), Ui.lp(this, 2));
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        rp.setMarginStart(Ui.dp(this, 16));
        ringCard.addView(rt, rp);
        ring.setLabel("Average");
        ringCard.setVisibility(View.GONE);
        ((LinearLayout) header).addView(ringCard, 1, Ui.lp(this, 12));
        // "Subject-wise Performance": one coloured bar per subject (filled in when the results arrive)
        final LinearLayout subjBox = new LinearLayout(this);
        subjBox.setOrientation(LinearLayout.VERTICAL);
        subjBox.setVisibility(View.GONE);
        ((LinearLayout) header).addView(subjBox, 2, Ui.lp(this, 18));
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { Nav.toLogin(this); return; }

        SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        FirebaseFirestore.getInstance().collection("results").whereEqualTo("uid", u.getUid()).get()
                .addOnSuccessListener(snap -> {
                    for (DocumentSnapshot d : snap.getDocuments()) items.add(ResultItem.from(d));
                    Collections.sort(items, (x, y) -> Long.compare(y.time, x.time));

                    int sum = 0, best = 0;
                    List<MyResultAdapter.Row> rows = new ArrayList<>();
                    for (ResultItem r : items) {
                        sum += r.percent();
                        best = Math.max(best, r.percent());
                        rows.add(new MyResultAdapter.Row(QuestionBank.nameOf(r.category), fmt.format(new java.util.Date(r.time)),
                                r.score + " / " + r.total, r.percent(), "\uD83D\uDCDC \u203A"));
                    }
                    boolean empty = items.isEmpty();
                    findViewById(R.id.emptyState).setVisibility(empty ? View.VISIBLE : View.GONE);
                    list.setVisibility(empty ? View.GONE : View.VISIBLE);
                    header.findViewById(R.id.heroCard).setVisibility(empty ? View.GONE : View.VISIBLE);
                    header.findViewById(R.id.tvHint).setVisibility(empty ? View.GONE : View.VISIBLE);
                    header.findViewById(R.id.tvHint2).setVisibility(empty ? View.GONE : View.VISIBLE);
                    findViewById(R.id.btnStartQuiz).setOnClickListener(v -> finish());
                    if (!empty) {
                        ((TextView) header.findViewById(R.id.tvTaken)).setText(String.valueOf(items.size()));
                        ((TextView) header.findViewById(R.id.tvAvg)).setText(Math.round(sum / (float) items.size()) + "%");
                        ((TextView) header.findViewById(R.id.tvBest)).setText(best + "%");
                        ringCard.setVisibility(View.VISIBLE);
                        ring.setPercent(Math.round(sum / (float) items.size()));
                        fillSubjects(subjBox);
                    }
                    list.setAdapter(new MyResultAdapter(this, rows));
                    list.setOnItemClickListener((p, v, pos, id) -> {
                        int idx = pos - list.getHeaderViewsCount();
                        if (idx < 0 || idx >= items.size()) return;
                        ResultItem r = items.get(idx);
                        Intent i = new Intent(this, CertificateActivity.class);
                        i.putExtra("exam", !r.examId.isEmpty());
                        i.putExtra("name", UserStore.displayName(u));
                        i.putExtra("category", r.category);
                        i.putExtra("score", r.score);
                        i.putExtra("total", r.total);
                        i.putExtra("time", r.time);
                        i.putExtra("uid", u.getUid());
                        startActivity(i);
                    });
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Could not load results: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    /** Groups the results by subject (average %, attempts, best %) and shows the 6 most practised subjects. */
    private void fillSubjects(LinearLayout box) {
        Map<String, int[]> by = new LinkedHashMap<>();   // subject -> {sum of %, attempts, best %}
        for (ResultItem r : items) {
            int[] a = by.get(r.category);
            if (a == null) { a = new int[3]; by.put(r.category, a); }
            a[0] += r.percent(); a[1]++; a[2] = Math.max(a[2], r.percent());
        }
        List<Map.Entry<String, int[]>> es = new ArrayList<>(by.entrySet());
        Collections.sort(es, (x, y) -> y.getValue()[1] - x.getValue()[1]);
        box.removeAllViews();
        box.addView(Ui.text(this, "Subject-wise Performance", 18, true, R.color.text_primary));
        int n = Math.min(6, es.size());
        for (int i = 0; i < n; i++) {
            int[] a = es.get(i).getValue();
            String key = es.get(i).getKey();
            box.addView(Ui.subjectCard(this, key, QuestionBank.nameOf(key), Math.round(a[0] / (float) a[1]), a[1], a[2]), Ui.lp(this, 8));
        }
        box.setVisibility(View.VISIBLE);
    }
}
