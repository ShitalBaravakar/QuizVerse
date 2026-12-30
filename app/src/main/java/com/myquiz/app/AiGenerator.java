package com.myquiz.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Writes multiple-choice questions + answers + explanations with the Anthropic (Claude) API.
 * The teacher pastes his/her own API key once; it is stored only in this phone's private app storage.
 */
public class AiGenerator {
    /** If the API says the model is unknown, change this to a current model name from docs.anthropic.com. */
    public static final String MODEL = "claude-sonnet-5-5";
    private static final String ENDPOINT = "https://api.anthropic.com/v1/messages";

    public static class Gen { public String q, correct, w1, w2, w3, explanation; }

    public interface Callback {
        void onProgress(String message);
        /** result may hold some questions even when error != null (partial result). */
        void onDone(List<Gen> result, String error);
    }

    public static String getKey(Context c) {
        return c.getSharedPreferences("qv_ai", Context.MODE_PRIVATE).getString("key", "");
    }

    public static void setKey(Context c, String key) {
        c.getSharedPreferences("qv_ai", Context.MODE_PRIVATE).edit().putString("key", key.trim()).apply();
    }

    public static void generate(Context c, String subject, String description, int total, Callback cb) {
        final String key = getKey(c).trim();
        final Handler main = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            final List<Gen> all = new ArrayList<>();
            try {
                final int perCall = 25;
                final int calls = (total + perCall - 1) / perCall;
                for (int i = 0; i < calls; i++) {
                    final int n = Math.min(perCall, total - all.size());
                    final int step = i + 1;
                    main.post(() -> cb.onProgress("Writing questions (" + step + " / " + calls + ")...\nPlease wait, about 30-60 seconds each."));
                    String reply = call(key, prompt(subject, description, n, all));
                    all.addAll(parse(reply));
                }
                final List<Gen> done = new ArrayList<>(all);
                main.post(() -> cb.onDone(done, null));
            } catch (final Exception e) {
                final List<Gen> partial = new ArrayList<>(all);
                final String msg = e.getMessage() == null ? e.toString() : e.getMessage();
                main.post(() -> cb.onDone(partial, msg));
            }
        }).start();
    }

    private static String prompt(String subject, String description, int n, List<Gen> already) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are a college exam paper setter. Write exactly ").append(n)
                .append(" multiple-choice questions for the subject \"").append(subject).append("\"");
        if (description != null && !description.trim().isEmpty()) sb.append(" (").append(description.trim()).append(")");
        sb.append(".\nLevel: diploma / engineering college students. English.\n")
                .append("Rules:\n")
                .append("- Exactly one correct answer. The 3 wrong answers must be believable.\n")
                .append("- No \"all of the above\" / \"none of the above\". Keep every option short.\n")
                .append("- Cover many different topics of the subject. No two questions may test the same thing.\n")
                .append("- explanation: one short sentence saying why the answer is correct.\n");
        if (!already.isEmpty()) {
            sb.append("- Do NOT repeat these questions that are already written:\n");
            for (Gen g : already) {
                String s = g.q.length() > 70 ? g.q.substring(0, 70) : g.q;
                sb.append("  * ").append(s).append("\n");
            }
        }
        sb.append("Reply with ONLY a JSON array (no markdown, no text before or after). Each item:\n")
                .append("{\"q\":\"question\",\"correct\":\"right answer\",\"w1\":\"wrong 1\",\"w2\":\"wrong 2\",\"w3\":\"wrong 3\",\"explanation\":\"...\"}");
        return sb.toString();
    }

    private static String call(String key, String prompt) throws Exception {
        JSONObject body = new JSONObject();
        body.put("model", MODEL);
        body.put("max_tokens", 8000);
        JSONArray msgs = new JSONArray();
        msgs.put(new JSONObject().put("role", "user").put("content", prompt));
        body.put("messages", msgs);

        HttpURLConnection c = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(20000);
        c.setReadTimeout(150000);
        c.setDoOutput(true);
        c.setRequestProperty("content-type", "application/json");
        c.setRequestProperty("x-api-key", key);
        c.setRequestProperty("anthropic-version", "2023-06-01");
        try (OutputStream os = c.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        int code = c.getResponseCode();
        InputStream is = code >= 400 ? c.getErrorStream() : c.getInputStream();
        String resp = readAll(is);
        if (code >= 400) {
            String msg = "HTTP " + code;
            try { msg = new JSONObject(resp).getJSONObject("error").getString("message"); } catch (Exception ignored) { }
            if (code == 401) msg = "API key is not valid. Tap \"AI key\" and enter it again.";
            throw new Exception(msg);
        }
        JSONArray content = new JSONObject(resp).getJSONArray("content");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < content.length(); i++) {
            JSONObject b = content.getJSONObject(i);
            if ("text".equals(b.optString("type"))) sb.append(b.optString("text"));
        }
        return sb.toString();
    }

    private static List<Gen> parse(String text) throws Exception {
        int a = text.indexOf('['), b = text.lastIndexOf(']');
        if (a < 0 || b <= a) throw new Exception("The AI reply could not be read. Please try again.");
        JSONArray arr = new JSONArray(text.substring(a, b + 1));
        List<Gen> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            Gen g = new Gen();
            g.q = o.optString("q").trim();
            g.correct = o.optString("correct").trim();
            g.w1 = o.optString("w1").trim();
            g.w2 = o.optString("w2").trim();
            g.w3 = o.optString("w3").trim();
            g.explanation = o.optString("explanation").trim();
            if (g.q.isEmpty() || g.correct.isEmpty() || g.w1.isEmpty() || g.w2.isEmpty() || g.w3.isEmpty()) continue;
            out.add(g);
        }
        return out;
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
        is.close();
        return bo.toString("UTF-8");
    }
}
