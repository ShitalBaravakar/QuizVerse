package com.myquiz.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class TeacherDashboardActivity extends BaseNavActivity {
    private android.view.View header;
    private LinearLayout chartCard;
    private BarChartView chart;
    private LinearLayout pieCard, weekCard;
    private PieChartView pie;
    private BarChartView weekChart;
    private int chartSig = -1;
    private final List<ResultItem> all = new ArrayList<>();
    private final SimpleDateFormat fmt = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
    private ListView list;
    private MyResultAdapter adapter;
    private String filterUid = null;
    private List<ResultItem> shownResults = new ArrayList<>();
    private String query = "";
    private String subject = null;
    private List<QuestionBank.Category> cats = QuestionBank.allCategories();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_teacher);
        setTitle("Teacher Dashboard");
        AnimatedBackground.attach(this);
        list = findViewById(R.id.lvResults);
        header = getLayoutInflater().inflate(R.layout.teacher_header, list, false);
        list.addHeaderView(header, null, false);
        // analytics: average % per subject (bars grow when shown)
        chartCard = Ui.card(this);
        chartCard.addView(Ui.text(this, "\uD83D\uDCC8  Class average by subject", 16, true, R.color.text_primary));
        chart = new BarChartView(this);
        chartCard.addView(chart, Ui.lp(this, 8));
        chartCard.setVisibility(android.view.View.GONE);
        ((LinearLayout) header).addView(chartCard, 1, Ui.lp(this, 12));
        // score distribution (donut) and activity of the last 7 days
        pieCard = Ui.card(this);
        pieCard.addView(Ui.text(this, "\uD83C\uDFAF  Score distribution", 16, true, R.color.text_primary));
        pieCard.addView(Ui.text(this, "All attempts by result", 12, false, R.color.text_secondary));
        pie = new PieChartView(this);
        pieCard.addView(pie, Ui.lp(this, 8));
        pieCard.setVisibility(android.view.View.GONE);
        ((LinearLayout) header).addView(pieCard, 2, Ui.lp(this, 12));
        weekCard = Ui.card(this);
        weekCard.addView(Ui.text(this, "\uD83D\uDCC5  Weekly activity", 16, true, R.color.text_primary));
        weekCard.addView(Ui.text(this, "Quizzes taken in the last 7 days", 12, false, R.color.text_secondary));
        weekChart = new BarChartView(this);
        weekCard.addView(weekChart, Ui.lp(this, 8));
        weekCard.setVisibility(android.view.View.GONE);
        ((LinearLayout) header).addView(weekCard, 3, Ui.lp(this, 12));
        adapter = new MyResultAdapter(this, new ArrayList<>());
        list.setAdapter(adapter); // set ONCE: setting a new adapter on every letter made the search box lose focus

        // search box + subject filter + export + weak topics
        android.widget.EditText etSearch = header.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b2, int d) { }
            @Override public void onTextChanged(CharSequence c, int a, int b2, int d) { }
            @Override public void afterTextChanged(android.text.Editable e) {
                String q = e.toString().trim().toLowerCase(Locale.getDefault());
                if (q.equals(query)) return;
                query = q;
                render();
                // safety: if the list refresh took the focus away, give it back so typing continues
                etSearch.post(() -> {
                    if (!etSearch.hasFocus()) {
                        etSearch.requestFocus();
                        etSearch.setSelection(etSearch.getText().length());
                        android.view.inputmethod.InputMethodManager imm =
                                (android.view.inputmethod.InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                        if (imm != null) imm.showSoftInput(etSearch, 0);
                    }
                });
            }
        });
        setupSubjectSpinner();
        CustomSubjects.load(() -> { cats = QuestionBank.allCategories(); setupSubjectSpinner(); });
        header.findViewById(R.id.btnExport).setOnClickListener(v -> {
            final boolean sheet = SheetSync.isConfigured();   // Google Sheet option is shown only when it is set up
            List<String> items = new ArrayList<>();
            items.add("Excel - 1 year report (all students)");
            items.add("Current list as Excel (CSV)");
            items.add("Current list as PDF");
            if (sheet) items.add("Send all results to Google Sheet");
            Dlg.choose(this, "Export", items.toArray(new String[0]), which -> {
                        if (which == 0) { ExportHelper.saveYearExcel(this, new ArrayList<>(all)); return; }
                        if (sheet && which == 3) {
                            Toast.makeText(this, "Sending " + all.size() + " results to Google Sheet...", Toast.LENGTH_SHORT).show();
                            SheetSync.pushAll(new ArrayList<>(all), () -> runOnUiThread(() ->
                                    Toast.makeText(this, "Google Sheet updated", Toast.LENGTH_LONG).show()));
                            return;
                        }
                        if (shownResults.isEmpty()) { Toast.makeText(this, "Nothing to export", Toast.LENGTH_SHORT).show(); return; }
                        ExportHelper.save(this, new ArrayList<>(shownResults), which == 2);
                    });
        });
        header.findViewById(R.id.btnClear).setOnClickListener(v -> confirmClear());
        header.findViewById(R.id.btnWeak).setOnClickListener(v ->
                startActivity(new Intent(this, WeakTopicsActivity.class)));

        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) { Nav.toLogin(this); return; }
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(u.getUid()).get().addOnSuccessListener(doc -> {
            if (!"teacher".equals(doc.getString("role"))) {
                Toast.makeText(this, "This screen is only for teachers", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            db.collection("results").get().addOnSuccessListener(snap -> {
                for (DocumentSnapshot d : snap.getDocuments()) all.add(ResultItem.from(d));
                Collections.sort(all, (x, y) -> Long.compare(y.time, x.time));
                render();
                ExportHelper.autoUpdateExcel(this, new ArrayList<>(all)); // Excel auto generate / update
            }).addOnFailureListener(e -> Toast.makeText(this, "Could not load results: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }).addOnFailureListener(e -> Toast.makeText(this, "Could not verify teacher role", Toast.LENGTH_LONG).show());
    }

    private void setupSubjectSpinner() {
        android.widget.Spinner sp = header.findViewById(R.id.spSubject);
        List<String> names = new ArrayList<>();
        names.add("All subjects");
        for (QuestionBank.Category c : cats) names.add(c.name);
        android.widget.ArrayAdapter<String> ad = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, names);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sp.setAdapter(ad);
        sp.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> p, android.view.View v, int pos, long id) {
                subject = pos == 0 ? null : cats.get(pos - 1).id;
                render();
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> p) { }
        });
    }

    /** "Delete all data": the standard red pop-up; the Delete button works only after DELETE is typed. */
    private void confirmClear() {
        List<String> rows = new ArrayList<>();
        rows.add("\uD83D\uDCDD   All quiz results");
        rows.add("\uD83D\uDCD3   All mistake notebook entries");
        rows.add("\uD83C\uDFC6   All leaderboard entries");
        rows.add("\uD83D\uDCCA   The Excel file in Downloads");
        if (SheetSync.isConfigured()) rows.add("\uD83D\uDCC4   All rows in the Google Sheet");
        Dlg.confirmTyped(this, "Delete all data?",
                "This permanently deletes everything listed below. Student and teacher accounts are kept. "
                        + "This cannot be undone.",
                rows.toArray(new String[0]), "DELETE", "Delete everything", () -> {
                    Toast.makeText(this, "Deleting...", Toast.LENGTH_SHORT).show();
                    DataCleaner.clearAll(this, () -> { all.clear(); filterUid = null; render(); });
                });
    }

    private void showStats(int students, int attempts, int avg) {
        ((TextView) header.findViewById(R.id.tvStatStudents)).setText(String.valueOf(students));
        ((TextView) header.findViewById(R.id.tvStatAttempts)).setText(String.valueOf(attempts));
        ((TextView) header.findViewById(R.id.tvStatAvg)).setText(avg + "%");
    }

    @Override
    public void onBackPressed() {
        if (filterUid != null) { filterUid = null; render(); } else super.onBackPressed();
    }

    private void render() {
        List<MyResultAdapter.Row> rows = new ArrayList<>();
        shownResults = new ArrayList<>();
        TextView who = header.findViewById(R.id.tvWho), hint = header.findViewById(R.id.tvHint);

        header.findViewById(R.id.filterBar).setVisibility(filterUid != null ? android.view.View.GONE : android.view.View.VISIBLE);
        Map<String, List<ResultItem>> groups = new LinkedHashMap<>();
        for (ResultItem r : all) {
            if (!matches(r)) continue;
            List<ResultItem> g = groups.get(r.uid);
            if (g == null) { g = new ArrayList<>(); groups.put(r.uid, g); }
            g.add(r);
        }

        int sum = 0;
        for (ResultItem r : all) {
            if (filterUid != null ? !filterUid.equals(r.uid) : !matches(r)) continue;
            shownResults.add(r);
            sum += r.percent();
            rows.add(new MyResultAdapter.Row(r.displayName(),
                    QuestionBank.nameOf(r.category) + (r.examId.isEmpty() ? "" : "  \u2022  \uD83D\uDCC5 Exam") + "  \u2022  " + fmt.format(new Date(r.time)),
                    r.score + " / " + r.total, r.percent(), filterUid != null ? "\uD83D\uDCDC \u203A" : "\u203A"));
        }
        int avg = shownResults.isEmpty() ? 0 : Math.round(sum / (float) shownResults.size());

        if (filterUid != null) {
            // "By student" page: one student's results; tap a result -> certificate
            setTitle("By student");
            String studentName = shownResults.isEmpty() ? "Student" : shownResults.get(0).displayName();
            who.setText("\u2039  " + studentName);
            who.setOnClickListener(v -> { filterUid = null; render(); });
            hint.setText("Tap a result to open its certificate");
            showStats(1, shownResults.size(), avg);
            list.setOnItemClickListener((p, v, pos, id) -> {
                ResultItem r = shownResults.get(pos - list.getHeaderViewsCount());
                Intent i = new Intent(this, CertificateActivity.class);
                        i.putExtra("exam", !r.examId.isEmpty());
                i.putExtra("name", r.displayName());
                i.putExtra("category", r.category);
                i.putExtra("score", r.score);
                i.putExtra("total", r.total);
                i.putExtra("time", r.time);
                i.putExtra("uid", r.uid);
                startActivity(i);
            });
        } else {
            // main page: all results; tap a row -> that student's "By student" page
            setTitle("Teacher Dashboard");
            who.setText("\uD83D\uDCCB  All results");
            who.setOnClickListener(null);
            hint.setText("Tap a student to see all their results");
            showStats(groups.size(), shownResults.size(), avg);
            list.setOnItemClickListener((p, v, pos, id) -> { filterUid = shownResults.get(pos - list.getHeaderViewsCount()).uid; render(); });
        }
        setList(rows);
        updateChart();
    }

    /** Average % of every subject that has results (top 6). Redrawn only when the data really changed. */
    private void updateChart() {
        Map<String, int[]> m = new LinkedHashMap<>();   // subject -> {sum of %, count}
        for (ResultItem r : all) {
            int[] a = m.get(r.category);
            if (a == null) { a = new int[2]; m.put(r.category, a); }
            a[0] += r.percent(); a[1]++;
        }
        boolean show = !m.isEmpty() && filterUid == null;
        chartCard.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        pieCard.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        weekCard.setVisibility(show ? android.view.View.VISIBLE : android.view.View.GONE);
        if (!show || all.size() == lastChartCount) return;
        lastChartCount = all.size();
        updatePieAndWeek();
        List<Map.Entry<String, int[]>> es = new ArrayList<>(m.entrySet());
        Collections.sort(es, (x, y) -> y.getValue()[1] - x.getValue()[1]);
        int n = Math.min(6, es.size());
        String[] labels = new String[n];
        float[] vals = new float[n];
        for (int i = 0; i < n; i++) {
            labels[i] = QuestionBank.nameOf(es.get(i).getKey()).replaceAll("\\(.*\\)", "").trim();
            vals[i] = es.get(i).getValue()[0] / (float) es.get(i).getValue()[1];
        }
        chart.setData(labels, vals);
    }
    private int lastChartCount = -1;

    private boolean matches(ResultItem r) {
        if (subject != null && !subject.equals(r.category)) return false;
        if (query.isEmpty()) return true;
        return r.displayName().toLowerCase(Locale.getDefault()).contains(query)
                || r.email.toLowerCase(Locale.getDefault()).contains(query)
                || QuestionBank.nameOf(r.category).toLowerCase(Locale.getDefault()).contains(query);
    }

    private void setList(List<MyResultAdapter.Row> rows) {
        boolean empty = rows.isEmpty();
        header.findViewById(R.id.emptyState).setVisibility(empty ? android.view.View.VISIBLE : android.view.View.GONE);
        adapter.setRows(rows);
    }

    /** Donut: excellent (75+), average (50-74), needs work (<50). Bars: quizzes per day for the last 7 days. */
    private void updatePieAndWeek() {
        int hi = 0, mid = 0, lo = 0;
        for (ResultItem r : all) {
            int p = r.percent();
            if (p >= 75) hi++; else if (p >= 50) mid++; else lo++;
        }
        pie.setData(new String[]{"Excellent", "Average", "Needs work"},
                new float[]{hi, mid, lo}, new int[]{0xFF10B981, 0xFFE8B84D, 0xFFEF4444});

        final long DAY = 24L * 60 * 60 * 1000;
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0); cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0); cal.set(java.util.Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();
        float[] counts = new float[7];
        for (ResultItem r : all) {
            int idx = r.time >= todayStart ? 6 : 6 - (int) ((todayStart - r.time + DAY - 1) / DAY);
            if (idx >= 0 && idx < 7) counts[idx]++;
        }
        String[] days = new String[7];
        SimpleDateFormat dayFmt = new SimpleDateFormat("EEE", Locale.getDefault());
        float max = 1f;
        for (int i = 0; i < 7; i++) {
            days[i] = dayFmt.format(new Date(todayStart - (6 - i) * DAY + DAY / 2));
            max = Math.max(max, counts[i]);
        }
        weekChart.setData(days, counts, max, "", 0xFFE8B84D);
    }
}
