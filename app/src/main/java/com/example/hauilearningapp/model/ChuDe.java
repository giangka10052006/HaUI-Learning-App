
package com.example.hauilearningapp.model;

public class ChuDe {

    // Các thuộc tính của chủ đề
    private int maChuDe;
    private String tenChuDe;
    private String moTa;
    private int thuTu;

    public ChuDe(int maChuDe, String tenChuDe, String moTa, int thuTu) {
        this.maChuDe = maChuDe;
        this.tenChuDe = tenChuDe;
        this.moTa = moTa;
        this.thuTu = thuTu;
    }

    public int getMaChuDe() {
        return maChuDe;
    }

    public String getTenChuDe() {
        return tenChuDe;
    }

    public String getMoTa() {
        return moTa;
    }

    public int getThuTu() {
        return thuTu;
    }

    public void setTenChuDe(String tenChuDe) {
        this.tenChuDe = tenChuDe;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public void setThuTu(int thuTu) {
        this.thuTu = thuTu;
    }
}
