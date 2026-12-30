package com.myquiz.app;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.List;

/** Neat Material form fields (outlined boxes with a label) for the dialogs. */
public class Form {
    /** Outlined text box with a floating label and optional helper text. */
    public static TextInputLayout field(Context c, String label, String helper, int inputType) {
        TextInputLayout tl = new TextInputLayout(c, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        tl.setHint(label);
        if (helper != null) tl.setHelperText(helper);
        TextInputEditText et = new TextInputEditText(tl.getContext());
        et.setInputType(inputType);
        tl.addView(et, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return tl;
    }

    /** Outlined drop-down list. selected[0] always holds the chosen position; onChange runs when it changes. */
    public static TextInputLayout dropdown(Context c, String label, List<String> items, int[] selected, Runnable onChange) {
        TextInputLayout tl = new TextInputLayout(c, null, com.google.android.material.R.attr.textInputOutlinedExposedDropdownMenuStyle);
        tl.setHint(label);
        MaterialAutoCompleteTextView ac = new MaterialAutoCompleteTextView(tl.getContext());
        ac.setInputType(android.text.InputType.TYPE_NULL);
        ac.setAdapter(new android.widget.ArrayAdapter<>(c, android.R.layout.simple_list_item_1, items));
        selected[0] = 0;
        ac.setText(items.get(0), false);
        ac.setOnItemClickListener((p, v, pos, id) -> { selected[0] = pos; if (onChange != null) onChange.run(); });
        tl.addView(ac, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return tl;
    }

    public static String text(TextInputLayout tl) {
        return tl.getEditText() == null ? "" : tl.getEditText().getText().toString().trim();
    }

    /** Padded vertical container used as the dialog body. */
    public static LinearLayout body(Context c) {
        LinearLayout f = new LinearLayout(c);
        f.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(c, 20);
        f.setPadding(p, Ui.dp(c, 8), p, 0);
        return f;
    }

    public static TextView note(Context c, String s) {
        return Ui.text(c, s, 13, false, R.color.text_secondary);
    }
}
