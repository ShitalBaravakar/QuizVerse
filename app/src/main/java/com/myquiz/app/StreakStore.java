package com.myquiz.app;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Daily streak: number of days in a row the student finished at least one quiz (stored in users/{uid}). */
public class StreakStore {
    public interface Callback { void done(int streak); }

    private static String dayString(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    private static String today() { return dayString(Calendar.getInstance()); }

    private static String yesterday() {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, -1);
        return dayString(c);
    }

    /** Streak to show right now (0 if the chain is already broken). */
    public static int current(DocumentSnapshot doc) {
        if (doc == null || !doc.exists()) return 0;
        String last = doc.getString("lastDay");
        Long s = doc.getLong("streak");
        if (last == null || s == null) return 0;
        return (last.equals(today()) || last.equals(yesterday())) ? s.intValue() : 0;
    }

    /** Call when a quiz is finished. */
    public static void record(String uid, Callback cb) {
        final DocumentReference ref = FirebaseFirestore.getInstance().collection("users").document(uid);
        ref.get().addOnSuccessListener(doc -> {
            String last = doc.getString("lastDay");
            Long s = doc.getLong("streak");
            int old = s == null ? 0 : s.intValue();
            if (today().equals(last)) { cb.done(Math.max(old, 1)); return; }
            final int ns = yesterday().equals(last) ? old + 1 : 1;
            Long b = doc.getLong("bestStreak");
            Map<String, Object> m = new HashMap<>();
            m.put("lastDay", today());
            m.put("streak", ns);
            m.put("bestStreak", Math.max(b == null ? 0 : b.intValue(), ns));
            ref.update(m).addOnSuccessListener(x -> cb.done(ns));
        });
    }
}
