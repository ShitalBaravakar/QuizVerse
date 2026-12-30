package com.myquiz.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.util.List;

/** Card list for "My Results": coloured % badge, subject, date, progress bar and score. */
public class MyResultAdapter extends BaseAdapter {
    public static class Row {
        public final String title, sub, right, arrow;
        public final int percent;
        public Row(String title, String sub, String right, int percent, String arrow) {
            this.title = title; this.sub = sub; this.right = right; this.percent = percent; this.arrow = arrow;
        }
    }

    private final Context ctx;
    private List<Row> rows;

    public MyResultAdapter(Context ctx, List<Row> rows) { this.ctx = ctx; this.rows = rows; }

    /** Swap the rows and refresh in place (the list keeps its header and the search box keeps focus). */
    public void setRows(List<Row> newRows) { this.rows = newRows; notifyDataSetChanged(); }

    @Override public int getCount() { return rows.size(); }
    @Override public Object getItem(int i) { return rows.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int i, View v, ViewGroup parent) {
        boolean fresh = v == null;
        if (fresh) {
            v = LayoutInflater.from(ctx).inflate(R.layout.item_my_result, parent, false);
            Anim.enter(v, i);   // rows slide in one after another the first time they appear
            Anim.pressEffect(v);
        }
        Row r = rows.get(i);
        int color = r.percent >= 75 ? 0xFF10B981 : r.percent >= 50 ? 0xFFD9A441 : 0xFFEF4444;
        TextView badge = v.findViewById(R.id.tvBadge);
        GradientDrawable g;
        if (badge.getTag() instanceof GradientDrawable) {
            g = (GradientDrawable) badge.getTag();      // reuse: no new object on every scroll
        } else {
            g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            badge.setBackground(g);
            badge.setTag(g);
        }
        g.setColor(color);
        badge.setText(r.percent + "%");
        ((TextView) v.findViewById(R.id.tvTitle)).setText(r.title);
        ((TextView) v.findViewById(R.id.tvDate)).setText(r.sub);
        ((TextView) v.findViewById(R.id.tvScore)).setText(r.right);
        ((TextView) v.findViewById(R.id.tvArrow)).setText(r.arrow);
        ProgressBar pb = v.findViewById(R.id.pbScore);
        pb.setMax(100);
        pb.setProgress(r.percent);                      // no animation while scrolling
        pb.setProgressTintList(ColorStateList.valueOf(color));
        return v;
    }
}
