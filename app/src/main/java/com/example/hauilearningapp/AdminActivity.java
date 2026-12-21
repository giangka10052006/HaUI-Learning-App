package com.example.hauilearningapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdminActivity extends AppCompatActivity {
    private TextView btnLogout;
    private TextView tvAdminWelcome;
    private TextView tvTotalStudents;
    private TextView tvTotalLessons;
    private TextView tvTotalQuestions;
    private TextView tvTotalDocuments;
    private DatabaseHelper databaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWidget();
        databaseHelper = new DatabaseHelper(this);
        tvAdminWelcome.setText("Xin chào, " + getIntent().getStringExtra("hoTen") + " 👋");
        loadAdminOverview();

        findViewById(R.id.cardManageUsers).setOnClickListener(v ->
                startActivity(new Intent(this, AdminUsersActivity.class))
        );

        findViewById(R.id.cardManageStatistics).setOnClickListener(v ->
                startActivity(new Intent(this, AdminStatisticsActivity.class))
        );

        findViewById(R.id.cardManageLessons).setOnClickListener(v -> {
            Intent intent = new Intent(this, QuanLyBaiHocActivity.class);
            intent.putExtra("maNguoiDung", getIntent().getIntExtra("maNguoiDung", -1));
            intent.putExtra("vaiTro", "ADMIN");
            startActivity(intent);
        });
        findViewById(R.id.cardManageQuestions).setOnClickListener(v -> startActivity(new Intent(this, AdminQuizActivity.class)));
        findViewById(R.id.cardManageDocuments).setOnClickListener(v -> {
            Intent moTaiLieu = new Intent(this, QuanLyTaiLieuActivity.class);
            moTaiLieu.putExtra("vaiTro", "ADMIN");
            startActivity(moTaiLieu);
        });

        findViewById(R.id.cardManageTopics).setOnClickListener(v ->
                startActivity(new Intent(this, QuanLyChuDeActivity.class))
        );
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);

            // Xóa các Activity trước đó khỏi ngăn xếp
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });
    }

    private void loadAdminOverview() {
        setCount(tvTotalStudents, "SELECT COUNT(*) FROM NGUOIDUNG WHERE vaiTro='SINHVIEN'");
        setCount(tvTotalLessons, "SELECT COUNT(*) FROM BAIHOC");
        setCount(tvTotalQuestions, "SELECT COUNT(*) FROM CAUHOI");
        setCount(tvTotalDocuments, "SELECT COUNT(*) FROM BAIHOC");
    }

    private void setCount(TextView target, String sql) {
        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(sql, null)) {
            if (cursor.moveToFirst()) {
                target.setText(String.valueOf(cursor.getInt(0)));
            }
        }
    }

    private void getWidget() {
        btnLogout = findViewById(R.id.btnLogout);
        tvAdminWelcome = findViewById(R.id.tvAdminWelcome);
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalLessons = findViewById(R.id.tvTotalLessons);
        tvTotalQuestions = findViewById(R.id.tvTotalQuestions);
        tvTotalDocuments = findViewById(R.id.tvTotalDocuments);
    }
}