package com.example.hauilearningapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdminActivity extends AppCompatActivity {
    private TextView btnLogout;
    private View cardQuanLyBaiHoc;
    private View cardQuanLyChuDe;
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
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);

            // Xóa các Activity trước đó khỏi ngăn xếp
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
        });

        // Chuyển đến màn hình quản lý bài học
        cardQuanLyBaiHoc.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, QuanLyBaiHocActivity.class);
            startActivity(intent);
        });

        cardQuanLyChuDe.setOnClickListener(v -> {
            Intent intent = new Intent(
                    AdminActivity.this,
                    QuanLyChuDeActivity.class
            );
            startActivity(intent);
        });
    }

    private void getWidget() {
        btnLogout = findViewById(R.id.btnLogout);
        cardQuanLyBaiHoc = findViewById(R.id.cardManageLessons);
        cardQuanLyChuDe = findViewById(R.id.cardManageTopics);
    }
}