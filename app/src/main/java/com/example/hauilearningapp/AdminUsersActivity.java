package com.example.hauilearningapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

public class AdminUsersActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private LinearLayout userList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        databaseHelper = new DatabaseHelper(this);
        setContentView(createLayout());
        loadUsers();
    }

    private LinearLayout createLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(12), dp(18), dp(12));
        root.setBackgroundColor(0xFFF1F5F9);

        TextView back = makeText("‹   Quay lại", 16, 0xFF1565C0, true);
        back.setPadding(0, dp(8), 0, dp(16));
        back.setOnClickListener(view -> finish());
        root.addView(back);

        TextView title = makeText("Người dùng", 24, 0xFF172033, true);
        root.addView(title);

        TextView subtitle = makeText("Thông tin tài khoản trong hệ thống", 14, 0xFF64748B, false);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(5);
        root.addView(subtitle, subtitleParams);

        ScrollView scroll = new ScrollView(this);
        userList = new LinearLayout(this);
        userList.setOrientation(LinearLayout.VERTICAL);
        userList.setPadding(0, dp(16), 0, dp(12));
        scroll.addView(userList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return root;
    }

    private void loadUsers() {
        userList.removeAllViews();
        int count = 0;

        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT maNguoiDung, hoTen, tenDangNhap, vaiTro FROM NGUOIDUNG ORDER BY vaiTro, hoTen",
                null)) {
            while (cursor.moveToNext()) {
                count++;
                addUserCard(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3)
                );
            }
        }

        if (count == 0) {
            TextView empty = makeText("Chưa có tài khoản nào.", 15, 0xFF64748B, false);
            empty.setGravity(Gravity.CENTER);
            userList.addView(empty, new LinearLayout.LayoutParams(-1, dp(100)));
        }
    }

    private void addUserCard(int id, String name, String username, String role) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        card.setBackground(roundBackground(0xFFFFFFFF, 0xFFE2E8F0));

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(-1, -2);
        cardParams.bottomMargin = dp(10);
        userList.addView(card, cardParams);

        card.addView(makeText(name == null ? "(Chưa có họ tên)" : name, 17, 0xFF172033, true));
        card.addView(makeText("Tên đăng nhập: " + username, 14, 0xFF475569, false), topMargin(6));
        card.addView(makeText("Vai trò: " + role, 13, "ADMIN".equals(role) ? 0xFF6D4CC3 : 0xFF16824B, true), topMargin(6));
        card.addView(makeText("Mã người dùng: " + id, 12, 0xFF94A3B8, false), topMargin(6));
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
        params.topMargin = margin;
        return params;
    }

    private android.graphics.drawable.GradientDrawable roundBackground(int fill, int stroke) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(14));
        drawable.setStroke(dp(1), stroke);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
