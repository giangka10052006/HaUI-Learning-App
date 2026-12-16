package com.example.hauilearningapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hauilearningapp.controller.BaiHocAdapter;
import com.example.hauilearningapp.dao.BaiHocDao;
import com.example.hauilearningapp.model.BaiHoc;

import java.util.List;

public class QuanLyBaiHocActivity extends AppCompatActivity {
    private RecyclerView rvDanhSachBaiHoc;
    private TextView tvSoLuongBaiHoc;
    private TextView tvTrongDanhSach;
    private TextView btnBack;
    private Button btnThemBaiHoc;
    private BaiHocDao baiHocDao;
    private EditText edtTimKiemBaiHoc;
    private BaiHocAdapter baiHocAdapter;

    private List<BaiHoc> danhSachBaiHoc;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_quan_ly_bai_hoc);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWidget();
        btnBack.setOnClickListener(v -> {
            finish();
        });

        //Khởi tạo DAO
        khoiTaoDAO();
        //Thiết lập RecyclerView
        thietLapRecyclerView();
        //Lấy danh sách bài học từ SQLite
        hienThiDanhSachBaiHoc();
        xuLyNutThemBaiHoc();
        xuLyTimKiemBaiHoc();
    }

    private void khoiTaoDAO() {
        baiHocDao = new BaiHocDao(this);
    }

    private void thietLapRecyclerView() {
        rvDanhSachBaiHoc.setLayoutManager(
                new LinearLayoutManager(this)
        );
    }

    // Xu ly tim kiem bai hoc
    private void xuLyTimKiemBaiHoc() {

        edtTimKiemBaiHoc.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                // Lay tu khoa nguoi dung nhap
                String tuKhoa = s.toString().trim();

                // Tim kiem trong SQLite
                danhSachBaiHoc = baiHocDao.timKiemBaiHoc(tuKhoa);

                // Cap nhat so luong bai hoc
                tvSoLuongBaiHoc.setText(
                        danhSachBaiHoc.size() + " bài học"
                );

                // Kiem tra ket qua tim kiem
                if (danhSachBaiHoc.isEmpty()) {

                    tvTrongDanhSach.setText("Không tìm thấy bài học phù hợp");
                    tvTrongDanhSach.setVisibility(TextView.VISIBLE);
                    rvDanhSachBaiHoc.setVisibility(RecyclerView.GONE);

                } else {

                    tvTrongDanhSach.setVisibility(TextView.GONE);
                    rvDanhSachBaiHoc.setVisibility(RecyclerView.VISIBLE);

                    baiHocAdapter = new BaiHocAdapter(
                            danhSachBaiHoc,
                            () -> hienThiDanhSachBaiHoc()
                    );

                    rvDanhSachBaiHoc.setAdapter(baiHocAdapter);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void hienThiDanhSachBaiHoc() {
        danhSachBaiHoc = baiHocDao.getAllBaiHoc();

        // Cập nhật số lượng bài học
        tvSoLuongBaiHoc.setText(
                danhSachBaiHoc.size() + " bài học"
        );

        // Kiểm tra danh sách có dữ liệu hay không
        if (danhSachBaiHoc.isEmpty()) {
            tvTrongDanhSach.setVisibility(TextView.VISIBLE);
            rvDanhSachBaiHoc.setVisibility(RecyclerView.GONE);
        } else {
            tvTrongDanhSach.setVisibility(TextView.GONE);
            rvDanhSachBaiHoc.setVisibility(RecyclerView.VISIBLE);

            // Đưa dữ liệu vào Adapter
            baiHocAdapter = new BaiHocAdapter(
                    danhSachBaiHoc,
                    () -> hienThiDanhSachBaiHoc()
            );

            rvDanhSachBaiHoc.setAdapter(baiHocAdapter);
        }
    }

    // Xử lý nút thêm bài học
    private void xuLyNutThemBaiHoc() {

        btnThemBaiHoc.setOnClickListener(v -> {

            Intent intent = new Intent(
                    QuanLyBaiHocActivity.this,
                    ThemBaiHocActivity.class
            );

            startActivity(intent);
        });
    }
    private void getWidget() {
        rvDanhSachBaiHoc = findViewById(R.id.rvDanhSachBaiHoc);
        tvSoLuongBaiHoc = findViewById(R.id.tvSoLuongBaiHoc);
        tvTrongDanhSach = findViewById(R.id.tvTrongDanhSach);
        btnBack = findViewById(R.id.btnBack);
        btnThemBaiHoc = findViewById(R.id.btnThemBaiHoc);
        edtTimKiemBaiHoc = findViewById(R.id.edtTimKiemBaiHoc);
    }
    @Override
    protected void onResume() {
        super.onResume();

        if (baiHocDao != null) {
            hienThiDanhSachBaiHoc();
        }
    }
}