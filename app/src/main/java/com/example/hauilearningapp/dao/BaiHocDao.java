package com.example.hauilearningapp.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.provider.ContactsContract;

import com.example.hauilearningapp.database.DatabaseHelper;
import com.example.hauilearningapp.model.BaiHoc;

import java.util.ArrayList;
import java.util.List;

public class BaiHocDao {
    private DatabaseHelper databaseHelper;

    // Khởi tạo Dao
    public BaiHocDao(Context context){
        databaseHelper = new DatabaseHelper(context);
    }

    // 1. Thêm bài học
    public long themBaiHoc(BaiHoc baiHoc){
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("maChuDe", baiHoc.getMaChuDe());
        values.put("tenBaiHoc", baiHoc.getTenBaiHoc());
        values.put("moTa", baiHoc.getMoTa());
        values.put("noiDung", baiHoc.getNoiDung());
        values.put("thuTu", baiHoc.getThuTu());
        values.put("ngayTao", baiHoc.getNgayTao());

        long ketQua = db.insert("BAIHOC", null, values);

        db.close();
        return ketQua;
    }

    // 2. Lấy toàn bộ danh sách bài học
    public List<BaiHoc> getAllBaiHoc() {
        List<BaiHoc> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM BAIHOC ORDER BY thuTu ASC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                BaiHoc baiHoc = new BaiHoc(
                        cursor.getInt(cursor.getColumnIndexOrThrow("maBaiHoc")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tenBaiHoc")),
                        cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                        cursor.getString(cursor.getColumnIndexOrThrow("noiDung")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("thuTu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ngayTao"))
                );

                danhSach.add(baiHoc);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // 3. Cập nhật bài học
    public int capNhatBaiHoc(BaiHoc baiHoc) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("maChuDe", baiHoc.getMaChuDe());
        values.put("tenBaiHoc", baiHoc.getTenBaiHoc());
        values.put("moTa", baiHoc.getMoTa());
        values.put("noiDung", baiHoc.getNoiDung());
        values.put("thuTu", baiHoc.getThuTu());

        int ketQua = db.update(
                "BAIHOC",
                values,
                "maBaiHoc = ?",
                new String[]{String.valueOf(baiHoc.getMaBaiHoc())}
        );

        db.close();
        return ketQua;
    }

    // 4. Xóa bài học
    public int xoaBaiHoc(int maBaiHoc) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        int ketQua = db.delete(
                "BAIHOC",
                "maBaiHoc = ?",
                new String[]{String.valueOf(maBaiHoc)}
        );

        db.close();
        return ketQua;
    }

    // 5. Tìm kiếm bài học theo tên
    public List<BaiHoc> timKiemBaiHoc(String tuKhoa) {
        List<BaiHoc> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM BAIHOC " +
                        "WHERE tenBaiHoc LIKE ? " +
                        "ORDER BY thuTu ASC",
                new String[]{"%" + tuKhoa + "%"}
        );

        if (cursor.moveToFirst()) {
            do {
                BaiHoc baiHoc = new BaiHoc(
                        cursor.getInt(cursor.getColumnIndexOrThrow("maBaiHoc")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tenBaiHoc")),
                        cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                        cursor.getString(cursor.getColumnIndexOrThrow("noiDung")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("thuTu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ngayTao"))
                );

                danhSach.add(baiHoc);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // 6. Lấy danh sách bài học theo chủ đề
    public List<BaiHoc> getBaiHocTheoChuDe(int maChuDe) {
        List<BaiHoc> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM BAIHOC " +
                        "WHERE maChuDe = ? " +
                        "ORDER BY thuTu ASC",
                new String[]{String.valueOf(maChuDe)}
        );

        if (cursor.moveToFirst()) {
            do {
                BaiHoc baiHoc = new BaiHoc(
                        cursor.getInt(cursor.getColumnIndexOrThrow("maBaiHoc")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                        cursor.getString(cursor.getColumnIndexOrThrow("tenBaiHoc")),
                        cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                        cursor.getString(cursor.getColumnIndexOrThrow("noiDung")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("thuTu")),
                        cursor.getString(cursor.getColumnIndexOrThrow("ngayTao"))
                );

                danhSach.add(baiHoc);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return danhSach;
    }
    // 7. Lấy danh sách tên chủ đề
    public List<String> getAllTenChuDe() {

        List<String> danhSach = new ArrayList<>();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT tenChuDe FROM CHUDE ORDER BY thuTu ASC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String tenChuDe = cursor.getString(0);
                danhSach.add(tenChuDe);

            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();

        return danhSach;
    }

    // 8. Lấy mã chủ đề theo tên chủ đề
    public int getMaChuDeTheoTen(String tenChuDe) {

        int maChuDe = -1;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT maChuDe FROM CHUDE WHERE tenChuDe = ?",
                new String[]{tenChuDe}
        );

        if (cursor.moveToFirst()) {
            maChuDe = cursor.getInt(0);
        }

        cursor.close();
        db.close();

        return maChuDe;
    }

    // Lay thong tin bai hoc theo ma bai hoc
    public BaiHoc getBaiHocTheoMa(int maBaiHoc) {

        BaiHoc baiHoc = null;

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM BAIHOC WHERE maBaiHoc = ?",
                new String[]{String.valueOf(maBaiHoc)}
        );

        if (cursor.moveToFirst()) {

            baiHoc = new BaiHoc(
                    cursor.getInt(cursor.getColumnIndexOrThrow("maBaiHoc")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("maChuDe")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tenBaiHoc")),
                    cursor.getString(cursor.getColumnIndexOrThrow("moTa")),
                    cursor.getString(cursor.getColumnIndexOrThrow("noiDung")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("thuTu")),
                    cursor.getString(cursor.getColumnIndexOrThrow("ngayTao"))
            );
        }

        cursor.close();
        db.close();

        return baiHoc;
    }
}
