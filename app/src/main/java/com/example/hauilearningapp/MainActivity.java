package com.example.hauilearningapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hauilearningapp.database.DatabaseHelper;

public class MainActivity extends AppCompatActivity {
    // Thông tin sinh viên
    private int maNguoiDung;
    private String hoTen;
    // Các thành phần giao diện
    private TextView tvWelcome;
    private TextView tvHomeProgressPercent;
    private TextView tvHomeProgressSub;
    private ProgressBar pbHomeProgress;
    private LinearLayout baiHoc;
    // Database
    private DatabaseHelper databaseHelper;
    private SQLiteDatabase db;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        // Nhận thông tin người dùng từ LoginActivity
        Intent intent = getIntent();

        maNguoiDung = intent.getIntExtra("maNguoiDung", -1);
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
        // Hiển thị tiến độ học tập
        hienThiTienDoHocTap();
        // Thiết lập sự kiện các chức năng
        suKienChuyenTrang();
    }

    private void suKienChuyenTrang() {
        // Chuyển đến danh sách chủ đề
        baiHoc.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    DanhSachBaiHocSinhVienActivity.class
            );

            intent.putExtra("maNguoiDung", maNguoiDung);
            intent.putExtra("hoTen", hoTen);

            startActivity(intent);
        });
    }

    // Tính và hiển thị tiến độ học tập
    private void hienThiTienDoHocTap() {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        int tongSoBaiHoc = 0;
        int soBaiDaHoanThanh = 0;

        // Đếm tổng số bài học
        Cursor cursorTong = db.rawQuery(
                "SELECT COUNT(*) FROM BAIHOC",
                null
        );

        if (cursorTong.moveToFirst()) {
            tongSoBaiHoc = cursorTong.getInt(0);
        }

        cursorTong.close();

        // Đếm số bài học sinh viên đã hoàn thành
        Cursor cursorHoanThanh = db.rawQuery(
                "SELECT COUNT(*) FROM TIENDO_BAIHOC " +
                        "WHERE maNguoiDung = ? AND trangThai = 1",
                new String[]{String.valueOf(maNguoiDung)}
        );

        if (cursorHoanThanh.moveToFirst()) {
            soBaiDaHoanThanh = cursorHoanThanh.getInt(0);
        }

        cursorHoanThanh.close();

        // Tính phần trăm tiến độ
        int phanTram = 0;

        if (tongSoBaiHoc > 0) {
            phanTram = soBaiDaHoanThanh * 100 / tongSoBaiHoc;
        }

        // Cập nhật giao diện
        pbHomeProgress.setProgress(phanTram);

        tvHomeProgressPercent.setText(phanTram + "%");

        tvHomeProgressSub.setText(
                "Đã hoàn thành " + soBaiDaHoanThanh
                        + "/" + tongSoBaiHoc + " bài học"
        );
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
        tvHomeProgressPercent = findViewById(R.id.tvHomeProgressPercent);
        tvHomeProgressSub = findViewById(R.id.tvHomeProgressSub);
        pbHomeProgress = findViewById(R.id.pbHomeProgress);
        baiHoc = findViewById(R.id.cardLessons);
    }

    // Cập nhật tiến độ khi quay lại trang chủ
    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && pbHomeProgress != null) {
            hienThiTienDoHocTap();
        }
    }
}