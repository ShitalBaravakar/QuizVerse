package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Teacher: full control of subjects.
 *  - your own subjects: add, open (add / edit / delete questions, AI generate), delete
 *  - built-in subjects: "Edit questions" (makes an editable copy), "Delete" (hides it from students), "Restore"
 *  - Exams button: schedule an exam for any subject
 */
public class SubjectsActivity extends BaseNavActivity {
    private LinearLayout box;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Subjects & Quizzes");
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_gradient);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, p);
        sv.addView(box);
        setContentView(sv);
        AnimatedBackground.attach(this);
        Teacher.check(ok -> {
            if (!ok) {
                Toast.makeText(this, "This screen is only for teachers", Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        build();
        CustomSubjects.load(() -> {
            build();
            if (FirebaseErr.isPermission(CustomSubjects.lastError)) {
                FirebaseErr.rulesDialog(this, "Could not load subjects");
                CustomSubjects.lastError = null;
            }
        });
    }

    private void build() {
        box.removeAllViews();
        box.addView(Ui.text(this, "\uD83D\uDCDA  Subjects & Quizzes", 22, true, R.color.text_primary));
        box.addView(Ui.text(this, "Add, edit or delete any subject and its questions. You can also give an exam.",
                14, false, R.color.text_secondary), Ui.lp(this, 4));

        MaterialButton add = Ui.button(this, "\u2795  Add subject", false);
        add.setOnClickListener(v -> addDialog());
        box.addView(add, Ui.lp(this, 12));

        MaterialButton exam = Ui.button(this, "\uD83D\uDCC5  Exams (give / schedule an exam)", true);
        exam.setOnClickListener(v -> startActivity(new Intent(this, ExamsActivity.class)));
        box.addView(exam, Ui.lp(this, 8));

        // ---- teacher's own subjects
        box.addView(Ui.text(this, "Your subjects", 16, true, R.color.primary_dark), Ui.lp(this, 18));
        List<CustomSubjects.Subject> l = CustomSubjects.list();
        if (l.isEmpty()) {
            box.addView(Ui.text(this, "No subject added yet.", 14, false, R.color.text_secondary), Ui.lp(this, 6));
        }
        for (CustomSubjects.Subject s : l) {
            LinearLayout card = Ui.card(this);
            card.addView(Ui.text(this, Ui.subjectIcon(null, s.name) + "  " + s.name, 17, true, R.color.text_primary));
            if (!s.description.isEmpty()) card.addView(Ui.text(this, s.description, 13, false, R.color.text_secondary));
            card.addView(Ui.text(this, "Quiz = " + s.quizSize + " random questions  \u2022  tap to add / delete questions or delete the subject",
                    12, false, R.color.text_secondary), Ui.lp(this, 4));
            card.setOnClickListener(v -> open(s.docId, s.name, s.description));
            box.addView(card, Ui.lp(this, 10));
        }

        // ---- built-in subjects
        box.addView(Ui.text(this, "Built-in subjects", 16, true, R.color.primary_dark), Ui.lp(this, 22));
        box.addView(Ui.text(this, "Tap one to edit its questions or delete it.", 12, false, R.color.text_secondary));
        for (QuestionBank.Category c : QuestionBank.allCategories()) {
            if (CustomSubjects.isCustom(c.id)) continue;
            boolean hid = CustomSubjects.isHidden(c.id);
            LinearLayout card = Ui.card(this);
            card.addView(Ui.text(this, Ui.subjectIcon(c.id, c.name) + "  " + c.name + (hid ? "   (deleted)" : ""), 16, true,
                    hid ? R.color.text_secondary : R.color.text_primary));
            card.addView(Ui.text(this, QuestionBank.bankSize(c.id) + " questions  \u2022  " + c.description,
                    12, false, R.color.text_secondary), Ui.lp(this, 4));
            card.setAlpha(hid ? 0.6f : 1f);
            card.setOnClickListener(v -> builtInMenu(c, hid));
            box.addView(card, Ui.lp(this, 8));
        }
    }

    private void builtInMenu(QuestionBank.Category c, boolean hid) {
        if (hid) {
            Dlg.choose(this, c.name, new String[]{"\u267B  Restore (show to students again)"}, w ->
                    CustomSubjects.setHidden(c.id, false, this::build,
                            m -> FirebaseErr.show(this, "Could not restore", m)));
            return;
        }
        Dlg.choose(this, c.name, new String[]{"\u270F\uFE0F  Edit questions (add / delete)", "\uD83D\uDDD1  Delete this subject"}, which -> {
            if (which == 0) confirmCopy(c); else confirmHide(c);
        });
    }

    private void confirmHide(QuestionBank.Category c) {
        Dlg.confirm(this, "Delete \"" + c.name + "\"?",
                "Students will no longer see this subject. Old results stay. You can restore it any time from this screen.",
                "Delete", true, () -> CustomSubjects.setHidden(c.id, true, () -> {
                    Toast.makeText(this, "Subject deleted", Toast.LENGTH_SHORT).show();
                    build();
                }, m -> FirebaseErr.show(this, "Could not delete subject", m)));
    }

    /** Built-in questions live inside the app, so "edit" = copy them into your own editable subject and hide the original. */
    private void confirmCopy(QuestionBank.Category c) {
        new AlertDialog.Builder(this)
                .setTitle("Edit \"" + c.name + "\"")
                .setMessage("All " + QuestionBank.bankSize(c.id) + " questions are copied into your own subject with the same name, "
                        + "where you can add, edit and delete any question. The original built-in subject is hidden from students.")
                .setPositiveButton("Continue", (d, w) -> copyBuiltIn(c))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void copyBuiltIn(QuestionBank.Category c) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) return;
        final List<Question> qs = new ArrayList<>(QuestionBank.getAll(c.id));
        final AlertDialog wait = new AlertDialog.Builder(this).setTitle("Copying...")
                .setMessage("Please wait").setCancelable(false).create();
        wait.show();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference sref = db.collection("subjects").document();
        Map<String, Object> m = new HashMap<>();
        m.put("name", c.name);
        m.put("description", c.description);
        m.put("quizSize", (long) QuestionBank.QUIZ_SIZE);
        m.put("createdBy", u.getUid());
        m.put("time", System.currentTimeMillis());
        WriteBatch b = db.batch();
        b.set(sref, m);
        long t = System.currentTimeMillis();
        for (int i = 0; i < qs.size(); i++) {
            Question q = qs.get(i);
            Map<String, Object> qm = new HashMap<>();
            qm.put("text", q.text);
            qm.put("options", Arrays.asList(q.options));
            qm.put("correct", (long) q.correct);
            qm.put("explanation", q.explanation == null ? "" : q.explanation);
            qm.put("topic", c.name);
            qm.put("time", t + i);
            b.set(sref.collection("questions").document(), qm);   // ~45 questions: well under the 500 writes per batch
        }
        b.commit().addOnSuccessListener(x -> CustomSubjects.setHidden(c.id, true, () -> {
            wait.dismiss();
            CustomSubjects.load(() -> { build(); open(sref.getId(), c.name, c.description); });
        }, err -> { wait.dismiss(); FirebaseErr.show(this, "Copied, but could not hide the original", err); }))
                .addOnFailureListener(e -> { wait.dismiss(); FirebaseErr.show(this, "Could not copy", e.getMessage()); });
    }

    private void open(String docId, String name, String desc) {
        Intent i = new Intent(this, SubjectQuestionsActivity.class);
        i.putExtra("docId", docId);
        i.putExtra("name", name);
        i.putExtra("desc", desc);
        startActivity(i);
    }

    private void addDialog() {
        LinearLayout f = Form.body(this);
        f.addView(Form.note(this, "Give the subject a name. You can add its questions next."));
        com.google.android.material.textfield.TextInputLayout tlName = Form.field(this, "Subject name", "e.g. Cyber Security",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        com.google.android.material.textfield.TextInputLayout tlSize = Form.field(this, "Questions per quiz", "Default 20 (maximum 100)",
                InputType.TYPE_CLASS_NUMBER);
        f.addView(tlName, Ui.lp(this, 12));
        f.addView(tlSize, Ui.lp(this, 8));
        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle("\u2795  Add subject")
                .setView(f)
                .setPositiveButton("Add", null)
                .setNegativeButton("Cancel", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = Form.text(tlName);
            if (name.isEmpty()) { tlName.setError("Enter subject name"); return; }
            String key = name.replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT);
            for (QuestionBank.Category c : QuestionBank.categories()) {   // built-in + teacher's subjects
                if (c.name.replaceAll("\\s+", " ").trim().toLowerCase(java.util.Locale.ROOT).equals(key)) {
                    tlName.setError("A subject named \"" + c.name + "\" already exists");
                    return;
                }
            }
            tlName.setError(null);
            int size = QuestionBank.QUIZ_SIZE;
            try { size = Integer.parseInt(Form.text(tlSize)); } catch (Exception ignored) { }
            if (size < 1) size = QuestionBank.QUIZ_SIZE;
            if (size > 100) size = 100;
            dlg.dismiss();
            create(name, "", size);
        }));
        dlg.show();
    }

    private void create(String name, String desc, int size) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) return;
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("description", desc);
        m.put("quizSize", (long) size);
        m.put("createdBy", u.getUid());
        m.put("time", System.currentTimeMillis());
        FirebaseFirestore.getInstance().collection("subjects").add(m)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Subject added. Now add questions.", Toast.LENGTH_SHORT).show();
                    CustomSubjects.load(() -> { build(); open(ref.getId(), name, desc); });
                })
                .addOnFailureListener(e -> FirebaseErr.show(this, "Could not add subject", e.getMessage()));
    }
}
