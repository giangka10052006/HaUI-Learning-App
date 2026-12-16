package com.example.hauilearningapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hauilearningapp.dao.BaiHocDao;
import com.example.hauilearningapp.model.BaiHoc;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ThemBaiHocActivity extends AppCompatActivity {
    private Spinner spnChuDe;
    private BaiHocDao baiHocDao;
    private EditText edtTenBaiHoc;
    private EditText edtMoTa;
    private EditText edtNoiDung;
    private EditText edtThuTu;

    private Button btnLuuBaiHoc;
    private TextView btnBack;
    private List<String> danhSachChuDe;
    // Ma bai hoc can sua
    private int maBaiHoc = -1;

    // Kiem tra dang them hay dang sua
    private boolean laCheDoSua = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_them_bai_hoc);

        // Nhan ma bai hoc tu man hinh truoc
        maBaiHoc = getIntent().getIntExtra("maBaiHoc", -1);

        // Kiem tra che do sua
        if (maBaiHoc != -1) {
            laCheDoSua = true;
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        getWidget();
        khoiTaoDAO();
        hienThiDanhSachChuDe();
        // Neu dang sua thi hien thi thong tin cu
        if (laCheDoSua) {
            hienThiThongTinBaiHoc();
        }

        xuLyNutQuayLai();
        xuLyNutLuu();
    }
    // Hien thi thong tin bai hoc cu khi sua
    private void hienThiThongTinBaiHoc() {

        BaiHoc baiHoc = baiHocDao.getBaiHocTheoMa(maBaiHoc);

        if (baiHoc == null) {
            Toast.makeText(this, "Không tìm thấy bài học", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Dien thong tin bai hoc vao cac o nhap
        edtTenBaiHoc.setText(baiHoc.getTenBaiHoc());
        edtMoTa.setText(baiHoc.getMoTa());
        edtNoiDung.setText(baiHoc.getNoiDung());
        edtThuTu.setText(String.valueOf(baiHoc.getThuTu()));

        // Chon dung chu de cua bai hoc
        String tenChuDe = null;

        for (String ten : danhSachChuDe) {
            if (baiHocDao.getMaChuDeTheoTen(ten) == baiHoc.getMaChuDe()) {
                tenChuDe = ten;
                break;
            }
        }

        if (tenChuDe != null) {
            int viTri = danhSachChuDe.indexOf(tenChuDe);
            spnChuDe.setSelection(viTri);
        }
    }
    // Xử lý sự kiện nhấn nút Lưu
    private void xuLyNutLuu() {
        btnLuuBaiHoc.setOnClickListener(v -> {

            if (kiemTraDuLieu()) {

                if (laCheDoSua) {
                    capNhatBaiHoc();
                } else {
                    luuBaiHoc();
                }

            }
        });
    }
    // Cap nhat bai hoc
    private void capNhatBaiHoc() {

        String tenBaiHoc = edtTenBaiHoc.getText().toString().trim();
        String moTa = edtMoTa.getText().toString().trim();
        String noiDung = edtNoiDung.getText().toString().trim();
        int thuTu = Integer.parseInt(edtThuTu.getText().toString().trim());

        String tenChuDe = spnChuDe.getSelectedItem().toString();
        int maChuDe = baiHocDao.getMaChuDeTheoTen(tenChuDe);

        if (maChuDe == -1) {
            Toast.makeText(this, "Không tìm thấy chủ đề", Toast.LENGTH_SHORT).show();
            return;
        }

        BaiHoc baiHoc = new BaiHoc(
                maBaiHoc,
                maChuDe,
                tenBaiHoc,
                moTa,
                noiDung,
                thuTu,
                null
        );

        int ketQua = baiHocDao.capNhatBaiHoc(baiHoc);

        if (ketQua > 0) {
            Toast.makeText(this, "Cập nhật bài học thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Cập nhật bài học thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
    // Lưu bài học vào SQLite
    private void luuBaiHoc() {

        // Lấy dữ liệu từ giao diện
        String tenBaiHoc = edtTenBaiHoc.getText().toString().trim();
        String moTa = edtMoTa.getText().toString().trim();
        String noiDung = edtNoiDung.getText().toString().trim();
        int thuTu = Integer.parseInt(
                edtThuTu.getText().toString().trim()
        );

        // Lấy mã chủ đề được chọn
        String tenChuDe = spnChuDe.getSelectedItem().toString();
        int maChuDe = baiHocDao.getMaChuDeTheoTen(tenChuDe);

        if (maChuDe == -1) {
            Toast.makeText(this, "Không tìm thấy chủ đề", Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy ngày tạo hiện tại
        String ngayTao = new SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.getDefault()
        ).format(new Date());

        // Tạo đối tượng bài học
        BaiHoc baiHoc = new BaiHoc(
                0,
                maChuDe,
                tenBaiHoc,
                moTa,
                noiDung,
                thuTu,
                ngayTao
        );

        // Gọi DAO để lưu vào SQLite
        long ketQua = baiHocDao.themBaiHoc(baiHoc);

        if (ketQua != -1) {
            Toast.makeText(this, "Thêm bài học thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Thêm bài học thất bại!", Toast.LENGTH_SHORT).show();
        }
    }
    // Kiểm tra dữ liệu nhập
    private boolean kiemTraDuLieu() {

        String tenBaiHoc = edtTenBaiHoc.getText().toString().trim();
        String noiDung = edtNoiDung.getText().toString().trim();
        String thuTu = edtThuTu.getText().toString().trim();

        if (tenBaiHoc.isEmpty()) {
            edtTenBaiHoc.setError("Vui lòng nhập tên bài học");
            edtTenBaiHoc.requestFocus();
            return false;
        }

        if (noiDung.isEmpty()) {
            edtNoiDung.setError("Vui lòng nhập nội dung bài học");
            edtNoiDung.requestFocus();
            return false;
        }

        if (spnChuDe.getSelectedItem() == null) {
            Toast.makeText(this, "Vui lòng chọn chủ đề", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (thuTu.isEmpty()) {
            edtThuTu.setError("Vui lòng nhập thứ tự bài học");
            edtThuTu.requestFocus();
            return false;
        }

        try {
            int thuTuBaiHoc = Integer.parseInt(thuTu);

            if (thuTuBaiHoc <= 0) {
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
    // Xử lý nút quay lại
    private void xuLyNutQuayLai() {
        btnBack.setOnClickListener(v -> finish());
    }

    //Khởi tạo DAO
    private void khoiTaoDAO() {
        baiHocDao = new BaiHocDao(this);
    }

    //Hiển thị danh sách chủ đề
    private void hienThiDanhSachChuDe() {

        // Lấy danh sách chủ đề từ SQLite
        danhSachChuDe = baiHocDao.getAllTenChuDe();

        // Tạo Adapter cho Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachChuDe
        );

        // Thiết lập giao diện danh sách xổ xuống
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        // Gắn Adapter vào Spinner
        spnChuDe.setAdapter(adapter);
    }
    private void getWidget() {
        spnChuDe = findViewById(R.id.spnChuDe);
        edtTenBaiHoc = findViewById(R.id.edtTenBaiHoc);
        edtMoTa = findViewById(R.id.edtMoTa);
        edtNoiDung = findViewById(R.id.edtNoiDung);
        edtThuTu = findViewById(R.id.edtThuTu);

        btnLuuBaiHoc = findViewById(R.id.btnLuuBaiHoc);
        btnBack = findViewById(R.id.btnBack);
    }
}