package com.myquiz.app;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

/** Small helpers for the user profile (name shown on certificates, role = student / teacher). */
public class UserStore {
    /** Creates users/{uid}. role = "student" or "teacher" (a teacher also needs the access code - see firestore.rules). */
    public static void create(String uid, String name, String email, String role, String teacherCode,
                              com.google.android.gms.tasks.OnCompleteListener<Void> done) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("email", email);
        m.put("role", role);
        if ("teacher".equals(role)) m.put("teacherCode", teacherCode);
        FirebaseFirestore.getInstance().collection("users").document(uid).set(m).addOnCompleteListener(done);
    }

    /** Kept for existing callers: plain student account. */
    public static void create(String uid, String name, String email) {
        create(uid, name, email, "student", null, t -> { });
    }

    public static String displayName(FirebaseUser u) {
        if (u == null) return "Student";
        String n = u.getDisplayName();
        if (n != null && !n.trim().isEmpty()) return n.trim();
        String e = u.getEmail();
        return e != null ? e.split("@")[0] : "Student";
    }
}
