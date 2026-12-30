package com.myquiz.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Student side menu (left rail, like the LernPilot design): cap logo, then Home | Study | Exams | AI Coach | My Results.
 * Current tab = gold icon + label, soft highlight and a gold bar on the left.
 * Teachers keep the old Back / Home bar. The teacher check is asked once and remembered.
 */
public class StudentTabs {
    private static final String[] LABELS = {"Home", "Study", "Exams", "AI Coach", "My Results"};
    private static final int[] ICONS = {R.drawable.ic_tab_home, R.drawable.ic_tab_study, R.drawable.ic_tab_tests,
            R.drawable.ic_tab_coach, R.drawable.ic_tab_results};
    private static final Class<?>[] TARGETS = {MainActivity.class, StudyModeActivity.class, ExamsActivity.class,
            AiCoachActivity.class, StudentDashboardActivity.class};
    // teacher side bar: Home | Dashboard | Subjects | Exams | Notes | 1 Year Report
    private static final String[] T_LABELS = {"Home", "Dashboard", "Subjects", "Exams", "Notes", "1 Yr Report"};
    private static final int[] T_ICONS = {R.drawable.ic_tab_home, R.drawable.ic_tab_dashboard, R.drawable.ic_tab_subjects,
            R.drawable.ic_tab_tests, R.drawable.ic_tab_notes, R.drawable.ic_tab_report};
    private static final Class<?>[] T_TARGETS = {MainActivity.class, TeacherDashboardActivity.class, SubjectsActivity.class,
            ExamsActivity.class, NotesActivity.class, ReportActivity.class};
    private static final int ON = 0xFFE8B84D, OFF = 0xFFA89F8E;

    private static String cacheUid;
    private static Boolean cacheTeacher;

    private static Boolean knownTeacher() {
        com.google.firebase.auth.FirebaseUser u = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
        String uid = u == null ? null : u.getUid();
        if (uid == null || !uid.equals(cacheUid)) { cacheUid = uid; cacheTeacher = null; }
        return cacheTeacher;
    }

    private interface Hide { void teacher(); }

    private static void askTeacher(Activity a, Hide h) {
        Teacher.check(t -> {
            cacheTeacher = t;
            if (t && !a.isFinishing()) h.teacher();
        });
    }

    /** Inner pages (BaseNavActivity): fills the slot with the side bar (student tabs or teacher tabs). */
    public static void install(Activity a, ViewGroup slot, View oldBar) {
        Boolean t = knownTeacher();
        oldBar.setVisibility(View.GONE);   // the side bar replaces the old Back / Home bar for everyone
        boolean teacher = t != null && t;
        slot.addView(build(a, selectedFor(a, teacher), teacher));
        slot.setVisibility(View.VISIBLE);
        float dd = a.getResources().getDisplayMetrics().density;
        slot.setTranslationX(-80 * dd);
        slot.animate().translationX(0f).setStartDelay(100).setDuration(350)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.8f)).start();
        if (t == null) askTeacher(a, () -> {   // role was not known yet: swap to the teacher bar
            slot.removeAllViews();
            slot.addView(build(a, selectedFor(a, true), true));
        });
    }

    /** Home screen (MainActivity): puts the side bar next to the existing content. Call before AnimatedBackground.attach. */
    public static void wrap(Activity a) {
        FrameLayout host = a.findViewById(android.R.id.content);
        if (host == null || host.getChildCount() == 0) return;
        Boolean t = knownTeacher();
        boolean teacher = t != null && t;
        View content = host.getChildAt(0);
        host.removeView(content);
        content.setBackground(null);   // the animated background (attach) sits behind it
        LinearLayout col = new LinearLayout(a);
        col.setOrientation(LinearLayout.HORIZONTAL);
        final FrameLayout slot = new FrameLayout(a);
        slot.addView(build(a, 0, teacher));
        col.addView(slot, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        col.addView(content, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        host.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        if (t == null) askTeacher(a, () -> { slot.removeAllViews(); slot.addView(build(a, 0, true)); });
    }

    private static int selectedFor(Activity a, boolean teacher) {
        Class<?>[] t = teacher ? T_TARGETS : TARGETS;
        for (int i = 0; i < t.length; i++) if (t[i].isInstance(a)) return i;
        // pages opened from a tab keep that tab lit (subject questions -> Subjects, exam results -> Exams, weak topics -> Dashboard)
        if (teacher) {
            if (a instanceof SubjectQuestionsActivity) return 2;
            if (a instanceof ExamResultsActivity) return 3;
            if (a instanceof WeakTopicsActivity) return 1;
        }
        return -1;
    }

    private static View build(Activity a, int selected, boolean teacher) {
        final String[] labels = teacher ? T_LABELS : LABELS;
        final int[] icons = teacher ? T_ICONS : ICONS;
        float d = a.getResources().getDisplayMetrics().density;
        LinearLayout outer = new LinearLayout(a);              // [ rail | thin divider ]
        outer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout rail = new LinearLayout(a);
        rail.setOrientation(LinearLayout.VERTICAL);
        rail.setGravity(Gravity.CENTER_HORIZONTAL);
        rail.setBackgroundColor(0xF20F0C0A);
        rail.setPadding(0, (int) (16 * d), 0, (int) (12 * d));
        ImageView cap = new ImageView(a);
        cap.setImageResource(R.drawable.ic_tab_cap);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams((int) (32 * d), (int) (32 * d));
        cp.bottomMargin = (int) (14 * d);
        rail.addView(cap, cp);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean on = i == selected;
            int color = on ? ON : OFF;
            FrameLayout cell = new FrameLayout(a);
            LinearLayout tab = new LinearLayout(a);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER);
            tab.setPadding((int) (2 * d), (int) (10 * d), (int) (2 * d), (int) (8 * d));
            if (on) {
                GradientDrawable hl = new GradientDrawable();
                hl.setColor(0xFF2B2319);
                hl.setCornerRadius(14 * d);
                tab.setBackground(hl);
            }
            ImageView iv = new ImageView(a);
            iv.setImageResource(icons[i]);
            iv.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            tab.addView(iv, new LinearLayout.LayoutParams((int) (26 * d), (int) (26 * d)));
            TextView tv = new TextView(a);
            tv.setText(labels[i]);
            tv.setTextSize(10);
            tv.setMaxLines(1);
            tv.setTextColor(color);
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(0, (int) (3 * d), 0, 0);
            tab.addView(tv);
            FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tp.setMargins((int) (7 * d), 0, (int) (7 * d), 0);
            cell.addView(tab, tp);
            if (on) {   // gold bar on the left edge
                View bar = new View(a);
                GradientDrawable bd = new GradientDrawable();
                bd.setColor(ON);
                bd.setCornerRadii(new float[]{0, 0, 3 * d, 3 * d, 3 * d, 3 * d, 0, 0});
                bar.setBackground(bd);
                cell.addView(bar, new FrameLayout.LayoutParams((int) (3 * d), (int) (36 * d), Gravity.START | Gravity.CENTER_VERTICAL));
            }
            cell.setContentDescription(labels[i]);
            cell.setOnClickListener(v -> go(a, idx, teacher));
            Anim.pressEffect(cell);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) (72 * d), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (6 * d);
            rail.addView(cell, lp);
        }
        android.widget.ScrollView railScroll = new android.widget.ScrollView(a);   // long list (teacher): scrolls on small phones
        railScroll.setVerticalScrollBarEnabled(false);
        railScroll.setFillViewport(true);
        railScroll.setBackgroundColor(0xF20F0C0A);
        railScroll.addView(rail, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        outer.addView(railScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View line = new View(a);
        line.setBackgroundColor(0xFF3A2F22);
        outer.addView(line, new LinearLayout.LayoutParams((int) Math.max(1, d), ViewGroup.LayoutParams.MATCH_PARENT));
        return outer;
    }

    private static void go(Activity a, int idx, boolean teacher) {
        Class<?>[] targets = teacher ? T_TARGETS : TARGETS;
        if (idx == 0) {
            if (!(a instanceof MainActivity)) Nav.toHome(a);
            return;
        }
        if (targets[idx].isInstance(a)) return;   // already on this tab
        a.startActivity(new Intent(a, targets[idx]));
        if (!(a instanceof MainActivity)) a.finish();   // tabs replace each other, Back still returns Home
    }
}
