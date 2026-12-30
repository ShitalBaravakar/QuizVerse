package com.myquiz.app;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

/**
 * Teacher: a real phone notification (status bar) every time a student submits an exam, like the exam
 * notice the students get. Tap it to open that exam's results. (Works while the app is running; the
 * e-mail from ExamMail.teacherAlert covers the time the app is closed.)
 */
public class ExamNotifier {
    private static final String CHANNEL = "exam_results";

    /** Android 13+: the teacher has to allow notifications once. */
    public static void askPermission(Activity a) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(a, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            a.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 71);
        }
    }

    private static void makeChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm == null || nm.getNotificationChannel(CHANNEL) != null) return;
        NotificationChannel ch = new NotificationChannel(CHANNEL, "Exam results", NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("A student submitted an exam");
        nm.createNotificationChannel(ch);
    }

    public static void submitted(Context c, String examId, String student, String examTitle, int score, int total) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        makeChannel(c);
        Intent i = new Intent(c, ExamResultsActivity.class);
        i.putExtra("examId", examId);
        PendingIntent pi = PendingIntent.getActivity(c, examId == null ? 0 : examId.hashCode(), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        int pct = Grade.percent(score, total);
        NotificationCompat.Builder b = new NotificationCompat.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_medal)
                .setContentTitle("\uD83D\uDCEC Exam submitted: " + examTitle)
                .setContentText(student + " scored " + score + " / " + total + " (" + pct + "%)  \u2022  " + Grade.label(score, total))
                .setStyle(new NotificationCompat.BigTextStyle().bigText(student + " scored " + score + " / " + total
                        + " (" + pct + "%)  \u2022  " + Grade.label(score, total) + "\nTap to see all marks."))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pi);
        try {
            NotificationManagerCompat.from(c).notify((int) (System.currentTimeMillis() & 0x7fffffff), b.build());
        } catch (SecurityException ignored) { }
    }
}
