package com.example.hauilearningapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChiTietBaiHocActivity extends AppCompatActivity {
    private TextView btnBack;
    private TextView tvTenBaiHoc;
    private TextView tvMoTa;
    private TextView tvNoiDung;
    private Button btnHoanThanh;

    private DatabaseHelper databaseHelper;

    private int maBaiHoc;
    private int maNguoiDung;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_chi_tiet_bai_hoc);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getDuLieu();
        getWidget();

        databaseHelper = new DatabaseHelper(this);

        hienThiThongTinBaiHoc();
        kiemTraTrangThai();

        suKienNutBam();
    }
    // Nhận thông tin bài học
    private void getDuLieu() {
        Intent intent = getIntent();

        maBaiHoc = intent.getIntExtra("maBaiHoc", -1);
        maNguoiDung = intent.getIntExtra("maNguoiDung", -1);
    }

    // Ánh xạ giao diện
    private void getWidget() {
        btnBack = findViewById(R.id.btnBack);
        tvTenBaiHoc = findViewById(R.id.tvTenBaiHoc);
        tvMoTa = findViewById(R.id.tvMoTa);
        tvNoiDung = findViewById(R.id.tvNoiDung);
        btnHoanThanh = findViewById(R.id.btnHoanThanh);
    }

    // Hiển thị thông tin bài học
    private void hienThiThongTinBaiHoc() {
        Intent intent = getIntent();

        tvTenBaiHoc.setText(
                intent.getStringExtra("tenBaiHoc")
        );

        String moTa = intent.getStringExtra("moTa");
        tvMoTa.setText(moTa == null ? "" : moTa);

        String noiDung = intent.getStringExtra("noiDung");
        tvNoiDung.setText(noiDung == null ? "" : noiDung);
    }

    // Kiểm tra bài học đã hoàn thành chưa
    private void kiemTraTrangThai() {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        String sql = "SELECT trangThai FROM TIENDO_BAIHOC " +
                "WHERE maNguoiDung = ? AND maBaiHoc = ?";

        android.database.Cursor cursor = db.rawQuery(
                sql,
                new String[]{
                        String.valueOf(maNguoiDung),
                        String.valueOf(maBaiHoc)
                }
        );

        if (cursor.moveToFirst() && cursor.getInt(0) == 1) {
            btnHoanThanh.setText("Đã hoàn thành");
            btnHoanThanh.setEnabled(false);
        }

        cursor.close();
    }

    // Lưu trạng thái hoàn thành
    private void danhDauHoanThanh() {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("maNguoiDung", maNguoiDung);
        values.put("maBaiHoc", maBaiHoc);
        values.put("trangThai", 1);

        String ngayHienTai = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
        ).format(new Date());

        values.put("ngayHoanThanh", ngayHienTai);

        // Kiểm tra bản ghi tiến độ đã tồn tại chưa
        int soDongCapNhat = db.update(
                "TIENDO_BAIHOC",
                values,
                "maNguoiDung = ? AND maBaiHoc = ?",
                new String[]{
                        String.valueOf(maNguoiDung),
                        String.valueOf(maBaiHoc)
                }
        );

        // Nếu chưa tồn tại thì thêm mới
        if (soDongCapNhat == 0) {
            db.insert("TIENDO_BAIHOC", null, values);
        }

        Toast.makeText(
                this,
                "Đã hoàn thành bài học!",
                Toast.LENGTH_SHORT
        ).show();

        btnHoanThanh.setText("Đã hoàn thành");
        btnHoanThanh.setEnabled(false);
    }

    // Xử lý sự kiện
    private void suKienNutBam() {
        btnBack.setOnClickListener(v -> finish());

        btnHoanThanh.setOnClickListener(v -> {
            danhDauHoanThanh();
        });
    }
}