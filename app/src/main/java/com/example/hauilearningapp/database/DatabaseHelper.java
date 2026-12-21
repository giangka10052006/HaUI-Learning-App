package com.example.hauilearningapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    // Thông tin database
    private static final String DATABASE_NAME = "HaUILearning.db";
    private static final int DATABASE_VERSION = 5;
    // Constructor
    public DatabaseHelper(Context context) {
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
                        "thoiGian INTEGER DEFAULT 15, " +
                        "maChuDe INTEGER REFERENCES CHUDE(maChuDe) ON DELETE SET NULL, " +
                        "hienThi INTEGER NOT NULL DEFAULT 1 CHECK(hienThi IN (0,1)))"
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

        // 9. Bảng CHITIET_KETQUA
        db.execSQL(
                "CREATE TABLE CHITIET_KETQUA (" +
                        "maChiTiet INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maKetQua INTEGER NOT NULL, " +
                        "maCauHoi INTEGER NOT NULL, " +
                        "maDapAnChon INTEGER, " +
                        "laTraLoiDung INTEGER NOT NULL DEFAULT 0, " +
                        "UNIQUE(maKetQua, maCauHoi), " +
                        "FOREIGN KEY(maKetQua) REFERENCES KETQUA(maKetQua) ON DELETE CASCADE, " +
                        "FOREIGN KEY(maCauHoi) REFERENCES CAUHOI(maCauHoi) ON DELETE CASCADE, " +
                        "FOREIGN KEY(maDapAnChon) REFERENCES DAPAN(maDapAn) ON DELETE SET NULL)"
        );

        // 10. Bảng NHACNHO
        db.execSQL(
                "CREATE TABLE NHACNHO (" +
                        "maNhacNho INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "maNguoiDung INTEGER NOT NULL, " +
                        "tieuDe TEXT NOT NULL, " +
                        "noiDung TEXT, " +
                        "ngayNhac TEXT NOT NULL, " +
                        "gioNhac TEXT NOT NULL, " +
                        "trangThai INTEGER NOT NULL DEFAULT 0, " +
                        "ngayTao TEXT, " +
                        "kieuLap TEXT NOT NULL DEFAULT 'Một lần', " +
                        "FOREIGN KEY(maNguoiDung) REFERENCES NGUOIDUNG(maNguoiDung) ON DELETE CASCADE)"
        );

        // 11. Bảng TAILIEU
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
        taoDuLieuMauNeuTrong(db);
    }
    // Nâng cấp database khi phiên bản thay đổi
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        if (oldVersion < 2) {

            // Bổ sung cột maChuDe vào bảng BAITRACNGHIEM
            if (!kiemTraCot(db, "BAITRACNGHIEM", "maChuDe")) {
                db.execSQL(
                        "ALTER TABLE BAITRACNGHIEM ADD COLUMN " +
                                "maChuDe INTEGER REFERENCES CHUDE(maChuDe) ON DELETE SET NULL"
                );
            }

            // Bổ sung cột hienThi vào bảng BAITRACNGHIEM
            if (!kiemTraCot(db, "BAITRACNGHIEM", "hienThi")) {
                db.execSQL(
                        "ALTER TABLE BAITRACNGHIEM ADD COLUMN " +
                                "hienThi INTEGER NOT NULL DEFAULT 1 CHECK(hienThi IN (0,1))"
                );
            }

            // Bổ sung cột kieuLap vào bảng NHACNHO
            if (!kiemTraCot(db, "NHACNHO", "kieuLap")) {
                db.execSQL(
                        "ALTER TABLE NHACNHO ADD COLUMN " +
                                "kieuLap TEXT NOT NULL DEFAULT 'Một lần'"
                );
            }

            // Tạo bảng CHITIET_KETQUA nếu chưa tồn tại
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS CHITIET_KETQUA (" +
                            "maChiTiet INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            "maKetQua INTEGER NOT NULL, " +
                            "maCauHoi INTEGER NOT NULL, " +
                            "maDapAnChon INTEGER, " +
                            "laTraLoiDung INTEGER NOT NULL DEFAULT 0, " +
                            "UNIQUE(maKetQua, maCauHoi), " +
                            "FOREIGN KEY(maKetQua) REFERENCES KETQUA(maKetQua) ON DELETE CASCADE, " +
                            "FOREIGN KEY(maCauHoi) REFERENCES CAUHOI(maCauHoi) ON DELETE CASCADE, " +
                            "FOREIGN KEY(maDapAnChon) REFERENCES DAPAN(maDapAn) ON DELETE SET NULL)"
            );

            // Bổ sung dữ liệu mẫu
            taoDuLieuMauNeuTrong(db);
        }

        // Nâng cấp bảng NHACNHO lên phiên bản 3
        if (oldVersion < 3) {

            // Bổ sung ngày nhắc nếu chưa tồn tại
            if (!kiemTraCot(db, "NHACNHO", "ngayNhac")) {
                db.execSQL(
                        "ALTER TABLE NHACNHO ADD COLUMN ngayNhac TEXT"
                );
            }

            // Bổ sung giờ nhắc nếu chưa tồn tại
            if (!kiemTraCot(db, "NHACNHO", "gioNhac")) {
                db.execSQL(
                        "ALTER TABLE NHACNHO ADD COLUMN gioNhac TEXT"
                );
            }

        }
        // Nâng cấp bảng NHACNHO lên phiên bản 4
        if (oldVersion < 4) {

            if (!kiemTraCot(db, "NHACNHO", "ngayTao")) {
                db.execSQL(
                        "ALTER TABLE NHACNHO ADD COLUMN ngayTao TEXT"
                );
            }
        }
        // Nâng cấp bảng NHACNHO lên phiên bản 5
        if (oldVersion < 5) {

            // Cột thoiGian cũ là NOT NULL nên cần bảo đảm
            // các bản ghi cũ có giá trị hợp lệ.
            if (kiemTraCot(db, "NHACNHO", "thoiGian")) {

                db.execSQL(
                        "UPDATE NHACNHO " +
                                "SET thoiGian = COALESCE(" +
                                "ngayNhac || ' ' || gioNhac, " +
                                "thoiGian, " +
                                "'2000-01-01 00:00') " +
                                "WHERE thoiGian IS NULL OR thoiGian = ''"
                );
            }
        }
    }

    // Kiểm tra cột đã tồn tại trong bảng hay chưa
    private boolean kiemTraCot(SQLiteDatabase db, String tenBang, String tenCot) {

        Cursor cursor = db.rawQuery(
                "PRAGMA table_info(" + tenBang + ")",
                null
        );

        try {
            while (cursor.moveToNext()) {
                String ten = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                );

                if (tenCot.equals(ten)) {
                    return true;
                }
            }
        } finally {
            cursor.close();
        }

        return false;
    }

    // Bật hỗ trợ khóa ngoại
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Được gọi khi mở database
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        taoDuLieuMauNeuTrong(db);
    }

    // Tạo dữ liệu mẫu nếu chưa có
    private void taoDuLieuMauNeuTrong(SQLiteDatabase db) {

        try {
            Cursor cursorLesson = db.rawQuery(
                    "SELECT COUNT(*) FROM BAIHOC",
                    null
            );

            try {
                if (cursorLesson.moveToFirst() && cursorLesson.getInt(0) == 0) {

                    db.execSQL(
                            "INSERT INTO BAIHOC(maChuDe, tenBaiHoc, moTa, noiDung, thuTu, ngayTao) VALUES " +
                                    "(1, 'Tổng quan về Java', 'Giới thiệu ngôn ngữ Java', 'Java là ngôn ngữ lập trình hướng đối tượng...', 1, '2026-01-01'), " +
                                    "(1, 'Biến và kiểu dữ liệu', 'Các kiểu dữ liệu trong Java', 'Java có 8 kiểu dữ liệu nguyên thủy...', 2, '2026-01-01'), " +
                                    "(2, 'Tổng quan về Android', 'Cấu trúc dự án Android', 'Android sử dụng Kotlin/Java và XML...', 1, '2026-01-01'), " +
                                    "(3, 'SQLite Database', 'Lưu trữ dữ liệu cục bộ', 'SQLite là CSDL quan hệ nhẹ...', 1, '2026-01-01')"
                    );
                }
            } finally {
                cursorLesson.close();
            }

            seedLessonQuizSets(db);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Tạo bộ đề, câu hỏi và đáp án trắc nghiệm mẫu
    private void seedLessonQuizSets(SQLiteDatabase db) {

        String[][] sets = {
                {
                        "Trắc nghiệm Java cơ bản",
                        "Ôn tập tổng quan Java, biến và kiểu dữ liệu",
                        "Tổng quan về Java",
                        "Biến và kiểu dữ liệu"
                },
                {
                        "Trắc nghiệm Android cơ bản",
                        "Ôn tập nền tảng Android và vòng đời Activity",
                        "Tổng quan về Android"
                },
                {
                        "Trắc nghiệm SQLite",
                        "Ôn tập cơ sở dữ liệu SQLite trên Android",
                        "SQLite Database"
                }
        };

        String[][][] questions = {
                {
                        {"Java thuộc loại ngôn ngữ lập trình nào?", "Hướng đối tượng", "Thủ tục thuần túy", "Ngôn ngữ đánh dấu", "Ngôn ngữ truy vấn", "0"},
                        {"Từ khóa nào khai báo hằng số trong Java?", "const", "final", "static", "fixed", "1"},
                        {"Kiểu dữ liệu nào lưu giá trị đúng hoặc sai?", "int", "String", "boolean", "double", "2"},
                        {"Giá trị mặc định của biến boolean cục bộ là gì?", "false", "true", "0", "Không có giá trị mặc định; phải khởi tạo trước khi dùng", "3"},
                        {"Khai báo nào là biến số nguyên 32-bit trong Java?", "long count", "int count", "short count", "byte count", "1"},
                        {"Phương thức main chuẩn để chạy ứng dụng Java có khai báo nào?", "public static void main(String[] args)", "public void main()", "static int main(String args)", "private void start(String[] args)", "0"}
                },
                {
                        {"Phương thức nào thường được gọi đầu tiên khi Activity được tạo?", "onResume()", "onCreate()", "onStop()", "onDestroy()", "1"},
                        {"Tệp AndroidManifest.xml thường khai báo thông tin nào?", "Chỉ màu giao diện", "Chỉ nội dung cơ sở dữ liệu", "Các thành phần ứng dụng và quyền", "Các câu trả lời trắc nghiệm", "2"},
                        {"Intent thường được dùng để làm gì?", "Chuyển thông điệp hoặc mở thành phần ứng dụng", "Tạo bảng SQLite", "Định dạng ảnh", "Đặt mật khẩu Wi-Fi", "0"},
                        {"Giao diện XML trong Android thường được nạp vào Activity bằng phương thức nào?", "setContentView()", "findViewById()", "onPause()", "notifyDataSetChanged()", "0"},
                        {"Khi Activity không còn hiển thị và sắp bị hủy, callback phù hợp là gì?", "onCreate()", "onDestroy()", "onStart()", "onRestart()", "1"},
                        {"View trong Android thường xử lý thao tác nhấn bằng cách nào?", "Đăng ký OnClickListener", "Gọi SQLiteDatabase", "Dùng AndroidManifest", "Thêm FOREIGN KEY", "0"}
                },
                {
                        {"SQLite là loại hệ quản trị cơ sở dữ liệu nào?", "Cơ sở dữ liệu quan hệ nhúng, không cần máy chủ riêng", "Cơ sở dữ liệu chỉ lưu ảnh", "Dịch vụ đám mây bắt buộc", "Hệ thống tệp XML", "0"},
                        {"Lớp nào hỗ trợ tạo và nâng cấp cơ sở dữ liệu SQLite trong Android?", "Cursor", "SQLiteOpenHelper", "ContentValues", "Intent", "1"},
                        {"Lệnh SQL nào dùng để truy vấn dữ liệu?", "INSERT", "UPDATE", "SELECT", "DELETE", "2"},
                        {"ContentValues thường được dùng để làm gì?", "Lưu cặp tên cột và giá trị khi thêm/cập nhật", "Hiển thị danh sách View", "Mở Activity", "Tạo thông báo", "0"},
                        {"Cursor dùng để làm gì?", "Duyệt kết quả truy vấn", "Tạo Activity", "Mã hóa mật khẩu", "Chọn tệp PDF", "0"},
                        {"Khóa ngoại giúp đảm bảo điều gì?", "Màu sắc đồng nhất", "Tính liên kết và toàn vẹn giữa các bảng", "Truy vấn luôn nhanh hơn", "Tự động mã hóa dữ liệu", "1"}
                }
        };

        for (int setIndex = 0; setIndex < sets.length; setIndex++) {

            String quizTitle = sets[setIndex][0];

            Cursor existing = db.rawQuery(
                    "SELECT maBaiKT FROM BAITRACNGHIEM WHERE tenBaiKT=?",
                    new String[]{quizTitle}
            );

            long quizId;

            try {
                if (existing.moveToFirst()) {
                    quizId = existing.getLong(0);
                } else {
                    ContentValues quiz = new ContentValues();
                    quiz.put("tenBaiKT", quizTitle);
                    quiz.put("moTa", sets[setIndex][1]);
                    quiz.put("thoiGian", 10);

                    quizId = db.insert("BAITRACNGHIEM", null, quiz);
                }
            } finally {
                existing.close();
            }

            if (quizId < 0) {
                continue;
            }

            for (int qIndex = 0; qIndex < questions[setIndex].length; qIndex++) {

                String[] data = questions[setIndex][qIndex];

                Cursor questionCursor = db.rawQuery(
                        "SELECT maCauHoi FROM CAUHOI WHERE maBaiKT=? AND noiDung=?",
                        new String[]{String.valueOf(quizId), data[0]}
                );

                long questionId;

                try {
                    if (questionCursor.moveToFirst()) {
                        questionId = questionCursor.getLong(0);
                    } else {
                        ContentValues question = new ContentValues();
                        question.put("maBaiKT", quizId);
                        question.put("noiDung", data[0]);

                        questionId = db.insert("CAUHOI", null, question);
                    }
                } finally {
                    questionCursor.close();
                }

                if (questionId < 0) {
                    continue;
                }

                Cursor answerCursor = db.rawQuery(
                        "SELECT COUNT(*) FROM DAPAN WHERE maCauHoi=?",
                        new String[]{String.valueOf(questionId)}
                );

                boolean noAnswers;

                try {
                    noAnswers = answerCursor.moveToFirst()
                            && answerCursor.getInt(0) == 0;
                } finally {
                    answerCursor.close();
                }

                if (noAnswers) {

                    for (int answerIndex = 1; answerIndex <= 4; answerIndex++) {

                        ContentValues answer = new ContentValues();
                        answer.put("maCauHoi", questionId);
                        answer.put("noiDung", data[answerIndex]);

                        answer.put(
                                "laDapAnDung",
                                Integer.parseInt(data[5]) == answerIndex - 1 ? 1 : 0
                        );

                        db.insert("DAPAN", null, answer);
                    }
                }
            }
        }
    }
}
