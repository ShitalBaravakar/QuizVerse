package com.myquiz.app;

/** Pass / fail rule. A student passes with at least PASS_PERCENT % of the marks (change the number here if needed). */
public class Grade {
    public static final int PASS_PERCENT = 40;

    public static int percent(int score, int total) {
        return total <= 0 ? 0 : Math.round(score * 100f / total);
    }

    public static boolean passed(int score, int total) {
        return total > 0 && score * 100f / total >= PASS_PERCENT;
    }

    public static String label(int score, int total) {
        return passed(score, total) ? "PASS" : "FAIL";
    }
}
