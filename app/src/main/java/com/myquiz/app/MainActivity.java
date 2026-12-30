package com.myquiz.app;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {
    private TextView tvWelcome;
    private View btnTeacher;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        StudentTabs.wrap(this);
        AnimatedBackground.attach(this);
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        tvWelcome = findViewById(R.id.tvWelcome);
        btnTeacher = findViewById(R.id.btnTeacher);
        if (u != null) {
            tvWelcome.setText("Welcome, " + UserStore.displayName(u));
            ensureProfile(u);
        }

        LinearLayout list = findViewById(R.id.llCategories);
        catList = list;
        buildCategories();

        // search: type part of a subject name (e.g. "java", "os", "data") and the list filters at once
        EditText etSearch = findViewById(R.id.etSubjectSearch);
        View tvNone = findViewById(R.id.tvNoSubject);
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            public void onTextChanged(CharSequence s, int a, int b, int c) { }
            public void afterTextChanged(android.text.Editable e) {
                String q = e.toString().trim().toLowerCase(java.util.Locale.ROOT);
                int shown = 0;
                for (int i = 0; i < list.getChildCount(); i++) {
                    View v = list.getChildAt(i);
                    boolean ok = q.isEmpty() || String.valueOf(v.getTag()).contains(q);
                    v.setVisibility(ok ? View.VISIBLE : View.GONE);
                    if (ok) shown++;
                }
                tvNone.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
            }
        });

        findViewById(R.id.btnLeaderboard).setOnClickListener(v ->
                startActivity(new Intent(this, LeaderboardActivity.class)));
        android.widget.Button btnTheme = findViewById(R.id.btnTheme);
        btnTheme.setVisibility(View.GONE);   // one theme: black + yellow
        final boolean night = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        btnTheme.setText(night ? "\u2600 Light mode" : "\uD83C\uDF19 Dark mode");
        btnTheme.setOnClickListener(v -> {
            int mode = night ? androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
                    : androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES;
            getSharedPreferences("qv", MODE_PRIVATE).edit().putInt("night", mode).apply();
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(mode);
        });
        findViewById(R.id.btnMistakes).setOnClickListener(v ->
                startActivity(new Intent(this, MistakeNotebookActivity.class)));
        findViewById(R.id.btnCoach).setOnClickListener(v ->
                startActivity(new Intent(this, AiCoachActivity.class)));
        findViewById(R.id.btnAudio).setOnClickListener(v ->
                startActivity(new Intent(this, AudioLearningActivity.class)));
        findViewById(R.id.btnStudy).setOnClickListener(v ->
                startActivity(new Intent(this, StudyModeActivity.class)));
        findViewById(R.id.btnNotes).setOnClickListener(v ->
                startActivity(new Intent(this, NotesActivity.class)));
        findViewById(R.id.btnExams).setOnClickListener(v ->
                startActivity(new Intent(this, ExamsActivity.class)));
        findViewById(R.id.btnMyResults).setOnClickListener(v ->
                startActivity(new Intent(this, StudentDashboardActivity.class)));
        btnTeacher.setOnClickListener(v ->
                startActivity(new Intent(this, TeacherDashboardActivity.class)));
        // Logout: ONE button at the very top (above the QuizVerse logo), same for student and teacher; it asks first
        findViewById(R.id.btnLogoutTop).setOnClickListener(v ->
                Dlg.sheet(this, "Logout?", "You will have to sign in again.",
                        new String[]{"Logout"}, new int[]{Dlg.DANGER}, true, w -> {
                            FirebaseAuth.getInstance().signOut();
                            Nav.toLogin(this);
                        }));
        // entrance animation: logout button and logo drop in, welcome text fades in
        Anim.fadeIn(findViewById(R.id.btnLogoutTop), 0);
        Anim.dropIn(findViewById(R.id.ivBanner), 80);
        Anim.fadeIn(tvWelcome, 350);
    }

    private LinearLayout catList;
    private String catSig = null;   // which subjects are drawn now (the list is redrawn only when it really changes)

    /** (Re)draws the subject cards: built-in subjects + subjects added by the teacher. */
    private void buildCategories() {
        LinearLayout list = catList;
        StringBuilder sig = new StringBuilder();
        for (QuestionBank.Category c : QuestionBank.categories()) sig.append(c.id).append('|').append(c.name).append(';');
        if (sig.toString().equals(catSig)) return;
        final boolean firstDraw = catSig == null;
        catSig = sig.toString();
        list.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (14 * d);
        for (QuestionBank.Category c : QuestionBank.categories()) {
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (10 * d);
            card.setLayoutParams(lp);
            card.setRadius(12 * d);
            card.setCardElevation(2 * d);
            card.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(this, R.color.card_bg));
            card.setClickable(true);
            card.setFocusable(true);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(pad, pad, pad, pad);

            TextView badge = new TextView(this);
            badge.setText(Ui.subjectIcon(c.id, c.name));
            badge.setTextColor(Color.BLACK);
            badge.setTextSize(22);
            badge.setTypeface(null, Typeface.BOLD);
            badge.setGravity(Gravity.CENTER);
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(Ui.subjectColor(c.id));
            badge.setBackground(circle);
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams((int) (46 * d), (int) (46 * d));
            bp.setMarginEnd((int) (14 * d));
            row.addView(badge, bp);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(this);
            title.setText(c.name);
            title.setTextSize(16);
            title.setTextColor(androidx.core.content.ContextCompat.getColor(this, R.color.text_primary));
            title.setTypeface(null, Typeface.BOLD);
            col.addView(title);
            row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            card.addView(row);
            card.setOnClickListener(v -> start(c.id));
            card.setTag(c.name.toLowerCase(java.util.Locale.ROOT) + " " + c.description.toLowerCase(java.util.Locale.ROOT));
            Anim.pressEffect(card);
            list.addView(card);
        }
        if (firstDraw) Anim.stagger(list);   // subjects slide in one after another
    }

    private long lastBack = 0;

    /** Home is the first page: press Back twice to leave the app. */
    @Override
    public void onBackPressed() {
        long now = System.currentTimeMillis();
        if (now - lastBack < 2000) { super.onBackPressed(); return; }
        lastBack = now;
        android.widget.Toast.makeText(this, "Press Back again to exit", android.widget.Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { Nav.toLogin(this); return; }
        // subjects added by the teacher: reload and redraw the list
        CustomSubjects.load(() -> {
            buildCategories();
            EditText es = findViewById(R.id.etSubjectSearch);
            es.setText(es.getText());   // re-apply the search filter
        });
        openPendingExam();
        loadExamNotices(u);
        TextView tvStreak = findViewById(R.id.tvStreak);
        FirebaseFirestore.getInstance().collection("users").document(u.getUid()).get().addOnSuccessListener(doc -> {
            int st = StreakStore.current(doc);
            if (isTeacher) return;
            tvStreak.setText(st > 0 ? "\uD83D\uDD25 " + st + (st == 1 ? " day streak" : " day streak") : "\uD83D\uDD25 Start your streak today");
            tvStreak.setVisibility(View.VISIBLE);
        });
    }

    /** The student came from the "Join exam" link in the e-mail: after login go straight to that exam. */
    private void openPendingExam() {
        android.content.SharedPreferences sp = getSharedPreferences("qv", MODE_PRIVATE);
        String id = sp.getString("pendingExam", "");
        if (id == null || id.isEmpty()) return;
        sp.edit().remove("pendingExam").apply();
        Intent i = new Intent(this, ExamsActivity.class);
        i.putExtra("openExam", id);
        startActivity(i);
    }

    /** Banner(s) for exams that are open or coming up and not yet taken. Each can be closed with the X button. */
    private void loadExamNotices(FirebaseUser u) {
        final LinearLayout holder = findViewById(R.id.llExamNotice);
        holder.removeAllViews();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(u.getUid()).get().addOnSuccessListener(me -> {
            if ("teacher".equals(me.getString("role"))) return;
            db.collection("exams").whereGreaterThan("endTime", System.currentTimeMillis()).get().addOnSuccessListener(es -> {
                db.collection("results").whereEqualTo("uid", u.getUid()).get().addOnSuccessListener(rs -> {
                    java.util.Set<String> taken = new java.util.HashSet<>();
                    for (com.google.firebase.firestore.DocumentSnapshot r : rs.getDocuments()) {
                        String ex = r.getString("examId");
                        if (ex != null) taken.add(ex);
                    }
                    android.content.SharedPreferences sp = getSharedPreferences("qv", MODE_PRIVATE);
                    java.util.Set<String> closed = new java.util.HashSet<>(sp.getStringSet("closedExamNotices", new java.util.HashSet<>()));
                    java.util.List<com.google.firebase.firestore.DocumentSnapshot> list = new java.util.ArrayList<>(es.getDocuments());
                    java.util.Collections.sort(list, (a, b) -> Long.compare(
                            a.getLong("startTime") == null ? 0 : a.getLong("startTime"),
                            b.getLong("startTime") == null ? 0 : b.getLong("startTime")));
                    holder.removeAllViews();
                    java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.getDefault());
                    for (com.google.firebase.firestore.DocumentSnapshot d : list) {
                        if (taken.contains(d.getId()) || closed.contains(d.getId())) continue;
                        Long st = d.getLong("startTime"), en = d.getLong("endTime"), dm = d.getLong("durationMin"), qc = d.getLong("questionCount");
                        boolean live = st == null || st <= System.currentTimeMillis();
                        LinearLayout card = Ui.card(this);
                        card.addView(Ui.text(this, (live ? "\uD83D\uDFE2 Exam is LIVE: " : "\uD83D\uDCE2 New exam: ") + d.getString("title"),
                                16, true, R.color.text_primary));
                        String by = d.getString("createdByName");
                        card.addView(Ui.text(this, (by == null ? "" : "By " + by + "  \u2022  ")
                                + (d.getString("subjectName") == null ? "" : d.getString("subjectName") + "\n")
                                + "Opens " + (st == null ? "-" : fmt.format(new java.util.Date(st)))
                                + "  \u2022  Closes " + (en == null ? "-" : fmt.format(new java.util.Date(en)))
                                + "\n" + (dm == null ? 0 : dm) + " min  \u2022  " + (d.getLong("totalMarks") != null ? d.getLong("totalMarks") : (qc == null ? 0 : qc)) + " marks",
                                13, false, R.color.text_secondary), Ui.lp(this, 4));
                        if (ClassCode.isClassExam(d)) {
                            card.addView(Ui.text(this, "\uD83C\uDFEB  Class exam - ask your teacher for the code",
                                    13, true, R.color.primary_dark), Ui.lp(this, 4));
                        }
                        LinearLayout row = new LinearLayout(this);
                        com.google.android.material.button.MaterialButton open = Ui.button(this, live ? "Start" : "View", false);
                        com.google.android.material.button.MaterialButton close = Ui.button(this, "\u2715 Close", true);
                        open.setOnClickListener(v -> {
                            Intent i = new Intent(this, ExamsActivity.class);
                            i.putExtra("openExam", d.getId());
                            startActivity(i);
                        });
                        close.setOnClickListener(v -> {
                            closed.add(d.getId());
                            sp.edit().putStringSet("closedExamNotices", new java.util.HashSet<>(closed)).apply();
                            holder.removeView(card);
                        });
                        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        LinearLayout.LayoutParams c = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                        c.setMarginStart(Ui.dp(this, 8));
                        row.addView(open, a);
                        row.addView(close, c);
                        card.addView(row, Ui.lp(this, 8));
                        holder.addView(card, Ui.lp(this, 10));
                    }
                });
            });
        });
    }

    /** Makes sure users/{uid} exists, shows the teacher button for teachers, asks for a name if missing. */
    private void ensureProfile(FirebaseUser u) {
        DocumentReference ref = FirebaseFirestore.getInstance().collection("users").document(u.getUid());
        ref.get().addOnSuccessListener(doc -> {
            if (!doc.exists()) {
                UserStore.create(u.getUid(), UserStore.displayName(u), u.getEmail());
            } else if ("teacher".equals(doc.getString("role"))) {
                showTeacherHome();
                // right after login a teacher lands directly on the students' marks
                if (getIntent().getBooleanExtra("fromLogin", false)) {
                    getIntent().removeExtra("fromLogin");
                    startActivity(new Intent(this, TeacherDashboardActivity.class));
                }
            }
            String dn = u.getDisplayName();
            if (dn == null || dn.trim().isEmpty()) askName(u, ref);
        });
    }

    private boolean isTeacher = false;

    /** Teacher home: only the Teacher Dashboard (plus Leaderboard, theme, logout). Student things are hidden. */
    // ---- teacher: a notice for every student who submits an exam
    private com.google.firebase.firestore.ListenerRegistration subReg;
    private final java.util.Map<String, String> examTitles = new java.util.HashMap<>();

    /** Live: while the app is open a message pops up as each student submits; the Home banner lists the new ones. */
    private void watchSubmissions(FirebaseUser u) {
        if (subReg != null) return;
        final android.content.SharedPreferences sp = getSharedPreferences("qv", MODE_PRIVATE);
        final String key = "examSeen_" + u.getUid();
        if (!sp.contains(key)) sp.edit().putLong(key, System.currentTimeMillis()).apply();   // first time: only new ones count
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("exams").get().addOnSuccessListener(es -> {
            for (com.google.firebase.firestore.DocumentSnapshot d : es.getDocuments()) examTitles.put(d.getId(), String.valueOf(d.getString("title")));
        });
        final boolean[] first = {true};
        subReg = db.collection("results").whereGreaterThan("time", sp.getLong(key, 0))
                .addSnapshotListener((snap, err) -> {
                    if (snap == null) return;
                    java.util.List<ResultItem> list = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot d : snap.getDocuments()) {
                        ResultItem r = ResultItem.from(d);
                        if (!r.examId.isEmpty()) list.add(r);
                    }
                    if (!first[0]) {
                        for (com.google.firebase.firestore.DocumentChange ch : snap.getDocumentChanges()) {
                            if (ch.getType() != com.google.firebase.firestore.DocumentChange.Type.ADDED) continue;
                            ResultItem r = ResultItem.from(ch.getDocument());
                            if (r.examId.isEmpty()) continue;
                            android.widget.Toast.makeText(this, "\uD83D\uDCEC " + r.displayName() + " submitted "
                                    + titleOf(r.examId) + ": " + r.score + " / " + r.total, android.widget.Toast.LENGTH_LONG).show();
                            ExamNotifier.submitted(this, r.examId, r.displayName(), titleOf(r.examId), r.score, r.total);
                        }
                    }
                    first[0] = false;
                    showSubmissionBanner(list, sp, key);
                });
    }

    private String titleOf(String examId) {
        String t = examTitles.get(examId);
        return t == null || t.equals("null") ? "the exam" : t;
    }

    private void showSubmissionBanner(java.util.List<ResultItem> list, android.content.SharedPreferences sp, String key) {
        final LinearLayout holder = findViewById(R.id.llTeacherNotice);
        holder.removeAllViews();
        if (list.isEmpty()) return;
        java.util.Collections.sort(list, (a, b) -> Long.compare(b.time, a.time));
        LinearLayout card = Ui.card(this);
        card.addView(Ui.text(this, "\uD83D\uDCEC " + list.size() + " new exam submission" + (list.size() == 1 ? "" : "s"),
                16, true, R.color.text_primary));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size() && i < 5; i++) {
            ResultItem r = list.get(i);
            if (i > 0) sb.append("\n");
            sb.append("\u2022 ").append(r.displayName()).append(" \u2014 ").append(titleOf(r.examId)).append(": ")
                    .append(r.score).append(" / ").append(r.total).append(" (").append(r.percent()).append("%)");
        }
        if (list.size() > 5) sb.append("\n+ ").append(list.size() - 5).append(" more");
        card.addView(Ui.text(this, sb.toString(), 13, false, R.color.text_secondary), Ui.lp(this, 4));
        final long newest = list.get(0).time;
        LinearLayout row = new LinearLayout(this);
        com.google.android.material.button.MaterialButton view = Ui.button(this, "View results", false);
        com.google.android.material.button.MaterialButton close = Ui.button(this, "\u2715 Close", true);
        view.setOnClickListener(v -> {
            sp.edit().putLong(key, newest).apply();
            startActivity(new Intent(this, ExamResultsActivity.class));
        });
        close.setOnClickListener(v -> {
            sp.edit().putLong(key, newest).apply();
            holder.removeAllViews();
        });
        LinearLayout.LayoutParams a = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams c = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c.setMarginStart(Ui.dp(this, 8));
        row.addView(view, a);
        row.addView(close, c);
        card.addView(row, Ui.lp(this, 8));
        holder.addView(card, Ui.lp(this, 10));
    }

    @Override
    protected void onDestroy() {
        if (subReg != null) subReg.remove();
        super.onDestroy();
    }

    private void showTeacherHome() {
        isTeacher = true;
        FirebaseUser tu = FirebaseAuth.getInstance().getCurrentUser();
        if (tu != null) watchSubmissions(tu);
        btnTeacher.setVisibility(View.VISIBLE);
        ExamNotifier.askPermission(this);
        int[] hide = {R.id.tvChoose, R.id.etSubjectSearch, R.id.tvNoSubject, R.id.llCategories, R.id.tvStreak,
                R.id.btnMistakes, R.id.btnCoach, R.id.btnMyResults};
        for (int id : hide) findViewById(id).setVisibility(View.GONE);
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u != null) tvWelcome.setText("Welcome, " + UserStore.displayName(u) + " (Teacher)");
    }

    private void askName(FirebaseUser u, DocumentReference ref) {
        EditText et = new EditText(this);
        et.setHint("Full name");
        new AlertDialog.Builder(this)
                .setTitle("Your name (printed on certificates)")
                .setView(et)
                .setCancelable(false)
                .setPositiveButton("Save", (dlg, w) -> {
                    String n = et.getText().toString().trim();
                    if (n.isEmpty()) { askName(u, ref); return; }
                    u.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(n).build());
                    ref.update("name", n);
                    tvWelcome.setText("Welcome, " + n);
                })
                .show();
    }

    private void start(String categoryId) {
        if (CustomSubjects.isCustom(categoryId)) {
            android.widget.Toast.makeText(this, "Loading questions...", android.widget.Toast.LENGTH_SHORT).show();
            CustomSubjects.loadQuestions(categoryId, () -> {
                if (CustomSubjects.questions(categoryId).isEmpty()) {
                    android.widget.Toast.makeText(this, "No questions in this subject yet", android.widget.Toast.LENGTH_LONG).show();
                    return;
                }
                launchQuiz(categoryId);
            });
            return;
        }
        launchQuiz(categoryId);
    }

    private void launchQuiz(String categoryId) {
        Intent i = new Intent(this, QuizActivity.class);
        i.putExtra("category", categoryId);
        startActivity(i);
    }

    /** Two-letter badge text, e.g. "Operating System (OSY)" -> "OS", "Java" -> "JA". */
    private static String initials(String name) {
        StringBuilder sb = new StringBuilder();
        for (String w : name.split(" ")) {
            if (!w.isEmpty() && Character.isLetter(w.charAt(0))) sb.append(Character.toUpperCase(w.charAt(0)));
            if (sb.length() == 2) break;
        }
        if (sb.length() < 2 && name.length() >= 2) return name.substring(0, 2).toUpperCase();
        return sb.toString();
    }
}
