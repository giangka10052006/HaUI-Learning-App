package com.example.hauilearningapp;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hauilearningapp.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {
    private String hoTen;
    private TextView tvWelcome;
    private DatabaseHelper databaseHelper;
    private SQLiteDatabase db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        // Nhận thông tin người dùng từ LoginActivity
        Intent intent = getIntent();

        int maNguoiDung = intent.getIntExtra("maNguoiDung", -1);
        hoTen = intent.getStringExtra("hoTen");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWidget();
        // Khởi tạo SQLite Database
        databaseHelper = new DatabaseHelper(this);
        db = databaseHelper.getWritableDatabase();
        hienThiLoiChao();
    }

    private void hienThiLoiChao() {
        if (hoTen != null && !hoTen.isEmpty()) {
            tvWelcome.setText("Xin chào, " + hoTen + " 👋");
        } else {
            tvWelcome.setText("Xin chào, Sinh viên HaUI 👋");
        }
    }

    private void getWidget() {
        tvWelcome = findViewById(R.id.tvWelcome);
    }
}