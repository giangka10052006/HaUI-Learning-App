package com.example.hauilearningapp.model;

public class BaiHoc {
    private int maBaiHoc;
    private int maChuDe;
    private String tenBaiHoc;
    private String moTa;
    private String noiDung;
    private int thuTu;
    private String ngayTao;

    public BaiHoc() {
    }

    public BaiHoc(int maBaiHoc, int maChuDe, String tenBaiHoc, String moTa, String noiDung, int thuTu, String ngayTao) {
        this.maBaiHoc = maBaiHoc;
        this.maChuDe = maChuDe;
        this.tenBaiHoc = tenBaiHoc;
        this.moTa = moTa;
        this.noiDung = noiDung;
        this.thuTu = thuTu;
        this.ngayTao = ngayTao;
    }

    public int getMaBaiHoc() {
        return maBaiHoc;
    }

    public void setMaBaiHoc(int maBaiHoc) {
        this.maBaiHoc = maBaiHoc;
    }

    public int getMaChuDe() {
        return maChuDe;
    }

    public void setMaChuDe(int maChuDe) {
        this.maChuDe = maChuDe;
    }

    public String getTenBaiHoc() {
        return tenBaiHoc;
    }

    public void setTenBaiHoc(String tenBaiHoc) {
        this.tenBaiHoc = tenBaiHoc;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getNoiDung() {
        return noiDung;
    }

    public void setNoiDung(String noiDung) {
        this.noiDung = noiDung;
    }

    public int getThuTu() {
        return thuTu;
    }

    public void setThuTu(int thuTu) {
        this.thuTu = thuTu;
    }

    public String getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(String ngayTao) {
        this.ngayTao = ngayTao;
    }
}
