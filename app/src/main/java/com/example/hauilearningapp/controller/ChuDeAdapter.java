
package com.example.hauilearningapp.controller;

import android.app.AlertDialog;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hauilearningapp.R;
import com.example.hauilearningapp.ThemChuDeActivity;
import com.example.hauilearningapp.dao.ChuDeDao;
import com.example.hauilearningapp.model.ChuDe;

import java.util.List;

public class ChuDeAdapter extends RecyclerView.Adapter<ChuDeAdapter.ChuDeViewHolder> {

    private List<ChuDe> danhSachChuDe;
    private OnChuDeChangeListener listener;

    public interface OnChuDeChangeListener {
        void onDataChanged();
    }

    public ChuDeAdapter(List<ChuDe> danhSachChuDe,
                        OnChuDeChangeListener listener) {
        this.danhSachChuDe = danhSachChuDe;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChuDeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chu_de, parent, false);

        return new ChuDeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChuDeViewHolder holder, int position) {
        ChuDe chuDe = danhSachChuDe.get(position);

        holder.tvThuTu.setText("Chủ đề " + chuDe.getThuTu());
        holder.tvTenChuDe.setText(chuDe.getTenChuDe());
        holder.tvMoTa.setText(chuDe.getMoTa());

        // Sửa chủ đề
        holder.btnSua.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), ThemChuDeActivity.class);
            intent.putExtra("maChuDe", chuDe.getMaChuDe());
            v.getContext().startActivity(intent);
        });

        // Xóa chủ đề
        holder.btnXoa.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa chủ đề \""
                            + chuDe.getTenChuDe() + "\" không?")
                    .setPositiveButton("Xóa", (dialog, which) -> {

                        ChuDeDao chuDeDao = new ChuDeDao(v.getContext());

                        if (chuDeDao.coBaiHoc(chuDe.getMaChuDe())) {
                            Toast.makeText(
                                    v.getContext(),
                                    "Không thể xóa! Chủ đề đang có bài học.",
                                    Toast.LENGTH_LONG
                            ).show();
                            return;
                        }

                        int ketQua = chuDeDao.xoaChuDe(chuDe.getMaChuDe());

                        if (ketQua > 0) {
                            Toast.makeText(
                                    v.getContext(),
                                    "Xóa chủ đề thành công!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            if (listener != null) {
                                listener.onDataChanged();
                            }
                        } else {
                            Toast.makeText(
                                    v.getContext(),
                                    "Xóa chủ đề thất bại!",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    })
                    .setNegativeButton("Hủy", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return danhSachChuDe.size();
    }

    public static class ChuDeViewHolder extends RecyclerView.ViewHolder {

        TextView tvThuTu, tvTenChuDe, tvMoTa;
        Button btnSua, btnXoa;

        public ChuDeViewHolder(@NonNull View itemView) {
            super(itemView);

            tvThuTu = itemView.findViewById(R.id.tvThuTu);
            tvTenChuDe = itemView.findViewById(R.id.tvTenChuDe);
            tvMoTa = itemView.findViewById(R.id.tvMoTa);
            btnSua = itemView.findViewById(R.id.btnSuaChuDe);
            btnXoa = itemView.findViewById(R.id.btnXoaChuDe);
        }
    }
}
