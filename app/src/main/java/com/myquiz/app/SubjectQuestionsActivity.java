package com.myquiz.app;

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
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Teacher: questions of one subject - add own question, edit, delete, or let AI generate 50. */
public class SubjectQuestionsActivity extends BaseNavActivity {
    private String docId, name, desc;
    private LinearLayout box;
    private CollectionReference qcol;
    private final List<DocumentSnapshot> docs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        docId = getIntent().getStringExtra("docId");
        name = getIntent().getStringExtra("name");
        desc = getIntent().getStringExtra("desc");
        if (docId == null) { finish(); return; }
        if (name == null) name = "Subject";
        setTitle(name);
        qcol = FirebaseFirestore.getInstance().collection("subjects").document(docId).collection("questions");
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_gradient);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, p);
        sv.addView(box);
        setContentView(sv);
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
        if (qcol != null) reload();
    }

    private void reload() {
        qcol.orderBy("time").get()
                .addOnSuccessListener(s -> { docs.clear(); docs.addAll(s.getDocuments()); build(); })
                .addOnFailureListener(e -> {
                    FirebaseErr.show(this, "Could not load questions", e.getMessage());
                    build();
                });
    }

    @SuppressWarnings("unchecked")
    private void build() {
        box.removeAllViews();
        box.addView(Ui.text(this, name, 22, true, R.color.text_primary));
        box.addView(Ui.text(this, docs.size() + " questions", 14, false, R.color.text_secondary));

        MaterialButton add = Ui.button(this, "\u270D\uFE0F  Add my own question", false);
        add.setOnClickListener(v -> questionDialog(null));
        box.addView(add, Ui.lp(this, 12));

        MaterialButton gen = Ui.button(this, "\uD83E\uDD16  Generate 50 questions & answers", false);
        gen.setOnClickListener(v -> startGenerate());
        box.addView(gen, Ui.lp(this, 8));

        LinearLayout row = new LinearLayout(this);
        MaterialButton del = Ui.button(this, "\uD83D\uDDD1 Delete subject", true);
        del.setTextColor(0xFFC62828);
        del.setOnClickListener(v -> confirmDeleteSubject());
        row.addView(del, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        box.addView(row, Ui.lp(this, 8));

        if (docs.isEmpty()) {
            box.addView(Ui.text(this, "No questions yet. Add your own, or tap Generate.", 15, false, R.color.text_secondary),
                    Ui.lp(this, 24));
            return;
        }
        int num = 0;
        for (DocumentSnapshot d : docs) {
            num++;
            List<String> o = (List<String>) d.get("options");
            Long ci = d.getLong("correct");
            String right = (o != null && ci != null && ci >= 0 && ci < o.size()) ? o.get(ci.intValue()) : "?";
            LinearLayout card = Ui.card(this);
            card.addView(Ui.text(this, num + ". " + d.getString("text"), 15, true, R.color.text_primary));
            card.addView(Ui.text(this, "\u2714  " + right, 14, false, R.color.text_secondary), Ui.lp(this, 4));
            final int qn = num;
            MaterialButton delQ = Ui.dangerButton(this, "\uD83D\uDDD1  Delete this question", true);
            delQ.setOnClickListener(v -> confirmDeleteQuestion(d));
            card.addView(delQ, Ui.lp(this, 8));
            card.setOnClickListener(v -> Dlg.choose(this, "Question " + qn,
                    new String[]{"\u270F\uFE0F  Edit", "\uD83D\uDDD1  Delete"}, which -> {
                        if (which == 0) questionDialog(d);
                        else confirmDeleteQuestion(d);
                    }));
            box.addView(card, Ui.lp(this, 8));
        }
    }

    private void confirmDeleteQuestion(DocumentSnapshot d) {
        Dlg.confirm(this, "Delete this question?", d.getString("text"), "Delete", true, () -> qcol.document(d.getId()).delete()
                .addOnSuccessListener(x -> { Toast.makeText(this, "Question deleted", Toast.LENGTH_SHORT).show(); reload(); })
                .addOnFailureListener(e -> FirebaseErr.show(this, "Could not delete", e.getMessage())));
    }

    private EditText field(String hint, boolean multi) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | (multi ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        return e;
    }

    /** Add (ex == null) or edit a question: question, 4 options, correct answer, explanation. */
    @SuppressWarnings("unchecked")
    private void questionDialog(DocumentSnapshot ex) {
        LinearLayout f = new LinearLayout(this);
        f.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 20);
        f.setPadding(p, p / 2, p, 0);
        EditText etQ = field("Question", true);
        EditText[] et = new EditText[4];
        for (int i = 0; i < 4; i++) et[i] = field("Option " + (char) ('A' + i), false);
        Spinner sp = new Spinner(this);
        ArrayAdapter<String> ad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"Correct answer: A", "Correct answer: B", "Correct answer: C", "Correct answer: D"});
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);
        EditText etEx = field("Explanation (optional)", true);

        if (ex != null) {
            etQ.setText(ex.getString("text"));
            List<String> o = (List<String>) ex.get("options");
            if (o != null) for (int i = 0; i < 4 && i < o.size(); i++) et[i].setText(o.get(i));
            Long c = ex.getLong("correct");
            if (c != null && c >= 0 && c < 4) sp.setSelection(c.intValue());
            etEx.setText(ex.getString("explanation"));
        }
        f.addView(etQ);
        for (EditText e : et) f.addView(e);
        f.addView(sp, Ui.lp(this, 8));
        f.addView(etEx);
        ScrollView s = new ScrollView(this);
        s.addView(f);

        AlertDialog dlg = new AlertDialog.Builder(this)
                .setTitle(ex == null ? "Add question" : "Edit question")
                .setView(s)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dlg.setOnShowListener(d -> dlg.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String q = etQ.getText().toString().trim();
            if (q.isEmpty()) { etQ.setError("Write the question"); return; }
            String[] o = new String[4];
            Set<String> seen = new HashSet<>();
            for (int i = 0; i < 4; i++) {
                o[i] = et[i].getText().toString().trim();
                if (o[i].isEmpty()) { et[i].setError("Fill this option"); return; }
                if (!seen.add(o[i].toLowerCase(Locale.ROOT))) { et[i].setError("Same as another option"); return; }
            }
            Map<String, Object> m = new HashMap<>();
            m.put("text", q);
            m.put("options", Arrays.asList(o));
            m.put("correct", (long) sp.getSelectedItemPosition());
            m.put("explanation", etEx.getText().toString().trim());
            m.put("topic", name);
            Long t = ex == null ? null : ex.getLong("time");
            m.put("time", t != null ? t : System.currentTimeMillis());
            DocumentReference ref = ex == null ? qcol.document() : qcol.document(ex.getId());
            dlg.dismiss();
            ref.set(m).addOnSuccessListener(x -> {
                Toast.makeText(this, ex == null ? "Question added" : "Question updated", Toast.LENGTH_SHORT).show();
                reload();
            }).addOnFailureListener(e -> FirebaseErr.show(this, "Could not save", e.getMessage()));
        }));
        dlg.show();
    }

    // ---------------------------------------------------------------- AI generate

    private void startGenerate() {
        new AlertDialog.Builder(this)
                .setTitle("Generate 50 questions?")
                .setMessage("50 questions with 4 options and the right answer will be downloaded from the internet and added to \""
                        + name + "\". Internet is needed. You can edit or delete any of them afterwards.")
                .setPositiveButton("Generate", (d, w) -> runGenerate())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void runGenerate() {
        final AlertDialog wait = new AlertDialog.Builder(this)
                .setTitle("Getting questions...")
                .setMessage("Starting...")
                .setCancelable(false)
                .create();
        wait.show();
        java.util.Set<String> have = new java.util.HashSet<>();
        for (DocumentSnapshot d : docs) { String t = d.getString("text"); if (t != null) have.add(t); }
        QuestionFetcher.generate(name, have, 50, new AiGenerator.Callback() {
            @Override public void onProgress(String message) { wait.setMessage(message); }
            @Override public void onDone(List<AiGenerator.Gen> result, String error) {
                wait.dismiss();
                if (result.isEmpty()) {
                    new AlertDialog.Builder(SubjectQuestionsActivity.this)
                            .setTitle("Could not generate")
                            .setMessage(error == null ? "No question received. Try again." : error)
                            .setPositiveButton("OK", null).show();
                    return;
                }
                saveGenerated(result, error);
            }
        });
    }

    private void saveGenerated(List<AiGenerator.Gen> list, String error) {
        WriteBatch batch = FirebaseFirestore.getInstance().batch();
        long t = System.currentTimeMillis();
        int i = 0;
        for (AiGenerator.Gen g : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("text", g.q);
            m.put("options", Arrays.asList(g.correct, g.w1, g.w2, g.w3));   // right answer first; shuffled when the quiz starts
            m.put("correct", 0L);
            m.put("explanation", g.explanation);
            m.put("topic", name);
            m.put("time", t + i++);
            batch.set(qcol.document(), m);
        }
        final int n = list.size();
        batch.commit().addOnSuccessListener(x -> {
            Toast.makeText(this, n + " questions added" + (error != null ? " (stopped early: " + error + ")" : ""),
                    Toast.LENGTH_LONG).show();
            reload();
        }).addOnFailureListener(e -> FirebaseErr.show(this, "Could not save", e.getMessage()));
    }

    // ---------------------------------------------------------------- delete subject

    private void confirmDeleteSubject() {
        Dlg.confirm(this, "Delete this subject?",
                "\"" + name + "\" and all its " + docs.size() + " questions will be deleted. Old results stay.",
                "Delete", true, () -> {
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    WriteBatch b = db.batch();
                    for (DocumentSnapshot q : docs) b.delete(q.getReference());
                    b.delete(db.collection("subjects").document(docId));
                    b.commit().addOnSuccessListener(x -> CustomSubjects.load(this::finish))
                            .addOnFailureListener(e -> FirebaseErr.show(this, "Could not delete", e.getMessage()));
                });
    }
}
