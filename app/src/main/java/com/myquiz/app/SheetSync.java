package com.myquiz.app;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.json.JSONObject;

/**
 * Talks to a Google Sheet through a Google Apps Script web app (setup: SHEET_SETUP.txt).
 * - push():     after every finished exam, adds one row.
 * - pushAll():  Teacher Dashboard -> Export -> "Send all results to Google Sheet" (old rows too; duplicates are skipped by ID).
 * - clearAll(): "Clear all data" also empties the sheet (keeps the header row).
 * If SCRIPT_URL is empty nothing happens.
 */
public class SheetSync {
    /** Paste the Apps Script "Web app" URL here (ends with /exec). */
    public static final String SCRIPT_URL = "";
    /** Must be the same text as SECRET inside the Apps Script. */
    public static final String SECRET = "change-me";

    /** true = the teacher also gets an e-mail every time a student submits his/her exam (uses the daily e-mail limit). */
    public static final boolean MAIL_TEACHER_ON_SUBMIT = true;

    public static boolean isConfigured() {
        return SCRIPT_URL != null && !SCRIPT_URL.isEmpty();
    }

    private static JSONObject row(String id, String name, String email, String category,
                                  int score, int total, int percent, long time) throws Exception {
        JSONObject j = new JSONObject();
        j.put("secret", SECRET);
        j.put("id", id);
        j.put("name", name);
        j.put("email", email == null ? "" : email);
        j.put("subject", QuestionBank.nameOf(category));
        j.put("score", score);
        j.put("total", total);
        j.put("percent", percent);
        j.put("time", time);
        return j;
    }

    /** Returns the script's reply ("ok", "dup", "denied", ...) or null if the request failed. */
    private static String post(JSONObject j) { return post(j, 20000); }

    private static String post(JSONObject j, int readTimeoutMs) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(SCRIPT_URL).openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(10000);
            c.setReadTimeout(readTimeoutMs);
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream os = c.getOutputStream()) {
                os.write(j.toString().getBytes(StandardCharsets.UTF_8));
            }
            int code = c.getResponseCode();
            if (code >= 200 && code < 400) return "ok";
            return null;
        } catch (Exception e) {
            return null; // offline / script error: the result is still safe in Firestore
        } finally {
            if (c != null) c.disconnect();
        }
    }

    /** Link put in the exam e-mail: a small page (served by the Apps Script) that opens the exam in the app. */
    public static String joinLink(String examId) { return SCRIPT_URL + "?join=" + examId; }

    /** Sends an e-mail to every address in `to` through the Apps Script (MailApp). attach may be null. */
    public static void sendMail(List<String> to, String subject, String html, String text, String attachName, byte[] attach) {
        if (!isConfigured() || to == null || to.isEmpty()) return;
        new Thread(() -> {
            try {
                JSONObject j = new JSONObject();
                j.put("secret", SECRET);
                j.put("action", "mail");
                j.put("to", new org.json.JSONArray(to));
                j.put("subject", subject);
                j.put("html", html);
                j.put("text", text);
                if (attach != null) {
                    j.put("attachName", attachName);
                    j.put("attachData", android.util.Base64.encodeToString(attach, android.util.Base64.NO_WRAP));
                }
                post(j, 120000);
            } catch (Exception ignored) { }
        }).start();
    }

    public static void push(String id, String name, String email, String category, int score, int total, int percent, long time) {
        if (!isConfigured()) return;
        new Thread(() -> {
            try { post(row(id, name, email, category, score, total, percent, time)); } catch (Exception ignored) { }
        }).start();
    }

    /** Sends every result one after another (one thread, so the script is never hit in parallel). */
    public static void pushAll(List<ResultItem> all, Runnable onDone) {
        new Thread(() -> {
            int ok = 0;
            for (ResultItem r : all) {
                try {
                    if (post(row(r.id, r.displayName(), r.email, r.category, r.score, r.total, r.percent(), r.time)) != null) ok++;
                } catch (Exception ignored) { }
            }
            if (onDone != null) onDone.run();
        }).start();
    }

    /** Empties the sheet's Results rows (header stays). Runs on the calling thread - call from a background thread. */
    public static void clearAllBlocking() {
        if (!isConfigured()) return;
        try {
            JSONObject j = new JSONObject();
            j.put("secret", SECRET);
            j.put("action", "clear");
            post(j);
        } catch (Exception ignored) { }
    }
}
