
package com.example.hauilearningapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.hauilearningapp.database.DatabaseHelper;
import com.example.hauilearningapp.model.ChuDe;

import java.util.ArrayList;
import java.util.List;

public class ChuDeDao {

    private DatabaseHelper databaseHelper;

    public ChuDeDao(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }

    // Lấy toàn bộ chủ đề
    public List<ChuDe> getAllChuDe() {
        List<ChuDe> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM CHUDE ORDER BY thuTu ASC",
                null
        );

        while (cursor.moveToNext()) {
            ChuDe chuDe = new ChuDe(
                    cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tenChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("thuTu"))
            );

            danhSach.add(chuDe);
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // Thêm chủ đề
    public long themChuDe(ChuDe chuDe) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("tenChuDe", chuDe.getTenChuDe());
        values.put("moTa", chuDe.getMoTa());
        values.put("thuTu", chuDe.getThuTu());

        long ketQua = db.insert("CHUDE", null, values);

        db.close();
        return ketQua;
    }

    // Cập nhật chủ đề
    public int capNhatChuDe(ChuDe chuDe) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("tenChuDe", chuDe.getTenChuDe());
        values.put("moTa", chuDe.getMoTa());
        values.put("thuTu", chuDe.getThuTu());

        int ketQua = db.update(
                "CHUDE",
                values,
                "maChuDe = ?",
                new String[]{String.valueOf(chuDe.getMaChuDe())}
        );

        db.close();
        return ketQua;
    }

    // Kiểm tra chủ đề đã có bài học chưa
    public boolean coBaiHoc(int maChuDe) {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM BAIHOC WHERE maChuDe = ?",
                new String[]{String.valueOf(maChuDe)}
        );

        boolean coBaiHoc = false;

        if (cursor.moveToFirst()) {
            coBaiHoc = cursor.getInt(0) > 0;
        }

        cursor.close();
        db.close();

        return coBaiHoc;
    }

    // Xóa chủ đề
    public int xoaChuDe(int maChuDe) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        int ketQua = db.delete(
                "CHUDE",
                "maChuDe = ?",
                new String[]{String.valueOf(maChuDe)}
        );

        db.close();
        return ketQua;
    }

    // Tìm kiếm chủ đề theo tên
    public List<ChuDe> timKiemChuDe(String tuKhoa) {
        List<ChuDe> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM CHUDE WHERE tenChuDe LIKE ? ORDER BY thuTu ASC",
                new String[]{"%" + tuKhoa + "%"}
        );

        while (cursor.moveToNext()) {
            ChuDe chuDe = new ChuDe(
                    cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tenChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("thuTu"))
            );

            danhSach.add(chuDe);
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // Lấy một chủ đề theo mã
    public ChuDe getChuDeTheoMa(int maChuDe) {
        ChuDe chuDe = null;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM CHUDE WHERE maChuDe = ?",
                new String[]{String.valueOf(maChuDe)}
        );

        if (cursor.moveToFirst()) {
            chuDe = new ChuDe(
                    cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tenChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("thuTu"))
            );
        }

        cursor.close();
        db.close();

        return chuDe;
    }
}
