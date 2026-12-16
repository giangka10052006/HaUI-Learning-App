package com.example.hauilearningapp.controller;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hauilearningapp.R;
import com.example.hauilearningapp.ThemBaiHocActivity;
import com.example.hauilearningapp.dao.BaiHocDao;
import com.example.hauilearningapp.model.BaiHoc;

import java.util.List;

public class BaiHocAdapter extends RecyclerView.Adapter<BaiHocAdapter.BaiHocViewHolder> {
    // Danh sach bai hoc
    private List<BaiHoc> danhSachBaiHoc;
    // Interface thong bao khi xoa bai hoc thanh cong
    public interface OnBaiHocDeleteListener {
        void onDeleteSuccess();
    }

    private OnBaiHocDeleteListener deleteListener;

    // Constructor
    public BaiHocAdapter(
            List<BaiHoc> danhSachBaiHoc,
            OnBaiHocDeleteListener deleteListener) {

        this.danhSachBaiHoc = danhSachBaiHoc;
        this.deleteListener = deleteListener;
    }

    // Tao giao dien cho mot item
    @NonNull
    @Override
    public BaiHocViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bai_hoc, parent, false);

        return new BaiHocViewHolder(view);
    }

    // Gan du lieu vao giao dien item
    @Override
    public void onBindViewHolder(@NonNull BaiHocViewHolder holder, int position) {

        BaiHoc baiHoc = danhSachBaiHoc.get(position);

        holder.tvTenBaiHoc.setText(baiHoc.getTenBaiHoc());
        holder.tvMoTaBaiHoc.setText(baiHoc.getMoTa());

        holder.tvThuTuChuDe.setText(
                "Bài số " + baiHoc.getThuTu()
        );

        holder.tvNgayTao.setText(baiHoc.getNgayTao());

        // Xu ly nut Sua bai hoc
        holder.btnSuaBaiHoc.setOnClickListener(v -> {

            Intent intent = new Intent(
                    v.getContext(),
                    ThemBaiHocActivity.class
            );

            // Truyen ma bai hoc sang man hinh sua
            intent.putExtra("maBaiHoc", baiHoc.getMaBaiHoc());

            v.getContext().startActivity(intent);
        });

        // Xu ly nut Xoa bai hoc
        holder.btnXoaBaiHoc.setOnClickListener(v -> {

            // Tao hop thoai xac nhan
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa bài học \""
                            + baiHoc.getTenBaiHoc() + "\" không?")

                    // Neu dong y xoa
                    .setPositiveButton("Xóa", (dialog, which) -> {

                        BaiHocDao baiHocDao = new BaiHocDao(v.getContext());

                        int ketQua = baiHocDao.xoaBaiHoc(
                                baiHoc.getMaBaiHoc()
                        );

                        if (ketQua > 0) {

                            android.widget.Toast.makeText(
                                    v.getContext(),
                                    "Xóa bài học thành công!",
                                    android.widget.Toast.LENGTH_SHORT
                            ).show();

                            // Thong bao Activity cap nhat danh sach
                            if (deleteListener != null) {
                                deleteListener.onDeleteSuccess();
                            }

                        } else {
                            android.widget.Toast.makeText(
                                    v.getContext(),
                                    "Xóa bài học thất bại!",
                                    android.widget.Toast.LENGTH_SHORT
                            ).show();
                        }
                    })

                    // Neu khong muon xoa
                    .setNegativeButton("Hủy", (dialog, which) -> {
                        dialog.dismiss();
                    })

                    .show();
        });

    }


    // Tra ve so luong bai hoc
    @Override
    public int getItemCount() {
        return danhSachBaiHoc.size();
    }

    // ViewHolder: Quan ly cac View trong mot item
    public static class BaiHocViewHolder extends RecyclerView.ViewHolder {

        TextView tvThuTuChuDe;
        TextView tvNgayTao;
        TextView tvTenBaiHoc;
        TextView tvMoTaBaiHoc;

        Button btnSuaBaiHoc;
        Button btnXoaBaiHoc;

        public BaiHocViewHolder(@NonNull View itemView) {
            super(itemView);

            tvThuTuChuDe = itemView.findViewById(R.id.tvThuTuChuDe);
            tvNgayTao = itemView.findViewById(R.id.tvNgayTao);
            tvTenBaiHoc = itemView.findViewById(R.id.tvTenBaiHoc);
            tvMoTaBaiHoc = itemView.findViewById(R.id.tvMoTaBaiHoc);

            btnSuaBaiHoc = itemView.findViewById(R.id.btnSuaBaiHoc);
            btnXoaBaiHoc = itemView.findViewById(R.id.btnXoaBaiHoc);
        }
    }
}
