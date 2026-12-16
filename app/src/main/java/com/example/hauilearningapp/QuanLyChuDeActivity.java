
package com.example.hauilearningapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hauilearningapp.controller.ChuDeAdapter;
import com.example.hauilearningapp.dao.ChuDeDao;
import com.example.hauilearningapp.model.ChuDe;

import java.util.List;

public class QuanLyChuDeActivity extends AppCompatActivity {

    private RecyclerView rvDanhSachChuDe;
    private EditText edtTimKiemChuDe;
    private TextView tvSoLuongChuDe, tvTrongDanhSach, btnBack;
    private Button btnThemChuDe;

    private ChuDeDao chuDeDao;
    private ChuDeAdapter chuDeAdapter;
    private List<ChuDe> danhSachChuDe;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quan_ly_chu_de);

        getWidget();

        chuDeDao = new ChuDeDao(this);

        // Hiển thị danh sách ban đầu
        hienThiDanhSachChuDe();

        // Xử lý nút quay lại
        btnBack.setOnClickListener(v -> finish());

        // Xử lý nút thêm
        btnThemChuDe.setOnClickListener(v -> {
            Intent intent = new Intent(
                    QuanLyChuDeActivity.this,
                    ThemChuDeActivity.class
            );
            startActivity(intent);
        });

        // Xử lý tìm kiếm
        xuLyTimKiemChuDe();
    }

    private void getWidget() {
        rvDanhSachChuDe = findViewById(R.id.rvDanhSachChuDe);
        edtTimKiemChuDe = findViewById(R.id.edtTimKiemChuDe);
        tvSoLuongChuDe = findViewById(R.id.tvSoLuongChuDe);
        tvTrongDanhSach = findViewById(R.id.tvTrongDanhSach);
        btnBack = findViewById(R.id.btnBack);
        btnThemChuDe = findViewById(R.id.btnThemChuDe);
    }

    // Hiển thị danh sách chủ đề
    private void hienThiDanhSachChuDe() {
        danhSachChuDe = chuDeDao.getAllChuDe();

        capNhatGiaoDien(danhSachChuDe, "Chưa có chủ đề nào");
    }

    // Cập nhật RecyclerView và số lượng
    private void capNhatGiaoDien(List<ChuDe> danhSach, String thongBao) {
        tvSoLuongChuDe.setText(danhSach.size() + " chủ đề");

        if (danhSach.isEmpty()) {
            tvTrongDanhSach.setText(thongBao);
            tvTrongDanhSach.setVisibility(TextView.VISIBLE);
            rvDanhSachChuDe.setVisibility(RecyclerView.GONE);
        } else {
            tvTrongDanhSach.setVisibility(TextView.GONE);
            rvDanhSachChuDe.setVisibility(RecyclerView.VISIBLE);

            chuDeAdapter = new ChuDeAdapter(
                    danhSach,
                    () -> hienThiDanhSachChuDe()
            );

            rvDanhSachChuDe.setAdapter(chuDeAdapter);
        }
    }

    // Tìm kiếm chủ đề
    private void xuLyTimKiemChuDe() {
        edtTimKiemChuDe.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {

                String tuKhoa = s.toString().trim();

                danhSachChuDe = chuDeDao.timKiemChuDe(tuKhoa);

                capNhatGiaoDien(
                        danhSachChuDe,
                        "Không tìm thấy chủ đề phù hợp"
                );
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (chuDeDao != null) {
            hienThiDanhSachChuDe();
        }
    }
}
