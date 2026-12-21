package com.example.hauilearningapp.model;

// Model: mỗi đối tượng là một nhắc nhở, tương ứng một dòng trong bảng NHACNHO
public class Reminder {

    // Khóa chính; bằng -1 khi nhắc nhở chưa được lưu
    private int maNhacNho;
    private int maNguoiDung;   // người sở hữu nhắc nhở
    // Tiêu đề và nội dung hiển thị trên danh sách, thông báo
    private String tieuDe;
    private String noiDung;
    // Thời điểm nhắc, tính bằng mili giây (epoch)
    private long thoiGian;
    // Kiểu lặp: "Một lần" hoặc "Hằng ngày"
    private String kieuLap;
    // Trạng thái: 0 = chưa hoàn thành, 1 = đã hoàn thành
    private int trangThai;

    // Khởi tạo đầy đủ các trường
    public Reminder(int maNhacNho, int maNguoiDung, String tieuDe, String noiDung,
                    long thoiGian, String kieuLap, int trangThai) {

        this.maNhacNho = maNhacNho;
        this.maNguoiDung = maNguoiDung;
        this.tieuDe = tieuDe;
        this.noiDung = noiDung;
        this.thoiGian = thoiGian;
        this.kieuLap = kieuLap;
        this.trangThai = trangThai;
    }

    // Các hàm getter (đối tượng không có setter, muốn đổi thì tạo mới)
    public int getMaNhacNho() {
        return maNhacNho;
    }

    public int getMaNguoiDung() {
        return maNguoiDung;
    }

    public String getTieuDe() {
        return tieuDe;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public long getThoiGian() {
        return thoiGian;
    }

    public String getKieuLap() {
        return kieuLap;
    }
    public int getTrangThai() {
        return trangThai;
    }
}