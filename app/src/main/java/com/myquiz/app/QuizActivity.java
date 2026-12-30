package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {
    private List<Question> questions;
    private int index = 0, score = 0;
    private String category;
    private TextView tvProgress, tvQuestion;
    private ProgressBar pb;
    private android.widget.LinearLayout group;
    private android.widget.ScrollView scroll;
    private final RadioButton[] options = new RadioButton[4];
    private Button next, prev, skip, quit, palette;
    private boolean finished = false;
    private int[] chosen;   // the selected option of every question (exam: first tap, final), -1 = not answered yet
    private boolean isExam = false;    // exam = answer is locked at the first tap and no hint
    private Button btnHint, btnSpeak;
    private TtsHelper tts;          // practice quiz only: reads the question aloud (phone voice, no AI key)
    private boolean speaking = false;
    private TextView tvHintText;
    private int TOTAL_SECONDS = 900;   // 15 minutes for the whole quiz (an exam uses the teacher's duration)
    private String examId = "";
    private ProgressBar pbTimer;
    private TextView tvTimer;
    private android.os.CountDownTimer timer;
    private long deadline = 0, startMs = 0, totalMs = 0, fullMs = 0;   // absolute end of the attempt (ms), start, bar length, exam duration
    private boolean blinking = false;
    private com.google.firebase.firestore.ListenerRegistration examReg;
    private android.content.res.ColorStateList defTextColor;
    private final StringBuilder review = new StringBuilder();
    // wrong answers (for the Mistake Notebook) and questions answered correctly in a revision quiz
    private final ArrayList<String> mQ = new ArrayList<>(), mYour = new ArrayList<>(), mCorrect = new ArrayList<>(),
            mExpl = new ArrayList<>(), mCat = new ArrayList<>(), mTopic = new ArrayList<>(), mastered = new ArrayList<>();
    // every question, for the "Review Answers & Explanations" popup
    /** Text saved as "your answer" when a question was left unanswered (time up). */
    public static final String NO_ANSWER = "Skipped (not answered)";
    private final ArrayList<String> rQ = new ArrayList<>(), rYour = new ArrayList<>(), rCorrect = new ArrayList<>(),
            rExpl = new ArrayList<>(), rRight = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_quiz);
        category = getIntent().getStringExtra("category");
        examId = getIntent().getStringExtra("examId") == null ? "" : getIntent().getStringExtra("examId");
        // EXAM SECURITY (scheduled exams only): no screenshots / screen recording, blank preview in "recent apps".
        // Practice quizzes can be screenshotted normally.
        if (!examId.isEmpty()) {
            getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE,
                    android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
        int examCount = getIntent().getIntExtra("examCount", 0);
        int examMinutes = getIntent().getIntExtra("examMinutes", 0);
        long examEnd = getIntent().getLongExtra("examEnd", 0);
        if (examMinutes > 0 && examEnd > 0 && examEnd <= System.currentTimeMillis()) {
            Toast.makeText(this, "This exam has already ended", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        if (examMinutes > 0) {
            fullMs = examMinutes * 60_000L;
            TOTAL_SECONDS = examMinutes * 60;
            if (examEnd > 0) {   // the exam window closing also ends the attempt
                long left = (examEnd - System.currentTimeMillis()) / 1000;
                if (left < TOTAL_SECONDS) TOTAL_SECONDS = (int) Math.max(30, left);
            }
        }
        questions = QuestionBank.REVISION.equals(category)
                ? new ArrayList<>(QuestionBank.revisionSet) : QuestionBank.get(category, examCount);
        String exTitle = getIntent().getStringExtra("examTitle");
        setTitle(exTitle != null && !exTitle.isEmpty() ? exTitle : QuestionBank.nameOf(category));
        if (questions.isEmpty()) {
            Toast.makeText(this, "No questions in this quiz", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        tvProgress = findViewById(R.id.tvProgress);
        tvQuestion = findViewById(R.id.tvQuestion);
        pb = findViewById(R.id.pbQuiz);
        pb.setMax(questions.size());
        pbTimer = findViewById(R.id.pbTimer);
        tvTimer = findViewById(R.id.tvTimer);
        pbTimer.setMax(TOTAL_SECONDS * 10);
        group = findViewById(R.id.rgOptions);
        scroll = findViewById(R.id.svQuiz);
        options[0] = findViewById(R.id.rb0);
        options[1] = findViewById(R.id.rb1);
        options[2] = findViewById(R.id.rb2);
        options[3] = findViewById(R.id.rb3);
        next = findViewById(R.id.btnNext);
        prev = findViewById(R.id.btnPrev);
        isExam = !examId.isEmpty();
        btnHint = findViewById(R.id.btnHint);
        btnSpeak = findViewById(R.id.btnSpeak);
        btnSpeak.setVisibility(isExam ? View.GONE : View.VISIBLE);   // no audio in an exam
        btnSpeak.setOnClickListener(v -> toggleSpeak());
        tvHintText = findViewById(R.id.tvHintText);
        btnHint.setOnClickListener(v -> {
            tvHintText.setText("\uD83D\uDCA1 Hint:  " + hintFor(questions.get(index)));
            Anim.fadeIn(tvHintText, 0);
            tvHintText.setVisibility(View.VISIBLE);
            btnHint.setVisibility(View.GONE);
        });
        chosen = new int[questions.size()];
        java.util.Arrays.fill(chosen, -1);
        defTextColor = options[0].getTextColors();

        // Exam: the first tap is final. Practice: only ONE option is selected at a time and it can be changed any time.
        for (int i = 0; i < 4; i++) {
            final int k = i;
            options[i].setOnClickListener(v -> choose(k));
        }

        skip = findViewById(R.id.btnSkip);
        quit = findViewById(R.id.btnQuit);
        palette = findViewById(R.id.btnPalette);
        // Exam: no Skip, no question grid (nothing to jump around with), no hint. Every question must be answered in order.
        if (isExam) {
            skip.setVisibility(View.GONE);
            palette.setVisibility(View.GONE);
        }
        show(true);

        prev.setOnClickListener(v -> {
            if (index > 0) { index--; show(false); }
        });

        skip.setOnClickListener(v -> {
            if (index < questions.size() - 1) { index++; show(true); } else tryFinish();
        });

        next.setOnClickListener(v -> {
            if (chosen[index] == -1) {
                Anim.shake(next);
                Toast.makeText(this, isExam ? "Select an answer to continue" : "Select an option, or tap Skip", Toast.LENGTH_SHORT).show();
                return;
            }
            if (index < questions.size() - 1) { index++; show(true); } else tryFinish();
        });

        quit.setOnClickListener(v -> confirmExit());
        palette.setOnClickListener(v -> showPalette());

        startTimer();
        watchExam();
        if (isExam) {
            Toast.makeText(this, "Exam: " + (TOTAL_SECONDS / 60) + " min. Do not leave the app: leaving "
                    + MAX_LEAVES + " times submits the exam.", Toast.LENGTH_LONG).show();
        }
    }

    /** Last question done: ask first (always in an exam, or when something is unanswered), then submit. */
    private void tryFinish() {
        int left = 0;
        for (int c : chosen) if (c < 0) left++;
        final int answered = chosen.length - left;
        String summary = "You answered " + answered + " of " + chosen.length + " questions.";
        if (left > 0) {
            summary += "\n" + left + (left == 1 ? " question is" : " questions are") + " not answered and will get 0 marks.";
        }
        if (isExam) {
            dlg = Dlg.sheet(this, "Submit exam?", summary + "\n\nYou cannot change your answers after submitting.",
                    new String[]{"Submit exam", "Go back"}, new int[]{Dlg.FILLED, Dlg.OUTLINED}, false, w -> {
                        if (w == 0) finishQuiz();
                    });
        } else if (left > 0) {
            dlg = Dlg.sheet(this, "Submit quiz now?", summary,
                    new String[]{"Go back and answer", "Submit now"}, new int[]{Dlg.FILLED, Dlg.OUTLINED}, false, w -> {
                        if (w == 1) { finishQuiz(); return; }
                        for (int i = 0; i < chosen.length; i++) {
                            if (chosen[i] < 0) { boolean fwd = i > index; index = i; show(fwd); break; }
                        }
                    });
        } else {
            finishQuiz();
        }
    }

    /** The Exit button: leave without submitting (for example a wrong subject was chosen). */
    private void confirmExit() {
        if (finished) return;
        String msg = isExam
                ? "Your answers will NOT be saved or submitted. You can open the exam again only while it is open, "
                + "and an exam can be exited at most 2 times."
                : "Your answers so far will be lost.";
        dlg = Dlg.sheet(this, isExam ? "Exit the exam?" : "Exit the quiz?", msg,
                new String[]{"Continue", "Exit"}, new int[]{Dlg.FILLED, Dlg.DANGER}, false, w -> {
                    if (w == 1) exitNow();
                });
    }

    private void exitNow() {
        finished = true;                 // leaving on purpose is not counted as "leaving the app"
        if (timer != null) timer.cancel();
        if (isExam) recordExamExit();
        finish();
    }

    /** Best effort: the teacher can see who left an exam; ExamsActivity stops a student who exited twice. */
    private void recordExamExit() {
        com.google.firebase.auth.FirebaseUser u = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        if (u == null || examId.isEmpty()) return;
        java.util.Map<String, Object> m = new java.util.HashMap<>();
        m.put("examId", examId);
        m.put("uid", u.getUid());
        m.put("exitCount", com.google.firebase.firestore.FieldValue.increment(1));
        m.put("lastExit", System.currentTimeMillis());
        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("examJoins")
                .document(examId + "_" + u.getUid()).set(m, com.google.firebase.firestore.SetOptions.merge());
    }

    /** Grid of all question numbers: filled = answered, ring = current. Tap a number to jump to it. */
    private void showPalette() {
        final int cols = 5;
        android.widget.GridLayout g = new android.widget.GridLayout(this);
        g.setColumnCount(cols);
        int size = Ui.dp(this, 44), mg = Ui.dp(this, 4);
        final AlertDialog[] h = new AlertDialog[1];
        int primaryText = androidx.core.content.ContextCompat.getColor(this, R.color.text_primary);
        int answered = 0;
        for (int i = 0; i < questions.size(); i++) {
            final int k = i;
            boolean done = chosen[i] >= 0, cur = i == index;
            if (done) answered++;
            TextView t = new TextView(this);
            t.setText(String.valueOf(i + 1));
            t.setGravity(android.view.Gravity.CENTER);
            t.setTextSize(15);
            t.setTypeface(null, android.graphics.Typeface.BOLD);
            t.setBackgroundResource(cur ? R.drawable.bg_palette_current : done ? R.drawable.bg_palette_done : R.drawable.bg_palette_todo);
            t.setTextColor(done && !cur ? 0xFFFFFFFF : primaryText);
            android.widget.GridLayout.LayoutParams lp = new android.widget.GridLayout.LayoutParams();
            lp.width = size;
            lp.height = size;
            lp.setMargins(mg, mg, mg, mg);
            t.setOnClickListener(v -> {
                if (h[0] != null) h[0].dismiss();
                if (k != index) { boolean fwd = k > index; index = k; show(fwd); }
            });
            g.addView(t, lp);
        }
        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        int p = Ui.dp(this, 16);
        root.setPadding(p, Ui.dp(this, 8), p, 0);
        root.addView(Ui.text(this, answered + " of " + questions.size() + " answered   \u2022   filled = answered, ring = you are here",
                12, false, R.color.text_secondary));
        root.addView(g, Ui.lp(this, 10));
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.addView(root);
        AlertDialog d = new AlertDialog.Builder(this).setTitle("All questions").setView(sv)
                .setPositiveButton("Close", null).create();
        h[0] = d;
        d.show();
        dlg = d;
    }

    /** Saves the answer of question number qi (selected = -1 means no answer). */
    private void record(int qi, int selected) {
        Question q = questions.get(qi);
        String yourText = selected < 0 ? NO_ANSWER : q.options[selected];
        boolean right = selected == q.correct;
        rQ.add(q.text);
        rYour.add(yourText);
        rCorrect.add(q.options[q.correct]);
        rExpl.add(q.explanation == null ? "" : q.explanation);
        rRight.add(right ? "1" : "0");
        if (right) {
            score++;
            mastered.add(q.text);
        } else {
            mQ.add(q.text);
            mYour.add(yourText);
            mCorrect.add(q.options[q.correct]);
            mExpl.add(q.explanation == null ? "" : q.explanation);
            mTopic.add(q.topic == null ? "" : q.topic);
        }
        review.append("Q").append(qi + 1).append(". ").append(q.text).append("\n")
                .append(right ? "✅ " : "❌ ").append("Your answer: ").append(yourText).append("\n");
        if (!right) review.append("✔ Correct answer: ").append(q.options[q.correct]).append("\n");
        review.append("ℹ ").append(q.explanation).append("\n\n");
    }

    /** Marks all answers and opens the result screen. */
    private void finishQuiz() {
        if (finished) return;
        finished = true;
        if (timer != null) timer.cancel();
        for (int qi = 0; qi < questions.size(); qi++) record(qi, chosen[qi]);
        Intent i = new Intent(this, ResultActivity.class);
        i.putExtra("category", category);
        i.putExtra("examId", examId);
        i.putExtra("examTitle", getIntent().getStringExtra("examTitle"));
        i.putExtra("score", score);
        i.putExtra("total", questions.size());
        i.putExtra("elapsed", startMs == 0 ? 0L : (System.currentTimeMillis() - startMs) / 1000);
        i.putExtra("review", review.toString());
        i.putStringArrayListExtra("rQ", rQ);
        i.putStringArrayListExtra("rYour", rYour);
        i.putStringArrayListExtra("rCorrect", rCorrect);
        i.putStringArrayListExtra("rExpl", rExpl);
        i.putStringArrayListExtra("rRight", rRight);
        i.putStringArrayListExtra("mQ", mQ);
        i.putStringArrayListExtra("mYour", mYour);
        i.putStringArrayListExtra("mCorrect", mCorrect);
        i.putStringArrayListExtra("mExpl", mExpl);
        i.putStringArrayListExtra("mTopic", mTopic);
        i.putStringArrayListExtra("mastered", mastered);
        startActivity(i);
        finish();
    }

    /** Time is over: whatever is chosen so far is submitted, the rest count as unanswered. */
    private void autoSubmit() {
        if (finished) return;
        if (!resumed) { pendingSubmit = true; return; }   // screen is not in front: submit as soon as it comes back
        Toast.makeText(this, isExam ? "Exam time is over. Your exam has been submitted." : "Time's up! Quiz submitted", Toast.LENGTH_LONG).show();
        finishQuiz();
    }

    private void show(boolean forward) {
        stopSpeak();
        Question q = questions.get(index);
        tvProgress.setText("Question " + (index + 1) + " / " + questions.size() + "  •  " + q.topic);
        pb.setProgress(index + 1);
        tvQuestion.setText(q.text);
        for (int i = 0; i < 4; i++) options[i].setText(q.options[i]);
        next.setText(index == questions.size() - 1 ? (isExam ? "Submit exam" : "Submit quiz") : "Next");
        tvHintText.setVisibility(View.GONE);
        btnHint.setVisibility(isExam ? View.GONE : View.VISIBLE);   // no hints during an exam
        btnHint.setText("\uD83D\uDCA1 Show hint");
        prev.setVisibility(index == 0 ? View.INVISIBLE : View.VISIBLE);
        paint();
        scroll.scrollTo(0, 0);
        if (isExam) examEnter(); else Anim.slideIn(scroll.getChildAt(0), forward);
    }

    /** Exam only: question comes from the left, option 1 from the right, option 2 from the left, option 3 from the right, option 4 from the left. */
    private void examEnter() {
        float w = getResources().getDisplayMetrics().widthPixels;
        View[] v = {(View) tvQuestion.getParent(), options[0], options[1], options[2], options[3]};
        for (int i = 0; i < v.length; i++) {
            boolean fromLeft = i % 2 == 0;   // 0 question: left, 1: right, 2: left, 3: right, 4: left
            v[i].animate().cancel();
            v[i].setAlpha(0f);
            v[i].setTranslationX(fromLeft ? -w : w);
            v[i].animate().translationX(0f).alpha(1f).setStartDelay(i * 90L).setDuration(380)
                    .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).start();
        }
    }

    /** Practice only: read the question and its options aloud with the phone's own voice. */
    private void toggleSpeak() {
        if (isExam) return;
        if (speaking) { stopSpeak(); return; }
        if (tts == null) tts = new TtsHelper(this);
        Question q = questions.get(index);
        StringBuilder sb = new StringBuilder(q.text).append(". ");
        for (int i = 0; i < q.options.length; i++)
            sb.append("Option ").append((char) ('A' + i)).append(". ").append(q.options[i]).append(". ");
        speaking = true;
        btnSpeak.setText("\u23F9 Stop");
        tts.speak(sb.toString(), new TtsHelper.Listener() {
            @Override public void done() { speaking = false; btnSpeak.setText("\uD83D\uDD0A Listen"); }
            @Override public void error() {
                speaking = false;
                btnSpeak.setText("\uD83D\uDD0A Listen");
                Toast.makeText(QuizActivity.this, "Voice is not available on this phone", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void stopSpeak() {
        speaking = false;
        if (tts != null) tts.stop();
        if (btnSpeak != null) btnSpeak.setText("\uD83D\uDD0A Listen");
    }

    /** An option was tapped. */
    private void choose(int k) {
        Question q = questions.get(index);
        if (isExam) {
            if (chosen[index] >= 0) { paint(); return; }   // exam: the first tap is final, even after Back / Next
        } else if (chosen[index] == k) { paint(); return; }   // practice: same option again, nothing changes
        chosen[index] = k;                                   // practice: replaces the earlier choice
        if (isExam) { paint(); Anim.bounce(options[k]); return; }   // exam: never show right / wrong while it is running
        if (k == q.correct) { Feedback.correct(this); paint(); Anim.bounce(options[k]); }
        else { Feedback.wrong(this); paint(); Anim.shake(options[k]); }
    }

    /** A hint written by the teacher, otherwise one made from the right answer. */
    private String hintFor(Question q) {
        if (q.hint != null && !q.hint.trim().isEmpty()) return q.hint.trim();
        String a = q.options[q.correct].trim();
        if (a.isEmpty()) return "Think about the key words in the question.";
        return "The answer starts with \"" + a.substring(0, 1).toUpperCase() + "\" and has " + a.length() + " characters.";
    }

    /** Draws the current question. Exam: chosen option is locked, right = green. Practice: only the selected option is
     *  coloured (green = right, red = wrong) and another option can be chosen at any time. */
    private void paint() {
        Question q = questions.get(index);
        boolean answered = chosen[index] >= 0;
        skip.setEnabled(!answered);
        for (int i = 0; i < 4; i++) {
            options[i].setChecked(i == chosen[index]);
            // practice: \u2714 for the right answer, \u2718 for a wrong one (exam: nothing is shown)
            String mark = !isExam && i == chosen[index] ? (i == q.correct ? "\u2714  " : "\u2718  ") : "";
            options[i].setText(mark + q.options[i]);
            options[i].setClickable(isExam ? !answered : true);
            if (isExam) {
                // the answer is locked and only marked as "selected" - the right answer is NOT shown during the exam
                if (answered && i == chosen[index]) {
                    tint(options[i], androidx.core.content.ContextCompat.getColor(this, R.color.tint_bg),
                            androidx.core.content.ContextCompat.getColor(this, R.color.primary),
                            androidx.core.content.ContextCompat.getColor(this, R.color.text_primary));
                } else { options[i].setBackground(null); options[i].setTextColor(defTextColor); }
            } else {
                if (i == chosen[index] && i == q.correct) tint(options[i], 0xFFD1FAE5, 0xFF10B981, 0xFF065F46);
                else if (i == chosen[index]) tint(options[i], 0xFFFEE2E2, 0xFFEF4444, 0xFF991B1B);
                else { options[i].setBackground(null); options[i].setTextColor(defTextColor); }
            }
        }
    }

    /** One countdown for the whole quiz (practice 15 min, exam = teacher's duration). At zero the quiz is submitted automatically. */
    private void startTimer() {
        startMs = System.currentTimeMillis();
        totalMs = TOTAL_SECONDS * 1000L;
        deadline = startMs + totalMs;
        pbTimer.setMax((int) (totalMs / 100));
        runTimer();
    }

    /** (Re)starts the countdown towards the absolute 'deadline'. Also used when the teacher changes the exam end time. */
    private void runTimer() {
        if (timer != null) timer.cancel();
        long left = deadline - System.currentTimeMillis();
        if (left <= 0) { pbTimer.setProgress(0); tvTimer.setText("\u23F1 0:00"); autoSubmit(); return; }
        timer = new android.os.CountDownTimer(left, 100) {
            @Override public void onTick(long ms) {
                pbTimer.setProgress((int) Math.min(pbTimer.getMax(), ms / 100));
                long sec = (ms + 999) / 1000;
                tvTimer.setText(String.format(java.util.Locale.US, "\u23F1 %d:%02d", sec / 60, sec % 60));
                int c = ms > totalMs * 0.5 ? 0xFF10B981 : ms > totalMs * 0.2 ? 0xFFD9A441 : 0xFFEF4444;
                pbTimer.setProgressTintList(android.content.res.ColorStateList.valueOf(c));
                tvTimer.setTextColor(ms <= 60_000 ? 0xFFEF4444 : androidx.core.content.ContextCompat.getColor(QuizActivity.this, R.color.text_secondary));
                if (ms <= 60_000 && !blinking) { blinking = true; Anim.pulse(tvTimer); }   // last minute: the timer blinks
            }
            @Override public void onFinish() {
                pbTimer.setProgress(0);
                tvTimer.setText("\u23F1 0:00");
                autoSubmit();
            }
        }.start();
    }

    /**
     * Exam only: follows the exam in the database. If the teacher presses "End exam now" (or shortens the end time)
     * every running attempt is submitted automatically at that moment; if the end time is moved later, the student
     * can use the rest of his own duration.
     */
    private void watchExam() {
        if (!isExam || fullMs <= 0) return;
        examReg = com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("exams").document(examId)
                .addSnapshotListener((snap, err) -> {
                    if (snap == null || !snap.exists() || finished) return;
                    Long en = snap.getLong("endTime");
                    if (en == null) return;
                    long nd = Math.min(startMs + fullMs, en);
                    if (nd == deadline) return;
                    deadline = nd;
                    totalMs = Math.max(totalMs, deadline - startMs);
                    pbTimer.setMax((int) (totalMs / 100));
                    runTimer();
                });
    }

    /** Back key: previous question; on the first question ask before quitting (progress would be lost). */
    @Override
    public void onBackPressed() {
        if (finished) { super.onBackPressed(); return; }
        if (index > 0) { index--; show(false); return; }
        confirmExit();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.shutdown(); tts = null; }
        if (timer != null) timer.cancel();
        if (examReg != null) examReg.remove();
        uiHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // ------------------------------------------------------------------ EXAM SECURITY
    private static final int MAX_LEAVES = 3;          // 3rd time the student leaves the app -> quiz is submitted
    private final android.os.Handler uiHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private boolean armed = false, away = false, resumed = false, pendingSubmit = false;
    private int leaves = 0;
    private AlertDialog dlg;   // the quiz's own dialogs (quit / warning) must not count as "leaving"

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (pendingSubmit && !finished) { pendingSubmit = false; autoSubmit(); }
        else if (!finished && deadline > 0 && System.currentTimeMillis() >= deadline) runTimer();   // time ran out while away
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSpeak();
        resumed = false;
        markAway();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (finished) return;
        if (hasFocus) {
            if (away) { away = false; onReturned(); }
            else if (!armed) uiHandler.postDelayed(() -> armed = true, 1500);   // ignore the focus flicker at start
        } else if (dlg == null || !dlg.isShowing()) {
            markAway();       // notification bar, another app on top, split screen ...
        }
    }

    /** The student left the quiz screen (Home, another app, notification bar ...). Counted once per leave. */
    private void markAway() {
        if (!isExam || !armed || finished || away) return;   // only a scheduled exam counts leaving the app
        away = true;
        leaves++;
    }

    private void onReturned() {
        if (finished) return;
        if (leaves >= MAX_LEAVES) {
            Toast.makeText(this, "You left the exam " + leaves + " times. Quiz submitted.", Toast.LENGTH_LONG).show();
            finishQuiz();
            return;
        }
        dlg = new AlertDialog.Builder(this)
                .setTitle("\u26A0 Warning " + leaves + " / " + MAX_LEAVES)
                .setMessage("Leaving the exam is not allowed. If you leave " + MAX_LEAVES
                        + " times your quiz is submitted automatically.")
                .setCancelable(false)
                .setPositiveButton("Continue exam", null)
                .show();
    }

    private void tint(RadioButton rb, int fill, int stroke, int textColor) {
        float d = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(fill);
        g.setStroke((int) (2 * d), stroke);
        g.setCornerRadius(10 * d);
        rb.setBackground(g);
        rb.setTextColor(textColor);
    }
}
