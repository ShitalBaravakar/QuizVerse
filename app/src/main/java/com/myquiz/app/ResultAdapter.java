package com.myquiz.app;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

public class ResultAdapter extends BaseAdapter {
    public static class Row {
        public final String title, sub, right;
        public Row(String title, String sub, String right) { this.title = title; this.sub = sub; this.right = right; }
    }

    private final Context ctx;
    private final List<Row> rows;

    public ResultAdapter(Context ctx, List<Row> rows) { this.ctx = ctx; this.rows = rows; }

    @Override public int getCount() { return rows.size(); }
    @Override public Object getItem(int i) { return rows.get(i); }
    @Override public long getItemId(int i) { return i; }

    @Override
    public View getView(int i, View v, ViewGroup parent) {
        if (v == null) v = LayoutInflater.from(ctx).inflate(R.layout.item_result, parent, false);
        Row r = rows.get(i);
        ((TextView) v.findViewById(R.id.tvTitle)).setText(r.title);
        ((TextView) v.findViewById(R.id.tvSub)).setText(r.sub);
        ((TextView) v.findViewById(R.id.tvRight)).setText(r.right);
        return v;
    }
}
