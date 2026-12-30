package com.myquiz.app;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/** Everything the study features keep on the phone (works with no internet): saved / known cards, last position, doubt history. */
public class StudyStore {
    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("qv_study", Context.MODE_PRIVATE);
    }

    public static String key(String category, Question q) {
        return category + "|" + q.text.hashCode();
    }

    public static Set<String> getSet(Context c, String name) {
        return new HashSet<>(sp(c).getStringSet(name, new HashSet<String>()));
    }

    /** Adds the key if missing, removes it if present. Returns true when it is now in the set. */
    public static boolean toggle(Context c, String name, String key) {
        Set<String> s = getSet(c, name);
        boolean on = !s.remove(key);
        if (on) s.add(key);
        sp(c).edit().putStringSet(name, s).apply();
        return on;
    }

    public static int getInt(Context c, String name) { return sp(c).getInt(name, 0); }

    public static void setInt(Context c, String name, int v) { sp(c).edit().putInt(name, v).apply(); }

    // ---- doubt history: newest first, max 30, each = {question, answer, source, time} ----
    public static List<String[]> doubts(Context c) {
        List<String[]> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp(c).getString("doubts", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                out.add(new String[]{o.optString("q"), o.optString("a"), o.optString("s"), o.optString("t")});
            }
        } catch (Exception ignored) { }
        return out;
    }

    public static void addDoubt(Context c, String q, String a, String source) {
        try {
            JSONArray old = new JSONArray(sp(c).getString("doubts", "[]"));
            JSONArray fresh = new JSONArray();
            fresh.put(new JSONObject().put("q", q).put("a", a).put("s", source).put("t", String.valueOf(System.currentTimeMillis())));
            for (int i = 0; i < old.length() && fresh.length() < 30; i++) {
                if (q.equalsIgnoreCase(old.getJSONObject(i).optString("q"))) continue;   // same doubt asked again: keep newest only
                fresh.put(old.getJSONObject(i));
            }
            sp(c).edit().putString("doubts", fresh.toString()).apply();
        } catch (Exception ignored) { }
    }
}
