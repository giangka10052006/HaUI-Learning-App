package com.example.hauilearningapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // ==================== KHAI BÁO BIẾN ====================

    private String hoTen;
    private int maNguoiDung;

    private TextView tvWelcome;
    private TextView tvHomeProgressPercent;
    private ProgressBar pbHomeProgress;
    private TextView tvHomeProgressSub;

    private android.view.View cardLessons;
    private android.view.View cardQuiz;
    private android.view.View cardStatistics;
    private android.view.View cardProgressOverview;
    private android.view.View cardReminders;
    private android.view.View cardDocuments;

    private android.view.View navReminders;
    private android.view.View navProfile;
    private android.view.View btnLogoutStudent;

    private DatabaseHelper databaseHelper;
    private SQLiteDatabase db;


    // ==================== KHỞI TẠO ACTIVITY ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        // Nhận thông tin người dùng từ LoginActivity
        Intent intent = getIntent();

        maNguoiDung = intent.getIntExtra("maNguoiDung", -1);
        hoTen = intent.getStringExtra("hoTen");

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Ánh xạ giao diện
        getWidget();

        // Khởi tạo SQLite Database
        databaseHelper = new DatabaseHelper(this);
        db = databaseHelper.getWritableDatabase();

        // Hiển thị lời chào
        hienThiLoiChao();

        // Xử lý sự kiện
        setEvent();
    }


    // ==================== ÁNH XẠ GIAO DIỆN ====================

    // Ánh xạ các thành phần giao diện từ XML
    private void getWidget() {
        tvWelcome = findViewById(R.id.tvWelcome);
        tvHomeProgressPercent = findViewById(R.id.tvHomeProgressPercent);
        pbHomeProgress = findViewById(R.id.pbHomeProgress);
        tvHomeProgressSub = findViewById(R.id.tvHomeProgressSub);

        cardLessons = findViewById(R.id.cardLessons);
        cardQuiz = findViewById(R.id.cardQuiz);
        cardStatistics = findViewById(R.id.cardStatistics);
        cardProgressOverview = findViewById(R.id.cardProgressOverview);
        cardReminders = findViewById(R.id.cardReminders);
        cardDocuments = findViewById(R.id.cardDocuments);

        navReminders = findViewById(R.id.navReminders);
        navProfile = findViewById(R.id.navProfile);
        btnLogoutStudent = findViewById(R.id.btnLogoutStudent);
    }


    // ==================== XỬ LÝ SỰ KIỆN ====================

    // Thiết lập sự kiện cho các thành phần giao diện
    private void setEvent() {

        // Các chức năng học tập trên trang chủ
        cardLessons.setOnClickListener(v -> moManHinhBaiHoc());

        cardQuiz.setOnClickListener(v -> moManHinhTracNhiem());

        cardStatistics.setOnClickListener(v -> moManHinhThongKe());

        cardProgressOverview.setOnClickListener(v -> moManHinhThongKe());

        cardReminders.setOnClickListener(v -> moManHinhNhacNho());

        cardDocuments.setOnClickListener(v -> {
            Intent moTaiLieu = new Intent(
                    this,
                    QuanLyTaiLieuActivity.class
            );

            moTaiLieu.putExtra("vaiTro", "SINHVIEN");

            startActivity(moTaiLieu);
        });

        // Thanh điều hướng
        navReminders.setOnClickListener(v -> moManHinhNhacNho());

        navProfile.setOnClickListener(v -> moTaiKhoan());

        // Đăng xuất
        btnLogoutStudent.setOnClickListener(v -> dangXuat());
    }


    // ==================== QUẢN LÝ TÀI KHOẢN ====================

    // Mở màn hình tài khoản
    private void moTaiKhoan() {
        Intent intent = new Intent(this, AccountActivity.class);

        intent.putExtra("maNguoiDung", maNguoiDung);
        intent.putExtra("hoTen", hoTen);
        intent.putExtra("vaiTro", getIntent().getStringExtra("vaiTro"));

        startActivity(intent);
    }

    // Đăng xuất tài khoản
    private void dangXuat() {
        Intent intent = new Intent(
                MainActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }


    // ==================== QUẢN LÝ TIẾN ĐỘ HỌC TẬP ====================

    // Cập nhật tiến độ khi quay lại màn hình chính
    @Override
    protected void onResume() {
        super.onResume();

        capNhatTienDoTrangChu();
    }

    // Tính toán và hiển thị tiến độ học tập
    private void capNhatTienDoTrangChu() {
        if (databaseHelper == null) return;

        int total = 0;
        int completed = 0;

        try (Cursor c = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT COUNT(DISTINCT b.maBaiHoc), COUNT(DISTINCT CASE WHEN t.trangThai = 1 THEN b.maBaiHoc END) " +
                        "FROM BAIHOC b LEFT JOIN TIENDO_BAIHOC t ON t.maBaiHoc = b.maBaiHoc AND t.maNguoiDung = ?",
                new String[]{String.valueOf(maNguoiDung)}
        )) {
            if (c.moveToFirst()) {
                total = c.getInt(0);
                completed = c.getInt(1);
            }
        }

        // Tính phần trăm hoàn thành
        int percent = total == 0
                ? 0
                : Math.round(completed * 100f / total);

        // Cập nhật phần trăm tiến độ
        if (tvHomeProgressPercent != null) {
            tvHomeProgressPercent.setText(percent + "%");
        }

        // Cập nhật thanh tiến độ
        if (pbHomeProgress != null) {
            pbHomeProgress.setProgress(percent);
        }

        // Cập nhật nội dung tiến độ
        if (tvHomeProgressSub != null) {
            tvHomeProgressSub.setText(
                    String.format(
                            Locale.getDefault(),
                            "Đã hoàn thành %d / %d bài học",
                            completed,
                            total
                    )
            );
        }
    }


    // ==================== ĐIỀU HƯỚNG CHỨC NĂNG HỌC TẬP ====================

    // Mở danh sách bài học
    private void moManHinhBaiHoc() {
        Intent intent = new Intent(
                MainActivity.this,
                DanhSachBaiHocSinhVienActivity.class
        );

        intent.putExtra("maNguoiDung", maNguoiDung);
        intent.putExtra("vaiTro", getIntent().getStringExtra("vaiTro"));

        startActivity(intent);
    }

    // Mở màn hình trắc nghiệm
    private void moManHinhTracNhiem() {
        Intent intent = new Intent(
                MainActivity.this,
                QuizActivity.class
        );

        intent.putExtra("maNguoiDung", maNguoiDung);

        startActivity(intent);
    }

    // Mở màn hình thống kê
    private void moManHinhThongKe() {
        Intent intent = new Intent(
                MainActivity.this,
                StatisticsActivity.class
        );

        intent.putExtra("maNguoiDung", maNguoiDung);

        startActivity(intent);
    }

    // Mở màn hình nhắc nhở
    private void moManHinhNhacNho() {
        Intent intent = new Intent(
                MainActivity.this,
                NhacNhoActivity.class
        );

        intent.putExtra("maNguoiDung", maNguoiDung);

        startActivity(intent);
    }


    // ==================== HIỂN THỊ THÔNG TIN ====================

    // Hiển thị lời chào người dùng
    private void hienThiLoiChao() {
        if (hoTen != null && !hoTen.isEmpty()) {
            tvWelcome.setText("Xin chào, " + hoTen + " 👋");
        } else {
            tvWelcome.setText("Xin chào, Sinh viên HaUI 👋");
        }
    }
}