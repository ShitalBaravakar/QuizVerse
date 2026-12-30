package com.myquiz.app;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * "1 Year Report": every result of the last 365 days, read live from the database (Firestore), shown inside the app
 * (one row per student + the list of all attempts) with a button to download it as Excel.
 */
public class ReportActivity extends BaseNavActivity {
    private final List<ResultItem> yearRows = new ArrayList<>();
    private final SimpleDateFormat dfmt = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
    private LinearLayout box, content;
    private TextView status;
    private float d;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        d = getResources().getDisplayMetrics().density;
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_gradient);
        sv.setFillViewport(true);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = (int) (16 * d);
        box.setPadding(p, p, p, p);
        sv.addView(box, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
        setTitle("1 Year Report");

        box.addView(text("📊  1 Year Report", 24, ContextCompat.getColor(this, R.color.text_primary), true));
        status = text("Loading...", 14, ContextCompat.getColor(this, R.color.text_secondary), false);
        box.addView(status);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        box.addView(content, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { Nav.toLogin(this); return; }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(u.getUid()).get().addOnSuccessListener(doc -> {
            if (!"teacher".equals(doc.getString("role"))) {
                Toast.makeText(this, "This screen is only for teachers", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            db.collection("results").get().addOnSuccessListener(snap -> {
                long from = System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000;
                for (DocumentSnapshot s : snap.getDocuments()) {
                    ResultItem r = ResultItem.from(s);
                    if (r.time >= from) yearRows.add(r);
                }
                Collections.sort(yearRows, (x, y) -> Long.compare(y.time, x.time));
                render();
            }).addOnFailureListener(e -> status.setText("Could not load: " + e.getMessage()));
        }).addOnFailureListener(e -> status.setText("Could not verify teacher role"));
    }

    private void render() {
        content.removeAllViews();
        if (yearRows.isEmpty()) {
            status.setText("No results in the last 1 year yet.");
            return;
        }
        int textMain = ContextCompat.getColor(this, R.color.text_primary);
        int textSub = ContextCompat.getColor(this, R.color.text_secondary);

        // one entry per student
        Map<String, List<ResultItem>> byStudent = new LinkedHashMap<>();
        int sum = 0;
        for (ResultItem r : yearRows) {
            sum += r.percent();
            List<ResultItem> g = byStudent.get(r.uid);
            if (g == null) { g = new ArrayList<>(); byStudent.put(r.uid, g); }
            g.add(r);
        }
        int avg = Math.round(sum / (float) yearRows.size());
        String totals = byStudent.size() + " students  \u2022  " + yearRows.size() + " attempts  \u2022  average " + avg + "%";
        status.setText(totals);

        Button dl = Ui.button(this, "\u2B07  Download Excel (1 year report)", false);
        dl.setOnClickListener(v -> ExportHelper.saveYearExcel(this, new ArrayList<>(yearRows)));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, (int) (52 * d));
        bp.topMargin = (int) (12 * d);
        content.addView(dl, bp);
        content.addView(text("Saved in your Downloads folder. All data stays safely in the database; this page always shows the latest.",
                12, textSub, false));

        // ---- per student
        content.addView(heading("Students (" + byStudent.size() + ")"));
        List<List<ResultItem>> groups = new ArrayList<>(byStudent.values());
        Collections.sort(groups, (x, y) -> x.get(0).displayName().compareToIgnoreCase(y.get(0).displayName()));
        for (List<ResultItem> g : groups) {
            int s = 0, best = 0;
            for (ResultItem r : g) { s += r.percent(); best = Math.max(best, r.percent()); }
            int a = Math.round(s / (float) g.size());
            ResultItem first = g.get(0);
            LinearLayout row = card();
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            left.addView(text(first.displayName(), 16, textMain, true));
            left.addView(text(first.email + "\n" + g.size() + " attempts  \u2022  best " + best + "%  \u2022  last "
                    + dfmt.format(new Date(first.time)), 12, textSub, false));
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.CENTER_HORIZONTAL);
            right.addView(text(a + "%", 20, a >= 75 ? 0xFF10B981 : a >= 50 ? 0xFFD9A441 : 0xFFEF4444, true));
            TextView del = deleteLink();
            del.setOnClickListener(v -> deleteStudent(g));
            right.addView(del);
            row.addView(right);
            content.addView(row);
        }

        // ---- every attempt
        content.addView(heading("All attempts (" + yearRows.size() + ")"));
        for (ResultItem r : new ArrayList<>(yearRows)) {
            LinearLayout row = card();
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout left = new LinearLayout(this);
            left.setOrientation(LinearLayout.VERTICAL);
            left.addView(text(r.displayName() + "  \u2022  " + QuestionBank.nameOf(r.category), 14, textMain, true));
            left.addView(text(r.score + " / " + r.total + "  (" + r.percent() + "%)  \u2022  " + dfmt.format(new Date(r.time)),
                    12, textSub, false));
            row.addView(left, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            TextView del = deleteLink();
            del.setOnClickListener(v -> deleteAttempt(r));
            row.addView(del);
            content.addView(row);
        }

        // ---- total at the bottom
        LinearLayout total = card();
        total.addView(text("Total", 16, textMain, true));
        total.addView(text(byStudent.size() + " students\n" + yearRows.size() + " attempts\nAverage score " + avg + "%",
                14, textMain, false));
        LinearLayout.LayoutParams tp = (LinearLayout.LayoutParams) total.getLayoutParams();
        tp.topMargin = (int) (16 * d);
        content.addView(total);
    }

    /** Small red "Delete" text button. */
    private TextView deleteLink() {
        com.google.android.material.button.MaterialButton t = Ui.dangerButton(this, "\uD83D\uDDD1 Delete", true);
        t.setTextSize(12);
        t.setMinHeight(0);
        t.setMinimumHeight(0);
        t.setMinWidth(0);
        t.setMinimumWidth(0);
        t.setInsetTop(0);
        t.setInsetBottom(0);
        t.setPadding((int) (12 * d), (int) (6 * d), (int) (12 * d), (int) (6 * d));
        return t;
    }

    /** Standard "danger" confirmation: Cancel / red Delete. */
    private void confirmDelete(String title, String message, Runnable onYes) {
        Dlg.confirm(this, title, message, "Delete", true, onYes);
    }

    /** Deletes the references in batches of 400 (Firestore limit is 500 per batch). */
    private void deleteRefs(List<DocumentReference> refs, Runnable ok, java.util.function.Consumer<Exception> fail) {
        if (refs.isEmpty()) { ok.run(); return; }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        List<WriteBatch> batches = new ArrayList<>();
        for (int i = 0; i < refs.size(); i++) {
            if (i % 400 == 0) batches.add(db.batch());
            batches.get(batches.size() - 1).delete(refs.get(i));
        }
        final int[] left = {batches.size()};
        final boolean[] failed = {false};
        for (WriteBatch wb : batches) {
            wb.commit().addOnSuccessListener(v -> { if (--left[0] == 0 && !failed[0]) ok.run(); })
                    .addOnFailureListener(e -> { if (!failed[0]) { failed[0] = true; fail.accept(e); } });
        }
    }

    private void deleteFailed(Exception e) {
        Toast.makeText(this, "Could not delete: " + e.getMessage()
                + "\n(Publish the latest firestore.rules in Firebase Console)", Toast.LENGTH_LONG).show();
    }

    /** Deletes ONE student's whole report: all attempts, mistake notebook and leaderboard row. Account stays. */
    private void deleteStudent(List<ResultItem> g) {
        final List<ResultItem> list = new ArrayList<>(g);
        final ResultItem first = list.get(0);
        confirmDelete("Delete this student's report?",
                first.displayName() + "\n" + first.email + "\n\nThis will permanently delete:\n\n"
                        + "\u2022  " + list.size() + " quiz attempts\n"
                        + "\u2022  Their mistake notebook entries\n"
                        + "\u2022  Their leaderboard entry\n\n"
                        + "The student's account is kept.\nThis action cannot be undone.",
                () -> {
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    List<DocumentReference> refs = new ArrayList<>();
                    for (ResultItem r : list) refs.add(db.collection("results").document(r.id));
                    refs.add(db.collection("leaderboard").document(first.uid));
                    deleteRefs(refs, () -> {
                        yearRows.removeAll(list);
                        render();
                        Toast.makeText(this, "Deleted: " + first.displayName(), Toast.LENGTH_LONG).show();
                        // mistake notebook of this student (best effort)
                        db.collection("mistakes").whereEqualTo("uid", first.uid).get().addOnSuccessListener(snap -> {
                            List<DocumentReference> m = new ArrayList<>();
                            for (DocumentSnapshot ds : snap.getDocuments()) m.add(ds.getReference());
                            deleteRefs(m, () -> { }, e -> { });
                        });
                    }, this::deleteFailed);
                });
    }

    /** Deletes ONE attempt (and takes its points off the student's leaderboard total). */
    private void deleteAttempt(ResultItem r) {
        confirmDelete("Delete this attempt?",
                r.displayName() + "  \u2022  " + QuestionBank.nameOf(r.category) + "\n"
                        + r.score + " / " + r.total + "  (" + r.percent() + "%)  \u2022  " + dfmt.format(new Date(r.time))
                        + "\n\nThis action cannot be undone.",
                () -> {
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    List<DocumentReference> refs = new ArrayList<>();
                    refs.add(db.collection("results").document(r.id));
                    deleteRefs(refs, () -> {
                        yearRows.remove(r);
                        render();
                        Toast.makeText(this, "Attempt deleted", Toast.LENGTH_SHORT).show();
                        if (!QuestionBank.REVISION.equals(r.category)) { // best effort: needs the latest firestore.rules
                            db.collection("leaderboard").document(r.uid).update(
                                    "points", FieldValue.increment(-r.score),
                                    "attempts", FieldValue.increment(-1),
                                    "percentSum", FieldValue.increment(-r.percent()));
                        }
                    }, this::deleteFailed);
                });
    }

    private TextView heading(String s) {
        TextView t = text(s, 18, ContextCompat.getColor(this, R.color.text_primary), true);
        t.setPadding(0, (int) (20 * d), 0, (int) (6 * d));
        return t;
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackgroundResource(R.drawable.bg_card_tint);
        int p = (int) (14 * d);
        c.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (8 * d);
        c.setLayoutParams(lp);
        return c;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }
}
