package com.example.hauilearningapp;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.controller.TaiLieuController;
import com.example.hauilearningapp.model.TaiLieu;
public class ThemTaiLieuActivity extends AppCompatActivity {
    private static final int REQUEST_CHON_TEP = 100;

    private EditText edtTenTaiLieu, edtMoTaTaiLieu;
    private TextView tvDuongDanTaiLieu, tvTieuDeForm;
    private Button btnChonTep, btnLuuTaiLieu, btnHuyTaiLieu;

    private TaiLieuController controller;

    private int maTaiLieu = 0;
    private String duongDan = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_tai_lieu);

        // Kết nối các thành phần giao diện
        edtTenTaiLieu = findViewById(R.id.edtTenTaiLieu);
        edtMoTaTaiLieu = findViewById(R.id.edtMoTaTaiLieu);
        tvDuongDanTaiLieu = findViewById(R.id.tvDuongDanTaiLieu);
        tvTieuDeForm = findViewById(R.id.tvTieuDeForm);

        btnChonTep = findViewById(R.id.btnChonTep);
        btnLuuTaiLieu = findViewById(R.id.btnLuuTaiLieu);
        btnHuyTaiLieu = findViewById(R.id.btnHuyTaiLieu);

        controller = new TaiLieuController(this);
        findViewById(R.id.btnBackTaiLieuForm).setOnClickListener(v -> finish());
        btnHuyTaiLieu.setOnClickListener(v -> finish());

        // Kiểm tra có phải đang sửa tài liệu không
        nhanDuLieuSua();

        // Chọn tệp PDF
        btnChonTep.setOnClickListener(v -> chonTep());

        // Lưu tài liệu
        btnLuuTaiLieu.setOnClickListener(v -> luuTaiLieu());

        // Hủy
        btnHuyTaiLieu.setOnClickListener(v -> finish());
    }

    // Nhận dữ liệu từ màn hình danh sách khi sửa
    private void nhanDuLieuSua() {
        Intent intent = getIntent();

        maTaiLieu = intent.getIntExtra("maTaiLieu", 0);

        if (maTaiLieu != 0) {
            tvTieuDeForm.setText("CẬP NHẬT TÀI LIỆU");

            edtTenTaiLieu.setText(
                    intent.getStringExtra("tenTaiLieu")
            );

            edtMoTaTaiLieu.setText(
                    intent.getStringExtra("moTa")
            );

            duongDan = intent.getStringExtra("duongDan");

            if (duongDan != null && !duongDan.isEmpty()) {
                tvDuongDanTaiLieu.setText("Đã chọn tệp tài liệu");
            }
        }
    }

    // Mở trình chọn tệp PDF
    private void chonTep() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");

        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        startActivityForResult(intent, REQUEST_CHON_TEP);
    }

    // Nhận tệp được người dùng chọn
    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, @Nullable Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CHON_TEP
                && resultCode == Activity.RESULT_OK
                && data != null) {

            Uri uri = data.getData();

            if (uri != null) {
                duongDan = uri.toString();

                // Giữ quyền đọc tệp sau khi đóng ứng dụng
                try {
                    getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (SecurityException e) {
                    Toast.makeText(
                            this,
                            "Không thể lưu quyền truy cập tệp",
                            Toast.LENGTH_SHORT
                    ).show();
                }

                tvDuongDanTaiLieu.setText("Đã chọn tệp PDF thành công");
            }
        }
    }

    // Thêm mới hoặc cập nhật tài liệu
    private void luuTaiLieu() {

        String tenTaiLieu = edtTenTaiLieu.getText().toString().trim();
        String moTa = edtMoTaTaiLieu.getText().toString().trim();

        if (tenTaiLieu.isEmpty()) {
            edtTenTaiLieu.setError("Vui lòng nhập tên tài liệu");
            edtTenTaiLieu.requestFocus();
            return;
        }

        if (duongDan == null || duongDan.isEmpty()) {
            Toast.makeText(
                    this,
                    "Vui lòng chọn tệp PDF",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        TaiLieu taiLieu = new TaiLieu(
                maTaiLieu,
                tenTaiLieu,
                moTa,
                duongDan
        );

        if (maTaiLieu == 0) {
            long ketQua = controller.themTaiLieu(taiLieu);

            if (ketQua != -1) {
                Toast.makeText(
                        this,
                        "Thêm tài liệu thành công",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            } else {
                Toast.makeText(
                        this,
                        "Thêm tài liệu thất bại",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {
            int ketQua = controller.capNhatTaiLieu(taiLieu);

            if (ketQua > 0) {
                Toast.makeText(
                        this,
                        "Cập nhật tài liệu thành công",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            } else {
                Toast.makeText(
                        this,
                        "Cập nhật tài liệu thất bại",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}
