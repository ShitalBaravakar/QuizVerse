package com.myquiz.app;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.text.format.Formatter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Study notes: the teacher uploads PDF / Excel files; teacher and students can open / download them. */
public class NotesActivity extends BaseNavActivity {
    private LinearLayout box;
    private boolean isTeacher = false;
    private final List<DocumentSnapshot> notes = new ArrayList<>();
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    private final ActivityResultLauncher<String[]> picker =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> { if (uri != null) askTitle(uri); });

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle("Study Notes");
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundResource(R.drawable.bg_gradient);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 16);
        box.setPadding(p, p, p, p);
        sv.addView(box);
        setContentView(sv);
        AnimatedBackground.attach(this);
        Teacher.check(t -> { isTeacher = t; build(); });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        FirebaseFirestore.getInstance().collection("notes").orderBy("time", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(s -> { notes.clear(); notes.addAll(s.getDocuments()); build(); })
                .addOnFailureListener(e -> {
                    FirebaseErr.show(this, "Could not load notes", e.getMessage());
                    build();
                });
    }

    private void build() {
        box.removeAllViews();
        box.addView(Ui.text(this, "\uD83D\uDCDD  Study Notes", 22, true, R.color.text_primary));
        box.addView(Ui.text(this, isTeacher ? "Upload PDF / Excel / image notes. Students can open and download them."
                : "Tap a note to open or download it.", 14, false, R.color.text_secondary), Ui.lp(this, 4));
        if (isTeacher) {
            MaterialButton up = Ui.button(this, "\u2B06  Upload note (PDF / Excel / Image)", false);
            up.setOnClickListener(v -> picker.launch(new String[]{"*/*"}));   // PDF, Excel, Word, images ... anything
            box.addView(up, Ui.lp(this, 12));
        }
        if (notes.isEmpty()) {
            box.addView(Ui.text(this, "No notes yet.", 15, false, R.color.text_secondary), Ui.lp(this, 24));
            return;
        }
        for (DocumentSnapshot d : notes) {
            Long size = d.getLong("size"), t = d.getLong("time");
            String sub = d.getString("fileName") + "  \u2022  "
                    + Formatter.formatShortFileSize(this, size == null ? 0 : size)
                    + "  \u2022  " + (t == null ? "" : fmt.format(new Date(t)))
                    + (d.getString("uploaderName") == null ? "" : "  \u2022  " + d.getString("uploaderName"));
            LinearLayout card = Ui.card(this);
            card.addView(Ui.text(this, "\uD83D\uDCC4  " + d.getString("title"), 16, true, R.color.text_primary));
            card.addView(Ui.text(this, sub, 12, false, R.color.text_secondary), Ui.lp(this, 4));
            card.setOnClickListener(v -> {
                List<String> items = new ArrayList<>();
                items.add("\u2B07  Download / Open");
                if (isTeacher) items.add("\uD83D\uDDD1  Delete");
                Dlg.choose(this, d.getString("title"), items.toArray(new String[0]), which -> {
                    if (which == 0) download(d); else confirmDelete(d);
                });
            });
            box.addView(card, Ui.lp(this, 10));
        }
    }

    // ---------------------------------------------------------------- upload

    private void askTitle(Uri uri) {
        final String fileName = fileNameOf(uri);
        final String mime = guessMime(fileName, getContentResolver().getType(uri));
        EditText et = new EditText(this);
        et.setText(fileName.replaceAll("\\.[^.]+$", ""));
        et.setSingleLine(true);
        LinearLayout f = new LinearLayout(this);
        int p = Ui.dp(this, 20);
        f.setPadding(p, p / 2, p, 0);
        f.addView(et, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        new AlertDialog.Builder(this)
                .setTitle("Note title")
                .setMessage(fileName)
                .setView(f)
                .setPositiveButton("Upload", (d, w) -> {
                    String title = et.getText().toString().trim();
                    if (title.isEmpty()) title = fileName;
                    doUpload(uri, title, fileName, mime);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void doUpload(Uri uri, String title, String fileName, String mime) {
        AlertDialog wait = new AlertDialog.Builder(this).setTitle("Uploading...")
                .setMessage("Please wait").setCancelable(false).create();
        wait.show();
        NoteStore.upload(this, uri, title, fileName, mime, err -> {
            wait.dismiss();
            if (err != null) {
                if (FirebaseErr.isPermission(err)) { FirebaseErr.rulesDialog(this, "Upload failed"); return; }
                new AlertDialog.Builder(this).setTitle("Upload failed").setMessage(err)
                        .setPositiveButton("OK", null).show();
                return;
            }
            Toast.makeText(this, "Note uploaded", Toast.LENGTH_SHORT).show();
            reload();
        });
    }

    private String fileNameOf(Uri uri) {
        String name = null;
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (i >= 0) name = c.getString(i);
            }
        } catch (Exception ignored) { }
        return name == null || name.isEmpty() ? "note" : name;
    }

    private static String guessMime(String fileName, String given) {
        String n = fileName.toLowerCase(Locale.ROOT);
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".xlsx")) return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        if (n.endsWith(".xls")) return "application/vnd.ms-excel";
        if (n.endsWith(".csv")) return "text/csv";
        if (n.endsWith(".docx")) return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        if (n.endsWith(".doc")) return "application/msword";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".webp")) return "image/webp";
        if (n.endsWith(".pptx")) return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        return given == null ? "application/octet-stream" : given;
    }

    // ---------------------------------------------------------------- download / delete

    private void download(DocumentSnapshot d) {
        Long chunks = d.getLong("chunks");
        final String fileName = d.getString("fileName") == null ? "note" : d.getString("fileName");
        final String mime = guessMime(fileName, d.getString("mime"));
        AlertDialog wait = new AlertDialog.Builder(this).setTitle("Downloading...")
                .setMessage("Please wait").setCancelable(false).create();
        wait.show();
        NoteStore.fetch(d.getId(), chunks == null ? 1 : chunks.intValue(), (data, err) -> {
            wait.dismiss();
            if (err != null) {
                new AlertDialog.Builder(this).setTitle("Download failed").setMessage(err)
                        .setPositiveButton("OK", null).show();
                return;
            }
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/QuizVerse");
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("Could not create file");
                try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                    os.write(data);
                }
                saved(uri, mime, fileName);
            } catch (Exception e) {
                Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saved(Uri uri, String mime, String fileName) {
        new AlertDialog.Builder(this)
                .setTitle("Downloaded \u2714")
                .setMessage(fileName + "\n\nSaved in Downloads/QuizVerse")
                .setPositiveButton("Open file", (dlg, w) -> {
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW);
                        i.setDataAndType(uri, mime);
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        startActivity(i);
                    } catch (Exception e) {
                        Toast.makeText(this, "No app found to open this file. Open it from Files > Downloads.", Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void confirmDelete(DocumentSnapshot d) {
        Dlg.confirm(this, "Delete note?", d.getString("title"), "Delete", true, () -> NoteStore.delete(d.getId(), err -> {
            if (err != null) FirebaseErr.show(this, "Could not delete", err);
            reload();
        }));
    }
}
