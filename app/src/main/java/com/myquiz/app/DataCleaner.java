package com.myquiz.app;

import android.app.Activity;
import android.widget.Toast;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * "Clear all data" (Teacher Dashboard): deletes ALL results, mistakes and leaderboard rows from Firebase,
 * the auto Excel file (Downloads/QuizVerse_Results.xlsx) and the Google Sheet rows.
 * Accounts (users) and the teacher code (config) are NOT deleted. Needs the updated firestore.rules published.
 */
public class DataCleaner {
    private static final String[] COLLECTIONS = {"results", "mistakes", "leaderboard"};

    public static void clearAll(Activity a, Runnable onSuccess) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        AtomicInteger left = new AtomicInteger(COLLECTIONS.length);
        final boolean[] failed = {false};
        for (String name : COLLECTIONS) {
            db.collection(name).get().addOnSuccessListener(snap -> {
                List<DocumentSnapshot> docs = snap.getDocuments();
                List<WriteBatch> batches = new ArrayList<>();
                WriteBatch b = null;
                for (int i = 0; i < docs.size(); i++) {
                    if (i % 400 == 0) { b = db.batch(); batches.add(b); }
                    b.delete(docs.get(i).getReference());
                }
                if (batches.isEmpty()) { oneDone(a, left, failed, onSuccess); return; }
                AtomicInteger bl = new AtomicInteger(batches.size());
                for (WriteBatch wb : batches) {
                    wb.commit().addOnSuccessListener(v -> {
                        if (bl.decrementAndGet() == 0) oneDone(a, left, failed, onSuccess);
                    }).addOnFailureListener(e -> fail(a, left, failed, onSuccess, e));
                }
            }).addOnFailureListener(e -> fail(a, left, failed, onSuccess, e));
        }
    }

    private static void fail(Activity a, AtomicInteger left, boolean[] failed, Runnable ok, Exception e) {
        if (!failed[0]) {
            failed[0] = true;
            FirebaseErr.show(a, "Could not clear data", e.getMessage());
        }
    }

    private static void oneDone(Activity a, AtomicInteger left, boolean[] failed, Runnable onSuccess) {
        if (left.decrementAndGet() != 0 || failed[0]) return;
        new Thread(() -> {
            ExportHelper.deleteLiveExcel(a);
            SheetSync.clearAllBlocking();
            a.runOnUiThread(() -> {
                Toast.makeText(a, "All data cleared", Toast.LENGTH_LONG).show();
                if (onSuccess != null) onSuccess.run();
            });
        }).start();
    }
}
