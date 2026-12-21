package com.example.hauilearningapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.hauilearningapp.database.DatabaseHelper;
import com.example.hauilearningapp.model.TaiLieu;

import java.util.ArrayList;
import java.util.List;
public class TaiLieuDao {
    private DatabaseHelper databaseHelper;

    // Khởi tạo DAO
    public TaiLieuDao(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    // 1. Thêm tài liệu
    public long themTaiLieu(TaiLieu taiLieu) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("tenTaiLieu", taiLieu.getTenTaiLieu());
        values.put("moTa", taiLieu.getMoTa());
        values.put("duongDan", taiLieu.getDuongDan());

        long ketQua = db.insert("TAILIEU", null, values);

        db.close();
        return ketQua;
    }

    // 2. Lấy toàn bộ danh sách tài liệu
    public List<TaiLieu> getAllTaiLieu() {
        List<TaiLieu> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM TAILIEU ORDER BY maTaiLieu DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                TaiLieu taiLieu = new TaiLieu(
                        cursor.getInt(cursor.getColumnIndexOrThrow("maTaiLieu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tenTaiLieu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                        cursor.getString(cursor.getColumnIndexOrThrow("duongDan"))
                );

                danhSach.add(taiLieu);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // 3. Cập nhật tài liệu
    public int capNhatTaiLieu(TaiLieu taiLieu) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("tenTaiLieu", taiLieu.getTenTaiLieu());
        values.put("moTa", taiLieu.getMoTa());
        values.put("duongDan", taiLieu.getDuongDan());

        int ketQua = db.update(
                "TAILIEU",
                values,
                "maTaiLieu = ?",
                new String[]{String.valueOf(taiLieu.getMaTaiLieu())}
        );

        db.close();
        return ketQua;
    }

    // 4. Xóa tài liệu
    public int xoaTaiLieu(int maTaiLieu) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        int ketQua = db.delete(
                "TAILIEU",
                "maTaiLieu = ?",
                new String[]{String.valueOf(maTaiLieu)}
        );

        db.close();
        return ketQua;
    }

    // 5. Tìm kiếm tài liệu theo tên
    public List<TaiLieu> timKiemTaiLieu(String tuKhoa) {
        List<TaiLieu> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM TAILIEU WHERE tenTaiLieu LIKE ? ORDER BY maTaiLieu DESC",
                new String[]{"%" + tuKhoa + "%"}
        );

        if (cursor.moveToFirst()) {
            do {
                TaiLieu taiLieu = new TaiLieu(
                        cursor.getInt(cursor.getColumnIndexOrThrow("maTaiLieu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tenTaiLieu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                        cursor.getString(cursor.getColumnIndexOrThrow("duongDan"))
                );

                danhSach.add(taiLieu);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // 6. Lấy tài liệu theo mã
    public TaiLieu getTaiLieuTheoMa(int maTaiLieu) {
        TaiLieu taiLieu = null;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM TAILIEU WHERE maTaiLieu = ?",
                new String[]{String.valueOf(maTaiLieu)}
        );

        if (cursor.moveToFirst()) {
            taiLieu = new TaiLieu(
                    cursor.getInt(cursor.getColumnIndexOrThrow("maTaiLieu")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tenTaiLieu")),
                    cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                    cursor.getString(cursor.getColumnIndexOrThrow("duongDan"))
            );
        }

        cursor.close();
        db.close();

        return taiLieu;
    }
}
