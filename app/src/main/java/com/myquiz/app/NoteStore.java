package com.myquiz.app;

import android.content.Context;
import android.net.Uri;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.Blob;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Notes (PDF / Excel / ...) kept in Firestore, so no Firebase Storage / billing plan is needed.
 * notes/{id} = details, notes/{id}/chunks/{000,001,..} = the file cut in ~800 KB pieces.
 */
public class NoteStore {
    public static final int MAX_BYTES = 8 * 1024 * 1024;   // 8 MB per file
    private static final int CHUNK = 800_000;

    public interface Done { void on(String error); }
    public interface Fetched { void on(byte[] data, String error); }

    public static void upload(Context c, Uri uri, String title, String fileName, String mime, Done done) {
        new Thread(() -> {
            final byte[] data;
            try (InputStream is = c.getContentResolver().openInputStream(uri)) {
                if (is == null) throw new Exception("Could not open the file");
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                byte[] buf = new byte[16384];
                int n;
                while ((n = is.read(buf)) > 0) {
                    bo.write(buf, 0, n);
                    if (bo.size() > MAX_BYTES) throw new Exception("File is too big (max 8 MB)");
                }
                data = bo.toByteArray();
            } catch (Exception e) {
                final String m = e.getMessage();
                android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
                h.post(() -> done.on(m == null ? "Could not read the file" : m));
                return;
            }
            android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
            h.post(() -> startWrite(data, title, fileName, mime, done));
        }).start();
    }

    private static void startWrite(byte[] data, String title, String fileName, String mime, Done done) {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { done.on("Please login again"); return; }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        final String id = db.collection("notes").document().getId();
        final int n = Math.max(1, (data.length + CHUNK - 1) / CHUNK);
        final CollectionReference col = db.collection("notes").document(id).collection("chunks");
        writeChunk(col, data, 0, n, () -> {
            Map<String, Object> m = new HashMap<>();
            m.put("title", title);
            m.put("fileName", fileName);
            m.put("mime", mime);
            m.put("size", (long) data.length);
            m.put("chunks", (long) n);
            m.put("uploaderUid", u.getUid());
            m.put("uploaderName", UserStore.displayName(u));
            m.put("time", System.currentTimeMillis());
            db.collection("notes").document(id).set(m)
                    .addOnSuccessListener(x -> done.on(null))
                    .addOnFailureListener(e -> done.on(e.getMessage()));
        }, done);
    }

    private static void writeChunk(CollectionReference col, byte[] data, int i, int n, Runnable allDone, Done fail) {
        if (i >= n) { allDone.run(); return; }
        int from = i * CHUNK, to = Math.min(data.length, from + CHUNK);
        Map<String, Object> m = new HashMap<>();
        m.put("i", (long) i);
        m.put("data", Blob.fromBytes(Arrays.copyOfRange(data, from, to)));
        col.document(String.format(java.util.Locale.US, "%03d", i)).set(m)
                .addOnSuccessListener(x -> writeChunk(col, data, i + 1, n, allDone, fail))
                .addOnFailureListener(e -> fail.on(e.getMessage()));
    }

    public static void fetch(String noteId, int chunks, Fetched cb) {
        FirebaseFirestore.getInstance().collection("notes").document(noteId).collection("chunks").get()
                .addOnSuccessListener(snap -> {
                    List<DocumentSnapshot> docs = new ArrayList<>(snap.getDocuments());
                    Collections.sort(docs, (a, b) -> {
                        Long x = a.getLong("i"), y = b.getLong("i");
                        return Long.compare(x == null ? 0 : x, y == null ? 0 : y);
                    });
                    if (docs.size() < chunks) { cb.on(null, "File is incomplete. Ask the teacher to upload it again."); return; }
                    ByteArrayOutputStream bo = new ByteArrayOutputStream();
                    for (DocumentSnapshot d : docs) {
                        Blob b = d.getBlob("data");
                        if (b != null) { byte[] part = b.toBytes(); bo.write(part, 0, part.length); }
                    }
                    cb.on(bo.toByteArray(), null);
                })
                .addOnFailureListener(e -> cb.on(null, e.getMessage()));
    }

    public static void delete(String noteId, Done done) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("notes").document(noteId).collection("chunks").get()
                .addOnSuccessListener(snap -> {
                    WriteBatch b = db.batch();
                    for (DocumentSnapshot d : snap.getDocuments()) b.delete(d.getReference());
                    b.delete(db.collection("notes").document(noteId));
                    b.commit().addOnSuccessListener(x -> done.on(null)).addOnFailureListener(e -> done.on(e.getMessage()));
                })
                .addOnFailureListener(e -> done.on(e.getMessage()));
    }
}
