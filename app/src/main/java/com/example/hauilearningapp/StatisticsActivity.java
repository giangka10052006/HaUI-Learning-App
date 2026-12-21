package com.example.hauilearningapp;

import android.database.Cursor;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.util.Locale;

public class StatisticsActivity extends AppCompatActivity {
    private DatabaseHelper helper;
    private int userId;
    private boolean adminMode;
    private LinearLayout listHistory;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_statistics);
        userId = getIntent().getIntExtra("maNguoiDung", -1);
        adminMode = "ADMIN".equals(getIntent().getStringExtra("vaiTro"));
        helper = new DatabaseHelper(this);
        listHistory = findViewById(R.id.listHistory);
        findViewById(R.id.btnBackStatistics).setOnClickListener(v -> finish());

        if (adminMode) {
            TextView title = findViewById(R.id.tvStatisticsTitle);
            title.setText("Thống kê hệ thống");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStatistics();
    }

    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    private void renderWeeklyChart() {
        LinearLayout chart = findViewById(R.id.chartWeekly);
        TextView empty = findViewById(R.id.tvChartEmpty);
        chart.removeAllViews();
        double[] averages = new double[4];
        int[] counts = new int[4];
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT CAST((julianday('now','localtime') - julianday(date(ngayLam))) / 7 AS INTEGER), AVG(diem), COUNT(*) " +
                        "FROM KETQUA WHERE maNguoiDung = ? AND date(ngayLam) >= date('now','localtime','-28 days') " +
                        "GROUP BY 1", new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                int weeksAgo = c.getInt(0);
                int index = 3 - weeksAgo;
                if (index >= 0 && index < 4) { averages[index] = c.getDouble(1); counts[index] = c.getInt(2); }
            }
        }
        boolean hasData = false;
        for (int i = 0; i < 4; i++) if (counts[i] > 0) hasData = true;
        empty.setVisibility(hasData ? View.GONE : View.VISIBLE);
        chart.setVisibility(hasData ? View.VISIBLE : View.GONE);
        if (!hasData) return;
        for (int i = 0; i < 4; i++) {
            LinearLayout column = new LinearLayout(this);
            column.setGravity(android.view.Gravity.BOTTOM | android.view.Gravity.CENTER_HORIZONTAL);
            column.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(0, -1, 1);
            columnParams.setMargins(dp(3), 0, dp(3), 0);
            chart.addView(column, columnParams);
            TextView value = new TextView(this);
            value.setGravity(android.view.Gravity.CENTER);
            value.setText(counts[i] == 0 ? "—" : String.format(Locale.getDefault(), "%.0f%%", averages[i]));
            value.setTextColor(0xFF111827);
            value.setTextSize(12);
            column.addView(value);
            android.widget.FrameLayout barArea = new android.widget.FrameLayout(this);
            LinearLayout.LayoutParams areaParams = new LinearLayout.LayoutParams(-1, 0, 1);
            areaParams.topMargin = dp(4);
            areaParams.bottomMargin = dp(4);
            column.addView(barArea, areaParams);
            if (counts[i] > 0) {
                View bar = new View(this);
                bar.setBackgroundColor(0xFF777777);
                android.widget.FrameLayout.LayoutParams barParams = new android.widget.FrameLayout.LayoutParams(-1,
                        Math.max(dp(4), (int) (getResources().getDisplayMetrics().density * 86 * Math.min(100, averages[i]) / 100.0)), android.view.Gravity.BOTTOM);
                barArea.addView(bar, barParams);
            }
            TextView label = new TextView(this);
            label.setGravity(android.view.Gravity.CENTER);
            label.setText("Tuần " + (i + 1));
            label.setTextColor(0xFF475569);
            label.setTextSize(11);
            column.addView(label);
        }
    }

    private void loadStatistics() {
        int total = 0, completed = 0, attempts = 0;
        double latest = 0, average = 0, highest = 0;
        String latestDate = null;

        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(DISTINCT b.maBaiHoc), COUNT(DISTINCT CASE WHEN t.trangThai = 1 THEN b.maBaiHoc END) " +
                        "FROM BAIHOC b LEFT JOIN TIENDO_BAIHOC t ON t.maBaiHoc = b.maBaiHoc AND t.maNguoiDung = ?",
                new String[]{String.valueOf(userId)})) {
            if (c.moveToFirst()) {
                total = c.getInt(0);
                completed = c.getInt(1);
            }
        }

        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*), " +
                        "(SELECT diem FROM KETQUA WHERE maNguoiDung = ? ORDER BY ngayLam DESC, maKetQua DESC LIMIT 1), " +
                        "(SELECT ngayLam FROM KETQUA WHERE maNguoiDung = ? ORDER BY ngayLam DESC, maKetQua DESC LIMIT 1) " +
                        "FROM KETQUA WHERE maNguoiDung = ?",
                new String[]{String.valueOf(userId), String.valueOf(userId), String.valueOf(userId)})) {
            if (c.moveToFirst()) {
                attempts = c.getInt(0);
                if (!c.isNull(1)) {
                    latest = c.getDouble(1);
                }
                latestDate = c.getString(2);
            }
        }

        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT COALESCE(AVG(diem),0), COALESCE(MAX(diem),0) FROM KETQUA WHERE maNguoiDung = ?",
                new String[]{String.valueOf(userId)})) {
            if (c.moveToFirst()) { average = c.getDouble(0); highest = c.getDouble(1); }
        }

        int percent = total == 0 ? 0 : Math.round(completed * 100f / total);
        ((TextView) findViewById(R.id.tvTotalLessons)).setText(String.valueOf(total));
        ((TextView) findViewById(R.id.tvCompletedLessons)).setText(String.valueOf(completed));
        ((TextView) findViewById(R.id.tvRemainingLessons)).setText(String.valueOf(Math.max(0, total - completed)));
        ((TextView) findViewById(R.id.tvProgressPercent)).setText(percent + "%");
        ((ProgressBar) findViewById(R.id.pbProgress)).setProgress(percent);
        ((TextView) findViewById(R.id.tvLessonCount)).setText(String.format(Locale.getDefault(), "Đã hoàn thành %d / %d bài học", completed, total));
        findViewById(R.id.tvNoData).setVisibility(total == 0 ? View.VISIBLE : View.GONE);

        ((TextView) findViewById(R.id.tvAttemptCount)).setText(String.valueOf(attempts));
        ((TextView) findViewById(R.id.tvAverageScore)).setText(attempts == 0 ? "—" : String.format(Locale.getDefault(), "%.1f", average));
        ((TextView) findViewById(R.id.tvHighestScore)).setText(attempts == 0 ? "—" : String.format(Locale.getDefault(), "%.1f", highest / 10.0));
        ((TextView) findViewById(R.id.tvLatestScore)).setText(attempts == 0 ? "Điểm gần nhất: —" : String.format(Locale.getDefault(), "Điểm gần nhất: %.1f / 10", latest / 10.0));
        renderWeeklyChart();

        ((TextView) findViewById(R.id.tvLatestDetail)).setText(attempts == 0 ? "Chưa có lượt luyện tập" : (latestDate == null ? "" : "Thời gian: " + latestDate));

        listHistory.removeAllViews();
        int rows = 0;
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT b.tenBaiKT, k.diem, k.ngayLam " +
                        "FROM KETQUA k JOIN BAITRACNGHIEM b ON b.maBaiKT = k.maBaiKT " +
                        "WHERE k.maNguoiDung = ? ORDER BY k.ngayLam DESC, k.maKetQua DESC",
                new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                rows++;
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(16), dp(13), dp(16), dp(13));
                card.setBackgroundResource(R.drawable.bg_card);
                card.setElevation(dp(2));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
                p.bottomMargin = dp(10);
                card.setLayoutParams(p);

                TextView title = new TextView(this);
                title.setText(c.getString(0));
                title.setTextColor(0xFF111827);
                title.setTextSize(15);
                title.setTypeface(null, Typeface.BOLD);
                card.addView(title);

                TextView detail = new TextView(this);
                detail.setText(String.format(Locale.getDefault(), "Điểm: %.1f / 100 · %s", c.getDouble(1), c.getString(2) == null ? "Chưa có ngày làm" : c.getString(2)));
                detail.setTextColor(0xFF64748B);
                detail.setTextSize(13);
                LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, -2);
                tp.topMargin = dp(5);
                card.addView(detail, tp);

                listHistory.addView(card);
            }
        }
        findViewById(R.id.tvEmptyHistory).setVisibility(rows == 0 ? View.VISIBLE : View.GONE);
    }
}