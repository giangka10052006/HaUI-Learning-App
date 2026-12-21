package com.example.hauilearningapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.hauilearningapp.database.DatabaseHelper;
import com.example.hauilearningapp.model.Reminder;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

// DAO: thao tác với bảng NHACNHO.
// Trong CSDL: ngayNhac dạng yyyy-MM-dd, gioNhac dạng HH:mm.
// Trong Java: gộp lại thành một số thoiGian (mili giây) để đặt báo thức
public class ReminderDao {

    private final DatabaseHelper databaseHelper;

    public ReminderDao(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    private static String dinhDang(String mau, long thoiGian) {
        return new SimpleDateFormat(mau, Locale.US).format(new Date(thoiGian));
    }

    private static long gopNgayGio(String ngay, String gio) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                    .parse(ngay + " " + gio).getTime();
        } catch (ParseException e) {
            return 0;
        }
    }

    private ContentValues taoGiaTri(Reminder reminder) {
        ContentValues values = new ContentValues();

        values.put("maNguoiDung", reminder.getMaNguoiDung());
        values.put("tieuDe", reminder.getTieuDe());
        values.put("noiDung", reminder.getNoiDung());

        values.put("ngayNhac",
                dinhDang("yyyy-MM-dd", reminder.getThoiGian()));

        values.put("gioNhac",
                dinhDang("HH:mm", reminder.getThoiGian()));

        values.put("thoiGian",
                dinhDang("yyyy-MM-dd HH:mm", reminder.getThoiGian()));

        values.put("trangThai", reminder.getTrangThai());
        values.put("kieuLap", reminder.getKieuLap());

        return values;
    }
    private String doc(Cursor cursor, String cot) {
        return cursor.getString(cursor.getColumnIndexOrThrow(cot));
    }

    private int docSo(Cursor cursor, String cot) {
        return cursor.getInt(cursor.getColumnIndexOrThrow(cot));
    }

    private ArrayList<Reminder> truyVan(String dieuKien, String... thamSo) {
        ArrayList<Reminder> danhSach = new ArrayList<>();
        SQLiteDatabase db = databaseHelper.getReadableDatabase();
        Cursor cursor = db.query("NHACNHO", null, dieuKien, thamSo,
                null, null, "ngayNhac, gioNhac");

        while (cursor.moveToNext()) {
            danhSach.add(new Reminder(
                    docSo(cursor, "maNhacNho"),
                    docSo(cursor, "maNguoiDung"),
                    doc(cursor, "tieuDe"),
                    doc(cursor, "noiDung"),
                    gopNgayGio(doc(cursor, "ngayNhac"), doc(cursor, "gioNhac")),
                    doc(cursor, "kieuLap"),
                    docSo(cursor, "trangThai")));
        }

        cursor.close();
        db.close();
        return danhSach;
    }

    // Trả về mã mới, hoặc -1 nếu lỗi (ví dụ mã người dùng không tồn tại)
    public long themNhacNho(Reminder reminder) {
        ContentValues values = taoGiaTri(reminder);
        values.put("ngayTao", dinhDang("yyyy-MM-dd HH:mm:ss", System.currentTimeMillis()));

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        long ketQua = db.insert("NHACNHO", null, values);
        db.close();
        return ketQua;
    }

    // Tất cả nhắc nhở của mọi người dùng, dùng khi đặt lại lịch
    public ArrayList<Reminder> layTatCaMoiNguoi() {
        return truyVan(null);
    }

    public ArrayList<Reminder> layTatCa(int maNguoiDung) {
        return truyVan("maNguoiDung = ?", String.valueOf(maNguoiDung));
    }

    public Reminder layTheoMa(int maNhacNho) {
        ArrayList<Reminder> ds = truyVan("maNhacNho = ?", String.valueOf(maNhacNho));
        return ds.isEmpty() ? null : ds.get(0);
    }

    public ArrayList<Reminder> layDaHoanThanh(int maNguoiDung) {
        return truyVan("maNguoiDung = ? AND trangThai = 1", String.valueOf(maNguoiDung));
    }

    // Nhắc trong hôm nay và nhắc hằng ngày đã bắt đầu
    public ArrayList<Reminder> layHomNay(int maNguoiDung) {
        String homNay = dinhDang("yyyy-MM-dd", System.currentTimeMillis());
        return truyVan("maNguoiDung = ? AND (ngayNhac = ? OR (kieuLap = 'Hằng ngày' AND ngayNhac <= ?))",
                String.valueOf(maNguoiDung), homNay, homNay);
    }

    public int capNhat(Reminder reminder) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        int ketQua = db.update("NHACNHO", taoGiaTri(reminder), "maNhacNho = ?",
                new String[]{String.valueOf(reminder.getMaNhacNho())});
        db.close();
        return ketQua;
    }

    public int capNhatTrangThai(int maNhacNho, int trangThai) {
        ContentValues values = new ContentValues();
        values.put("trangThai", trangThai);

        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        int ketQua = db.update("NHACNHO", values, "maNhacNho = ?",
                new String[]{String.valueOf(maNhacNho)});
        db.close();
        return ketQua;
    }

    public int xoaNhacNho(int maNhacNho) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();
        int ketQua = db.delete("NHACNHO", "maNhacNho = ?",
                new String[]{String.valueOf(maNhacNho)});
        db.close();
        return ketQua;
    }
}
