package com.myquiz.app;

import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

/**
 * Audio Learning Mode: the phone reads a subject aloud (question, answer, explanation) one after another with the
 * built-in voice. Play / Pause, Previous / Next, and "read options" on / off. Works offline when the phone has
 * an offline voice installed (most Android phones do).
 */
public class AudioLearningActivity extends BaseNavActivity {

    private LinearLayout root;
    private TtsHelper tts;
    private QuestionBank.Category cat;
    private List<Question> list = new ArrayList<>();
    private int idx = 0;
    private boolean playing = false, withOptions = false;
    private TextView tvCount, tvQ, tvA, tvE;
    private MiniBar bar;
    private MaterialButton btnPlay;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        sv.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        root.setPadding(p, p, p, p);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
        AnimatedBackground.attach(this);
        tts = new TtsHelper(this);
        showSubjects();
        CustomSubjects.load(() -> { if (cat == null && !isFinishing()) showSubjects(); });
    }

    private void showSubjects() {
        cat = null;
        playing = false;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setTitle("Audio Learning");
        root.removeAllViews();
        root.addView(Ui.text(this, "\uD83C\uDFA7 Audio Learning Mode", 24, true, R.color.text_primary));
        root.addView(Ui.text(this, "Choose a subject and listen: question, answer and explanation are read aloud one after another.",
                14, false, R.color.text_secondary), Ui.lp(this, 4));
        for (QuestionBank.Category c : QuestionBank.categories()) {
            int n = QuestionBank.getAll(c.id).size();
            if (n == 0) continue;
            final QuestionBank.Category cc = c;
            root.addView(StudyUi.subjectRow(this, c, n + " questions", () -> openSubject(cc)), Ui.lp(this, 10));
        }
    }

    private void openSubject(QuestionBank.Category c) {
        list = new ArrayList<>(QuestionBank.getAll(c.id));
        if (list.isEmpty()) { Toast.makeText(this, "No questions in this subject", Toast.LENGTH_SHORT).show(); return; }
        cat = c;
        idx = 0;
        playing = false;
        setTitle(c.name);
        buildPlayer();
        showCurrent();
    }

    private void buildPlayer() {
        root.removeAllViews();
        root.addView(Ui.text(this, "\uD83C\uDFA7 " + cat.name, 20, true, R.color.text_primary));
        bar = new MiniBar(this);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 8));
        bp.topMargin = Ui.dp(this, 10);
        root.addView(bar, bp);

        LinearLayout card = Ui.card(this);
        tvCount = Ui.text(this, "", 14, true, R.color.primary);
        tvQ = Ui.text(this, "", 18, true, R.color.text_primary);
        tvA = Ui.text(this, "", 16, true, R.color.text_primary);
        tvA.setTextColor(0xFF34D399);
        tvE = Ui.text(this, "", 14, false, R.color.text_secondary);
        card.addView(tvCount);
        card.addView(tvQ, Ui.lp(this, 8));
        card.addView(tvA, Ui.lp(this, 12));
        card.addView(tvE, Ui.lp(this, 8));
        root.addView(card, Ui.lp(this, 14));

        LinearLayout ctl = new LinearLayout(this);
        ctl.setOrientation(LinearLayout.HORIZONTAL);
        ctl.setGravity(Gravity.CENTER_VERTICAL);
        MaterialButton prev = Ui.button(this, "\u23EE", true);
        prev.setOnClickListener(v -> { if (idx > 0) { idx--; afterMove(); } });
        btnPlay = Ui.button(this, "\u25B6  Play", false);
        btnPlay.setOnClickListener(v -> { if (playing) pause(); else play(); });
        MaterialButton next = Ui.button(this, "\u23ED", true);
        next.setOnClickListener(v -> { if (idx < list.size() - 1) { idx++; afterMove(); } });
        addWeighted(ctl, prev, 1f);
        addWeighted(ctl, btnPlay, 2f);
        addWeighted(ctl, next, 1f);
        root.addView(ctl, Ui.lp(this, 16));

        LinearLayout opts = new LinearLayout(this);
        opts.setOrientation(LinearLayout.HORIZONTAL);
        final MaterialButton opt = Ui.button(this, withOptions ? "Options: ON" : "Options: OFF", true);
        opt.setOnClickListener(v -> {
            withOptions = !withOptions;
            opt.setText(withOptions ? "Options: ON" : "Options: OFF");
        });
        addWeighted(opts, opt, 1f);
        root.addView(opts, Ui.lp(this, 10));
        root.addView(Ui.text(this, "Keep the screen on while listening. Audio pauses when you leave this page.", 12, false, R.color.text_secondary), Ui.lp(this, 12));
    }

    private void addWeighted(LinearLayout row, MaterialButton b, float w) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, w);
        p.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        b.setMaxLines(1);
        row.addView(b, p);
    }

    private void showCurrent() {
        Question q = list.get(idx);
        tvCount.setText("Question " + (idx + 1) + " / " + list.size());
        tvQ.setText(q.text);
        tvA.setText("\u2714 " + q.options[q.correct]);
        tvE.setText(q.explanation == null ? "" : q.explanation);
        bar.setProgress((idx + 1) * 100 / list.size(), Ui.subjectColor(cat.id));
        btnPlay.setText(playing ? "\u23F8  Pause" : "\u25B6  Play");
    }

    private void play() {
        playing = true;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        speakCurrent();
    }

    private void speakCurrent() {
        showCurrent();
        final int mine = idx;
        tts.speak(StudyUi.script(list.get(idx), withOptions), new TtsHelper.Listener() {
            @Override public void done() {
                if (!playing || idx != mine) return;
                if (idx < list.size() - 1) {
                    idx++;
                    speakCurrent();
                } else {
                    playing = false;
                    getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    showCurrent();
                    Toast.makeText(AudioLearningActivity.this, "Finished. Well done!", Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void error() {
                playing = false;
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                showCurrent();
                Toast.makeText(AudioLearningActivity.this, "Text-to-speech is not available on this phone. Install a voice in Settings > Text-to-speech.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void pause() {
        playing = false;
        tts.stop();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        showCurrent();
    }

    private void afterMove() {
        if (playing) speakCurrent();
        else { tts.stop(); showCurrent(); }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (playing) pause();
    }

    @Override
    public void onBackPressed() {
        if (cat != null) {
            tts.stop();
            showSubjects();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        tts.shutdown();
        super.onDestroy();
    }
}
