package com.example.hauilearningapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.controller.TaiLieuController;
import com.example.hauilearningapp.database.DatabaseHelper;
import com.example.hauilearningapp.model.TaiLieu;

import java.util.ArrayList;
import java.util.List;

public class QuanLyTaiLieuActivity extends AppCompatActivity {

    // ==================== KHAI BÁO BIẾN ====================

    private EditText edtTimKiemTaiLieu;

    private Button btnThemTaiLieu, btnThemBaiHoc;

    private ListView lvDanhSachTaiLieu, lvDanhSachBaiHoc;

    private TextView tvThongBao, tvThongBaoBaiHoc, btnQuayLai;

    private TaiLieuController controller;
    private DatabaseHelper databaseHelper;

    private boolean laAdmin;

    private List<TaiLieu> danhSachTaiLieu = new ArrayList<>();
    private List<BaiHocItem> danhSachBaiHoc = new ArrayList<>();

    private ArrayAdapter<TaiLieu> adapter;
    private ArrayAdapter<BaiHocItem> baiHocAdapter;


    // ==================== KHỞI TẠO ACTIVITY ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_quan_ly_tai_lieu);

        // Ánh xạ giao diện
        getWidget();

        // Khởi tạo Controller và Database
        controller = new TaiLieuController(this);
        databaseHelper = new DatabaseHelper(this);

        // Kiểm tra quyền Admin
        laAdmin = "ADMIN".equals(
                getIntent().getStringExtra("vaiTro")
        );

        // Thiết lập Adapter
        setAdapter();

        // Phân quyền hiển thị
        if (!laAdmin) {
            btnThemTaiLieu.setVisibility(View.GONE);
        }

        btnThemBaiHoc.setVisibility(
                laAdmin ? View.VISIBLE : View.GONE
        );

        // Xử lý sự kiện
        setEvent();

        // Hiển thị dữ liệu ban đầu
        hienThiDanhSachTaiLieu("");
    }


    // ==================== ÁNH XẠ GIAO DIỆN ====================

    // Ánh xạ các thành phần giao diện từ XML
    private void getWidget() {
        edtTimKiemTaiLieu = findViewById(R.id.edtTimKiemTaiLieu);

        btnThemTaiLieu = findViewById(R.id.btnThemTaiLieu);
        btnThemBaiHoc = findViewById(R.id.btnThemBaiHocTaiLieu);
        btnQuayLai = findViewById(R.id.btnQuayLai);

        lvDanhSachTaiLieu = findViewById(R.id.lvDanhSachTaiLieu);
        lvDanhSachBaiHoc = findViewById(R.id.lvDanhSachBaiHocTaiLieu);

        tvThongBao = findViewById(R.id.tvThongBao);
        tvThongBaoBaiHoc = findViewById(R.id.tvThongBaoBaiHoc);
    }


    // ==================== XỬ LÝ SỰ KIỆN ====================

    // Thiết lập sự kiện cho các thành phần giao diện
    private void setEvent() {

        // Nút quay lại
        btnQuayLai.setOnClickListener(v -> finish());

        // Nút thêm tài liệu mới
        btnThemTaiLieu.setOnClickListener(v ->
                startActivity(
                        new Intent(this, ThemTaiLieuActivity.class)
                )
        );

        // Nút thêm bài học
        btnThemBaiHoc.setOnClickListener(v ->
                showLessonEditor(null)
        );

        // Tìm kiếm tài liệu theo tên
        edtTimKiemTaiLieu.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after
            ) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count
            ) {
                hienThiDanhSachTaiLieu(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Sự kiện click mở tài liệu
        lvDanhSachTaiLieu.setOnItemClickListener(
                (parent, view, position, id) -> {
                    if (position < danhSachTaiLieu.size()) {
                        moTaiLieu(danhSachTaiLieu.get(position));
                    }
                }
        );

        // Sự kiện nhấn giữ tài liệu
        lvDanhSachTaiLieu.setOnItemLongClickListener(
                (parent, view, position, id) -> {
                    if (laAdmin && position < danhSachTaiLieu.size()) {
                        hienThiMenuTaiLieu(danhSachTaiLieu.get(position));
                    }

                    return true;
                }
        );

        // Sự kiện click bài học
        lvDanhSachBaiHoc.setOnItemClickListener(
                (parent, view, position, id) -> {
                    if (position < danhSachBaiHoc.size()) {
                        showLessonMenu(danhSachBaiHoc.get(position));
                    }
                }
        );
    }


    // ==================== THIẾT LẬP ADAPTER ====================

    // Cấu hình danh sách tài liệu và danh sách bài học
    private void setAdapter() {

        // Cấu hình ListView tài liệu
        lvDanhSachTaiLieu.setDivider(null);
        lvDanhSachTaiLieu.setDividerHeight(dp(10));

        adapter = new ArrayAdapter<TaiLieu>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachTaiLieu
        ) {
            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent
            ) {
                TaiLieu item = getItem(position);

                LinearLayout row = new LinearLayout(
                        QuanLyTaiLieuActivity.this
                );

                row.setOrientation(LinearLayout.VERTICAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16), dp(14), dp(16), dp(14));
                row.setBackground(cardBackground());

                // Hàng tiêu đề và icon PDF
                LinearLayout topRow = new LinearLayout(
                        QuanLyTaiLieuActivity.this
                );

                topRow.setOrientation(LinearLayout.HORIZONTAL);
                topRow.setGravity(Gravity.CENTER_VERTICAL);

                TextView icon = new TextView(
                        QuanLyTaiLieuActivity.this
                );

                icon.setText("▤");
                icon.setTextSize(22);
                icon.setTextColor(0xFF2563EB);

                topRow.addView(
                        icon,
                        new LinearLayout.LayoutParams(dp(36), dp(36))
                );

                TextView title = new TextView(
                        QuanLyTaiLieuActivity.this
                );

                title.setText(item.getTenTaiLieu());
                title.setTextColor(0xFF1E293B);
                title.setTextSize(16);
                title.setTypeface(null, Typeface.BOLD);

                topRow.addView(
                        title,
                        new LinearLayout.LayoutParams(0, -2, 1)
                );

                TextView arrow = new TextView(
                        QuanLyTaiLieuActivity.this
                );

                arrow.setText("›");
                arrow.setTextColor(0xFF94A3B8);
                arrow.setTextSize(24);

                topRow.addView(arrow);
                row.addView(topRow);

                // Mô tả tài liệu
                TextView desc = new TextView(
                        QuanLyTaiLieuActivity.this
                );

                String description = item.getMoTa();

                desc.setText(
                        description == null || description.trim().isEmpty()
                                ? "Không có mô tả"
                                : description
                );

                desc.setMaxLines(2);
                desc.setEllipsize(TextUtils.TruncateAt.END);
                desc.setTextColor(0xFF64748B);
                desc.setTextSize(13);
                desc.setPadding(0, dp(6), 0, dp(4));

                row.addView(desc);

                // Đường dẫn tệp PDF
                TextView path = new TextView(
                        QuanLyTaiLieuActivity.this
                );

                String duongDan = item.getDuongDan();

                path.setText(
                        "📁 " + (duongDan != null
                                ? duongDan
                                : "Chưa có đường dẫn")
                );

                path.setMaxLines(1);
                path.setEllipsize(TextUtils.TruncateAt.MIDDLE);
                path.setTextColor(0xFF94A3B8);
                path.setTextSize(11);

                row.addView(path);

                return row;
            }
        };

        lvDanhSachTaiLieu.setAdapter(adapter);


        // Cấu hình ListView bài học
        baiHocAdapter = new ArrayAdapter<BaiHocItem>(
                this,
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                danhSachBaiHoc
        ) {
            @Override
            public View getView(
                    int position,
                    View convertView,
                    ViewGroup parent
            ) {
                View row = super.getView(position, convertView, parent);

                TextView title = row.findViewById(android.R.id.text1);
                TextView subtitle = row.findViewById(android.R.id.text2);

                BaiHocItem item = getItem(position);

                title.setText(item.title);
                title.setTextColor(0xFF1E293B);
                title.setTypeface(null, Typeface.BOLD);

                subtitle.setText(
                        item.topic +
                                (item.description.isEmpty()
                                        ? ""
                                        : " · " + item.description)
                );

                subtitle.setTextColor(0xFF64748B);

                return row;
            }
        };

        lvDanhSachBaiHoc.setAdapter(baiHocAdapter);
        lvDanhSachBaiHoc.setDivider(null);
        lvDanhSachBaiHoc.setDividerHeight(dp(8));
    }


    // ==================== VÒNG ĐỜI ACTIVITY ====================

    // Cập nhật danh sách khi quay lại màn hình
    @Override
    protected void onResume() {
        super.onResume();

        if (controller != null) {
            hienThiDanhSachTaiLieu(
                    edtTimKiemTaiLieu == null
                            ? ""
                            : edtTimKiemTaiLieu.getText().toString()
            );

            hienThiBaiHoc();
        }
    }


    // ==================== QUẢN LÝ DANH SÁCH TÀI LIỆU ====================

    // Hiển thị danh sách tài liệu từ Controller
    private void hienThiDanhSachTaiLieu(String tuKhoa) {
        danhSachTaiLieu.clear();

        List<TaiLieu> result =
                (tuKhoa == null || tuKhoa.trim().isEmpty())
                        ? controller.layDanhSachTaiLieu()
                        : controller.timKiemTaiLieu(tuKhoa.trim());

        if (result != null) {
            danhSachTaiLieu.addAll(result);
        }

        // Nếu không có tài liệu thì lấy danh sách bài học
        if (danhSachTaiLieu.isEmpty()) {
            try (Cursor c = databaseHelper.getReadableDatabase().rawQuery(
                    "SELECT maBaiHoc,tenBaiHoc,COALESCE(moTa,''),noiDung FROM BAIHOC ORDER BY maBaiHoc DESC",
                    null
            )) {
                while (c.moveToNext()) {
                    danhSachTaiLieu.add(
                            new TaiLieu(
                                    -c.getInt(0),
                                    c.getString(1),
                                    c.getString(2),
                                    "lesson:" + c.getInt(0)
                            )
                    );
                }
            }
        }

        adapter.notifyDataSetChanged();

        // Hiển thị thông báo khi không có tài liệu
        if (danhSachTaiLieu.isEmpty()) {
            tvThongBao.setVisibility(View.VISIBLE);
            tvThongBao.setText("Không tìm thấy tài liệu nào.");
        } else {
            tvThongBao.setVisibility(View.GONE);
        }
    }


    // ==================== QUẢN LÝ DANH SÁCH BÀI HỌC ====================

    // Hiển thị danh sách bài học
    private void hienThiBaiHoc() {
        danhSachBaiHoc.clear();

        String sql =
                "SELECT b.maBaiHoc,b.tenBaiHoc,COALESCE(b.moTa,''),COALESCE(c.tenChuDe,'') " +
                        "FROM BAIHOC b LEFT JOIN CHUDE c ON c.maChuDe=b.maChuDe " +
                        "ORDER BY c.thuTu,b.thuTu,b.maBaiHoc";

        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                sql,
                null
        )) {
            while (cursor.moveToNext()) {
                danhSachBaiHoc.add(
                        new BaiHocItem(
                                cursor.getLong(0),
                                cursor.getString(1),
                                cursor.getString(2),
                                cursor.getString(3)
                        )
                );
            }
        }

        baiHocAdapter.notifyDataSetChanged();

        tvThongBaoBaiHoc.setVisibility(
                danhSachBaiHoc.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    // Hiển thị menu thao tác bài học
    private void showLessonMenu(BaiHocItem item) {
        String[] options = laAdmin
                ? new String[]{
                "Xem bài học",
                "Sửa bài học",
                "Xóa bài học"
        }
                : new String[]{
                "Xem bài học"
        };

        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        xemBaiHoc(item);
                    } else if (which == 1) {
                        showLessonEditor(item);
                    } else {
                        xacNhanXoaBaiHoc(item);
                    }
                })
                .show();
    }

    // Xem nội dung bài học
    private void xemBaiHoc(BaiHocItem item) {
        try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT noiDung FROM BAIHOC WHERE maBaiHoc=?",
                new String[]{String.valueOf(item.id)}
        )) {
            if (cursor.moveToFirst()) {
                new AlertDialog.Builder(this)
                        .setTitle(item.title)
                        .setMessage(cursor.getString(0))
                        .setPositiveButton("Đóng", null)
                        .show();
            }
        }
    }

    // Thêm hoặc chỉnh sửa bài học
    private void showLessonEditor(BaiHocItem existing) {
        LinearLayout form = new LinearLayout(this);

        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        EditText title = new EditText(this);
        title.setHint("Tên bài học");

        EditText description = new EditText(this);
        description.setHint("Mô tả ngắn");

        EditText body = new EditText(this);
        body.setHint("Nội dung bài học");
        body.setMinLines(4);

        form.addView(title);
        form.addView(description);
        form.addView(body);

        // Hiển thị dữ liệu cũ khi chỉnh sửa
        if (existing != null) {
            title.setText(existing.title);
            description.setText(existing.description);

            try (Cursor cursor = databaseHelper.getReadableDatabase().rawQuery(
                    "SELECT noiDung FROM BAIHOC WHERE maBaiHoc=?",
                    new String[]{String.valueOf(existing.id)}
            )) {
                if (cursor.moveToFirst()) {
                    body.setText(cursor.getString(0));
                }
            }
        }

        // Hiển thị hộp thoại lưu bài học
        new AlertDialog.Builder(this)
                .setTitle(
                        existing == null
                                ? "Thêm bài học"
                                : "Sửa bài học"
                )
                .setView(form)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {

                    String name = title.getText().toString().trim();
                    String content = body.getText().toString().trim();

                    if (name.isEmpty() || content.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Tên và nội dung bài học không được để trống",
                                Toast.LENGTH_SHORT
                        ).show();

                        return;
                    }

                    ContentValues values = new ContentValues();

                    values.put("tenBaiHoc", name);
                    values.put(
                            "moTa",
                            description.getText().toString().trim()
                    );
                    values.put("noiDung", content);

                    if (existing == null) {
                        values.put("maChuDe", 1);
                        values.put("thuTu", 999);

                        values.put(
                                "ngayTao",
                                new java.text.SimpleDateFormat(
                                        "yyyy-MM-dd",
                                        java.util.Locale.getDefault()
                                ).format(new java.util.Date())
                        );

                        databaseHelper.getWritableDatabase().insert(
                                "BAIHOC",
                                null,
                                values
                        );

                    } else {
                        databaseHelper.getWritableDatabase().update(
                                "BAIHOC",
                                values,
                                "maBaiHoc=?",
                                new String[]{String.valueOf(existing.id)}
                        );
                    }

                    hienThiBaiHoc();

                    Toast.makeText(
                            this,
                            existing == null
                                    ? "Đã thêm bài học"
                                    : "Đã cập nhật bài học",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    // Xác nhận xóa bài học
    private void xacNhanXoaBaiHoc(BaiHocItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa bài học?")
                .setMessage(
                        "Xóa bài học \"" + item.title +
                                "\" và tiến độ liên quan?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {

                    int result = databaseHelper.getWritableDatabase().delete(
                            "BAIHOC",
                            "maBaiHoc=?",
                            new String[]{String.valueOf(item.id)}
                    );

                    if (result > 0) {
                        hienThiBaiHoc();

                        Toast.makeText(
                                this,
                                "Đã xóa bài học",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {
                        Toast.makeText(
                                this,
                                "Xóa bài học thất bại",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .show();
    }


    // ==================== QUẢN LÝ TÀI LIỆU ====================

    // Mở tài liệu PDF hoặc nội dung bài học
    private void moTaiLieu(TaiLieu taiLieu) {

        // Kiểm tra tài liệu có phải bài học hay không
        if (taiLieu.getDuongDan() != null &&
                taiLieu.getDuongDan().startsWith("lesson:")) {

            String id = taiLieu.getDuongDan().substring(7);

            try (Cursor c = databaseHelper.getReadableDatabase().rawQuery(
                    "SELECT noiDung FROM BAIHOC WHERE maBaiHoc=?",
                    new String[]{id}
            )) {
                if (c.moveToFirst()) {
                    new AlertDialog.Builder(this)
                            .setTitle(taiLieu.getTenTaiLieu())
                            .setMessage(c.getString(0))
                            .setPositiveButton("Đóng", null)
                            .show();
                }
            }

            return;
        }

        // Mở tệp PDF
        try {
            Uri uri = Uri.parse(taiLieu.getDuongDan());

            Intent intent = new Intent(Intent.ACTION_VIEW);

            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(
                    Intent.createChooser(intent, "Mở tài liệu bằng")
            );

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Không thể mở tài liệu. Vui lòng kiểm tra tệp PDF.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Hiển thị menu tùy chọn thao tác tài liệu cho Admin
    private void hienThiMenuTaiLieu(TaiLieu taiLieu) {
        String[] luaChon = {
                "Mở tài liệu",
                "Cập nhật tài liệu",
                "Xóa tài liệu"
        };

        new AlertDialog.Builder(this)
                .setTitle(taiLieu.getTenTaiLieu())
                .setItems(luaChon, (dialog, which) -> {

                    if (which == 0) {
                        moTaiLieu(taiLieu);

                    } else if (which == 1) {
                        capNhatTaiLieu(taiLieu);

                    } else {
                        xacNhanXoa(taiLieu);
                    }
                })
                .show();
    }

    // Chuyển sang màn hình cập nhật tài liệu
    private void capNhatTaiLieu(TaiLieu taiLieu) {
        Intent intent = new Intent(
                this,
                ThemTaiLieuActivity.class
        );

        intent.putExtra("maTaiLieu", taiLieu.getMaTaiLieu());
        intent.putExtra("tenTaiLieu", taiLieu.getTenTaiLieu());
        intent.putExtra("moTa", taiLieu.getMoTa());
        intent.putExtra("duongDan", taiLieu.getDuongDan());

        startActivity(intent);
    }

    // Xác nhận xóa tài liệu
    private void xacNhanXoa(TaiLieu taiLieu) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa tài liệu")
                .setMessage(
                        "Bạn có chắc chắn muốn xóa tài liệu \"" +
                                taiLieu.getTenTaiLieu() + "\" không?"
                )
                .setPositiveButton("Xóa", (dialog, which) -> {

                    int ketQua = controller.xoaTaiLieu(
                            taiLieu.getMaTaiLieu()
                    );

                    if (ketQua > 0) {
                        Toast.makeText(
                                this,
                                "Xóa tài liệu thành công",
                                Toast.LENGTH_SHORT
                        ).show();

                        hienThiDanhSachTaiLieu(
                                edtTimKiemTaiLieu.getText().toString()
                        );

                    } else {
                        Toast.makeText(
                                this,
                                "Xóa tài liệu thất bại",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }


    // ==================== LỚP DỮ LIỆU BÀI HỌC ====================

    // Lưu thông tin bài học hiển thị trên ListView
    private static class BaiHocItem {

        final long id;
        final String title, description, topic;

        BaiHocItem(
                long id,
                String title,
                String description,
                String topic
        ) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.topic = topic;
        }
    }


    // ==================== CÁC HÀM HỖ TRỢ ====================

    // Chuyển đổi dp sang pixel
    private int dp(int value) {
        return Math.round(
                value * getResources().getDisplayMetrics().density
        );
    }

    // Tạo giao diện nền cho thẻ tài liệu
    private GradientDrawable cardBackground() {
        GradientDrawable bg = new GradientDrawable();

        bg.setColor(0xFFFFFFFF);
        bg.setCornerRadius(dp(12));
        bg.setStroke(dp(1), 0xFFE2E8F0);

        return bg;
    }
}