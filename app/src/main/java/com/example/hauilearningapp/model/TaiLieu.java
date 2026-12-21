package com.example.hauilearningapp.model;

public class TaiLieu {
    private int maTaiLieu;
    private String tenTaiLieu;
    private String moTa;
    private String duongDan;

    // Constructor rỗng
    public TaiLieu() {
    }

    // Constructor đầy đủ
    public TaiLieu(int maTaiLieu, String tenTaiLieu,
                   String moTa, String duongDan) {
        this.maTaiLieu = maTaiLieu;
        this.tenTaiLieu = tenTaiLieu;
        this.moTa = moTa;
        this.duongDan = duongDan;
    }

    public int getMaTaiLieu() {
        return maTaiLieu;
    }

    public void setMaTaiLieu(int maTaiLieu) {
        this.maTaiLieu = maTaiLieu;
    }

    public String getTenTaiLieu() {
        return tenTaiLieu;
    }

    public void setTenTaiLieu(String tenTaiLieu) {
        this.tenTaiLieu = tenTaiLieu;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getDuongDan() {
        return duongDan;
    }

    public void setDuongDan(String duongDan) {
        this.duongDan = duongDan;
    }
}
