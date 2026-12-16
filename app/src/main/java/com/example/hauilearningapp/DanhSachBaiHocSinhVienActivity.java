package com.example.hauilearningapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hauilearningapp.controller.BaiHocSinhVienAdapter;
import com.example.hauilearningapp.dao.BaiHocDao;
import com.example.hauilearningapp.dao.ChuDeDao;
import com.example.hauilearningapp.database.DatabaseHelper;
import com.example.hauilearningapp.model.BaiHoc;
import com.example.hauilearningapp.model.ChuDe;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DanhSachBaiHocSinhVienActivity extends AppCompatActivity {
    // Khai báo giao diện
    private TextView btnBack;
    private TextView tvSoLuongBaiHoc;
    private EditText edtTimKiem;
    private LinearLayout layoutLocChuDe;
    private RecyclerView rvDanhSachBaiHoc;

    // Khai báo xử lý dữ liệu
    private BaiHocDao baiHocDao;
    private ChuDeDao chuDeDao;
    private DatabaseHelper databaseHelper;

    private BaiHocSinhVienAdapter baiHocAdapter;

    private List<BaiHoc> danhSachBaiHoc;
    private List<BaiHoc> danhSachHienThi;

    private Set<Integer> danhSachDaHoanThanh;

    private int maNguoiDung;
    private int maChuDeDangChon = -1;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_danh_sach_bai_hoc_sinh_vien);
        // Nhận mã người dùng từ trang chủ
        Intent intent = getIntent();
        maNguoiDung = intent.getIntExtra("maNguoiDung", -1);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        getWidget();
        khoiTao();
        taoNutLocChuDe();
        suKienTimKiem();
        suKienNutBam();
        hienThiDanhSachBaiHoc();
    }
    private void suKienNutBam() {
        btnBack.setOnClickListener(v -> finish());
    }
    // Xử lý tìm kiếm
    private void suKienTimKiem() {
        edtTimKiem.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {
                locDanhSachBaiHoc();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Lấy danh sách bài học từ SQLite
    private void hienThiDanhSachBaiHoc() {
        danhSachBaiHoc.clear();

        danhSachBaiHoc.addAll(
                baiHocDao.getAllBaiHoc()
        );

        hienThiTrangThaiHoanThanh();
        locDanhSachBaiHoc();
    }
    // Lọc bài học theo chủ đề và từ khóa tìm kiếm
    private void locDanhSachBaiHoc() {
        String tuKhoa = edtTimKiem.getText().toString().trim().toLowerCase();

        danhSachHienThi.clear();

        for (BaiHoc baiHoc : danhSachBaiHoc) {

            boolean dungChuDe =
                    maChuDeDangChon == -1 ||
                            baiHoc.getMaChuDe() == maChuDeDangChon;

            boolean dungTuKhoa =
                    baiHoc.getTenBaiHoc().toLowerCase().contains(tuKhoa);

            if (dungChuDe && dungTuKhoa) {
                danhSachHienThi.add(baiHoc);
            }
        }

        baiHocAdapter.notifyDataSetChanged();

        tvSoLuongBaiHoc.setText(
                "Có " + danhSachHienThi.size() + " bài học"
        );
    }
    // Lấy các bài học đã hoàn thành của sinh viên
    private void hienThiTrangThaiHoanThanh() {
        danhSachDaHoanThanh.clear();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT maBaiHoc FROM TIENDO_BAIHOC " +
                        "WHERE maNguoiDung = ? AND trangThai = 1",
                new String[]{String.valueOf(maNguoiDung)}
        );

        while (cursor.moveToNext()) {
            danhSachDaHoanThanh.add(cursor.getInt(0));
        }

        cursor.close();
    }

    // Tạo một nút lọc
    private void taoMotNutLoc(String tenChuDe, int maChuDe) {
        TextView nutLoc = new TextView(this);

        nutLoc.setText(tenChuDe);
        nutLoc.setTextSize(13);
        nutLoc.setPadding(18, 10, 18, 10);
        nutLoc.setGravity(Gravity.CENTER);
        nutLoc.setTextColor(
                maChuDe == maChuDeDangChon ? 0xFFFFFFFF : 0xFF334155
        );

        nutLoc.setBackgroundResource(
                maChuDe == maChuDeDangChon
                        ? R.drawable.bg_nut_loc_dang_chon
                        : R.drawable.bg_nut_loc
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 0, 8, 0);
        nutLoc.setLayoutParams(params);

        nutLoc.setOnClickListener(v -> {
            maChuDeDangChon = maChuDe;
            taoNutLocChuDe();
            locDanhSachBaiHoc();
        });

        layoutLocChuDe.addView(nutLoc);
    }
    // Tạo các nút lọc chủ đề
    private void taoNutLocChuDe() {

        // Xóa các nút lọc cũ
        layoutLocChuDe.removeAllViews();

        // Tạo nút Tất cả
        taoMotNutLoc("Tất cả", -1);

        // Lấy danh sách chủ đề từ SQLite
        List<ChuDe> danhSachChuDe = chuDeDao.getAllChuDe();

        // Duyệt từng chủ đề
        for (ChuDe chuDe : danhSachChuDe) {

            int maChuDe = chuDe.getMaChuDe();
            String tenChuDe = chuDe.getTenChuDe();

            taoMotNutLoc(tenChuDe, maChuDe);
        }
    }
    private void khoiTao() {
        baiHocDao = new BaiHocDao(this);
        chuDeDao = new ChuDeDao(this);
        databaseHelper = new DatabaseHelper(this);

        danhSachBaiHoc = new ArrayList<>();
        danhSachHienThi = new ArrayList<>();
        danhSachDaHoanThanh = new HashSet<>();

        rvDanhSachBaiHoc.setLayoutManager(
                new LinearLayoutManager(this)
        );

        baiHocAdapter = new BaiHocSinhVienAdapter(
                danhSachHienThi,
                danhSachDaHoanThanh,
                baiHoc -> moChiTietBaiHoc(baiHoc)
        );

        rvDanhSachBaiHoc.setAdapter(baiHocAdapter);
    }

    private void getWidget() {
        btnBack = findViewById(R.id.btnBack);
        tvSoLuongBaiHoc = findViewById(R.id.tvSoLuongBaiHoc);
        edtTimKiem = findViewById(R.id.edtTimKiem);
        layoutLocChuDe = findViewById(R.id.layoutLocChuDe);
        rvDanhSachBaiHoc = findViewById(R.id.rvDanhSachBaiHoc);
    }

    // Chuyển sang trang chi tiết bài học
    private void moChiTietBaiHoc(BaiHoc baiHoc) {
        Intent intent = new Intent(
                this,
                ChiTietBaiHocActivity.class
        );

        intent.putExtra("maBaiHoc", baiHoc.getMaBaiHoc());
        intent.putExtra("tenBaiHoc", baiHoc.getTenBaiHoc());
        intent.putExtra("moTa", baiHoc.getMoTa());
        intent.putExtra("noiDung", baiHoc.getNoiDung());
        intent.putExtra("maNguoiDung", maNguoiDung);

        startActivity(intent);
    }
    // Cập nhật trạng thái khi quay lại màn hình
    @Override
    protected void onResume() {
        super.onResume();

        if (baiHocDao != null) {
            hienThiDanhSachBaiHoc();
        }
    }
}