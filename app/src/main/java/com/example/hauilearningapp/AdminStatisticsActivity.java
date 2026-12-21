package com.example.hauilearningapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.util.Locale;

public class AdminStatisticsActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(this);
        setContentView(createLayout());
        loadStatistics();
    }

    private LinearLayout createLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF1F5F9);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(8), dp(16), dp(8));
        header.setBackgroundColor(0xFF1769C2);

        TextView back = makeText("‹", 30, 0xFFFFFFFF, false);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(view -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(42), dp(48)));
        header.addView(makeText("Thống kê hệ thống", 20, 0xFFFFFFFF, true));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(18), dp(16), dp(20));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return root;
    }

    private void loadStatistics() {
        int users = queryCount("SELECT COUNT(*) FROM NGUOIDUNG");
        int students = queryCount("SELECT COUNT(*) FROM NGUOIDUNG WHERE vaiTro='SINHVIEN'");
        int lessons = queryCount("SELECT COUNT(*) FROM BAIHOC");
        int quizzes = queryCount("SELECT COUNT(*) FROM BAITRACNGHIEM WHERE hienThi=1");
        int questions = queryCount("SELECT COUNT(*) FROM CAUHOI");
        int documents = queryCount("SELECT COUNT(*) FROM TAILIEU");
        int attempts = queryCount("SELECT COUNT(*) FROM KETQUA");

        double averageScore = 0;
        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT COALESCE(AVG(diem), 0) FROM KETQUA",
                null
        )) {
            if (cursor.moveToFirst()) {
                averageScore = cursor.getDouble(0);
            }
        }

        addSection("Tài khoản và nội dung");
        addStatCard("👥", "Tổng người dùng", String.valueOf(users), students + " sinh viên");
        addStatCard("📚", "Bài học", String.valueOf(lessons), "Tổng số bài học trong hệ thống");
        addStatCard("📝", "Bài luyện tập", String.valueOf(quizzes), questions + " câu hỏi");
        addStatCard("📁", "Tài liệu", String.valueOf(documents), "Tổng tài liệu được chia sẻ");

        addSection("Hoạt động học tập");
        addStatCard("✅", "Lượt làm trắc nghiệm", String.valueOf(attempts), "Tổng số lượt đã nộp bài");
        addStatCard(
                "⭐",
                "Điểm trung bình",
                String.format(Locale.getDefault(), "%.1f / 100", averageScore),
                "Tính trên tất cả kết quả đã lưu"
        );
    }

    private int queryCount(String sql) {
        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(sql, null)) {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        }
    }

    private void addSection(String title) {
        TextView heading = makeText(title, 18, 0xFF172033, true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = content.getChildCount() == 0 ? 0 : dp(18);
        params.bottomMargin = dp(10);
        content.addView(heading, params);
    }

    private void addStatCard(String icon, String label, String value, String detail) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(roundBackground());

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = dp(10);
        content.addView(card, cardParams);

        TextView iconView = makeText(icon, 24, 0xFF1769C2, false);
        card.addView(iconView);
        card.addView(makeText(label, 13, 0xFF64748B, false), topMargin(5));
        card.addView(makeText(value, 25, 0xFF172033, true), topMargin(3));
        card.addView(makeText(detail, 12, 0xFF8793A1, false), topMargin(3));
    }

    private TextView makeText(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        if (bold) {
            text.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        return text;
    }

    private LinearLayout.LayoutParams topMargin(int margin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(margin);
        return params;
    }

    private android.graphics.drawable.GradientDrawable roundBackground() {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(0xFFFFFFFF);
        drawable.setCornerRadius(dp(16));
        drawable.setStroke(dp(1), 0xFFE2E8F0);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
