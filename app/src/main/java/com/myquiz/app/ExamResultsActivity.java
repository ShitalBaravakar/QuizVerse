package com.myquiz.app;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Teacher only: results of scheduled exams, separate from the normal quiz results.
 * List of exams (status, teacher, time, marks, how many joined / submitted) -> tap one -> every student's marks.
 * Same look as the rest of the app: orange summary card, white cards, coloured chips.
 */
public class ExamResultsActivity extends BaseNavActivity {
    private static final int GREEN = 0xFF10B981, RED = 0xFFEF4444, AMBER = 0xFFD9A441, GREY = 0xFF9E9E9E;

    private LinearLayout box;
    private final List<DocumentSnapshot> exams = new ArrayList<>();
    private final List<ResultItem> results = new ArrayList<>();
    private final List<DocumentSnapshot> joins = new ArrayList<>();
    private final List<DocumentSnapshot> students = new ArrayList<>();
    private final Map<String, String> teacherNames = new HashMap<>();
    private String openId = null;
    private boolean loaded = false;
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
    private final SimpleDateFormat dayFmt = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Exam results");
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_gradient);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, p);
        sv.addView(box);
        setContentView(sv);
        AnimatedBackground.attach(this);
        openId = getIntent().getStringExtra("examId");
        Teacher.check(t -> {
            if (!t) { finish(); return; }
            load();
        });
    }

    private void load() {
        box.removeAllViews();
        android.widget.ProgressBar wait = new android.widget.ProgressBar(this);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        wp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        wp.topMargin = Ui.dp(this, 48);
        box.addView(wait, wp);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        final int[] left = {4};
        final Runnable one = () -> { if (--left[0] == 0) { loaded = true; render(); } };
        exams.clear(); results.clear(); joins.clear(); students.clear(); teacherNames.clear();
        db.collection("exams").orderBy("startTime", Query.Direction.DESCENDING).get().addOnSuccessListener(s -> {
            exams.addAll(s.getDocuments()); one.run();
        }).addOnFailureListener(e -> { FirebaseErr.show(this, "Could not load exams", e.getMessage()); one.run(); });
        db.collection("results").get().addOnSuccessListener(s -> {
            for (DocumentSnapshot d : s.getDocuments()) {
                ResultItem r = ResultItem.from(d);
                if (!r.examId.isEmpty()) results.add(r);
            }
            one.run();
        }).addOnFailureListener(e -> { FirebaseErr.show(this, "Could not load results", e.getMessage()); one.run(); });
        db.collection("examJoins").get().addOnSuccessListener(s -> {
            joins.addAll(s.getDocuments()); one.run();
        }).addOnFailureListener(e -> one.run());   // examJoins rule not published yet: lists still work
        db.collection("users").get().addOnSuccessListener(s -> {
            for (DocumentSnapshot d : s.getDocuments()) {
                String role = d.getString("role");
                if ("teacher".equals(role)) teacherNames.put(d.getId(), nz(d.getString("name")));
                else students.add(d);
            }
            one.run();
        }).addOnFailureListener(e -> one.run());
    }

    private static String nz(String s) { return s == null ? "" : s; }

    @Override
    public void onBackPressed() {
        if (openId != null) { openId = null; getIntent().removeExtra("examId"); render(); }
        else super.onBackPressed();
    }

    private void render() {
        if (!loaded) return;
        box.removeAllViews();
        DocumentSnapshot open = null;
        if (openId != null) for (DocumentSnapshot d : exams) if (d.getId().equals(openId)) open = d;
        if (open != null) renderDetail(open); else renderList();
    }

    // ---- helpers
    private List<ResultItem> resultsOf(String examId) {
        List<ResultItem> l = new ArrayList<>();
        for (ResultItem r : results) if (examId.equals(r.examId)) l.add(r);
        return l;
    }

    private Set<String> joinedUids(String examId) {
        Set<String> s = new HashSet<>();
        for (DocumentSnapshot d : joins) if (examId.equals(d.getString("examId"))) { String u = d.getString("uid"); if (u != null) s.add(u); }
        for (ResultItem r : resultsOf(examId)) s.add(r.uid);   // submitted also means joined
        return s;
    }

    private String teacherOf(DocumentSnapshot d) {
        String n = d.getString("createdByName");
        if (n != null && !n.isEmpty()) return n;
        String t = teacherNames.get(d.getString("createdBy"));
        return t == null || t.isEmpty() ? "-" : t;
    }

    private long marksOf(DocumentSnapshot d) {
        Long m = d.getLong("totalMarks"), q = d.getLong("questionCount");
        return m != null ? m : q == null ? 0 : q;
    }

    private TextView statusChip(DocumentSnapshot d) {
        long now = System.currentTimeMillis();
        Long st = d.getLong("startTime"), en = d.getLong("endTime");
        if (st != null && now < st) return Ui.chip(this, "\u25CF UPCOMING", 0xFFFEF3C7, 0xFF92400E);
        if (en != null && now > en) return Ui.chip(this, "\u25CF ENDED", 0xFFE5E7EB, 0xFF4B5563);
        TextView c = Ui.chip(this, "\u25CF LIVE NOW", 0xFFD1FAE5, 0xFF065F46);
        Anim.pulse(c);
        return c;
    }

    private String infoText(DocumentSnapshot d) {
        Long st = d.getLong("startTime"), en = d.getLong("endTime"), dm = d.getLong("durationMin");
        String subj = d.getString("subjectName");
        return "Scheduled by: " + teacherOf(d)
                + "\nSubject: " + (subj == null ? "-" : subj)
                + "\nDate: " + (st == null ? "-" : dayFmt.format(new Date(st)))
                + "\nOpens: " + (st == null ? "-" : fmt.format(new Date(st)))
                + "\nCloses: " + (en == null ? "-" : fmt.format(new Date(en)))
                + "\nDuration: " + (dm == null ? 0 : dm) + " min   \u2022   Total marks: " + marksOf(d);
    }

    /** Heading of a section: "Gave the exam (4)". */
    private TextView heading(String s) {
        return Ui.text(this, s, 17, true, R.color.text_primary);
    }

    /** Row of small chips (wraps nothing, so keep it to 3). */
    private LinearLayout chips(TextView... cs) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < cs.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(Ui.dp(this, 6));
            row.addView(cs[i], lp);
        }
        return row;
    }

    // ---- list of exams
    private void renderList() {
        setTitle("Exam results");
        box.addView(Ui.text(this, "\uD83D\uDCCA  Exam results", 22, true, R.color.text_primary));
        box.addView(Ui.text(this, "Only scheduled exams. Practice quizzes are not shown here. Tap an exam to see every student's marks.",
                14, false, R.color.text_secondary), Ui.lp(this, 4));
        if (exams.isEmpty()) {
            box.addView(Ui.text(this, "No exams scheduled yet.", 15, false, R.color.text_secondary), Ui.lp(this, 24));
            return;
        }
        int totalSubmitted = 0;
        for (DocumentSnapshot d : exams) totalSubmitted += resultsOf(d.getId()).size();
        box.addView(Ui.hero(this, new String[][]{{String.valueOf(exams.size()), "Exams"},
                {String.valueOf(totalSubmitted), "Submissions"}, {String.valueOf(students.size()), "Students"}}), Ui.lp(this, 14));
        for (DocumentSnapshot d : exams) {
            int joined = joinedUids(d.getId()).size(), submitted = resultsOf(d.getId()).size();
            LinearLayout card = Ui.card(this);
            card.addView(statusChip(d));
            card.addView(Ui.text(this, d.getString("title"), 17, true, R.color.text_primary), Ui.lp(this, 6));
            card.addView(Ui.text(this, infoText(d), 13, false, R.color.text_secondary), Ui.lp(this, 4));
            card.addView(chips(
                    Ui.chip(this, "\uD83D\uDC65 Joined " + joined, 0xFFFEF3C7, 0xFF92400E),
                    Ui.chip(this, "\u2714 Submitted " + submitted, 0xFFD1FAE5, 0xFF065F46),
                    Ui.chip(this, "\u2718 Not joined " + Math.max(0, students.size() - joined), 0xFFFEE2E2, 0xFF991B1B)), Ui.lp(this, 10));
            final String id = d.getId();
            card.setOnClickListener(v -> { openId = id; render(); });
            box.addView(card, Ui.lp(this, 10));
        }
    }

    // ---- one exam
    private void renderDetail(DocumentSnapshot d) {
        setTitle(nz(d.getString("title")));
        TextView back = Ui.text(this, "\u2039  All exams", 15, true, R.color.primary_dark);
        back.setOnClickListener(v -> { openId = null; getIntent().removeExtra("examId"); render(); });
        box.addView(back);
        LinearLayout head = Ui.card(this);
        head.addView(statusChip(d));
        head.addView(Ui.text(this, nz(d.getString("title")), 22, true, R.color.text_primary), Ui.lp(this, 6));
        head.addView(Ui.text(this, infoText(d), 14, false, R.color.text_secondary), Ui.lp(this, 4));
        box.addView(head, Ui.lp(this, 8));

        List<ResultItem> done = resultsOf(d.getId());
        Collections.sort(done, (x, y) -> x.score != y.score ? Integer.compare(y.score, x.score) : Long.compare(x.time, y.time));
        Set<String> joined = joinedUids(d.getId());
        Set<String> submittedUids = new HashSet<>();
        int sum = 0, best = 0, passCount = 0;
        for (ResultItem r : done) {
            submittedUids.add(r.uid); sum += r.score; best = Math.max(best, r.score);
            if (Grade.passed(r.score, r.total)) passCount++;
        }
        String avg = done.isEmpty() ? "-" : String.format(Locale.US, "%.1f", sum / (float) done.size());
        box.addView(Ui.hero(this, new String[][]{{String.valueOf(done.size()), "Submitted"}, {avg, "Average"},
                {done.isEmpty() ? "-" : String.valueOf(best), "Highest"}}), Ui.lp(this, 12));
        box.addView(chips(
                Ui.chip(this, "\uD83D\uDC65 Joined " + joined.size(), 0xFFFEF3C7, 0xFF92400E),
                Ui.chip(this, "\u2714 Passed " + passCount, 0xFFD1FAE5, 0xFF065F46),
                Ui.chip(this, "\u2718 Failed " + (done.size() - passCount), 0xFFFEE2E2, 0xFF991B1B)), Ui.lp(this, 10));

        box.addView(heading("\u2714  Gave the exam (" + done.size() + ")"), Ui.lp(this, 18));
        if (done.isEmpty()) box.addView(Ui.text(this, "Nobody has submitted yet.", 14, false, R.color.text_secondary), Ui.lp(this, 6));
        int rank = 0;
        for (ResultItem r : done) {
            rank++;
            boolean pass = Grade.passed(r.score, r.total);
            LinearLayout c = Ui.card(this);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            TextView badge = new TextView(this);
            badge.setText(String.valueOf(rank));
            badge.setTextColor(0xFFFFFFFF);
            badge.setTextSize(16);
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
            badge.setGravity(android.view.Gravity.CENTER);
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
            g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
            g.setColor(pass ? GREEN : RED);
            badge.setBackground(g);
            row.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 42), Ui.dp(this, 42)));
            LinearLayout mid = new LinearLayout(this);
            mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(Ui.text(this, r.displayName(), 16, true, R.color.text_primary));
            mid.addView(Ui.text(this, (r.email.isEmpty() ? "" : r.email + "\n") + "Submitted: " + fmt.format(new Date(r.time)),
                    12, false, R.color.text_secondary));
            LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(0, android.view.ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            mp.setMarginStart(Ui.dp(this, 12));
            row.addView(mid, mp);
            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(android.view.Gravity.END);
            TextView marks = Ui.text(this, r.score + " / " + r.total, 17, true, R.color.primary_dark);
            right.addView(marks);
            right.addView(Ui.text(this, r.percent() + "%", 12, false, R.color.text_secondary));
            right.addView(Ui.chip(this, pass ? "\u2714 PASS" : "\u2718 FAIL", pass ? 0xFFD1FAE5 : 0xFFFEE2E2,
                    pass ? 0xFF065F46 : 0xFF991B1B), Ui.lp(this, 4));
            row.addView(right);
            c.addView(row);
            box.addView(c, Ui.lp(this, 8));
        }

        List<String> notSubmitted = new ArrayList<>();
        Set<String> seenJoin = new HashSet<>();
        for (DocumentSnapshot j : joins) {
            if (!d.getId().equals(j.getString("examId"))) continue;
            String u = j.getString("uid");
            if (u == null || submittedUids.contains(u) || !seenJoin.add(u)) continue;
            notSubmitted.add(nz(j.getString("name")) + (nz(j.getString("email")).isEmpty() ? "" : "  \u2022  " + j.getString("email")));
        }
        nameCard("\u23F3  Joined but not submitted (" + notSubmitted.size() + ")", notSubmitted, AMBER);

        List<String> notJoined = new ArrayList<>();
        for (DocumentSnapshot st : students) {
            if (joined.contains(st.getId())) continue;
            notJoined.add(nz(st.getString("name")) + (nz(st.getString("email")).isEmpty() ? "" : "  \u2022  " + st.getString("email")));
        }
        Collections.sort(notJoined);
        nameCard("\u274C  Did not join (" + notJoined.size() + ")", notJoined, RED);
    }

    /** One card with a heading and a list of names. */
    private void nameCard(String title, List<String> names, int dot) {
        box.addView(heading(title), Ui.lp(this, 18));
        if (names.isEmpty()) {
            box.addView(Ui.text(this, "Nobody.", 14, false, R.color.text_secondary), Ui.lp(this, 6));
            return;
        }
        LinearLayout c = Ui.card(this);
        for (int i = 0; i < names.size(); i++) {
            TextView t = Ui.text(this, "\u25CF  " + names.get(i), 14, false, R.color.text_primary);
            t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 4));
            c.addView(t);
        }
        box.addView(c, Ui.lp(this, 8));
    }
}
