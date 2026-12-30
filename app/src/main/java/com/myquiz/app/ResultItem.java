package com.myquiz.app;

import com.google.firebase.firestore.DocumentSnapshot;

public class ResultItem {
    public String id = "", uid = "", name = "", email = "", category = "", examId = "";
    public int score, total;
    public long time;

    public int percent() {
        return total == 0 ? 0 : Math.round(score * 100f / total);
    }

    public String displayName() {
        if (name != null && !name.isEmpty()) return name;
        return email != null ? email : "Unknown";
    }

    public static ResultItem from(DocumentSnapshot d) {
        ResultItem r = new ResultItem();
        r.id = d.getId();
        r.uid = str(d.getString("uid"));
        r.name = str(d.getString("name"));
        r.email = str(d.getString("email"));
        r.category = str(d.getString("category"));
        r.examId = str(d.getString("examId"));
        Long s = d.getLong("score"), t = d.getLong("total"), tm = d.getLong("time");
        r.score = s == null ? 0 : s.intValue();
        r.total = t == null ? 0 : t.intValue();
        r.time = tm == null ? 0 : tm;
        return r;
    }

    private static String str(String s) { return s == null ? "" : s; }
}
