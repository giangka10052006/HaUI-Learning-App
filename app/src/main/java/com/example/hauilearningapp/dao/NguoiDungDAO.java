package com.example.hauilearningapp.dao;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.util.Base64;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class NguoiDungDAO {
    // Khởi tạo DatabaseHelper
    private final DatabaseHelper databaseHelper;

    public NguoiDungDAO(DatabaseHelper databaseHelper){
        this.databaseHelper = databaseHelper;
    }

    // Băm mật khẩu bằng PBKDF2
    private String hashPassword(String password) throws Exception {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        KeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                120000,
                256
        );

        SecretKeyFactory factory = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        return Base64.encodeToString(salt, Base64.NO_WRAP)
                + ":"
                + Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    // Xác minh mật khẩu khi đăng nhập
    private boolean verifyPassword(String password, String storedPassword) {

        try {
            // Tách salt và hash đã lưu trong database
            String[] parts = storedPassword.split(":");

            if (parts.length != 2) {
                return false;
            }

            // Giải mã salt và hash từ Base64
            byte[] salt = Base64.decode(parts[0], Base64.NO_WRAP);
            byte[] storedHash = Base64.decode(parts[1], Base64.NO_WRAP);

            // Băm lại mật khẩu người dùng nhập bằng salt cũ
            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    120000,
                    storedHash.length * 8
            );

            SecretKeyFactory factory = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256");

            byte[] newHash = factory.generateSecret(spec).getEncoded();

            // So sánh hash mới và hash đã lưu
            return MessageDigest.isEqual(newHash, storedHash);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Đăng ký tài khoản Sinh viên
    public boolean dangKy(String hoTen, String tenDangNhap,
                          String matKhau) {

        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        try {
            String matKhauDaBam = hashPassword(matKhau);

            ContentValues values = new ContentValues();
            values.put("hoTen", hoTen);
            values.put("tenDangNhap", tenDangNhap);
            values.put("matKhau", matKhauDaBam);
            values.put("vaiTro", "SINHVIEN");

            long result = db.insertOrThrow(
                    "NGUOIDUNG",
                    null,
                    values
            );

            return result != -1;

        } catch (SQLiteConstraintException e) {
            // Tên đăng nhập đã tồn tại
            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Kiểm tra tên đăng nhập đã tồn tại
    public boolean kiemTraTenDangNhap(String tenDangNhap) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        android.database.Cursor cursor = db.rawQuery(
                "SELECT maNguoiDung FROM NGUOIDUNG " +
                        "WHERE tenDangNhap = ?",
                new String[]{tenDangNhap}
        );

        boolean tonTai = cursor.moveToFirst();
        cursor.close();

        return tonTai;
    }
    // Kiểm tra đăng nhập
    public Cursor dangNhap(String tenDangNhap, String matKhau) {

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        // Tìm tài khoản theo tên đăng nhập
        Cursor cursor = db.rawQuery(
                "SELECT maNguoiDung, hoTen, tenDangNhap, matKhau, vaiTro " +
                        "FROM NGUOIDUNG WHERE tenDangNhap = ?",
                new String[]{tenDangNhap}
        );

        // Không tìm thấy tài khoản
        if (!cursor.moveToFirst()) {
            cursor.close();
            return null;
        }

        // Lấy mật khẩu đã băm trong database
        String matKhauDaLuu = cursor.getString(
                cursor.getColumnIndexOrThrow("matKhau")
        );

        // Xác minh mật khẩu
        boolean hopLe = verifyPassword(matKhau, matKhauDaLuu);

        if (hopLe) {
            return cursor;
        } else {
            cursor.close();
            return null;
        }
    }
}
