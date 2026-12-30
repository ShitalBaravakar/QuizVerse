package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** "Assessment Passed!" screen: score card, correct / wrong / skipped, certificate, review, AI coach. */
public class ResultActivity extends BaseNavActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_result);
        AnimatedBackground.attach(this);
        String category = getIntent().getStringExtra("category");
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        float pct = total == 0 ? 0 : score * 100f / total;
        int percent = Math.round(pct);
        // skipped = left unanswered (time up); wrong = answered but incorrect
        ArrayList<String> yourAll = getIntent().getStringArrayListExtra("rYour");
        int skipped = 0;
        if (yourAll != null) for (String s : yourAll) if (QuizActivity.NO_ANSWER.equals(s)) skipped++;
        int wrong = Math.max(0, total - score - skipped);
        long time = System.currentTimeMillis();

        findViewById(R.id.tvTitle).setVisibility(android.view.View.GONE); // no "Assessment Passed!" text
        ((TextView) findViewById(R.id.tvCategory)).setText(QuestionBank.nameOf(category));
        TextView tvScore = findViewById(R.id.tvScore);
        android.animation.ValueAnimator countUp = android.animation.ValueAnimator.ofInt(0, score);
        countUp.setDuration(900);
        countUp.addUpdateListener(a -> tvScore.setText(a.getAnimatedValue() + " / " + total));
        countUp.start();
        // every result gets the same big celebration and the success sound
        ConfettiView.show(this, percent);
        Feedback.correct(this);

        // medal pops in with a bounce, then keeps a gentle "breathing" pulse
        final android.view.View medal = findViewById(R.id.ivMedal);
        medal.setScaleX(0f);
        medal.setScaleY(0f);
        medal.setRotation(-25f);
        medal.animate().scaleX(1f).scaleY(1f).rotation(0f).setStartDelay(150).setDuration(700)
                .setInterpolator(new android.view.animation.OvershootInterpolator(2.2f))
                .withEndAction(() -> {
                    android.animation.ObjectAnimator px = android.animation.ObjectAnimator.ofFloat(medal, "scaleX", 1f, 1.08f, 1f);
                    android.animation.ObjectAnimator py = android.animation.ObjectAnimator.ofFloat(medal, "scaleY", 1f, 1.08f, 1f);
                    px.setRepeatCount(android.animation.ValueAnimator.INFINITE);
                    py.setRepeatCount(android.animation.ValueAnimator.INFINITE);
                    px.setDuration(1600); py.setDuration(1600);
                    px.start(); py.start();
                }).start();
        ((TextView) findViewById(R.id.tvAccuracy)).setText(String.format(Locale.US, "%.1f%% Accuracy", pct));
        styleHero(percent);
        // accuracy as a glowing gold ring (same look as the Study Progress ring)
        android.widget.LinearLayout hero = findViewById(R.id.heroResult);
        RingView ring = new RingView(this);
        ring.setBig();
        ring.setLabel("Accuracy");
        android.widget.LinearLayout.LayoutParams rlp = new android.widget.LinearLayout.LayoutParams(
                (int) (170 * getResources().getDisplayMetrics().density), (int) (170 * getResources().getDisplayMetrics().density));
        rlp.topMargin = (int) (12 * getResources().getDisplayMetrics().density);
        rlp.bottomMargin = (int) (6 * getResources().getDisplayMetrics().density);
        hero.addView(ring, 1, rlp);
        findViewById(R.id.tvAccuracy).setVisibility(android.view.View.GONE);
        ring.setPercent(percent);
        long elapsed = getIntent().getLongExtra("elapsed", 0L);
        ((TextView) findViewById(R.id.tvMeta)).setText(total + " questions"
                + (elapsed > 0 ? "  \u2022  Time taken " + (elapsed >= 60 ? (elapsed / 60) + "m " + (elapsed % 60) + "s" : elapsed + "s") : ""));
        ((TextView) findViewById(R.id.tvCorrect)).setText(String.valueOf(score));
        ((TextView) findViewById(R.id.tvWrong)).setText(String.valueOf(wrong));
        ((TextView) findViewById(R.id.tvSkipped)).setText(String.valueOf(skipped));
        findViewById(R.id.boxCorrect).setOnClickListener(v -> showList(MODE_CORRECT));
        findViewById(R.id.boxWrong).setOnClickListener(v -> showList(MODE_WRONG));
        findViewById(R.id.boxSkipped).setOnClickListener(v -> showList(MODE_SKIPPED));

        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        String name = UserStore.displayName(u);
        if (u != null) {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            Map<String, Object> data = new HashMap<>();
            data.put("uid", u.getUid());
            data.put("name", name);
            data.put("email", u.getEmail());
            data.put("category", category);
            String examId = getIntent().getStringExtra("examId");
            if (examId != null && !examId.isEmpty()) data.put("examId", examId);   // result of a scheduled exam
            data.put("score", score);
            data.put("total", total);
            data.put("percent", percent);
            data.put("time", time);
            db.collection("results").add(data)
                    .addOnSuccessListener(ref -> {
                        SheetSync.push(ref.getId(), name, u.getEmail(), category, score, total, percent, time);
                        if (examId != null && !examId.isEmpty()) {
                            mailCertificate(u.getEmail(), name, category, score, total, time);
                            mailTeacher(examId, name, u.getEmail(), score, total);
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Could not save result", Toast.LENGTH_SHORT).show());
            saveMistakes(db, u.getUid(), category, time);
            if (!QuestionBank.REVISION.equals(category)) {
                Map<String, Object> lb = new HashMap<>();
                lb.put("uid", u.getUid());
                lb.put("name", name);
                lb.put("points", com.google.firebase.firestore.FieldValue.increment(score));
                lb.put("percentSum", com.google.firebase.firestore.FieldValue.increment(percent));
                lb.put("attempts", com.google.firebase.firestore.FieldValue.increment(1));
                db.collection("leaderboard").document(u.getUid())
                        .set(lb, com.google.firebase.firestore.SetOptions.merge());
            }
            StreakStore.record(u.getUid(), st -> {
                if (st >= 2) Toast.makeText(this, "\uD83D\uDD25 " + st + "-day streak!", Toast.LENGTH_LONG).show();
            });
        }

        findViewById(R.id.btnCertificate).setOnClickListener(v -> {
            Intent i = new Intent(this, CertificateActivity.class);
            String exId = getIntent().getStringExtra("examId");
            i.putExtra("exam", exId != null && !exId.isEmpty());
            i.putExtra("name", name);
            i.putExtra("category", category);
            i.putExtra("score", score);
            i.putExtra("total", total);
            i.putExtra("time", time);
            i.putExtra("uid", u == null ? "" : u.getUid());
            startActivity(i);
        });

        findViewById(R.id.btnReview).setOnClickListener(v -> showList(MODE_ALL));

        findViewById(R.id.btnCoach).setOnClickListener(v ->
                startActivity(new Intent(this, AiCoachActivity.class)));

        findViewById(R.id.btnHome).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    /** After a scheduled exam the certificate goes straight to the student's e-mail (normal quizzes: download in the app). */
    private void mailCertificate(String email, String name, String category, int score, int total, long time) {
        if (email == null || email.isEmpty() || !SheetSync.isConfigured()) return;
        String t = getIntent().getStringExtra("examTitle");
        final String examTitle = t == null || t.isEmpty() ? QuestionBank.nameOf(category) : t;
        new Thread(() -> {
            try {
                android.graphics.Bitmap bm = CertificateGenerator.create(this, name, QuestionBank.nameOf(category), score, total, time, true);
                java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
                bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, bo);
                ExamMail.certificate(email, name, examTitle, QuestionBank.nameOf(category), score, total, bo.toByteArray());
            } catch (Exception ignored) { }
        }).start();
    }

    /** The teacher who scheduled the exam is told (by e-mail) that this student has submitted. */
    private void mailTeacher(String examId, String studentName, String studentEmail, int score, int total) {
        if (!SheetSync.isConfigured() || !SheetSync.MAIL_TEACHER_ON_SUBMIT) return;
        FirebaseFirestore.getInstance().collection("exams").document(examId).get().addOnSuccessListener(d -> {
            String to = d.getString("createdByEmail");
            String title = d.getString("title");
            if (to == null || to.isEmpty()) return;
            ExamMail.teacherAlert(to, studentName, studentEmail == null ? "" : studentEmail, title == null ? "Exam" : title, score, total);
        });
    }

    /** Rounded box with a coloured border (dp radius / width). */
    private android.graphics.drawable.GradientDrawable box(int fill, int stroke, int radiusDp, int widthDp) {
        float dd = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(radiusDp * dd);
        g.setStroke((int) (widthDp * dd), stroke);
        return g;
    }

    private static final int MODE_ALL = 0, MODE_CORRECT = 1, MODE_WRONG = 2, MODE_SKIPPED = 3;

    /**
     * Popup with one card per question. MODE_ALL = "Review Answers & Explanations";
     * MODE_CORRECT / MODE_WRONG / MODE_SKIPPED = only that group (opened by tapping the Correct / Wrong / Skipped boxes).
     */
    private void showList(int mode) {
        ArrayList<String> q = getIntent().getStringArrayListExtra("rQ");
        ArrayList<String> your = getIntent().getStringArrayListExtra("rYour");
        ArrayList<String> correct = getIntent().getStringArrayListExtra("rCorrect");
        ArrayList<String> expl = getIntent().getStringArrayListExtra("rExpl");
        ArrayList<String> right = getIntent().getStringArrayListExtra("rRight");
        float d = getResources().getDisplayMetrics().density;
        int p = (int) (16 * d);
        int textMain = androidx.core.content.ContextCompat.getColor(this, R.color.text_primary);
        int textSub = androidx.core.content.ContextCompat.getColor(this, R.color.text_secondary);

        android.widget.LinearLayout root = new android.widget.LinearLayout(this);
        root.setOrientation(android.widget.LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.bg_gradient);
        root.setPadding(p, p, p, p);
        int count = 0;
        if (q != null && your != null && correct != null && expl != null && right != null) {
            for (int i = 0; i < q.size(); i++) {
                boolean ok = "1".equals(right.get(i));
                boolean skip = QuizActivity.NO_ANSWER.equals(your.get(i));
                boolean show = mode == MODE_ALL
                        || (mode == MODE_CORRECT && ok)
                        || (mode == MODE_SKIPPED && skip)
                        || (mode == MODE_WRONG && !ok && !skip);
                if (!show) continue;
                count++;
                android.widget.LinearLayout c = new android.widget.LinearLayout(this);
                c.setOrientation(android.widget.LinearLayout.VERTICAL);
                final int st = ok ? 0xFF10B981 : skip ? 0xFFA89F8E : 0xFFEF4444;   // green / grey / red
                if (skip) c.setBackgroundResource(R.drawable.bg_card);
                else c.setBackground(box(ok ? 0xFF0E2B2A : 0xFF2D1220, st, 16, 2));      // wrong answers: red card
                c.setPadding(p, p, p, p);
                android.widget.LinearLayout.LayoutParams lp = new android.widget.LinearLayout.LayoutParams(
                        android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = (int) (12 * d);
                root.addView(c, lp);
                c.addView(line("Question " + (i + 1) + ":", 16, 0xFFE8B84D, false));
                c.addView(line(ok ? "\u2713 Correct" : skip ? "\u2022 Skipped" : "\u2717 Wrong", 14, st, true));
                TextView qt = line(q.get(i), 18, textMain, false);
                qt.setPadding(0, (int) (4 * d), 0, (int) (10 * d));
                c.addView(qt);
                if (mode == MODE_CORRECT) {
                    c.addView(line("Answer: " + correct.get(i), 16, 0xFF10B981, true));
                } else {
                    c.addView(line("Your Answer: " + (skip ? "Not answered" : your.get(i)), 16,
                            ok ? 0xFF10B981 : skip ? textSub : 0xFFFF5A5A, true));
                    c.addView(line("Correct Answer: " + correct.get(i), 16, 0xFF10B981, true));
                }
                String e = expl.get(i);
                if (e != null && !e.isEmpty()) {
                    TextView ex = line("Explanation: " + e, 15, textMain, false);
                    if (skip) ex.setBackgroundResource(R.drawable.bg_explain);
                    else ex.setBackground(box(ok ? 0xFF10332B : 0xFF3A1620, st, 16, 2));   // wrong: red explanation box
                    ex.setPadding(p, (int) (10 * d), p, (int) (10 * d));
                    android.widget.LinearLayout.LayoutParams ep = new android.widget.LinearLayout.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
                    ep.topMargin = (int) (10 * d);
                    c.addView(ex, ep);
                }
            }
        }
        String title;
        switch (mode) {
            case MODE_CORRECT: title = "Correct answers (" + count + ")"; break;
            case MODE_WRONG: title = "Wrong answers (" + count + ")"; break;
            case MODE_SKIPPED: title = "Skipped questions (" + count + ")"; break;
            default: title = "Review Answers & Explanations";
        }
        if (count == 0) {
            TextView none = line(mode == MODE_CORRECT ? "No correct answers in this quiz."
                    : mode == MODE_WRONG ? "No wrong answers. Great job!"
                    : mode == MODE_SKIPPED ? "No skipped questions."
                    : "Nothing to review.", 16, textSub, false);
            none.setGravity(android.view.Gravity.CENTER);
            none.setPadding(0, p, 0, p);
            root.addView(none);
        }
        android.widget.ScrollView sv = new android.widget.ScrollView(this);
        sv.addView(root);
        AlertDialog reviewDlg = new AlertDialog.Builder(this).setTitle(title).setView(sv)
                .setPositiveButton("Done", null).create();
        // exam answers only: dialogs are separate windows, so they need the screenshot block too
        String exId = getIntent().getStringExtra("examId");
        if (exId != null && !exId.isEmpty() && reviewDlg.getWindow() != null) {
            reviewDlg.getWindow().setFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE,
                    android.view.WindowManager.LayoutParams.FLAG_SECURE);
        }
        reviewDlg.show();
    }

    private TextView line(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    /** Wrong answers go to the Mistake Notebook; in a revision quiz, correct answers become "mastered". */
    private void saveMistakes(FirebaseFirestore db, String uid, String category, long time) {
        CollectionReference col = db.collection("mistakes");
        boolean revision = QuestionBank.REVISION.equals(category);
        if (revision) {
            ArrayList<String> ok = getIntent().getStringArrayListExtra("mastered");
            if (ok == null) return;
            for (String text : ok) {
                col.whereEqualTo("uid", uid).whereEqualTo("question", text).get().addOnSuccessListener(snap ->
                        snap.getDocuments().forEach(d -> d.getReference().update("mastered", true)));
            }
            return;
        }
        ArrayList<String> q = getIntent().getStringArrayListExtra("mQ");
        ArrayList<String> your = getIntent().getStringArrayListExtra("mYour");
        ArrayList<String> correct = getIntent().getStringArrayListExtra("mCorrect");
        ArrayList<String> expl = getIntent().getStringArrayListExtra("mExpl");
        ArrayList<String> topic = getIntent().getStringArrayListExtra("mTopic");
        if (q == null) return;
        for (int i = 0; i < q.size(); i++) {
            final int k = i;
            col.whereEqualTo("uid", uid).whereEqualTo("question", q.get(k)).get().addOnSuccessListener(snap -> {
                if (!snap.isEmpty()) {
                    snap.getDocuments().forEach(d -> d.getReference().update("mastered", false, "yourAnswer", your.get(k)));
                    return;
                }
                Map<String, Object> m = new HashMap<>();
                m.put("uid", uid);
                m.put("category", category);
                m.put("topic", topic.get(k));
                m.put("question", q.get(k));
                m.put("yourAnswer", your.get(k));
                m.put("correctAnswer", correct.get(k));
                m.put("explanation", expl.get(k));
                m.put("mastered", false);
                m.put("time", time);
                col.add(m);
            });
        }
    }

    /** Score card colour follows the result: green (75+), gold (50-74) or red (below 50), with a short message. */
    private void styleHero(int percent) {
        int msgColor;
        String msg;
        if (percent >= 75) { msgColor = 0xFF34D399; msg = percent >= 90 ? "Outstanding! You have mastered this topic." : "Great job! Keep it up."; }
        else if (percent >= 50) { msgColor = 0xFFF3D27A; msg = "Good effort. Read the explanations to improve."; }
        else { msgColor = 0xFFF87171; msg = "Requires significant effort. Consider reviewing fundamentals."; }
        float dd = getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
                android.graphics.drawable.GradientDrawable.Orientation.TL_BR, new int[]{0xFF2B2319, 0xFF0B0907});
        g.setCornerRadius(24 * dd);
        g.setStroke((int) (1.5f * dd), 0xFFE8B84D);
        findViewById(R.id.heroResult).setBackground(g);
        ((TextView) findViewById(R.id.tvMessage)).setTextColor(msgColor);
        ((TextView) findViewById(R.id.tvMessage)).setText(msg);
    }
}
