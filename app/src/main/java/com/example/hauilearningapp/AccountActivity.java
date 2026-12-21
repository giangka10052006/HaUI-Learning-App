package com.example.hauilearningapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

public class AccountActivity extends AppCompatActivity {
    private int userId;
    private String fullName;
    private String role;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        userId = getIntent().getIntExtra("maNguoiDung", -1);
        fullName = getIntent().getStringExtra("hoTen");
        role = getIntent().getStringExtra("vaiTro");
        databaseHelper = new DatabaseHelper(this);
        setContentView(createLayout());
    }

    private LinearLayout createLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF1F5F9);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(12), dp(18), dp(12));
        header.setBackgroundColor(0xFF1769C2);

        TextView back = makeText("‹", 30, 0xFFFFFFFF, false);
        back.setGravity(Gravity.CENTER);
        back.setOnClickListener(view -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(42), dp(48)));
        header.addView(makeText("Tài khoản", 21, 0xFFFFFFFF, true), topMargin(0));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(20), dp(24), dp(20), dp(24));
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView avatar = makeText("♙", 42, 0xFF1769C2, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(roundBackground(0xFFE3EEFC));
        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dp(92), dp(92));
        avatarParams.gravity = Gravity.CENTER_HORIZONTAL;
        content.addView(avatar, avatarParams);

        TextView name = makeText(
                fullName == null || fullName.trim().isEmpty() ? "Người dùng HaUI" : fullName,
                22,
                0xFF172033,
                true
        );
        name.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams nameParams = topMargin(14);
        content.addView(name, nameParams);

        TextView roleText = makeText(role == null ? "Tài khoản" : role, 13, 0xFF1769C2, true);
        roleText.setGravity(Gravity.CENTER);
        content.addView(roleText, topMargin(6));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(16), dp(16), dp(16), dp(16));
        details.setBackground(roundBackground(0xFFFFFFFF));
        LinearLayout.LayoutParams detailsParams = topMargin(26);
        content.addView(details, detailsParams);

        addDetail(details, "Họ và tên", fullName == null ? "Chưa cập nhật" : fullName);
        addDetail(details, "Mã người dùng", userId < 0 ? "Không xác định" : String.valueOf(userId));
        addDetail(details, "Vai trò", role == null ? "Không xác định" : role);

        TextView logout = makeText("↪   Đăng xuất", 16, 0xFFFFFFFF, true);
        logout.setGravity(Gravity.CENTER);
        logout.setBackground(roundBackground(0xFF1769C2));
        logout.setPadding(dp(12), 0, dp(12), 0);
        LinearLayout.LayoutParams logoutParams = new LinearLayout.LayoutParams(-1, dp(52));
        logoutParams.topMargin = dp(26);
        content.addView(logout, logoutParams);
        logout.setOnClickListener(view -> logout());

        return root;
    }

    private void addDetail(LinearLayout parent, String label, String value) {
        TextView labelView = makeText(label, 12, 0xFF8793A1, false);
        parent.addView(labelView);

        TextView valueView = makeText(value, 16, 0xFF263445, true);
        parent.addView(valueView, topMargin(4));

        if (parent.getChildCount() > 2) {
            TextView divider = makeText("", 1, 0x00000000, false);
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(-1, dp(1));
            dividerParams.setMargins(0, dp(14), 0, dp(14));
            divider.setBackgroundColor(0xFFE8EDF2);
            parent.addView(divider, dividerParams);
        }
    }

    private void logout() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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

    private android.graphics.drawable.GradientDrawable roundBackground(int fill) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(18));
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
