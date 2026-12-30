package com.myquiz.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.button.MaterialButton;

/**
 * One standard look for every pop-up in the app: rounded card, title, message and REAL buttons
 * (filled / outlined / soft / red). Plain AlertDialogs get the same look from the theme (see QV.Dialog in themes.xml).
 */
public class Dlg {
    public interface IntCb { void on(int which); }

    /** Button looks used by {@link #sheet}. */
    public static final int FILLED = 0, OUTLINED = 1, SOFT = 2, DANGER = 3;

    public static final int RED = 0xFFC62828;

    /** Title + message + [Cancel] [Yes]. danger = the Yes button is red (delete etc.). */
    public static AlertDialog confirm(Context c, String title, String message, String yes, boolean danger, Runnable onYes) {
        AlertDialog d = new AlertDialog.Builder(c)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(yes, (x, w) -> { if (onYes != null) onYes.run(); })
                .setNegativeButton("Cancel", null)
                .create();
        if (danger) d.setOnShowListener(x -> makeDanger(d));
        d.show();
        return d;
    }

    /** Title + message + one OK button. */
    public static AlertDialog info(Context c, String title, String message) {
        AlertDialog d = new AlertDialog.Builder(c).setTitle(title).setMessage(message)
                .setPositiveButton("OK", null).create();
        d.show();
        return d;
    }

    /** Turns the positive button of a plain AlertDialog red (call after show, or inside setOnShowListener). */
    public static void makeDanger(AlertDialog d) {
        android.widget.Button b = d.getButton(AlertDialog.BUTTON_POSITIVE);
        if (b == null) return;
        if (b instanceof MaterialButton) ((MaterialButton) b).setBackgroundTintList(ColorStateList.valueOf(RED));
        b.setTextColor(0xFFFFFFFF);
    }

    /** A list of choices as full-width buttons, with a Cancel button at the bottom. */
    public static AlertDialog choose(Context c, String title, String[] labels, IntCb cb) {
        int[] st = new int[labels.length];
        java.util.Arrays.fill(st, SOFT);
        return sheet(c, title, null, labels, st, true, cb);
    }

    /**
     * Title, optional message and a column of full-width buttons (labels[i] looks like styles[i]).
     * cb gets the index of the tapped button. withCancel adds an outlined Cancel button (no callback).
     */
    public static AlertDialog sheet(Context c, String title, String message, String[] labels, int[] styles,
                                    boolean withCancel, IntCb cb) {
        return form(c, title, message, null, labels, styles, withCancel, w -> { if (cb != null) cb.on(w); return true; }, null);
    }

    /** Like IntCb, but returns true to close the pop-up and false to keep it open (wrong input etc.). */
    public interface BoolCb { boolean on(int which); }

    /**
     * THE standard pop-up: title, optional message, optional body view (text boxes, big code ...) and a column of
     * full-width buttons. Used by every screen so all pop-ups look the same.
     * out (optional) receives the created buttons so the caller can enable / disable them.
     */
    public static AlertDialog form(Context c, String title, String message, View body, String[] labels, int[] styles,
                                   boolean withCancel, BoolCb cb, MaterialButton[] out) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(c, 22);
        root.setPadding(p, p, p, Ui.dp(c, 16));
        root.addView(Ui.text(c, title, 20, true, R.color.text_primary));
        if (message != null && !message.isEmpty()) {
            root.addView(Ui.text(c, message, 15, false, R.color.text_secondary), Ui.lp(c, 10));
        }
        if (body != null) root.addView(body, Ui.lp(c, 14));
        final AlertDialog[] holder = new AlertDialog[1];
        for (int i = 0; i < labels.length; i++) {
            final int k = i;
            int s = styles != null && i < styles.length ? styles[i] : SOFT;
            MaterialButton b = styled(c, labels[i], s);
            b.setOnClickListener(v -> {
                boolean close = cb == null || cb.on(k);
                if (close && holder[0] != null) holder[0].dismiss();
            });
            if (out != null && i < out.length) out[i] = b;
            root.addView(b, Ui.lp(c, i == 0 ? 18 : 8));
        }
        if (withCancel) {
            MaterialButton cancel = styled(c, "Cancel", OUTLINED);
            cancel.setOnClickListener(v -> { if (holder[0] != null) holder[0].dismiss(); });
            root.addView(cancel, Ui.lp(c, labels.length == 0 ? 18 : 8));
        }
        ScrollView sv = new ScrollView(c);
        sv.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog d = new AlertDialog.Builder(c).setView(sv).create();
        holder[0] = d;
        d.show();
        return d;
    }

    /**
     * Danger confirmation (delete all data ...): a red list of what will happen, and the red button stays
     * disabled until the person types the keyword (for example DELETE).
     */
    public static AlertDialog confirmTyped(Context c, String title, String message, String[] items, String keyword,
                                           String yes, Runnable onYes) {
        LinearLayout body = new LinearLayout(c);
        body.setOrientation(LinearLayout.VERTICAL);
        if (items != null && items.length > 0) {
            LinearLayout list = new LinearLayout(c);
            list.setOrientation(LinearLayout.VERTICAL);
            android.graphics.drawable.GradientDrawable lb = new android.graphics.drawable.GradientDrawable();
            lb.setColor(0xFFFEF2F2);
            lb.setStroke(Ui.dp(c, 1), 0xFFFECACA);
            lb.setCornerRadius(Ui.dp(c, 14));
            list.setBackground(lb);
            int lp = Ui.dp(c, 14);
            list.setPadding(lp, Ui.dp(c, 8), lp, Ui.dp(c, 8));
            for (String r : items) {
                TextView t = Ui.text(c, r, 15, false, R.color.text_primary);
                t.setTextColor(0xFF7F1D1D);
                t.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 4));
                list.addView(t);
            }
            body.addView(list);
        }
        final com.google.android.material.textfield.TextInputLayout tl = Form.field(c, "Type " + keyword + " to confirm", null,
                android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
                        | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        body.addView(tl, Ui.lp(c, 14));
        final MaterialButton[] btn = new MaterialButton[1];
        AlertDialog d = form(c, title, message, body, new String[]{yes}, new int[]{DANGER}, true, w -> {
            if (!keyword.equals(Form.text(tl))) return false;
            if (onYes != null) onYes.run();
            return true;
        }, btn);
        btn[0].setEnabled(false);
        btn[0].setAlpha(0.45f);
        if (tl.getEditText() != null) {
            tl.getEditText().addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int a, int b, int c2) { }
                @Override public void onTextChanged(CharSequence s, int a, int b, int c2) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    boolean ok = keyword.equals(s.toString().trim());
                    btn[0].setEnabled(ok);
                    btn[0].setAlpha(ok ? 1f : 0.45f);
                }
            });
        }
        return d;
    }

    /** A MaterialButton in one of the four looks. */
    public static MaterialButton styled(Context c, String label, int style) {
        MaterialButton b = Ui.button(c, label, style == OUTLINED);
        if (style == SOFT) {
            b.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(c, R.color.btn_soft)));
            b.setTextColor(androidx.core.content.ContextCompat.getColor(c, R.color.text_primary));
        } else if (style == DANGER) {
            b.setBackgroundTintList(ColorStateList.valueOf(RED));
            b.setTextColor(0xFFFFFFFF);
        }
        return b;
    }
}
