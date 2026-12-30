package com.myquiz.app;

import android.text.TextUtils;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Builds the e-mails of the exam feature (the sending itself is done by SheetSync / Google Apps Script). */
public class ExamMail {
    private static String when(long t) {
        return new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date(t));
    }

    private static String e(String s) { return TextUtils.htmlEncode(s == null ? "" : s); }

    private static String row(String k, String v) {
        return "<tr><td style=\"padding:6px 12px 6px 0;color:#777\">" + k + "</td><td style=\"padding:6px 0;font-weight:bold\">"
                + v + "</td></tr>";
    }

    /** Sent to every student when a teacher schedules an exam. */
    public static void announce(List<String> emails, String examId, String title, String subject, String teacher,
                                long start, long end, int minutes, int marks) {
        String link = SheetSync.joinLink(examId);
        String html = "<div style=\"font-family:Arial,sans-serif;max-width:520px;margin:auto\">"
                + "<h2 style=\"color:#9C6A1F\">📅 New exam: " + e(title) + "</h2>"
                + "<p>" + e(teacher) + " has scheduled an exam for you on QuizVerse.</p>"
                + "<table>"
                + row("Teacher", e(teacher))
                + row("Subject", e(subject))
                + row("Starts", e(when(start)))
                + row("Ends", e(when(end)))
                + row("Duration", minutes + " minutes")
                + row("Total marks", String.valueOf(marks))
                + "</table>"
                + "<p style=\"margin:24px 0\"><a href=\"" + link + "\" style=\"background:#E8B84D;color:#000;padding:14px 26px;"
                + "border-radius:10px;text-decoration:none;font-size:17px\">Join exam</a></p>"
                + "<p style=\"color:#777;font-size:13px\">Open this e-mail on your Android phone, tap <b>Join exam</b>, log in to QuizVerse "
                + "and the exam opens. You can start it only between the start and end time. Do not leave the app during the exam.</p>"
                + "</div>";
        String text = "New exam: " + title + "\nTeacher: " + teacher + "\nSubject: " + subject + "\nStarts: " + when(start)
                + "\nEnds: " + when(end) + "\nDuration: " + minutes + " min\nTotal marks: " + marks + "\nJoin: " + link;
        SheetSync.sendMail(emails, "New exam: " + title + " (" + when(start) + ")", html, text, null, null);
    }

    /** Sent to the teacher each time a student submits his/her exam. */
    public static void teacherAlert(String teacherEmail, String student, String studentEmail, String examTitle, int score, int total) {
        int pct = total == 0 ? 0 : Math.round(score * 100f / total);
        String html = "<div style=\"font-family:Arial,sans-serif;max-width:520px;margin:auto\">"
                + "<h2 style=\"color:#9C6A1F\">\uD83D\uDCEC Exam submitted</h2>"
                + "<table>" + row("Exam", e(examTitle)) + row("Student", e(student)) + row("E-mail", e(studentEmail))
                + row("Marks", score + " / " + total + " (" + pct + "%)") + row("Result", Grade.label(score, total)) + row("Submitted", e(when(System.currentTimeMillis())))
                + "</table><p style=\"color:#777;font-size:13px\">See everyone's marks in QuizVerse &gt; Exams &gt; Exam results.</p></div>";
        String text = student + " (" + studentEmail + ") submitted " + examTitle + ": " + score + " / " + total + " (" + pct + "%)";
        java.util.List<String> to = new java.util.ArrayList<>();
        to.add(teacherEmail);
        SheetSync.sendMail(to, "Exam submitted: " + student + " - " + examTitle + " (" + score + "/" + total + ")", html, text, null, null);
    }

    /** Sent to a student right after he/she submits an exam. */
    public static void certificate(String email, String name, String examTitle, String subject, int score, int total, byte[] png) {
        String html = "<div style=\"font-family:Arial,sans-serif;max-width:520px;margin:auto\">"
                + "<h2 style=\"color:#9C6A1F\">🏆 Your certificate</h2>"
                + "<p>Hi " + e(name) + ", you have completed <b>" + e(examTitle) + "</b>.</p>"
                + "<table>" + row("Subject", e(subject)) + row("Your marks", score + " / " + total)
                + row("Percentage", Grade.percent(score, total) + "%")
                + row("Result", Grade.passed(score, total) ? "PASS" : "FAIL") + "</table>"
                + "<p>Your certificate is attached to this e-mail.</p></div>";
        String text = "Hi " + name + ", you completed " + examTitle + ". Marks: " + score + " / " + total
                + " (" + Grade.percent(score, total) + "%) - " + Grade.label(score, total) + ". Your certificate is attached.";
        java.util.List<String> to = new java.util.ArrayList<>();
        to.add(email);
        SheetSync.sendMail(to, "Your certificate: " + examTitle, html, text, "Certificate_" + examTitle.replaceAll("[^A-Za-z0-9]+", "_") + ".png", png);
    }
}
