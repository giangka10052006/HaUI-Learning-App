
package com.example.hauilearningapp.controller;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hauilearningapp.R;
import com.example.hauilearningapp.model.BaiHoc;

import java.util.List;
import java.util.Set;

public class BaiHocSinhVienAdapter
        extends RecyclerView.Adapter<BaiHocSinhVienAdapter.BaiHocViewHolder> {

    private List<BaiHoc> danhSachBaiHoc;
    private Set<Integer> danhSachDaHoanThanh;
    private OnBaiHocClickListener listener;

    // Interface xử lý khi chọn bài học
    public interface OnBaiHocClickListener {
        void onClick(BaiHoc baiHoc);
    }

    public BaiHocSinhVienAdapter(
            List<BaiHoc> danhSachBaiHoc,
            Set<Integer> danhSachDaHoanThanh,
            OnBaiHocClickListener listener) {

        this.danhSachBaiHoc = danhSachBaiHoc;
        this.danhSachDaHoanThanh = danhSachDaHoanThanh;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BaiHocViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_bai_hoc_sinh_vien, parent, false);

        return new BaiHocViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull BaiHocViewHolder holder, int position) {

        BaiHoc baiHoc = danhSachBaiHoc.get(position);

        holder.tvTenBaiHoc.setText(baiHoc.getTenBaiHoc());

        // Hiển thị dấu tích nếu bài học đã hoàn thành
        if (danhSachDaHoanThanh.contains(baiHoc.getMaBaiHoc())) {
            holder.tvTrangThai.setText("✓");
        } else {
            holder.tvTrangThai.setText("");
        }

        // Xử lý khi nhấn vào bài học
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onClick(baiHoc);
            }
        });
    }

    @Override
    public int getItemCount() {
        return danhSachBaiHoc.size();
    }

    // Ánh xạ các thành phần của một item
    public static class BaiHocViewHolder extends RecyclerView.ViewHolder {

        TextView tvTenBaiHoc;
        TextView tvTrangThai;

        public BaiHocViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTenBaiHoc = itemView.findViewById(R.id.tvTenBaiHoc);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
        }
    }
}
