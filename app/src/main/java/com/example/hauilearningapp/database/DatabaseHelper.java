package com.example.hauilearningapp.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Thông tin database
    private static final String DATABASE_NAME = "HaUILearning.db";
    private static final int DATABASE_VERSION = 1;
    // Constructor
    public DatabaseHelper(Context context){
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    // Được gọi khi database được tạo lần đầu
    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Bảng NGUOIDUNG
        db.execSQL(
                "CREATE TABLE NGUOIDUNG (" +
                        "maNguoiDung INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "hoTen TEXT NOT NULL, " +
                        "tenDangNhap TEXT NOT NULL UNIQUE, " +
                        "matKhau TEXT NOT NULL, " +
                        "vaiTro TEXT NOT NULL CHECK(vaiTro IN ('ADMIN', 'SINHVIEN')))"
        );

        // 2. Bảng CHUDE
        db.execSQL(
                "CREATE TABLE CHUDE (" +
                        "maChuDe INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "tenChuDe TEXT NOT NULL, " +
                        "moTa TEXT, " +
                        "thuTu INTEGER)"
        );
        // 3. Bảng BAIHOC
        db.execSQL(
                "CREATE TABLE BAIHOC (" +
                        "maBaiHoc INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maChuDe INTEGER NOT NULL, " +
                        "tenBaiHoc TEXT NOT NULL, " +
                        "moTa TEXT, " +
                        "noiDung TEXT NOT NULL, " +
                        "thuTu INTEGER, " +
                        "ngayTao TEXT, " +
                        "FOREIGN KEY(maChuDe) REFERENCES CHUDE(maChuDe) ON DELETE RESTRICT)"
        );
        // 4. Bảng TIENDO_BAIHOC
        db.execSQL(
                "CREATE TABLE TIENDO_BAIHOC (" +
                        "maTienDo INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maNguoiDung INTEGER NOT NULL, " +
                        "maBaiHoc INTEGER NOT NULL, " +
                        "trangThai INTEGER NOT NULL DEFAULT 0 CHECK(trangThai IN (0, 1)), " +
                        "ngayHoanThanh TEXT, " +
                        "UNIQUE(maNguoiDung, maBaiHoc), " +
                        "FOREIGN KEY(maNguoiDung) REFERENCES NGUOIDUNG(maNguoiDung) ON DELETE CASCADE, " +
                        "FOREIGN KEY(maBaiHoc) REFERENCES BAIHOC(maBaiHoc) ON DELETE CASCADE)"
        );
        // 5. Bảng BAITRACNGHIEM
        db.execSQL(
                "CREATE TABLE BAITRACNGHIEM (" +
                        "maBaiKT INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "tenBaiKT TEXT NOT NULL, " +
                        "moTa TEXT, " +
                        "thoiGian INTEGER DEFAULT 15)"
        );

        // 6. Bảng CAUHOI
        db.execSQL(
                "CREATE TABLE CAUHOI (" +
                        "maCauHoi INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maBaiKT INTEGER NOT NULL, " +
                        "noiDung TEXT NOT NULL, " +
                        "FOREIGN KEY(maBaiKT) REFERENCES BAITRACNGHIEM(maBaiKT) ON DELETE CASCADE)"
        );

        // 7. Bảng DAPAN
        db.execSQL(
                "CREATE TABLE DAPAN (" +
                        "maDapAn INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maCauHoi INTEGER NOT NULL, " +
                        "noiDung TEXT NOT NULL, " +
                        "laDapAnDung INTEGER DEFAULT 0, " +
                        "FOREIGN KEY(maCauHoi) REFERENCES CAUHOI(maCauHoi) ON DELETE CASCADE)"
        );

        // 8. Bảng KETQUA
        db.execSQL(
                "CREATE TABLE KETQUA (" +
                        "maKetQua INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maNguoiDung INTEGER NOT NULL, " +
                        "maBaiKT INTEGER NOT NULL, " +
                        "diem REAL DEFAULT 0, " +
                        "ngayLam TEXT, " +
                        "FOREIGN KEY(maNguoiDung) REFERENCES NGUOIDUNG(maNguoiDung) ON DELETE CASCADE, " +
                        "FOREIGN KEY(maBaiKT) REFERENCES BAITRACNGHIEM(maBaiKT) ON DELETE CASCADE)"
        );

        // 9. Bảng NHACNHO
        db.execSQL(
                "CREATE TABLE NHACNHO (" +
                        "maNhacNho INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maNguoiDung INTEGER NOT NULL, " +
                        "tieuDe TEXT NOT NULL, " +
                        "noiDung TEXT, " +
                        "thoiGian TEXT NOT NULL, " +
                        "trangThai INTEGER DEFAULT 1, " +
                        "FOREIGN KEY(maNguoiDung) REFERENCES NGUOIDUNG(maNguoiDung) ON DELETE CASCADE)"
        );

        // 10. Bảng TAILIEU
        db.execSQL(
                "CREATE TABLE TAILIEU (" +
                        "maTaiLieu INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "tenTaiLieu TEXT NOT NULL, " +
                        "moTa TEXT, " +
                        "duongDan TEXT NOT NULL)"
        );
        // Tạo dữ liệu chủ đề mẫu
        db.execSQL(
                "INSERT INTO CHUDE(tenChuDe, moTa, thuTu) VALUES " +
                        "('Java cơ bản', 'Kiến thức nền tảng về Java', 1)," +
                        "('Android cơ bản', 'Phát triển ứng dụng Android', 2)," +
                        "('SQLite', 'Quản lý dữ liệu trên Android', 3)"
        );
    }
    // Được gọi khi phiên bản database thay đổi
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
    // Bật hỗ trợ khóa ngoại
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }
}
