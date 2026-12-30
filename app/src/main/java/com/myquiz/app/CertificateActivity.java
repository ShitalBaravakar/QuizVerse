package com.myquiz.app;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class CertificateActivity extends AppCompatActivity {
    private Bitmap bitmap;
    private String fileBase;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_certificate);
        setTitle("Certificate");

        String name = getIntent().getStringExtra("name");
        String category = getIntent().getStringExtra("category");
        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);
        long time = getIntent().getLongExtra("time", System.currentTimeMillis());
        String shownName = name == null ? "Student" : name;
        String catName = QuestionBank.nameOf(category);

        boolean exam = getIntent().getBooleanExtra("exam", false);
        bitmap = CertificateGenerator.create(this, shownName, catName, score, total, time, exam);
        fileBase = "Certificate_" + (category == null ? "quiz" : category) + "_" + time;
        ImageView iv = (ImageView) findViewById(R.id.ivCertificate);
        iv.setImageBitmap(bitmap);
        // reveal: the certificate unfolds slowly, then a small shower of gold particles
        iv.setAlpha(0f);
        iv.setScaleX(0.85f);
        iv.setScaleY(0.85f);
        iv.setRotationX(35f);
        iv.animate().alpha(1f).scaleX(1f).scaleY(1f).rotationX(0f).setStartDelay(150).setDuration(900)
                .setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f)).start();
        ConfettiView.showGold(this);

        // Two simple buttons; a dialog then asks "Image or PDF" (same idea as Sign in -> Student/Teacher)
        findViewById(R.id.btnSave).setOnClickListener(v ->
                Dlg.choose(this, "Download certificate as", new String[]{"\uD83D\uDDBC  Image", "\uD83D\uDCC4  PDF"}, which -> {
                    if (which == 0) saveToGallery(); else downloadAndOpenPdf();
                }));
        findViewById(R.id.btnShare).setOnClickListener(v ->
                Dlg.choose(this, "Share certificate as", new String[]{"\uD83D\uDDBC  Image", "\uD83D\uDCC4  PDF"}, which -> {
                    if (which == 0) shareImage(); else sharePdf();
                }));
        findViewById(R.id.btnHome).setOnClickListener(v -> goHome());
        findViewById(R.id.btnExit).setOnClickListener(v ->
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .setTitle("Exit QuizVerse?")
                        .setMessage("The app will close.")
                        .setPositiveButton("Exit", (d, w) -> finishAffinity())
                        .setNegativeButton("Cancel", null)
                        .show());
    }

    /** Goes back to the home page (category list) so another exam can be started. */
    private void goHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        finish();
    }

    /** Writes the certificate as a one-page PDF into the given stream. */
    private void writePdf(OutputStream os) throws Exception {
        PdfDocument doc = new PdfDocument();
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(bitmap.getWidth(), bitmap.getHeight(), 1).create());
        page.getCanvas().drawBitmap(bitmap, 0, 0, null);
        doc.finishPage(page);
        doc.writeTo(os);
        doc.close();
    }

    private void downloadAndOpenPdf() {
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, fileBase + ".pdf");
            cv.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Could not create file");
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                writePdf(os);
            }
            Toast.makeText(this, "Saved to Downloads", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(Intent.ACTION_VIEW);
            i.setDataAndType(uri, "application/pdf");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            try {
                startActivity(i);
            } catch (Exception noViewer) {
                Toast.makeText(this, "PDF saved, but no PDF viewer app found", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void sharePdf() {
        try {
            File dir = new File(getCacheDir(), "certificates");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cache folder error");
            File f = new File(dir, fileBase + ".pdf");
            try (FileOutputStream fos = new FileOutputStream(f)) {
                writePdf(fos);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("application/pdf");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "Share certificate"));
        } catch (Exception e) {
            Toast.makeText(this, "Share failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void saveToGallery() {
        try {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, fileBase + ".png");
            cv.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            cv.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/QuizVerse");
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Could not create file");
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, os);
            }
            Toast.makeText(this, "Saved to Pictures/QuizVerse", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void shareImage() {
        try {
            File dir = new File(getCacheDir(), "certificates");
            if (!dir.exists() && !dir.mkdirs()) throw new Exception("Cache folder error");
            File f = new File(dir, fileBase + ".png");
            try (FileOutputStream fos = new FileOutputStream(f)) {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", f);
            Intent i = new Intent(Intent.ACTION_SEND);
            i.setType("image/png");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i, "Share certificate"));
        } catch (Exception e) {
            Toast.makeText(this, "Share failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
