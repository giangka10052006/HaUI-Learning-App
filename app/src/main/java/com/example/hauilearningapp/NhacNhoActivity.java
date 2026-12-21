package com.example.hauilearningapp;

import android.app.AlarmManager;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.Toast;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.dao.ReminderDao;
import com.example.hauilearningapp.model.Reminder;
import com.example.hauilearningapp.utils.ReminderScheduler;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

// Màn hình chính: hiển thị, lọc, hoàn thành, sửa và xóa nhắc nhở
public class NhacNhoActivity extends AppCompatActivity {

    // Các thành phần giao diện
    Button btnThemNhacNho;
    Button btnTatCa, btnHomNay, btnDaHoanThanh;

    LinearLayout layoutDanhSach;

    ReminderDao reminderDAO;

    // Bộ lọc đang chọn: "tatca", "homnay" hoặc "hoanthanh"
    int maNguoiDung;

    String boLoc = "tatca";

    // Khởi tạo màn hình
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nhac_nho);

        // Mã người dùng đang đăng nhập, do trang chủ gửi sang
        maNguoiDung = getIntent().getIntExtra("maNguoiDung", -1);

        if (maNguoiDung == -1) {
            Toast.makeText(this, "Chưa có thông tin đăng nhập", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Đóng trang nhắc nhở để trở về trang đã mở nó (trang chủ chính).
        // Nếu chạy riêng app này thì nút sẽ thoát ứng dụng
        findViewById(R.id.btnQuayLai).setOnClickListener(v -> finish());

        // Giữ lại bộ lọc khi xoay màn hình
        if (savedInstanceState != null) {
            boLoc = savedInstanceState.getString("boLoc", "tatca");
        } else {
            xinQuyenBaoThucChinhXac();
        }

        btnThemNhacNho = findViewById(R.id.btnThemNhacNho);

        btnTatCa = findViewById(R.id.btnTatCa);
        btnHomNay = findViewById(R.id.btnHomNay);
        btnDaHoanThanh = findViewById(R.id.btnDaHoanThanh);

        layoutDanhSach = findViewById(R.id.layoutDanhSach);

        reminderDAO = new ReminderDao(this);
        // Từ Android 13 phải xin quyền gửi thông báo
        if (Build.VERSION.SDK_INT >= 33) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        100
                );
            }
        }

        // Mở màn hình thêm mới
        btnThemNhacNho.setOnClickListener(v -> {
            Intent intent = new Intent(NhacNhoActivity.this, ThemNhacNhoActivity.class);
            intent.putExtra("maNguoiDung", maNguoiDung);
            startActivity(intent);
        });

        // Ba nút lọc: đổi bộ lọc rồi vẽ lại danh sách
        btnTatCa.setOnClickListener(v -> {
            boLoc = "tatca";
            hienThiDanhSach();
        });

        btnHomNay.setOnClickListener(v -> {
            boLoc = "homnay";
            hienThiDanhSach();
        });

        btnDaHoanThanh.setOnClickListener(v -> {
            boLoc = "hoanthanh";
            hienThiDanhSach();
        });

    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("boLoc", boLoc);
    }

    // Từ Android 12: mời người dùng bật quyền để thông báo đến đúng giờ
    private void xinQuyenBaoThucChinhXac() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);

        if (alarmManager == null || alarmManager.canScheduleExactAlarms()) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Cho phép nhắc đúng giờ")
                .setMessage("Hãy bật quyền \"Chuông báo và lời nhắc\" để thông báo không bị trễ.")
                .setNegativeButton("Để sau", null)
                .setPositiveButton("Mở cài đặt", (dialog, which) -> startActivity(new Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName()))))
                .show();
    }

    // Tải lại danh sách khi quay về màn hình này
    @Override
    protected void onResume() {
        super.onResume();
        hienThiDanhSach();
    }

    // Xóa danh sách cũ và dựng lại theo bộ lọc
    private void hienThiDanhSach() {

        layoutDanhSach.removeAllViews();

        ArrayList<Reminder> danhSach;

        if (boLoc.equals("homnay")) {
            danhSach = reminderDAO.layHomNay(maNguoiDung);
        } else if (boLoc.equals("hoanthanh")) {
            danhSach = reminderDAO.layDaHoanThanh(maNguoiDung);
        } else {
            danhSach = reminderDAO.layTatCa(maNguoiDung);
        }

        // Sắp xếp theo lần nhắc kế tiếp
        danhSach.sort((a, b) -> Long.compare(
                ReminderScheduler.thoiGianKeTiep(a),
                ReminderScheduler.thoiGianKeTiep(b)));

        // Danh sách rỗng thì hiện dòng thông báo
        if (danhSach.isEmpty()) {

            TextView tvTrong = new TextView(this);

            tvTrong.setText("Chưa có nhắc nhở nào");
            tvTrong.setTextSize(16);
            tvTrong.setTextColor(Color.GRAY);
            tvTrong.setGravity(Gravity.CENTER);
            tvTrong.setPadding(10, 50, 10, 50);

            layoutDanhSach.addView(tvTrong);

            return;
        }

        for (Reminder reminder : danhSach) {
            taoTheNhacNho(reminder);
        }
    }

    // Dựng một thẻ nhắc nhở bằng code Java
    private void taoTheNhacNho(Reminder reminder) {

        LinearLayout theNhacNho = new LinearLayout(this);

        theNhacNho.setOrientation(LinearLayout.VERTICAL);
        theNhacNho.setPadding(20, 18, 20, 18);
        theNhacNho.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        params.setMargins(0, 0, 0, 16);

        theNhacNho.setLayoutParams(params);

        // Tiêu đề
        TextView tvTieuDe = new TextView(this);

        tvTieuDe.setText(reminder.getTieuDe());
        tvTieuDe.setTextSize(18);
        tvTieuDe.setTextColor(Color.rgb(24, 90, 188));
        tvTieuDe.setTypeface(null, Typeface.BOLD);

        // Nội dung
        TextView tvNoiDung = new TextView(this);

        String noiDung = reminder.getNoiDung();

        if (noiDung == null || noiDung.isEmpty()) {
            noiDung = "Không có nội dung";
        }

        tvNoiDung.setText(noiDung);
        tvNoiDung.setTextSize(14);
        tvNoiDung.setTextColor(Color.DKGRAY);
        tvNoiDung.setPadding(0, 8, 0, 8);

        // Ngày giờ, định dạng dd/MM/yyyy - HH:mm
        TextView tvThoiGian = new TextView(this);

        String ngayGio = new SimpleDateFormat(
                "dd/MM/yyyy - HH:mm",
                Locale.getDefault()
        ).format(new Date(ReminderScheduler.thoiGianKeTiep(reminder)));

        tvThoiGian.setText(ngayGio);
        tvThoiGian.setTextSize(14);
        tvThoiGian.setTextColor(Color.GRAY);

        // Kiểu lặp
        TextView tvLap = new TextView(this);

        tvLap.setText("Lặp lại: " + reminder.getKieuLap());
        tvLap.setTextSize(13);
        tvLap.setTextColor(Color.rgb(80, 110, 150));
        tvLap.setPadding(0, 8, 0, 8);

        // Trạng thái, mỗi loại một màu
        TextView tvTrangThai = new TextView(this);

        if (reminder.getTrangThai() == 1) {
            tvTrangThai.setText("Đã hoàn thành");
            tvTrangThai.setTextColor(Color.rgb(30, 140, 70));
        } else {
            tvTrangThai.setText("Chưa hoàn thành");
            tvTrangThai.setTextColor(Color.rgb(220, 140, 20));
        }

        tvTrangThai.setTextSize(14);

        // Hàng nút thao tác
        LinearLayout layoutNut = new LinearLayout(this);

        layoutNut.setOrientation(LinearLayout.HORIZONTAL);

        Button btnHoanThanh = new Button(this);

        btnHoanThanh.setText(
                reminder.getTrangThai() == 1
                        ? "Bỏ hoàn thành"
                        : "Hoàn thành"
        );

        Button btnSua = new Button(this);
        btnSua.setText("Sửa");

        Button btnXoa = new Button(this);
        btnXoa.setText("Xóa");

        layoutNut.addView(btnHoanThanh);
        layoutNut.addView(btnSua);
        layoutNut.addView(btnXoa);

        // Đảo trạng thái; hoàn thành thì hủy lịch, bỏ hoàn thành thì đặt lại.
        btnHoanThanh.setOnClickListener(v -> {

            int trangThaiMoi =
                    reminder.getTrangThai() == 1 ? 0 : 1;

            reminderDAO.capNhatTrangThai(
                    reminder.getMaNhacNho(),
                    trangThaiMoi
            );

            if (trangThaiMoi == 1) {
                ReminderScheduler.huyLich(this, reminder.getMaNhacNho());
            } else {
                // Đọc lại để lấy trạng thái mới trước khi đặt lịch
                Reminder moi = reminderDAO.layTheoMa(reminder.getMaNhacNho());

                if (moi != null) {
                    ReminderScheduler.datLich(this, moi);

                    if (ReminderScheduler.thoiGianKeTiep(moi) <= System.currentTimeMillis()) {
                        Toast.makeText(this, "Đã quá giờ, hãy sửa lại thời gian để được nhắc",
                                Toast.LENGTH_LONG).show();
                    }
                }
            }

            hienThiDanhSach();
        });

        // Sửa: truyền mã sang ThemNhacNhoActivity
        btnSua.setOnClickListener(v -> {

            Intent intent = new Intent(
                    NhacNhoActivity.this,
                    ThemNhacNhoActivity.class
            );

            intent.putExtra("maNhacNho", reminder.getMaNhacNho());
            intent.putExtra("maNguoiDung", maNguoiDung);

            startActivity(intent);
        });

        // Xóa: hỏi xác nhận, hủy lịch rồi xóa khỏi CSDL
        btnXoa.setOnClickListener(v -> {

            new AlertDialog.Builder(NhacNhoActivity.this)
                    .setTitle("Xóa nhắc nhở")
                    .setMessage("Cậu có chắc chắn muốn xóa nhắc nhở này?")
                    .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                    .setPositiveButton("Xóa", (dialog, which) -> {

                        ReminderScheduler.huyLich(
                                NhacNhoActivity.this,
                                reminder.getMaNhacNho()
                        );

                        reminderDAO.xoaNhacNho(
                                reminder.getMaNhacNho()
                        );

                        hienThiDanhSach();
                    })
                    .show();
        });

        // Ghép các thành phần vào thẻ và thêm thẻ vào danh sách
        theNhacNho.addView(tvTieuDe);
        theNhacNho.addView(tvNoiDung);
        theNhacNho.addView(tvThoiGian);
        theNhacNho.addView(tvLap);
        theNhacNho.addView(tvTrangThai);
        theNhacNho.addView(layoutNut);

        layoutDanhSach.addView(theNhacNho);
    }
}