package com.myquiz.app;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Environment;
import android.database.Cursor;
import android.provider.MediaStore;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Saves the teacher's (filtered) results list to Downloads as CSV (opens in Excel) or PDF. */
public class ExportHelper {
    private static final SimpleDateFormat FMT = new SimpleDateFormat("dd MMM yyyy hh:mm a", Locale.getDefault());

    public static void save(Activity a, List<ResultItem> rows, boolean pdf) {
        try {
            String name = "QuizVerse_Results_" + System.currentTimeMillis() + (pdf ? ".pdf" : ".csv");
            String mime = pdf ? "application/pdf" : "text/csv";
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
            cv.put(MediaStore.Downloads.MIME_TYPE, mime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Could not create file");
            try (OutputStream os = a.getContentResolver().openOutputStream(uri)) {
                if (pdf) writePdf(os, rows); else writeCsv(os, rows);
            }
            showSaved(a, uri, mime, name);
        } catch (Exception e) {
            Toast.makeText(a, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** After saving: tells the person where the file is and offers "Open Downloads" / "Open file". */
    private static void showSaved(Activity a, Uri uri, String mime, String name) {
        Dlg.sheet(a, "Download complete \u2714", name + "\n\nSaved in your phone's Downloads folder.",
                new String[]{"Open file", "Open Downloads", "Close"},
                new int[]{Dlg.FILLED, Dlg.SOFT, Dlg.OUTLINED}, false, which -> {
                    if (which == 1) { openDownloads(a); return; }
                    if (which != 0) return;
                    try {
                        Intent i = new Intent(Intent.ACTION_VIEW);
                        i.setDataAndType(uri, mime);
                        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        a.startActivity(i);
                    } catch (Exception noViewer) {
                        Toast.makeText(a, "No app can open this file here. Opening Downloads...", Toast.LENGTH_LONG).show();
                        openDownloads(a);
                    }
                });
    }

    /** Opens the system Downloads screen (the file is listed there). */
    private static void openDownloads(Activity a) {
        try {
            a.startActivity(new Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS));
        } catch (Exception e) {
            Toast.makeText(a, "Open the Files app > Downloads", Toast.LENGTH_LONG).show();
        }
    }

    /** Real .xlsx: sheet "Results" = every attempt of the last 365 days (all students), sheet "Summary" = one row per student. */
    public static void saveYearExcel(Activity a, List<ResultItem> all) {
        try {
            long from = System.currentTimeMillis() - 365L * 24 * 60 * 60 * 1000;
            List<ResultItem> rows = new java.util.ArrayList<>();
            for (ResultItem r : all) if (r.time >= from) rows.add(r);
            if (rows.isEmpty()) { Toast.makeText(a, "No results in the last 1 year", Toast.LENGTH_LONG).show(); return; }

            SimpleDateFormat dfmt = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            SimpleDateFormat tfmt = new SimpleDateFormat("hh:mm a", Locale.getDefault());

            List<Object[]> s1 = new java.util.ArrayList<>();
            s1.add(new Object[]{"Name", "Email", "Subject", "Score", "Total", "Percent", "Date", "Time"});
            for (ResultItem r : rows) {
                s1.add(new Object[]{r.displayName(), r.email, QuestionBank.nameOf(r.category), r.score, r.total,
                        r.percent(), dfmt.format(new Date(r.time)), tfmt.format(new Date(r.time))});
            }

            // per-student summary
            java.util.Map<String, int[]> agg = new java.util.LinkedHashMap<>(); // uid -> {attempts, sumPercent, best}
            java.util.Map<String, ResultItem> who = new java.util.HashMap<>();
            java.util.Map<String, Long> last = new java.util.HashMap<>();
            for (ResultItem r : rows) {
                int[] g = agg.get(r.uid);
                if (g == null) { g = new int[3]; agg.put(r.uid, g); who.put(r.uid, r); }
                g[0]++; g[1] += r.percent(); g[2] = Math.max(g[2], r.percent());
                Long l = last.get(r.uid);
                if (l == null || r.time > l) last.put(r.uid, r.time);
            }
            List<String> uids = new java.util.ArrayList<>(agg.keySet());
            java.util.Collections.sort(uids, (x, y) -> who.get(x).displayName().compareToIgnoreCase(who.get(y).displayName()));
            List<Object[]> s2 = new java.util.ArrayList<>();
            s2.add(new Object[]{"Name", "Email", "Attempts", "Average %", "Best %", "Last exam"});
            for (String u : uids) {
                int[] g = agg.get(u);
                ResultItem r = who.get(u);
                s2.add(new Object[]{r.displayName(), r.email, g[0], Math.round(g[1] / (float) g[0]), g[2],
                        dfmt.format(new Date(last.get(u)))});
            }

            String name = "QuizVerse_1Year_Report_" + new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date()) + ".xlsx";
            String mime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
            cv.put(MediaStore.Downloads.MIME_TYPE, mime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Could not create file");
            try (OutputStream os = a.getContentResolver().openOutputStream(uri)) {
                new XlsxWriter()
                        .addSheet("Results", s1, new int[]{24, 30, 26, 8, 8, 9, 14, 11})
                        .addSheet("Summary", s2, new int[]{24, 30, 10, 11, 9, 14})
                        .write(os);
            }
            showSaved(a, uri, mime, name);
        } catch (Exception e) {
            Toast.makeText(a, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    /** Fixed file name: the same file is rewritten every time, so there is always ONE up-to-date Excel. */
    public static final String LIVE_FILE = "QuizVerse_Results.xlsx";

    /**
     * Silent auto-update: rebuilds Downloads/QuizVerse_Results.xlsx from ALL results
     * (sheet "Results" + sheet "Summary"). Creates the file the first time, later overwrites it.
     * Called automatically when the Teacher Dashboard loads (teachers are the only ones who can read all results).
     */
    public static void autoUpdateExcel(Activity a, List<ResultItem> all) {
        if (all == null || all.isEmpty()) return;
        new Thread(() -> {
            try {
                List<ResultItem> rows = new java.util.ArrayList<>(all);
                java.util.Collections.sort(rows, (x, y) -> Long.compare(x.time, y.time)); // oldest first
                List<Object[]>[] sheets = buildSheets(rows);
                String mime = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
                Uri uri = findLiveFile(a);
                OutputStream os = null;
                if (uri != null) {
                    try { os = a.getContentResolver().openOutputStream(uri, "wt"); } catch (Exception ignored) { os = null; }
                }
                if (os == null) { // first time (or the old file belongs to an older install)
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Downloads.DISPLAY_NAME, LIVE_FILE);
                    cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                    cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    uri = a.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                    if (uri == null) throw new Exception("Could not create file");
                    os = a.getContentResolver().openOutputStream(uri, "wt");
                }
                try {
                    new XlsxWriter()
                            .addSheet("Results", sheets[0], new int[]{24, 30, 26, 8, 8, 9, 14, 11})
                            .addSheet("Summary", sheets[1], new int[]{24, 30, 10, 11, 9, 14})
                            .write(os);
                } finally { os.close(); }
                final int n = rows.size();
                a.runOnUiThread(() -> Toast.makeText(a,
                        "Excel updated: Downloads/" + LIVE_FILE + " (" + n + " results)", Toast.LENGTH_SHORT).show());
            } catch (Exception e) {
                // silent: manual Export still works
            }
        }).start();
    }

    /** Deletes Downloads/QuizVerse_Results.xlsx (if this install created it). */
    public static void deleteLiveExcel(Activity a) {
        try {
            Uri u = findLiveFile(a);
            if (u != null) a.getContentResolver().delete(u, null, null);
        } catch (Exception ignored) { }
    }

    private static Uri findLiveFile(Activity a) {
        try (Cursor c = a.getContentResolver().query(MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                new String[]{MediaStore.Downloads._ID},
                MediaStore.Downloads.DISPLAY_NAME + "=? AND " + MediaStore.Downloads.RELATIVE_PATH + "=?",
                new String[]{LIVE_FILE, Environment.DIRECTORY_DOWNLOADS + "/"}, null)) {
            if (c != null && c.moveToFirst())
                return android.content.ContentUris.withAppendedId(MediaStore.Downloads.EXTERNAL_CONTENT_URI, c.getLong(0));
        } catch (Exception ignored) { }
        return null;
    }

    /** Builds [Results rows, Summary rows] (first row = header) from the given results. */
    @SuppressWarnings("unchecked")
    private static List<Object[]>[] buildSheets(List<ResultItem> rows) {
        SimpleDateFormat dfmt = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        SimpleDateFormat tfmt = new SimpleDateFormat("hh:mm a", Locale.getDefault());

        List<Object[]> s1 = new java.util.ArrayList<>();
        s1.add(new Object[]{"Name", "Email", "Subject", "Score", "Total", "Percent", "Date", "Time"});
        for (ResultItem r : rows) {
            s1.add(new Object[]{r.displayName(), r.email, QuestionBank.nameOf(r.category), r.score, r.total,
                    r.percent(), dfmt.format(new Date(r.time)), tfmt.format(new Date(r.time))});
        }

        java.util.Map<String, int[]> agg = new java.util.LinkedHashMap<>(); // uid -> {attempts, sumPercent, best}
        java.util.Map<String, ResultItem> who = new java.util.HashMap<>();
        java.util.Map<String, Long> last = new java.util.HashMap<>();
        for (ResultItem r : rows) {
            int[] g = agg.get(r.uid);
            if (g == null) { g = new int[3]; agg.put(r.uid, g); who.put(r.uid, r); }
            g[0]++; g[1] += r.percent(); g[2] = Math.max(g[2], r.percent());
            Long l = last.get(r.uid);
            if (l == null || r.time > l) last.put(r.uid, r.time);
        }
        List<String> uids = new java.util.ArrayList<>(agg.keySet());
        java.util.Collections.sort(uids, (x, y) -> who.get(x).displayName().compareToIgnoreCase(who.get(y).displayName()));
        List<Object[]> s2 = new java.util.ArrayList<>();
        s2.add(new Object[]{"Name", "Email", "Attempts", "Average %", "Best %", "Last exam"});
        for (String u : uids) {
            int[] g = agg.get(u);
            ResultItem r = who.get(u);
            s2.add(new Object[]{r.displayName(), r.email, g[0], Math.round(g[1] / (float) g[0]), g[2],
                    dfmt.format(new Date(last.get(u)))});
        }
        return new List[]{s1, s2};
    }

    private static String csv(String s) {
        return "\"" + (s == null ? "" : s.replace("\"", "\"\"")) + "\"";
    }

    private static void writeCsv(OutputStream os, List<ResultItem> rows) throws Exception {
        StringBuilder sb = new StringBuilder("\uFEFF");
        sb.append("Name,Email,Subject,Score,Total,Percent,Date\n");
        for (ResultItem r : rows) {
            sb.append(csv(r.displayName())).append(',').append(csv(r.email)).append(',')
                    .append(csv(QuestionBank.nameOf(r.category))).append(',')
                    .append(r.score).append(',').append(r.total).append(',').append(r.percent()).append("%,")
                    .append(csv(FMT.format(new Date(r.time)))).append('\n');
        }
        os.write(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    private static String cut(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 1) + "\u2026";
    }

    private static void writePdf(OutputStream os, List<ResultItem> rows) throws Exception {
        PdfDocument doc = new PdfDocument();
        Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        Paint head = new Paint(Paint.ANTI_ALIAS_FLAG);
        head.setTextSize(11);
        head.setTypeface(Typeface.DEFAULT_BOLD);
        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setTextSize(11);

        int pageNo = 1;
        PdfDocument.Page page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, pageNo).create());
        Canvas c = page.getCanvas();
        c.drawText("QuizVerse - Results", 30, 40, title);
        c.drawText(rows.size() + " attempts  \u2022  " + new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date()), 30, 58, body);
        int y = 86;
        y = header(c, head, y);
        for (ResultItem r : rows) {
            if (y > 800) {
                doc.finishPage(page);
                pageNo++;
                page = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, pageNo).create());
                c = page.getCanvas();
                y = header(c, head, 40);
            }
            c.drawText(cut(r.displayName(), 22), 30, y, body);
            c.drawText(cut(QuestionBank.nameOf(r.category), 26), 180, y, body);
            c.drawText(r.score + " / " + r.total, 385, y, body);
            c.drawText(r.percent() + "%", 440, y, body);
            c.drawText(new SimpleDateFormat("dd MMM yy", Locale.getDefault()).format(new Date(r.time)), 485, y, body);
            y += 20;
        }
        doc.finishPage(page);
        doc.writeTo(os);
        doc.close();
    }

    private static int header(Canvas c, Paint head, int y) {
        c.drawText("Name", 30, y, head);
        c.drawText("Subject", 180, y, head);
        c.drawText("Score", 385, y, head);
        c.drawText("%", 440, y, head);
        c.drawText("Date", 485, y, head);
        return y + 22;
    }
}
