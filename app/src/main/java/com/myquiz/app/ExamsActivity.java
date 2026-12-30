package com.myquiz.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Exams. Teacher: create an exam (subject, number of questions, duration, start and end time), end it early, delete it,
 * see how many students submitted. Student: sees the list; a LIVE exam can be started once.
 */
public class ExamsActivity extends BaseNavActivity {
    private LinearLayout box;
    private boolean isTeacher = false, ready = false;
    private final List<DocumentSnapshot> exams = new ArrayList<>();
    private final Set<String> myDone = new HashSet<>();            // exam ids this student already submitted
    private final Map<String, Integer> submitted = new HashMap<>(); // teacher: submissions per exam
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Exams");
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_gradient);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, p);
        sv.addView(box);
        setContentView(sv);
        AnimatedBackground.attach(this);
        android.widget.ProgressBar wait = new android.widget.ProgressBar(this);   // shown until the list is loaded
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
        wp.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        wp.topMargin = Ui.dp(this, 48);
        box.addView(wait, wp);
        Teacher.check(t -> { isTeacher = t; ready = true; reload(); });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ready) reload();
        tick.postDelayed(refresher, 5000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        tick.removeCallbacks(refresher);
    }

    // The list follows the clock: an exam that reaches its start time becomes LIVE, one that reaches its end time becomes ENDED
    private final android.os.Handler tick = new android.os.Handler(android.os.Looper.getMainLooper());
    private String statusSig = "";
    private final Runnable refresher = new Runnable() {
        @Override public void run() {
            if (ready && !exams.isEmpty() && !statusSignature().equals(statusSig)) build();
            tick.postDelayed(this, 5000);
        }
    };

    private String statusSignature() {
        StringBuilder sb = new StringBuilder();
        for (DocumentSnapshot d : exams) sb.append(d.getId()).append(statusOf(d)).append(';');
        return sb.toString();
    }

    private void reload() {
        CustomSubjects.load(() -> { });
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("exams").orderBy("startTime", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(s -> {
                    exams.clear();
                    exams.addAll(s.getDocuments());
                    loadResults(db);
                })
                .addOnFailureListener(e -> {
                    FirebaseErr.show(this, "Could not load exams", e.getMessage());
                    build();
                });
    }

    /** Teacher: submissions per exam. Student: which exams are already done. */
    private void loadResults(FirebaseFirestore db) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        myDone.clear();
        submitted.clear();
        com.google.firebase.firestore.Query q = isTeacher || u == null
                ? db.collection("results")
                : db.collection("results").whereEqualTo("uid", u.getUid());
        q.get().addOnSuccessListener(s -> {
            for (DocumentSnapshot d : s.getDocuments()) {
                String ex = d.getString("examId");
                if (ex == null || ex.isEmpty()) continue;
                myDone.add(ex);
                Integer n = submitted.get(ex);
                submitted.put(ex, n == null ? 1 : n + 1);
            }
            build();
        }).addOnFailureListener(e -> build());
    }

    private static final int UPCOMING = 0, LIVE = 1, ENDED = 2;
    private static final int MAX_EXITS = 2;   // see QuizActivity.confirmExit

    private int statusOf(DocumentSnapshot d) {
        long now = System.currentTimeMillis();
        Long st = d.getLong("startTime"), en = d.getLong("endTime");
        if (st != null && now < st) return UPCOMING;
        if (en != null && now > en) return ENDED;
        return LIVE;
    }

    private void build() {
        statusSig = statusSignature();
        box.removeAllViews();
        box.addView(Ui.text(this, "\uD83D\uDCC5  Exams", 22, true, R.color.text_primary));
        box.addView(Ui.text(this, isTeacher
                        ? "Schedule an exam for any subject. Students can start it only between the start and end time."
                        : "Your teacher's exams. A live exam can be taken only once.",
                14, false, R.color.text_secondary), Ui.lp(this, 4));
        if (isTeacher) {
            MaterialButton add = Ui.button(this, "\u2795  Create exam", false);
            add.setOnClickListener(v -> createDialog());
            box.addView(add, Ui.lp(this, 12));
            MaterialButton res = Ui.button(this, "\uD83D\uDCCA  Exam results", true);
            res.setOnClickListener(v -> startActivity(new Intent(this, ExamResultsActivity.class)));
            box.addView(res, Ui.lp(this, 8));
        }
        if (exams.isEmpty()) {
            box.addView(Ui.text(this, "No exams yet.", 15, false, R.color.text_secondary), Ui.lp(this, 24));
            return;
        }
        for (DocumentSnapshot d : exams) {
            final int status = statusOf(d);
            final boolean done = myDone.contains(d.getId());
            LinearLayout card = Ui.card(this);
            TextView chip = Ui.text(this, status == LIVE ? "\u25CF LIVE NOW" : status == UPCOMING ? "\u25CF UPCOMING" : "\u25CF ENDED",
                    11, true, R.color.text_secondary);
            chip.setTextColor(status == LIVE ? 0xFF10B981 : status == UPCOMING ? 0xFFD9A441 : 0xFF9E9E9E);
            if (status == LIVE) Anim.pulse(chip);
            card.addView(chip);
            card.addView(Ui.text(this, d.getString("title"), 17, true, R.color.text_primary));
            if (ClassCode.isClassExam(d)) {
                card.addView(Ui.text(this, "\uD83C\uDFEB  Class exam  \u2022  only students in the class (code needed)",
                        12, true, R.color.primary_dark), Ui.lp(this, 2));
            }
            Long qc = d.getLong("questionCount"), dm = d.getLong("durationMin"), st = d.getLong("startTime"), en = d.getLong("endTime");
            String subj = d.getString("subjectName");
            Long tm = d.getLong("totalMarks");
            card.addView(Ui.text(this, (subj == null ? "" : subj + "  \u2022  ") + (qc == null ? 0 : qc) + " questions  \u2022  "
                    + (dm == null ? 0 : dm) + " min  \u2022  " + (tm != null ? tm : (qc == null ? 0 : qc)) + " marks",
                    13, false, R.color.text_secondary), Ui.lp(this, 2));
            card.addView(Ui.text(this, "Opens: " + (st == null ? "-" : fmt.format(new Date(st)))
                    + "\nCloses: " + (en == null ? "-" : fmt.format(new Date(en))), 12, false, R.color.text_secondary), Ui.lp(this, 4));
            if (isTeacher) {
                Integer n = submitted.get(d.getId());
                card.addView(Ui.text(this, "\u2714 Submitted by " + (n == null ? 0 : n) + " student(s)  \u2022  tap for options",
                        12, true, R.color.primary_dark), Ui.lp(this, 6));
            } else if (done) {
                card.addView(Ui.text(this, "\u2714 You have submitted this exam", 12, true, R.color.primary_dark), Ui.lp(this, 6));
            } else if (status == LIVE) {
                card.addView(Ui.text(this, ClassCode.isClassExam(d) ? "Tap to start (class code needed)" : "Tap to start",
                        12, true, R.color.primary_dark), Ui.lp(this, 6));
            }
            card.setOnClickListener(v -> onTap(d, status, done));
            box.addView(card, Ui.lp(this, 10));
        }
        openFromLink();
    }

    /** The student tapped "Join exam" in the e-mail: open that exam's start dialog once. */
    private void openFromLink() {
        String id = getIntent().getStringExtra("openExam");
        if (id == null || isTeacher) return;
        getIntent().removeExtra("openExam");
        for (DocumentSnapshot d : exams) {
            if (d.getId().equals(id)) { onTap(d, statusOf(d), myDone.contains(id)); return; }
        }
        Toast.makeText(this, "That exam was not found (it may have been deleted)", Toast.LENGTH_LONG).show();
    }

    private void onTap(DocumentSnapshot d, int status, boolean done) {
        if (isTeacher) { teacherMenu(d, status); return; }
        if (done) { Toast.makeText(this, "You already submitted this exam", Toast.LENGTH_SHORT).show(); return; }
        if (status == UPCOMING) {
            Long st = d.getLong("startTime");
            Toast.makeText(this, "Exam opens on " + (st == null ? "" : fmt.format(new Date(st))), Toast.LENGTH_LONG).show();
            return;
        }
        if (status == ENDED) { Toast.makeText(this, "This exam has ended", Toast.LENGTH_SHORT).show(); return; }
        Long dm = d.getLong("durationMin");
        final String rules = "\u23F1  Time: " + (dm == null ? 0 : dm) + " minutes\n"
                + "\u261D  You can take this exam only once\n"
                + "\u2714  Every answer is final - there is no Skip\n"
                + "\uD83D\uDCF5  Do not leave the app: leaving 3 times submits the exam\n"
                + "\uD83D\uDCF7  Screenshots are blocked";
        if (ClassCode.isClassExam(d)) { askClassCode(d, rules); return; }
        Dlg.sheet(this, "Start \"" + d.getString("title") + "\"?", rules,
                new String[]{"Start exam"}, new int[]{Dlg.FILLED}, true, w -> startExam(d));
    }

    private int wrongCodes = 0;
    private long codeLockUntil = 0;

    /** Class exam: the student must type the code the teacher shows in class. */
    private void askClassCode(DocumentSnapshot d, String rules) {
        if (System.currentTimeMillis() < codeLockUntil) {
            Toast.makeText(this, "Too many wrong codes. Try again in a minute.", Toast.LENGTH_LONG).show();
            return;
        }
        final com.google.android.material.textfield.TextInputLayout tl = Form.field(this, "Class code", null, InputType.TYPE_CLASS_NUMBER);
        if (tl.getEditText() != null) {
            tl.getEditText().setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(ClassCode.LENGTH)});
        }
        Dlg.form(this, "Start \"" + d.getString("title") + "\"?",
                "\uD83C\uDFEB  This is a class exam. Type the " + ClassCode.LENGTH + "-digit code your teacher shows in class.\n\n" + rules,
                tl, new String[]{"Start exam"}, new int[]{Dlg.FILLED}, true, w -> {
                    if (ClassCode.matches(d, Form.text(tl))) {
                        wrongCodes = 0;
                        startExam(d);
                        return true;
                    }
                    Anim.shake(tl);
                    if (++wrongCodes >= 5) {
                        wrongCodes = 0;
                        codeLockUntil = System.currentTimeMillis() + 60_000L;
                        Toast.makeText(this, "Too many wrong codes. Try again in a minute.", Toast.LENGTH_LONG).show();
                        return true;
                    }
                    tl.setError("Wrong code. Ask your teacher.");
                    return false;
                }, null);
    }

    private void startExam(DocumentSnapshot d) {
        final String cat = d.getString("category");
        if (cat == null) return;
        Runnable launch = () -> {
            if (QuestionBank.getAll(cat).isEmpty()) {
                Toast.makeText(this, "This subject has no questions (the teacher removed it)", Toast.LENGTH_LONG).show();
                return;
            }
            Long qc = d.getLong("questionCount"), dm = d.getLong("durationMin"), en = d.getLong("endTime");
            if (en != null && en <= System.currentTimeMillis()) {
                Toast.makeText(this, "This exam has ended", Toast.LENGTH_LONG).show();
                reload();
                return;
            }
            FirebaseUser me = FirebaseAuth.getInstance().getCurrentUser();
            Runnable go = () -> {
                if (me != null) {   // remember who joined (the teacher sees it in Exam results)
                    Map<String, Object> j = new HashMap<>();
                    j.put("examId", d.getId());
                    j.put("uid", me.getUid());
                    j.put("name", UserStore.displayName(me));
                    j.put("email", me.getEmail());
                    j.put("time", System.currentTimeMillis());
                    FirebaseFirestore.getInstance().collection("examJoins").document(d.getId() + "_" + me.getUid())
                            .set(j, com.google.firebase.firestore.SetOptions.merge());   // merge keeps the exit counter
                }
                Intent i = new Intent(this, QuizActivity.class);
                i.putExtra("category", cat);
                i.putExtra("examId", d.getId());
                i.putExtra("examTitle", d.getString("title"));
                i.putExtra("examCount", qc == null ? 0 : qc.intValue());
                i.putExtra("examMinutes", dm == null ? 30 : dm.intValue());
                i.putExtra("examEnd", en == null ? 0L : en);
                startActivity(i);
            };
            if (me == null) { go.run(); return; }
            // a student who already exited this exam twice cannot start it again (stops "look at the questions and quit" tricks)
            FirebaseFirestore.getInstance().collection("examJoins").document(d.getId() + "_" + me.getUid()).get()
                    .addOnSuccessListener(js -> {
                        Long ec = js.getLong("exitCount");
                        if (ec != null && ec >= MAX_EXITS) {
                            Toast.makeText(this, "You left this exam " + ec + " times, so you cannot start it again.", Toast.LENGTH_LONG).show();
                        } else go.run();
                    })
                    .addOnFailureListener(e -> go.run());
        };
        if (CustomSubjects.isCustom(cat)) {
            Toast.makeText(this, "Loading questions...", Toast.LENGTH_SHORT).show();
            CustomSubjects.loadQuestions(cat, launch);
        } else launch.run();
    }

    private void teacherMenu(DocumentSnapshot d, int status) {
        List<String> items = new ArrayList<>();
        items.add("\uD83D\uDCCA  View results");
        if (status == LIVE) items.add("\u23F9  End exam now");
        if (status == LIVE || status == UPCOMING) items.add("\uD83D\uDD52  Change end time");
        if (ClassCode.isClassExam(d) && status != ENDED) items.add("\uD83D\uDD11  New class code");
        items.add("\uD83D\uDDD1  Delete exam");
        Dlg.choose(this, d.getString("title"), items.toArray(new String[0]), which -> {
                    String it = items.get(which);
                    if (it.contains("View results")) {
                        Intent ri = new Intent(this, ExamResultsActivity.class);
                        ri.putExtra("examId", d.getId());
                        startActivity(ri);
                    } else if (it.contains("End exam now")) {
                        d.getReference().update("endTime", System.currentTimeMillis())
                                .addOnSuccessListener(x -> reload())
                                .addOnFailureListener(e -> FirebaseErr.show(this, "Could not end exam", e.getMessage()));
                    } else if (it.contains("New class code")) {
                        final String code = ClassCode.newCode();
                        d.getReference().update("classCodeHash", ClassCode.hash(code))
                                .addOnSuccessListener(x -> ClassCode.showToTeacher(this, d.getString("title"), code))
                                .addOnFailureListener(e -> FirebaseErr.show(this, "Could not make a new code", e.getMessage()));
                    } else if (it.contains("Change end time")) {
                        pickDateTime(System.currentTimeMillis() + 3600_000L, t -> {
                            if (t <= System.currentTimeMillis()) {
                                Toast.makeText(this, "End time must be in the future", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            d.getReference().update("endTime", t)
                                    .addOnSuccessListener(x -> reload())
                                    .addOnFailureListener(e -> FirebaseErr.show(this, "Could not change time", e.getMessage()));
                        });
                    } else {
                        Dlg.confirm(this, "Delete exam?",
                                "\"" + d.getString("title") + "\" will be deleted. Results already submitted stay.",
                                "Delete", true, () -> d.getReference().delete()
                                        .addOnSuccessListener(y -> reload())
                                        .addOnFailureListener(e -> FirebaseErr.show(this, "Could not delete exam", e.getMessage())));
                    }
                });
    }

    // ---------------------------------------------------------------- create

    private interface LongCb { void on(long v); }

    private void pickDateTime(long initial, LongCb cb) {
        final Calendar c = Calendar.getInstance();
        c.setTimeInMillis(initial);
        new DatePickerDialog(this, (v, y, m, day) ->
                new TimePickerDialog(this, (tv, h, min) -> {
                    Calendar r = Calendar.getInstance();
                    r.set(y, m, day, h, min, 0);
                    r.set(Calendar.MILLISECOND, 0);
                    cb.on(r.getTimeInMillis());
                }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show(),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** E-mails every registered student: teacher, subject, start / end time, duration, total marks and a join link. */
    private void mailStudents(String examId, Map<String, Object> m) {
        if (!SheetSync.isConfigured()) {
            Toast.makeText(this, "E-mails not sent: e-mail service is not set up yet (see SHEET_SETUP.txt)", Toast.LENGTH_LONG).show();
            return;
        }
        FirebaseFirestore.getInstance().collection("users").whereEqualTo("role", "student").get()
                .addOnSuccessListener(s -> {
                    List<String> emails = new ArrayList<>();
                    for (DocumentSnapshot d : s.getDocuments()) {
                        String e = d.getString("email");
                        if (e != null && e.contains("@")) emails.add(e);
                    }
                    if (emails.isEmpty()) return;
                    ExamMail.announce(emails, examId, (String) m.get("title"), (String) m.get("subjectName"),
                            (String) m.get("createdByName"), (Long) m.get("startTime"), (Long) m.get("endTime"),
                            ((Long) m.get("durationMin")).intValue(), ((Long) m.get("totalMarks")).intValue());
                    Toast.makeText(this, "E-mail sent to " + emails.size() + " student(s)", Toast.LENGTH_LONG).show();
                })
                .addOnFailureListener(e -> FirebaseErr.show(this, "Could not read student list for e-mail", e.getMessage()));
    }

    /** First loads the questions of the teacher's own subjects (to know which subjects really have questions). */
    private void createDialog() {
        List<CustomSubjects.Subject> cs = CustomSubjects.list();
        if (cs.isEmpty()) { showCreateDialog(); return; }
        Toast.makeText(this, "Loading subjects...", Toast.LENGTH_SHORT).show();
        final int[] left = {cs.size()};
        for (CustomSubjects.Subject sub : cs) {
            CustomSubjects.loadQuestions(sub.catId(), () -> { if (--left[0] == 0) showCreateDialog(); });
        }
    }

    private void showCreateDialog() {
        // an exam can be scheduled only for a subject that exists in the app AND has questions
        final List<QuestionBank.Category> cats = new ArrayList<>();
        for (QuestionBank.Category c : QuestionBank.categories()) if (QuestionBank.bankSize(c.id) > 0) cats.add(c);
        if (cats.isEmpty()) {
            Toast.makeText(this, "No subject with questions yet. Add a subject and its questions first.", Toast.LENGTH_LONG).show();
            return;
        }
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        List<String> names = new ArrayList<>();
        for (QuestionBank.Category c : cats) names.add(c.name + "  (" + QuestionBank.bankSize(c.id) + " questions)");
        final int[] sel = {0};
        final com.google.android.material.textfield.TextInputLayout tlCount = Form.field(this, "Number of questions",
                "Available: " + QuestionBank.bankSize(cats.get(0).id) + "  \u2022  default 20", InputType.TYPE_CLASS_NUMBER);
        final com.google.android.material.textfield.TextInputLayout tlSubject = Form.dropdown(this, "Subject", names, sel,
                () -> tlCount.setHelperText("Available: " + QuestionBank.bankSize(cats.get(sel[0]).id) + "  \u2022  default 20"));
        final com.google.android.material.textfield.TextInputLayout tlTitle = Form.field(this, "Exam title", "e.g. Unit Test 1",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        final com.google.android.material.textfield.TextInputLayout tlMin = Form.field(this, "Duration (minutes)",
                "Default 30  \u2022  the closing time is set from this automatically", InputType.TYPE_CLASS_NUMBER);
        f.addView(tlSubject);
        f.addView(tlTitle, Ui.lp(this, 8));
        f.addView(tlCount, Ui.lp(this, 8));
        f.addView(tlMin, Ui.lp(this, 8));
        f.addView(Ui.text(this, "Who can take it", 14, true, R.color.text_primary), Ui.lp(this, 16));
        final com.google.android.material.switchmaterial.SwitchMaterial swClass = new com.google.android.material.switchmaterial.SwitchMaterial(this);
        swClass.setText("\uD83C\uDFEB  Class exam (only students in the class)");
        swClass.setTextSize(15);
        f.addView(swClass, Ui.lp(this, 6));
        f.addView(Form.note(this, "ON: a " + ClassCode.LENGTH + "-digit class code is made. Show it on the board - only students who type it "
                + "can start, so students at home cannot. No e-mail is sent to students.\nOFF: every registered student can start it "
                + "and gets the e-mail."), Ui.lp(this, 2));
        f.addView(Ui.text(this, "When", 14, true, R.color.text_primary), Ui.lp(this, 16));

        // Opens = now and Closes = Opens + duration, both automatic. Tap a button to change either one yourself.
        final long[] when = {System.currentTimeMillis(), 0};
        final boolean[] startAuto = {true}, endAuto = {true};
        final int[] minutes = {30};
        MaterialButton bStart = Ui.button(this, "", true), bEnd = Ui.button(this, "", true);
        final Runnable paint = () -> {
            long s0 = startAuto[0] ? System.currentTimeMillis() : when[0];
            if (endAuto[0]) when[1] = s0 + minutes[0] * 60_000L;
            bStart.setText("\uD83D\uDFE2  Opens: " + (startAuto[0] ? "Now" : fmt.format(new Date(when[0]))));
            bEnd.setText("\uD83D\uDD34  Closes: " + fmt.format(new Date(when[1])) + (endAuto[0] ? "   (automatic)" : ""));
        };
        paint.run();
        if (tlMin.getEditText() != null) {
            tlMin.getEditText().addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) { }
                @Override public void onTextChanged(CharSequence c, int a, int b, int d) { }
                @Override public void afterTextChanged(android.text.Editable e) {
                    int m = 30;
                    try { m = Integer.parseInt(e.toString().trim()); } catch (Exception ignored) { }
                    minutes[0] = Math.max(1, Math.min(300, m));
                    endAuto[0] = true;   // a new duration sets the closing time again
                    paint.run();
                }
            });
        }
        bStart.setOnClickListener(v -> pickDateTime(startAuto[0] ? System.currentTimeMillis() : when[0], t -> {
            when[0] = t; startAuto[0] = false; endAuto[0] = true; paint.run();
        }));
        bEnd.setOnClickListener(v -> pickDateTime(when[1], t -> { when[1] = t; endAuto[0] = false; paint.run(); }));
        f.addView(bStart, Ui.lp(this, 6));
        f.addView(bEnd, Ui.lp(this, 4));
        f.addView(Form.note(this, "Example: duration 10 -> Opens now, Closes 10 minutes later. "
                + "A student who starts late gets only the time that is left before it closes."), Ui.lp(this, 6));

        Dlg.form(this, "\uD83D\uDCC5  Create exam", null, f, new String[]{"Create exam"}, new int[]{Dlg.FILLED}, true, w -> {
            QuestionBank.Category cat = cats.get(sel[0]);
            String title = Form.text(tlTitle);
            if (title.isEmpty()) title = cat.name + " Exam";
            int count = 20;
            try { count = Integer.parseInt(Form.text(tlCount)); } catch (Exception ignored) { }
            if (count < 1) count = 20;
            if (count > 100) count = 100;
            int available = QuestionBank.bankSize(cat.id);
            if (count > available) {
                Toast.makeText(this, "\"" + cat.name + "\" has only " + available + " questions. Choose " + available
                        + " or fewer, or add more questions to the subject.", Toast.LENGTH_LONG).show();
                return false;
            }
            int min = minutes[0];
            long now = System.currentTimeMillis();
            long start = startAuto[0] ? now : when[0];
            long end = endAuto[0] ? start + min * 60_000L : when[1];
            if (end <= now || end <= start) {
                Toast.makeText(this, "Closing time must be after the opening time (and in the future)", Toast.LENGTH_LONG).show();
                return false;
            }
            FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
            if (u == null) return true;
            Map<String, Object> m = new HashMap<>();
            m.put("title", title);
            m.put("category", cat.id);
            m.put("subjectName", cat.name);
            m.put("questionCount", (long) count);
            m.put("durationMin", (long) min);
            m.put("startTime", start);
            m.put("endTime", end);
            m.put("createdBy", u.getUid());
            m.put("createdByName", UserStore.displayName(u));
            m.put("createdByEmail", u.getEmail());
            m.put("totalMarks", (long) count);   // 1 mark per question
            m.put("time", now);
            final boolean classOnly = swClass.isChecked();
            final String code = classOnly ? ClassCode.newCode() : null;
            if (classOnly) {
                m.put("classOnly", true);
                m.put("classCodeHash", ClassCode.hash(code));   // only the hash is stored
            }
            final String examTitle = title;
            FirebaseFirestore.getInstance().collection("exams").add(m)
                    .addOnSuccessListener(r -> {
                        Toast.makeText(this, "Exam created", Toast.LENGTH_SHORT).show();
                        if (classOnly) ClassCode.showToTeacher(this, examTitle, code);
                        else mailStudents(r.getId(), m);
                        reload();
                    })
                    .addOnFailureListener(e -> FirebaseErr.show(this, "Could not create exam", e.getMessage()));
            return true;
        }, null);
    }
}
