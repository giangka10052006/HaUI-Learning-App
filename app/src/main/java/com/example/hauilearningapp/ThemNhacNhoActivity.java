package com.example.hauilearningapp;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.dao.ReminderDao;
import com.example.hauilearningapp.model.Reminder;
import com.example.hauilearningapp.utils.ReminderScheduler;

import java.util.Calendar;
import java.util.Locale;

// Màn hình thêm mới hoặc chỉnh sửa nhắc nhở
public class ThemNhacNhoActivity extends AppCompatActivity {

    EditText edtTieuDe, edtNoiDung;
    Button btnChonNgay, btnChonGio, btnLuuNhacNho;
    Spinner spKieuLap;

    ReminderDao reminderDAO;

    // Lưu ngày giờ người dùng đang chọn (mặc định: hiện tại)
    Calendar calendar = Calendar.getInstance();

    // -1 = thêm mới; khác -1 = đang sửa
    int maNhacNho = -1;
    int maNguoiDung;

    // Các lựa chọn kiểu lặp
    // Trạng thái hoàn thành hiện có, giữ nguyên khi sửa
    int trangThai = 0;

    String[] danhSachLap = {
            "Một lần",
            "Hằng ngày"
    };

    // Khởi tạo màn hình
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_them_nhac_nho);

        edtTieuDe = findViewById(R.id.edtTieuDe);
        edtNoiDung = findViewById(R.id.edtNoiDung);

        btnChonNgay = findViewById(R.id.btnChonNgay);
        btnChonGio = findViewById(R.id.btnChonGio);
        btnLuuNhacNho = findViewById(R.id.btnLuuNhacNho);

        spKieuLap = findViewById(R.id.spKieuLap);

        reminderDAO = new ReminderDao(this);

        // Đóng màn hình này để trở về màn hình chính, không lưu thay đổi
        findViewById(R.id.btnQuayLai).setOnClickListener(v -> finish());

        // Đổ dữ liệu vào Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachLap
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spKieuLap.setAdapter(adapter);

        btnChonNgay.setOnClickListener(v -> chonNgay());
        btnChonGio.setOnClickListener(v -> chonGio());
        btnLuuNhacNho.setOnClickListener(v -> luuNhacNho());

        // Có mã gửi kèm thì nạp dữ liệu cũ để sửa
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        maNhacNho = getIntent().getIntExtra("maNhacNho", -1);
        maNguoiDung = getIntent().getIntExtra("maNguoiDung", -1);

        if (maNhacNho != -1) {
            hienThiThongTin();
        } else {
            capNhatNutNgayGio();
        }

        // Khôi phục ngày giờ đang chọn sau khi xoay màn hình
        if (savedInstanceState != null) {
            calendar.setTimeInMillis(savedInstanceState.getLong("thoiGian"));
            capNhatNutNgayGio();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong("thoiGian", calendar.getTimeInMillis());
    }

    // Hiển thị ngày giờ đã chọn lên hai nút
    private void capNhatNutNgayGio() {

        String ngay = String.format(
                Locale.getDefault(),
                "%02d/%02d/%04d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR)
        );

        String gio = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE)
        );

        btnChonNgay.setText(ngay);
        btnChonGio.setText(gio);
    }

    // Hộp thoại chọn ngày (tháng trong Calendar bắt đầu từ 0)
    private void chonNgay() {

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, day);

                    capNhatNutNgayGio();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    // Hộp thoại chọn giờ, định dạng 24 giờ
    private void chonGio() {

        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, hour, minute) -> {

                    calendar.set(Calendar.HOUR_OF_DAY, hour);
                    calendar.set(Calendar.MINUTE, minute);
                    calendar.set(Calendar.SECOND, 0);
                    calendar.set(Calendar.MILLISECOND, 0);

                    capNhatNutNgayGio();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
        );

        dialog.show();
    }

    // Nạp nhắc nhở cần sửa lên giao diện
    private void hienThiThongTin() {

        Reminder reminder = reminderDAO.layTheoMa(maNhacNho);

        if (reminder == null) {
            Toast.makeText(this, "Không tìm thấy nhắc nhở", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtTieuDe.setText(reminder.getTieuDe());
        edtNoiDung.setText(reminder.getNoiDung());

        trangThai = reminder.getTrangThai();

        calendar.setTimeInMillis(ReminderScheduler.thoiGianKeTiep(reminder));

        capNhatNutNgayGio();

        for (int i = 0; i < danhSachLap.length; i++) {
            if (danhSachLap[i].equals(reminder.getKieuLap())) {
                spKieuLap.setSelection(i);
                break;
            }
        }
    }

    // Kiểm tra dữ liệu, lưu vào CSDL và đặt lịch
    private void luuNhacNho() {

        String tieuDe = edtTieuDe.getText().toString().trim();
        String noiDung = edtNoiDung.getText().toString().trim();

        // Tiêu đề là bắt buộc
        if (tieuDe.isEmpty()) {
            edtTieuDe.setError("Vui lòng nhập tiêu đề");
            edtTieuDe.requestFocus();
            return;
        }

        long thoiGian = calendar.getTimeInMillis();

        String kieuLap = spKieuLap.getSelectedItem().toString();

        // Nhắc một lần phải ở tương lai; nhắc hằng ngày sẽ tự tính lần kế tiếp
        if (!"Hằng ngày".equals(kieuLap) && thoiGian <= System.currentTimeMillis()) {
            Toast.makeText(
                    this,
                    "Thời gian nhắc nhở phải ở tương lai",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Reminder reminder = new Reminder(
                maNhacNho,
                maNguoiDung,
                tieuDe,
                noiDung,
                thoiGian,
                kieuLap,
                trangThai
        );

        // Thêm mới
        if (maNhacNho == -1) {

            long ketQua = reminderDAO.themNhacNho(reminder);

            if (ketQua != -1) {

                // Tạo lại đối tượng với mã vừa sinh để đặt lịch đúng
                Reminder reminderMoi = new Reminder(
                        (int) ketQua,
                        maNguoiDung,
                        tieuDe,
                        noiDung,
                        thoiGian,
                        kieuLap,
                        0
                );

                ReminderScheduler.datLich(this, reminderMoi);

                Toast.makeText(this, "Thêm nhắc nhở thành công", Toast.LENGTH_SHORT).show();
                finish();

            } else {
                Toast.makeText(this, "Không thể lưu nhắc nhở", Toast.LENGTH_SHORT).show();
            }

        } else {

            // Chỉnh sửa: cập nhật, hủy lịch cũ và đặt lịch mới
            int ketQua = reminderDAO.capNhat(reminder);

            if (ketQua > 0) {

                ReminderScheduler.huyLich(this, maNhacNho);
                ReminderScheduler.datLich(this, reminder);

                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                finish();

            } else {
                Toast.makeText(this, "Không thể cập nhật", Toast.LENGTH_SHORT).show();
            }
        }
    }
}