package com.example.hauilearningapp.controller;
import android.content.Context;

import com.example.hauilearningapp.dao.TaiLieuDao;
import com.example.hauilearningapp.model.TaiLieu;

import java.util.List;
public class TaiLieuController {
    private TaiLieuDao taiLieuDao;

    public TaiLieuController(Context context) {
        taiLieuDao = new TaiLieuDao(context);
    }

    // Lấy danh sách tài liệu
    public List<TaiLieu> layDanhSachTaiLieu() {
        return taiLieuDao.getAllTaiLieu();
    }

    // Thêm tài liệu
    public long themTaiLieu(TaiLieu taiLieu) {
        if (taiLieu.getTenTaiLieu() == null ||
                taiLieu.getTenTaiLieu().trim().isEmpty()) {
            return -1;
        }

        if (taiLieu.getDuongDan() == null ||
                taiLieu.getDuongDan().trim().isEmpty()) {
            return -1;
        }

        return taiLieuDao.themTaiLieu(taiLieu);
    }

    // Cập nhật tài liệu
    public int capNhatTaiLieu(TaiLieu taiLieu) {
        return taiLieuDao.capNhatTaiLieu(taiLieu);
    }

    // Xóa tài liệu
    public int xoaTaiLieu(int maTaiLieu) {
        return taiLieuDao.xoaTaiLieu(maTaiLieu);
    }

    // Tìm kiếm tài liệu
    public List<TaiLieu> timKiemTaiLieu(String tuKhoa) {
        return taiLieuDao.timKiemTaiLieu(tuKhoa);
    }

    // Lấy tài liệu theo mã
    public TaiLieu layTaiLieuTheoMa(int maTaiLieu) {
        return taiLieuDao.getTaiLieuTheoMa(maTaiLieu);
    }
}
