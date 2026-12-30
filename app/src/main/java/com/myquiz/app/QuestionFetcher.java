package com.myquiz.app;

import android.os.Handler;
import android.os.Looper;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Downloads ready-made multiple-choice questions from the free Open Trivia DB (https://opentdb.com).
 * No account and no API key are needed - only internet.
 */
public class QuestionFetcher {
    private static final String BASE = "https://opentdb.com/api.php?type=multiple&encode=url3986";

    /** Picks an Open Trivia category from the subject name. 9 = General Knowledge (default). */
    static int categoryFor(String subject) {
        String s = subject == null ? "" : subject.toLowerCase(Locale.US);
        if (s.contains("general")) return 9;
        if (s.contains("computer") || s.contains("it ") || s.contains("programming") || s.contains("cyber")) return 18;
        if (s.contains("math")) return 19;
        if (s.contains("science") || s.contains("physics") || s.contains("chemistry") || s.contains("biology")) return 17;
        if (s.contains("history")) return 23;
        if (s.contains("geograph")) return 22;
        if (s.contains("sport") || s.contains("cricket")) return 21;
        if (s.contains("politic") || s.contains("civics")) return 24;
        if (s.contains("film") || s.contains("movie") || s.contains("cinema")) return 11;
        if (s.contains("music")) return 12;
        if (s.contains("mytholog")) return 20;
        if (s.contains("animal")) return 27;
        if (s.contains("art")) return 25;
        return 9;
    }

    /** Fetches up to `total` new questions (skips the ones already in `existing`). Callback runs on the main thread. */
    public static void generate(String subject, Set<String> existing, int total, AiGenerator.Callback cb) {
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            List<AiGenerator.Gen> out = new ArrayList<>();
            String error = null;
            try {
                int cat = categoryFor(subject);
                Set<String> seen = new HashSet<>(existing);
                int amount = Math.min(50, total);
                for (int attempt = 0; attempt < 4 && out.size() < total; attempt++) {
                    main.post(() -> cb.onProgress("Downloading questions from the internet...\nPlease wait."));
                    String url = BASE + "&amount=" + amount + "&category=" + cat;
                    JSONObject r = new JSONObject(get(url));
                    int code = r.optInt("response_code", 0);
                    if (code == 5) { Thread.sleep(6000); continue; }          // rate limit: 1 request / 5 sec
                    if (code == 1) { if (amount > 10) { amount = 10; continue; } break; }   // not enough questions
                    if (code != 0) throw new Exception("Question server error (code " + code + ")");
                    JSONArray arr = r.getJSONArray("results");
                    for (int i = 0; i < arr.length() && out.size() < total; i++) {
                        JSONObject o = arr.getJSONObject(i);
                        AiGenerator.Gen g = new AiGenerator.Gen();
                        g.q = dec(o.getString("question"));
                        g.correct = dec(o.getString("correct_answer"));
                        JSONArray w = o.getJSONArray("incorrect_answers");
                        if (w.length() < 3 || seen.contains(g.q)) continue;
                        g.w1 = dec(w.getString(0));
                        g.w2 = dec(w.getString(1));
                        g.w3 = dec(w.getString(2));
                        g.explanation = "Correct answer: " + g.correct;
                        seen.add(g.q);
                        out.add(g);
                    }
                    if (out.size() < total) Thread.sleep(6000);   // be polite before asking again for the missing ones
                }
                if (out.isEmpty() && error == null) error = "No new questions received. Try again in a minute.";
            } catch (Exception e) {
                error = e.getMessage() == null ? e.toString() : e.getMessage();
                if (e instanceof java.io.IOException) error = "Could not reach the internet. Check your connection and try again.";
            }
            final String err = error;
            main.post(() -> cb.onDone(out, err));
        }).start();
    }

    private static String dec(String s) throws Exception { return URLDecoder.decode(s, "UTF-8").trim(); }

    private static String get(String u) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        if (c.getResponseCode() == 429) return "{\"response_code\":5}";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        }
    }
}
