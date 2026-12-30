package com.myquiz.app;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Subjects added by the teacher (Firestore: subjects/{id} and subjects/{id}/questions/{qid}).
 * Category id of such a subject is "cust_" + document id. Everything is cached in memory.
 */
public class CustomSubjects {
    public static final String PREFIX = "cust_";

    public static class Subject {
        public final String docId, name, description;
        public final int quizSize;
        final long time;
        Subject(String docId, String name, String description, int quizSize, long time) {
            this.docId = docId; this.name = name; this.description = description;
            this.quizSize = quizSize; this.time = time;
        }
        public String catId() { return PREFIX + docId; }
    }

    private static final List<Subject> subjects = new ArrayList<>();
    private static final Map<String, List<Question>> cache = new HashMap<>();

    /** Built-in subjects the teacher "deleted" (hidden from students). Stored in settings/hidden {ids:[...]}. */
    private static final Set<String> hidden = new HashSet<>();
    /** Error text of the last failed load (used to show the PERMISSION_DENIED help). null = ok. */
    public static String lastError = null;

    public static boolean isHidden(String catId) { return hidden.contains(catId); }

    public static void setHidden(String catId, boolean hide, Runnable done, java.util.function.Consumer<String> fail) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (hide) hidden.add(catId); else hidden.remove(catId);
        Map<String, Object> m = new HashMap<>();
        m.put("ids", new ArrayList<>(hidden));
        db.collection("settings").document("hidden").set(m)
                .addOnSuccessListener(x -> { if (done != null) done.run(); })
                .addOnFailureListener(e -> {
                    if (hide) hidden.remove(catId); else hidden.add(catId);
                    if (fail != null) fail.accept(e.getMessage());
                });
    }

    public static boolean isCustom(String catId) { return catId != null && catId.startsWith(PREFIX); }

    public static List<Subject> list() { return new ArrayList<>(subjects); }

    public static List<QuestionBank.Category> categories() {
        List<QuestionBank.Category> l = new ArrayList<>();
        for (Subject s : subjects) {
            l.add(new QuestionBank.Category(s.catId(), s.name,
                    s.description.isEmpty() ? "Added by teacher" : s.description));
        }
        return l;
    }

    public static String nameOf(String catId) {
        for (Subject s : subjects) if (s.catId().equals(catId)) return s.name;
        return null;
    }

    public static int quizSize(String catId) {
        for (Subject s : subjects) if (s.catId().equals(catId)) return s.quizSize;
        return QuestionBank.QUIZ_SIZE;
    }

    public static List<Question> questions(String catId) {
        List<Question> l = cache.get(catId);
        return l == null ? new ArrayList<>() : l;
    }

    /** Loads the subject list (needs a signed-in user). done is always called, also on failure. */
    @SuppressWarnings("unchecked")
    public static void load(Runnable done) {
        FirebaseFirestore.getInstance().collection("settings").document("hidden").get()
                .addOnSuccessListener(d -> {
                    hidden.clear();
                    List<String> ids = d.exists() ? (List<String>) d.get("ids") : null;
                    if (ids != null) hidden.addAll(ids);
                });
        FirebaseFirestore.getInstance().collection("subjects").get()
                .addOnSuccessListener(snap -> {
                    lastError = null;
                    subjects.clear();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        String name = d.getString("name");
                        if (name == null || name.trim().isEmpty()) continue;
                        String desc = d.getString("description");
                        Long qs = d.getLong("quizSize");
                        Long t = d.getLong("time");
                        subjects.add(new Subject(d.getId(), name.trim(), desc == null ? "" : desc.trim(),
                                qs == null || qs < 1 ? QuestionBank.QUIZ_SIZE : qs.intValue(), t == null ? 0 : t));
                    }
                    Collections.sort(subjects, (a, b) -> Long.compare(a.time, b.time));
                    if (done != null) done.run();
                })
                .addOnFailureListener(e -> { lastError = e.getMessage(); if (done != null) done.run(); });
    }

    /** Loads the questions of one subject into the cache. done is always called. */
    public static void loadQuestions(String catId, Runnable done) {
        final String name = nameOf(catId);
        String docId = catId.substring(PREFIX.length());
        FirebaseFirestore.getInstance().collection("subjects").document(docId).collection("questions").get()
                .addOnSuccessListener(snap -> {
                    List<Question> l = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Question q = fromDoc(d, name == null ? "Quiz" : name);
                        if (q != null) l.add(q);
                    }
                    cache.put(catId, l);
                    if (done != null) done.run();
                })
                .addOnFailureListener(e -> { if (done != null) done.run(); });
    }

    @SuppressWarnings("unchecked")
    private static Question fromDoc(DocumentSnapshot d, String subjectName) {
        String text = d.getString("text");
        List<String> opts = (List<String>) d.get("options");
        Long c = d.getLong("correct");
        if (text == null || opts == null || opts.size() < 4 || c == null || c < 0 || c >= opts.size()) return null;
        String correct = opts.get(c.intValue());
        List<String> sh = new ArrayList<>(opts.subList(0, 4));
        Collections.shuffle(sh);   // options are shuffled for every attempt
        String ex = d.getString("explanation");
        return new Question(text, sh.toArray(new String[0]), sh.indexOf(correct), "",
                ex == null ? "" : ex, subjectName);
    }
}
