
package com.example.hauilearningapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.dao.ChuDeDao;
import com.example.hauilearningapp.model.ChuDe;

public class ThemChuDeActivity extends AppCompatActivity {

    private EditText edtTenChuDe, edtMoTa, edtThuTu;
    private Button btnLuuChuDe;
    private TextView btnBack, tvTieuDe;

    private ChuDeDao chuDeDao;

    private int maChuDe = -1;
    private boolean laCheDoSua = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_chu_de);

        getWidget();

        chuDeDao = new ChuDeDao(this);

        // Nhận mã chủ đề từ màn hình quản lý
        maChuDe = getIntent().getIntExtra("maChuDe", -1);

        if (maChuDe != -1) {
            laCheDoSua = true;
            tvTieuDe.setText("Cập nhật chủ đề");
            btnLuuChuDe.setText("Cập nhật");
            hienThiThongTinChuDe();
        }

        // Nút quay lại
        btnBack.setOnClickListener(v -> finish());

        // Nút lưu
        btnLuuChuDe.setOnClickListener(v -> {
            if (kiemTraDuLieu()) {
                if (laCheDoSua) {
                    capNhatChuDe();
                } else {
                    luuChuDe();
                }
            }
        });
    }

    private void getWidget() {
        edtTenChuDe = findViewById(R.id.edtTenChuDe);
        edtMoTa = findViewById(R.id.edtMoTa);
        edtThuTu = findViewById(R.id.edtThuTu);

        btnLuuChuDe = findViewById(R.id.btnLuuChuDe);
        btnBack = findViewById(R.id.btnBack);
        tvTieuDe = findViewById(R.id.tvTieuDe);
    }

    // Hiển thị dữ liệu khi sửa
    private void hienThiThongTinChuDe() {
        ChuDe chuDe = chuDeDao.getChuDeTheoMa(maChuDe);

        if (chuDe == null) {
            Toast.makeText(this,
                    "Không tìm thấy chủ đề!",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtTenChuDe.setText(chuDe.getTenChuDe());
        edtMoTa.setText(chuDe.getMoTa());
        edtThuTu.setText(String.valueOf(chuDe.getThuTu()));
    }

    // Kiểm tra dữ liệu nhập
    private boolean kiemTraDuLieu() {
        String tenChuDe = edtTenChuDe.getText().toString().trim();
        String thuTu = edtThuTu.getText().toString().trim();

        if (tenChuDe.isEmpty()) {
            edtTenChuDe.setError("Vui lòng nhập tên chủ đề");
            edtTenChuDe.requestFocus();
            return false;
        }

        if (thuTu.isEmpty()) {
            edtThuTu.setError("Vui lòng nhập thứ tự");
            edtThuTu.requestFocus();
            return false;
        }

        try {
            int thuTuSo = Integer.parseInt(thuTu);

            if (thuTuSo <= 0) {
                edtThuTu.setError("Thứ tự phải lớn hơn 0");
                edtThuTu.requestFocus();
                return false;
            }

        } catch (NumberFormatException e) {
            edtThuTu.setError("Thứ tự không hợp lệ");
            edtThuTu.requestFocus();
            return false;
        }

        return true;
    }

    // Thêm chủ đề mới
    private void luuChuDe() {
        String tenChuDe = edtTenChuDe.getText().toString().trim();
        String moTa = edtMoTa.getText().toString().trim();
        int thuTu = Integer.parseInt(
                edtThuTu.getText().toString().trim()
        );

        ChuDe chuDe = new ChuDe(
                0,
                tenChuDe,
                moTa,
                thuTu
        );

        long ketQua = chuDeDao.themChuDe(chuDe);

        if (ketQua > 0) {
            Toast.makeText(this,
                    "Thêm chủ đề thành công!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this,
                    "Thêm chủ đề thất bại!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Cập nhật chủ đề
    private void capNhatChuDe() {
        String tenChuDe = edtTenChuDe.getText().toString().trim();
        String moTa = edtMoTa.getText().toString().trim();
        int thuTu = Integer.parseInt(
                edtThuTu.getText().toString().trim()
        );

        ChuDe chuDe = new ChuDe(
                maChuDe,
                tenChuDe,
                moTa,
                thuTu
        );

        int ketQua = chuDeDao.capNhatChuDe(chuDe);

        if (ketQua > 0) {
            Toast.makeText(this,
                    "Cập nhật chủ đề thành công!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this,
                    "Cập nhật chủ đề thất bại!",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
