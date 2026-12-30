package com.myquiz.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Draws the certificate as a Bitmap (1600 x 1130): dark brown-black page, left-aligned serif title, gold small caps,
 * big script name, two signature lines, gold wave lines at the bottom right and a gold medal with a red ribbon at the top right
 * (the winner cup sits inside the medal). QuizVerse logo at the top left.
 */
public class CertificateGenerator {
    private static final int W = 1600, H = 1130;
    private static final int GOLD = 0xFFE8B84D, GOLD_LIGHT = 0xFFF6DC8E, GOLD_DARK = 0xFFB8862B, GOLD_SMALL = 0xFFD2A85C;
    private static final float LEFT = 116f;

    /** Practice quiz certificate: no score, no percentage, no pass / fail. */
    public static Bitmap create(Context ctx, String name, String category, int score, int total, long time) {
        return create(ctx, name, category, score, total, time, false);
    }

    /** exam = true: the certificate also shows score, percentage and PASSED / FAILED (scheduled exams only). */
    public static Bitmap create(Context ctx, String name, String category, int score, int total, long time, boolean exam) {
        Bitmap bmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        drawBackground(c);
        drawWaves(c);
        drawMedalAndRibbon(c);

        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date(time > 0 ? time : System.currentTimeMillis()));

        // app logo, small, top left
        Bitmap logo = BitmapFactory.decodeResource(ctx.getResources(), R.drawable.brand_banner);
        if (logo != null) {
            int lw = 480, lh = lw * logo.getHeight() / logo.getWidth();
            Paint lp = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
            c.drawBitmap(logo, null, new Rect((int) LEFT, 20, (int) LEFT + lw, 20 + lh), lp);
            logo.recycle();
        }

        Typeface serif = Typeface.create(Typeface.SERIF, Typeface.NORMAL);
        Typeface serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD);
        Typeface script = Typeface.create("cursive", Typeface.NORMAL);   // Dancing Script on Android
        Typeface sans = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL);

        left(c, "CERTIFICATE OF", LEFT, 246, 88, 0xFFFFFFFF, serif, 0.02f, 1100);
        left(c, "COMPLETION", LEFT, 346, 88, 0xFFFFFFFF, serif, 0.02f, 1100);
        left(c, "THIS IS PROUDLY PRESENTED TO", LEFT, 424, 34, GOLD_SMALL, serif, 0.18f, 1100);
        left(c, name == null ? "Student" : name, LEFT - 6, 574, 96, 0xFFFFFFFF, script, 0f, 1090);

        left(c, "for successfully completing the quiz on", LEFT, 676, 34, 0xFFF1EDE4, serif, 0.04f, 1100);
        left(c, category, LEFT, 726, 40, GOLD_LIGHT, serifBold, 0.02f, 1100);
        if (exam) {
            final boolean pass = Grade.passed(score, total);
            left(c, "Score: " + score + " / " + total + "   \u2022   " + Grade.percent(score, total) + "%", LEFT, 782, 32, 0xFFF1EDE4, serif, 0.04f, 1100);

            // pass / fail badge under the medal (exam only)
            Paint badge = new Paint(Paint.ANTI_ALIAS_FLAG);
            badge.setColor(pass ? 0xFF10B981 : 0xFFEF4444);
            c.drawRoundRect(new RectF(1262, 446, 1500, 524), 22, 22, badge);
            Paint bt = new Paint(Paint.ANTI_ALIAS_FLAG);
            bt.setColor(0xFFFFFFFF);
            bt.setTextAlign(Paint.Align.CENTER);
            bt.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
            bt.setTextSize(44);
            c.drawText(pass ? "PASSED" : "FAILED", 1381, 500, bt);
        }

        // two signature blocks: Date | QuizVerse
        Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
        line.setShader(new LinearGradient(0, 0, 1000, 0, new int[]{0xFFB8862B, 0xFFF3D27A, 0xFFC99A35}, null, Shader.TileMode.CLAMP));
        line.setStrokeWidth(4);
        c.drawLine(LEFT, 866, 504, 866, line);
        c.drawLine(616, 866, 1006, 866, line);
        left(c, date.toUpperCase(Locale.getDefault()), LEFT, 922, 32, 0xFFFFFFFF, sans, 0.06f, 390);
        left(c, "Date", LEFT, 970, 24, 0xFFBFB8A8, sans, 0.04f, 390);
        left(c, "QUIZVERSE", 616, 922, 32, 0xFFFFFFFF, sans, 0.06f, 390);
        left(c, "Online Quiz Platform", 616, 970, 24, 0xFFBFB8A8, sans, 0.04f, 390);
        return bmp;
    }

    // ------------------------------------------------------------------ page

    private static void drawBackground(Canvas c) {
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setShader(new LinearGradient(0, 0, W * 0.4f, H, new int[]{0xFF2B2520, 0xFF1B1713, 0xFF100D0B}, new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, bg);
        // thin curve in the top-left corner
        Paint cv = new Paint(Paint.ANTI_ALIAS_FLAG);
        cv.setStyle(Paint.Style.STROKE);
        cv.setStrokeWidth(2.5f);
        cv.setColor(0x55C9A24A);
        Path p = new Path();
        p.moveTo(0, 470);
        p.quadTo(30, 130, 200, 0);
        c.drawPath(p, cv);
        // faint dotted pattern (top left)
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(0x14FFFFFF);
        for (int y = 40; y < 320; y += 22) for (int x = 20; x < 150; x += 22) c.drawCircle(x, y, 2.2f, dot);
    }

    private static void drawWaves(Canvas c) {
        // dark glossy shape on the right
        Path blob = new Path();
        blob.moveTo(1206, 892);
        blob.quadTo(1330, 640, 1600, 432);
        blob.lineTo(1600, H);
        blob.lineTo(1206, H);
        blob.close();
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setShader(new LinearGradient(1206, 432, 1600, H, new int[]{0xFF2E2822, 0xFF1A1612, 0xFF120F0C}, null, Shader.TileMode.CLAMP));
        c.drawPath(blob, fill);
        // halftone dots inside the shape
        c.save();
        c.clipPath(blob);
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(0x33B58B45);
        for (int y = 640; y < 900; y += 15) for (int x = 1390; x < 1600; x += 15) {
            float r = 1.2f + 2.4f * (x - 1390) / 210f * (1f - (y - 640) / 330f);
            c.drawCircle(x, y, Math.max(0.8f, r), dot);
        }
        c.restore();

        Paint gold = new Paint(Paint.ANTI_ALIAS_FLAG);
        gold.setStyle(Paint.Style.STROKE);
        gold.setStrokeCap(Paint.Cap.ROUND);
        gold.setShader(new LinearGradient(376, 1130, 1600, 800, new int[]{0xFF8A5A22, 0xFFE8B84D, 0xFFF6DC8E, 0xFFC99A35}, null, Shader.TileMode.CLAMP));
        // edge of the dark shape (brown)
        Paint edge = new Paint(gold);
        edge.setStrokeWidth(3.5f);
        edge.setShader(new LinearGradient(1206, 892, 1600, 432, new int[]{0xFFC98A3A, 0xFF8A5A22}, null, Shader.TileMode.CLAMP));
        Path e1 = new Path();
        e1.moveTo(1206, 892);
        e1.quadTo(1330, 640, 1600, 432);
        c.drawPath(e1, edge);
        Path e2 = new Path();
        e2.moveTo(1306, 882);
        e2.quadTo(1450, 760, 1600, 622);
        edge.setStrokeWidth(2.5f);
        c.drawPath(e2, edge);
        // bright gold wave, bottom left to right edge
        gold.setStrokeWidth(5f);
        Path w1 = new Path();
        w1.moveTo(376, 1130);
        w1.cubicTo(640, 1040, 900, 930, 1180, 922);
        w1.cubicTo(1400, 915, 1500, 870, 1600, 800);
        c.drawPath(w1, gold);
        gold.setStrokeWidth(4f);
        Path w2 = new Path();
        w2.moveTo(836, 1130);
        w2.cubicTo(1100, 1060, 1350, 1040, 1600, 990);
        c.drawPath(w2, gold);
        // fine parallel lines near the bottom right
        gold.setStrokeWidth(1.6f);
        gold.setAlpha(150);
        for (int i = 1; i <= 3; i++) {
            Path w = new Path();
            w.moveTo(1000 + i * 40, 1130);
            w.cubicTo(1200, 1085 + i * 8, 1400, 1070 + i * 10, 1600, 1040 + i * 14);
            c.drawPath(w, gold);
        }
    }

    // ------------------------------------------------------------------ medal + ribbon

    private static void drawMedalAndRibbon(Canvas c) {
        final float cx = 1342, cy = 262, r = 144;
        Paint f = new Paint(Paint.ANTI_ALIAS_FLAG);
        // leather corner, gold edge, red band with a white stripe (diagonal, top right)
        f.setColor(0xFF0B0907);
        poly(c, f, 1500, 0, 1600, 0, 1600, 75);
        f.setShader(new LinearGradient(1420, 0, 1600, 134, new int[]{0xFFF6DC8E, 0xFFC99A35, 0xFFE8B84D}, null, Shader.TileMode.CLAMP));
        poly(c, f, 1420, 0, 1500, 0, 1600, 75, 1600, 134);
        f.setShader(null);
        f.setColor(0xFFC4161C);
        poly(c, f, 1276, 0, 1420, 0, 1600, 134, 1600, 242);
        f.setColor(0xFFF3F0EA);
        poly(c, f, 1330, 0, 1352, 0, 1600, 186, 1600, 202);
        // red strap down to the medal
        f.setColor(0xFFB3121A);
        poly(c, f, 1262, 0, 1412, 0, 1374, 128, 1316, 128);
        f.setColor(0xFFF3F0EA);
        poly(c, f, 1330, 0, 1348, 0, 1340, 128, 1328, 128);
        // loop
        Paint loop = new Paint(Paint.ANTI_ALIAS_FLAG);
        loop.setStyle(Paint.Style.STROKE);
        loop.setStrokeWidth(9);
        loop.setColor(GOLD);
        c.drawCircle(cx, 138, 22, loop);

        // medal body
        Paint body = new Paint(Paint.ANTI_ALIAS_FLAG);
        body.setShader(new LinearGradient(cx - r, cy - r, cx + r, cy + r, new int[]{GOLD_LIGHT, GOLD, GOLD_DARK, 0xFFF3D27A}, new float[]{0f, 0.4f, 0.8f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, r, body);
        // ring of small stars
        Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
        star.setColor(0xFF9C6A1F);
        for (int i = 0; i < 18; i++) {
            double a = i * Math.PI * 2 / 18;
            c.drawPath(starPath(cx + (float) Math.cos(a) * 120, cy + (float) Math.sin(a) * 120, 8, 3.4f), star);
        }
        // inner disc with a diagonal shine
        float ri = 96;
        Paint inner = new Paint(Paint.ANTI_ALIAS_FLAG);
        inner.setShader(new LinearGradient(cx - ri, cy - ri, cx + ri, cy + ri,
                new int[]{0xFFF3D27A, 0xFFE8B84D, 0xFFF9E7B0, 0xFFC99A35}, new float[]{0f, 0.42f, 0.58f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, ri, inner);
        Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(5);
        rim.setColor(0xFFB8862B);
        c.drawCircle(cx, cy, ri, rim);
        rim.setStrokeWidth(3);
        rim.setColor(0x66FFFFFF);
        c.drawCircle(cx, cy, r - 3, rim);
        // winner cup embossed in the middle of the medal
        c.save();
        c.translate(cx, cy - 62);
        c.scale(0.62f, 0.62f);
        drawCup(c, 0, 0, 0xFF9C6A1F, 0xFF6E4F12, 0xFF6E4F12, 0xFF8A5A22);
        c.restore();
    }

    private static void poly(Canvas c, Paint p, float... pts) {
        Path path = new Path();
        path.moveTo(pts[0], pts[1]);
        for (int i = 2; i < pts.length; i += 2) path.lineTo(pts[i], pts[i + 1]);
        path.close();
        c.drawPath(path, p);
    }

    private static Path starPath(float cx, float cy, float r, float ri) {
        Path st = new Path();
        for (int i = 0; i < 10; i++) {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            float rr = i % 2 == 0 ? r : ri;
            float x = cx + (float) (Math.cos(ang) * rr), y = cy + (float) (Math.sin(ang) * rr);
            if (i == 0) st.moveTo(x, y); else st.lineTo(x, y);
        }
        st.close();
        return st;
    }

    /** Winner cup. cx = centre x, top = y of the rim. Colours are passed in so it can also be embossed on the medal. */
    private static void drawCup(Canvas c, float cx, float top, int fillC, int edgeC, int plateC, int handleC) {
        Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        fill.setStyle(Paint.Style.FILL);
        fill.setColor(fillC);
        Paint edge = new Paint(Paint.ANTI_ALIAS_FLAG);
        edge.setStyle(Paint.Style.STROKE);
        edge.setStrokeWidth(6);
        edge.setColor(edgeC);
        Paint handle = new Paint(edge);
        handle.setStrokeWidth(14);
        handle.setColor(handleC);
        c.drawArc(new RectF(cx - 118, top + 12, cx - 48, top + 82), 90, 180, false, handle);
        c.drawArc(new RectF(cx + 48, top + 12, cx + 118, top + 82), 270, 180, false, handle);
        Path bowl = new Path();
        bowl.moveTo(cx - 80, top);
        bowl.lineTo(cx + 80, top);
        bowl.cubicTo(cx + 80, top + 95, cx + 40, top + 125, cx, top + 130);
        bowl.cubicTo(cx - 40, top + 125, cx - 80, top + 95, cx - 80, top);
        bowl.close();
        c.drawPath(bowl, fill);
        c.drawPath(bowl, edge);
        Paint shine = new Paint(Paint.ANTI_ALIAS_FLAG);
        shine.setColor(0x55FFFFFF);
        c.drawRoundRect(new RectF(cx - 58, top + 14, cx - 40, top + 80), 9, 9, shine);
        Paint starP = new Paint(Paint.ANTI_ALIAS_FLAG);
        starP.setColor(plateC);
        c.drawPath(starPath(cx, top + 55, 26, 11), starP);
        c.drawRect(cx - 14, top + 128, cx + 14, top + 165, fill);
        c.drawRect(cx - 14, top + 128, cx + 14, top + 165, edge);
        RectF base = new RectF(cx - 62, top + 165, cx + 62, top + 192);
        c.drawRoundRect(base, 8, 8, fill);
        c.drawRoundRect(base, 8, 8, edge);
    }

    // ------------------------------------------------------------------ text

    /** Left-aligned text; the size shrinks until it fits maxWidth. */
    private static void left(Canvas c, String text, float x, float y, float size, int color, Typeface tf, float spacing, float maxWidth) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color);
        p.setTypeface(tf);
        p.setLetterSpacing(spacing);
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(size);
        while (p.measureText(text) > maxWidth && size > 18) {
            size -= 2;
            p.setTextSize(size);
        }
        c.drawText(text, x, y, p);
    }
}
