package com.myquiz.app;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/** Asks Firestore whether the signed-in user is a teacher. */
public class Teacher {
    public interface Cb { void on(boolean isTeacher); }

    public static void check(Cb cb) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { cb.on(false); return; }
        FirebaseFirestore.getInstance().collection("users").document(u.getUid()).get()
                .addOnSuccessListener(d -> cb.on("teacher".equals(d.getString("role"))))
                .addOnFailureListener(e -> cb.on(false));
    }
}
