package com.myquiz.app;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Offline Study Mode: every subject as flashcards (question, options, "Show answer", explanation).
 * The built-in question bank lives inside the app, so this works with no internet.
 * Saved cards, "known" cards and the last card you were on are kept on the phone.
 */
public class StudyModeActivity extends BaseNavActivity {
    private LinearLayout root;
    private ScrollView sv;
    private TtsHelper tts;
    private QuestionBank.Category cat;
    private List<Question> all = new ArrayList<>();
    private List<Question> cards = new ArrayList<>();
    private int pos = 0;
    private boolean revealed = false, savedOnly = false;
    private Set<String> known = new HashSet<>(), saved = new HashSet<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        sv = new ScrollView(this);
        sv.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        root.setPadding(p, p, p, p);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(sv);
        AnimatedBackground.attach(this);
        showSubjects();
        CustomSubjects.load(() -> { if (cat == null && !isFinishing()) showSubjects(); });   // teacher's subjects (cached offline by Firebase)
    }

    private void showSubjects() {
        cat = null;
        setTitle("Offline Study");
        root.removeAllViews();
        known = StudyStore.getSet(this, "known");
        saved = StudyStore.getSet(this, "saved");
        root.addView(Ui.text(this, "\uD83D\uDCF4 Offline Study Mode", 24, true, R.color.text_primary));
        root.addView(Ui.text(this, "Read questions, answers and explanations like flashcards. Built-in subjects work without internet.",
                14, false, R.color.text_secondary), Ui.lp(this, 4));
        root.addView(StudyUi.netChip(this), StudyUi.wrap(this, 10));
        for (QuestionBank.Category c : QuestionBank.categories()) {
            List<Question> qs = QuestionBank.getAll(c.id);
            if (qs.isEmpty()) continue;
            int k = 0;
            for (Question q : qs) if (known.contains(StudyStore.key(c.id, q))) k++;
            final QuestionBank.Category cc = c;
            root.addView(StudyUi.subjectRow(this, c, qs.size() + " cards  \u2022  " + k + " known", () -> openSubject(cc)), Ui.lp(this, 10));
        }
    }

    private void openSubject(QuestionBank.Category c) {
        cat = c;
        all = new ArrayList<>(QuestionBank.getAll(c.id));
        known = StudyStore.getSet(this, "known");
        saved = StudyStore.getSet(this, "saved");
        savedOnly = false;
        applyFilter();
        pos = Math.max(0, Math.min(StudyStore.getInt(this, "pos_" + c.id), cards.size() - 1));
        revealed = false;
        setTitle(c.name);
        showCard();
    }

    private void applyFilter() {
        cards = new ArrayList<>();
        for (Question q : all) if (!savedOnly || saved.contains(StudyStore.key(cat.id, q))) cards.add(q);
    }

    private int countIn(Set<String> set) {
        int n = 0;
        for (Question q : all) if (set.contains(StudyStore.key(cat.id, q))) n++;
        return n;
    }

    private void showCard() {
        if (tts != null) tts.stop();
        sv.post(() -> sv.scrollTo(0, 0));
        root.removeAllViews();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(Ui.text(this, cards.isEmpty() ? "No cards" : "Card " + (pos + 1) + " / " + cards.size(), 15, true, R.color.primary),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        MaterialButton filter = Ui.button(this, savedOnly ? "Show all" : "\u2B50 Saved (" + countIn(saved) + ")", true);
        filter.setOnClickListener(v -> {
            savedOnly = !savedOnly;
            applyFilter();
            if (savedOnly && cards.isEmpty()) {
                savedOnly = false;
                applyFilter();
                Toast.makeText(this, "No saved cards yet. Tap \u2606 Save on a card.", Toast.LENGTH_SHORT).show();
            }
            pos = 0;
            revealed = false;
            showCard();
        });
        top.addView(filter);
        root.addView(top);

        int kn = countIn(known);
        MiniBar bar = new MiniBar(this);
        bar.setProgress(all.isEmpty() ? 0 : kn * 100 / all.size(), Ui.subjectColor(cat.id));
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 8));
        bp.topMargin = Ui.dp(this, 10);
        root.addView(bar, bp);
        root.addView(Ui.text(this, kn + " of " + all.size() + " cards known", 12, false, R.color.text_secondary), Ui.lp(this, 6));

        if (cards.isEmpty()) {
            root.addView(Ui.text(this, "This subject has no cards yet.", 16, false, R.color.text_secondary), Ui.lp(this, 20));
            return;
        }
        final Question q = cards.get(pos);
        final String key = StudyStore.key(cat.id, q);
        StudyStore.setInt(this, "pos_" + cat.id, pos);

        LinearLayout card = Ui.card(this);
        if (q.topic != null && !q.topic.isEmpty()) card.addView(Ui.chip(this, q.topic, 0xFF2A2410, 0xFFF6DC8E), StudyUi.wrap(this, 0));
        card.addView(Ui.text(this, q.text, 18, true, R.color.text_primary), Ui.lp(this, 10));
        for (int i = 0; i < q.options.length; i++) {
            boolean right = revealed && i == q.correct;
            TextView o = Ui.text(this, StudyUi.letter(i) + ".  " + q.options[i], 15, false, R.color.text_primary);
            if (right) o.setTextColor(0xFF34D399);
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(Ui.dp(this, 12));
            g.setColor(right ? 0x3310B981 : 0x00000000);
            g.setStroke(Ui.dp(this, 1), right ? 0xFF10B981 : 0xFF2E261D);
            o.setBackground(g);
            int pd = Ui.dp(this, 12);
            o.setPadding(pd, pd, pd, pd);
            card.addView(o, Ui.lp(this, 8));
        }
        root.addView(card, Ui.lp(this, 14));

        if (!revealed) {
            MaterialButton show = Ui.button(this, "\uD83D\uDC41  Show answer", false);
            show.setOnClickListener(v -> { revealed = true; showCard(); });
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 56));
            sp.topMargin = Ui.dp(this, 14);
            root.addView(show, sp);
        } else if (q.explanation != null && !q.explanation.isEmpty()) {
            TextView ex = Ui.text(this, "\uD83D\uDCA1 " + q.explanation, 15, false, R.color.text_primary);
            ex.setBackgroundResource(R.drawable.bg_explain);
            int pd = Ui.dp(this, 14);
            ex.setPadding(pd, pd, pd, pd);
            root.addView(ex, Ui.lp(this, 12));
        }

        LinearLayout act = new LinearLayout(this);
        act.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton bSave = Ui.button(this, saved.contains(key) ? "\u2B50 Saved" : "\u2606 Save", true);
        bSave.setOnClickListener(v -> {
            if (StudyStore.toggle(this, "saved", key)) saved.add(key); else saved.remove(key);
            showCard();
        });
        MaterialButton bListen = Ui.button(this, "\uD83D\uDD0A Listen", true);
        bListen.setOnClickListener(v -> speak(StudyUi.script(q, true)));
        final boolean isKnown = known.contains(key);
        MaterialButton bKnown = Ui.button(this, isKnown ? "\u2705 Known" : "\u2610 Got it", !isKnown);
        bKnown.setOnClickListener(v -> {
            boolean on = StudyStore.toggle(this, "known", key);
            if (on) known.add(key); else known.remove(key);
            if (on && pos < cards.size() - 1) { pos++; revealed = false; }   // known: move on to the next card
            showCard();
        });
        addWeighted(act, bSave);
        addWeighted(act, bListen);
        addWeighted(act, bKnown);
        root.addView(act, Ui.lp(this, 14));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        MaterialButton prev = Ui.button(this, "\u2039  Previous", true);
        prev.setEnabled(pos > 0);
        prev.setOnClickListener(v -> { pos--; revealed = false; showCard(); });
        final boolean last = pos >= cards.size() - 1;
        MaterialButton next = Ui.button(this, last ? "Finish" : "Next  \u203A", false);
        next.setOnClickListener(v -> {
            if (last) { showSubjects(); return; }
            pos++; revealed = false; showCard();
        });
        addWeighted(nav, prev);
        addWeighted(nav, next);
        root.addView(nav, Ui.lp(this, 8));
    }

    private void addWeighted(LinearLayout row, MaterialButton b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(Ui.dp(this, 3), 0, Ui.dp(this, 3), 0);
        b.setMaxLines(1);
        row.addView(b, p);
    }

    private void speak(String text) {
        if (tts == null) tts = new TtsHelper(this);
        tts.speak(text, new TtsHelper.Listener() {
            @Override public void done() { }
            @Override public void error() {
                Toast.makeText(StudyModeActivity.this, "Text-to-speech is not available on this phone", Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onBackPressed() {
        if (cat != null) {
            if (tts != null) tts.stop();
            showSubjects();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) tts.shutdown();
        super.onDestroy();
    }
}
