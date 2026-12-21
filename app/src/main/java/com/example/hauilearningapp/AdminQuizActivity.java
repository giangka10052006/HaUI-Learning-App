package com.example.hauilearningapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.util.ArrayList;

/**
 * Admin quiz flow: quiz list, add/edit quiz form, then question list.
 */
public class AdminQuizActivity extends AppCompatActivity {

    // ==================== KHAI BÁO BIẾN ====================

    private static final int BLUE = 0xFF1769C2;
    private static final int BACKGROUND = 0xFFF1F5F9;
    private static final int TEXT = 0xFF263445;
    private static final int MUTED = 0xFF788797;

    private DatabaseHelper db;

    private LinearLayout root, content, list;
    private EditText search;

    private String topicFilter = "Tất cả";

    private final ArrayList<Long> topicIds = new ArrayList<>();
    private final ArrayList<String> topicNames = new ArrayList<>();


    // ==================== KHỞI TẠO ACTIVITY ====================

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        db = new DatabaseHelper(this);

        renderList("");
    }


    // ==================== HIỂN THỊ GIAO DIỆN ====================

    // Khởi tạo giao diện chung của màn hình
    private void page(String title) {
        root = vertical();
        root.setBackgroundColor(BACKGROUND);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(12), 0, dp(12), 0);
        header.setBackgroundColor(BLUE);
        header.setMinimumHeight(dp(44));

        TextView back = text("‹", 28, 0xFFFFFFFF, false);
        back.setGravity(Gravity.CENTER);
        header.addView(back, params(dp(28), dp(44)));

        back.setOnClickListener(v -> finish());

        TextView heading = text(title, 16, 0xFFFFFFFF, true);

        LinearLayout.LayoutParams hp = params(-2, -2);
        hp.leftMargin = dp(7);

        header.addView(heading, hp);
        root.addView(header);

        content = vertical();
        root.addView(content, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    // Tạo ô tìm kiếm
    private EditText searchBox(String hint) {
        EditText e = new EditText(this);

        e.setSingleLine(true);
        e.setTextSize(14);
        e.setHint(hint);
        e.setPadding(dp(12), 0, dp(12), 0);
        e.setBackground(shape(0xFFFFFFFF, 9, 0xFFDCE4EC));

        LinearLayout.LayoutParams p = params(-1, dp(42));
        p.setMargins(dp(10), dp(10), dp(10), dp(6));

        content.addView(e, p);

        return e;
    }

    // Hiển thị danh sách bài luyện tập
    private void renderList(String query) {
        page("Quản lý luyện tập");

        search = searchBox("⌕  Tìm kiếm bài luyện tập...");
        search.setText(query);

        addTopicFilters();

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        section.setPadding(dp(10), dp(4), dp(10), dp(4));

        section.addView(
                text("Danh sách bài luyện tập", 14, TEXT, true),
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        section.addView(text(quizCount() + " bài", 12, MUTED, false));

        content.addView(section);

        ScrollView scroll = new ScrollView(this);

        list = vertical();
        list.setPadding(dp(9), dp(5), dp(9), dp(8));

        scroll.addView(list);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button add = bottomButton("＋  Thêm bài luyện tập", 0xFF6B50A5);
        root.addView(add);

        add.setOnClickListener(v ->
                renderEditor(-1, "", "", 15, -1, true)
        );

        search.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int st, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int st, int before, int count) {
                load(s.toString());
            }

            @Override
            public void afterTextChanged(Editable e) {
            }
        });

        load(query);
    }

    // Đếm tổng số bài luyện tập
    private int quizCount() {
        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM BAITRACNGHIEM",
                null
        )) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    // Hiển thị bộ lọc chủ đề
    private void addTopicFilters() {
        HorizontalScrollView hsv = new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);

        LinearLayout chips = new LinearLayout(this);
        chips.setPadding(dp(9), 0, dp(9), dp(4));

        ArrayList<String> names = new ArrayList<>();
        names.add("Tất cả");

        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT tenChuDe FROM CHUDE ORDER BY thuTu,tenChuDe",
                null
        )) {
            while (c.moveToNext()) {
                names.add(c.getString(0));
            }
        }

        for (String name : names) {
            TextView chip = text(
                    name,
                    11,
                    name.equals(topicFilter) ? 0xFFFFFFFF : 0xFF46586A,
                    true
            );

            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(9), 0, dp(9), 0);

            chip.setBackground(shape(
                    name.equals(topicFilter) ? BLUE : 0xFFE2E8F0,
                    20,
                    0
            ));

            LinearLayout.LayoutParams p = params(-2, dp(27));
            p.rightMargin = dp(5);

            chips.addView(chip, p);

            chip.setOnClickListener(v -> {
                topicFilter = name;
                renderList(search == null ? "" : search.getText().toString());
            });
        }

        hsv.addView(chips);
        content.addView(hsv);
    }


    // ==================== QUẢN LÝ DANH SÁCH BÀI LUYỆN TẬP ====================

    // Tải và hiển thị danh sách bài luyện tập
    private void load(String query) {
        list.removeAllViews();

        int count = 0;

        String sql = "SELECT b.maBaiKT,b.tenBaiKT,COALESCE(b.moTa,''),b.thoiGian,"
                + "COUNT(q.maCauHoi),COALESCE(b.maChuDe,-1),"
                + "COALESCE(ch.tenChuDe,'Chưa phân loại'),b.hienThi "
                + "FROM BAITRACNGHIEM b "
                + "LEFT JOIN CAUHOI q ON q.maBaiKT=b.maBaiKT "
                + "LEFT JOIN CHUDE ch ON ch.maChuDe=b.maChuDe "
                + "WHERE b.tenBaiKT LIKE ? AND (?='Tất cả' OR ch.tenChuDe=?) "
                + "GROUP BY b.maBaiKT ORDER BY b.maBaiKT DESC";

        try (Cursor c = db.getReadableDatabase().rawQuery(
                sql,
                new String[]{"%" + query + "%", topicFilter, topicFilter}
        )) {
            while (c.moveToNext()) {
                count++;

                long id = c.getLong(0);
                String name = c.getString(1);
                String desc = c.getString(2);
                String topic = c.getString(6);

                int minutes = c.getInt(3);
                int questions = c.getInt(4);

                long topicId = c.getLong(5);
                boolean visible = c.getInt(7) == 1;

                // Tạo thẻ bài luyện tập
                LinearLayout card = vertical();
                card.setPadding(dp(13), dp(11), dp(13), dp(9));
                card.setBackground(shape(0xFFFFFFFF, 9, 0xFFE2E8EF));

                LinearLayout.LayoutParams cp = params(-1, -2);
                cp.bottomMargin = dp(9);

                list.addView(card, cp);

                // Hiển thị trạng thái bài luyện tập
                LinearLayout top = new LinearLayout(this);
                top.setGravity(Gravity.CENTER_VERTICAL);

                top.addView(
                        text("Bài luyện tập " + count, 11, BLUE, true),
                        new LinearLayout.LayoutParams(0, -2, 1)
                );

                TextView status = text(
                        visible ? "Đang hiển thị" : "Đang ẩn",
                        10,
                        visible ? 0xFF15803D : 0xFFB45309,
                        true
                );

                status.setPadding(dp(7), dp(3), dp(7), dp(3));
                status.setBackground(shape(
                        visible ? 0xFFDCFCE7 : 0xFFFFEDD5,
                        12,
                        0
                ));

                top.addView(status);
                card.addView(top);

                // Hiển thị tên bài luyện tập
                TextView title = text(name, 16, TEXT, true);

                LinearLayout.LayoutParams tp = params(-1, -2);
                tp.topMargin = dp(5);

                card.addView(title, tp);

                // Hiển thị thông tin bài luyện tập
                TextView meta = text(
                        topic + "  ·  " + questions + " câu hỏi  ·  " + minutes + " phút",
                        12,
                        MUTED,
                        false
                );

                LinearLayout.LayoutParams mp = params(-1, -2);
                mp.topMargin = dp(5);

                card.addView(meta, mp);

                // Hiển thị mô tả nếu có
                if (!desc.trim().isEmpty()) {
                    TextView description = text(desc, 12, MUTED, false);
                    description.setMaxLines(2);

                    LinearLayout.LayoutParams dp = params(-1, -2);
                    dp.topMargin = dp(3);

                    card.addView(description, dp);
                }

                // Các nút thao tác với bài luyện tập
                LinearLayout actions = new LinearLayout(this);
                actions.setGravity(Gravity.CENTER_VERTICAL);

                Button questionsButton = smallButton("Câu hỏi (" + questions + ")");

                actions.addView(
                        questionsButton,
                        new LinearLayout.LayoutParams(0, dp(42), 1)
                );

                questionsButton.setOnClickListener(v -> {
                    Intent i = new Intent(this, AdminQuestionsActivity.class);
                    i.putExtra("maBaiKT", id);
                    i.putExtra("tenBaiKT", name);
                    startActivity(i);
                });

                Button edit = smallButton("Sửa");

                LinearLayout.LayoutParams ep = params(dp(67), dp(42));
                ep.leftMargin = dp(4);

                actions.addView(edit, ep);

                edit.setOnClickListener(v ->
                        renderEditor(id, name, desc, minutes, topicId, visible)
                );

                Button delete = smallButton("Xóa");

                LinearLayout.LayoutParams del = params(dp(67), dp(42));
                del.leftMargin = dp(4);

                actions.addView(delete, del);

                delete.setOnClickListener(v -> confirmDelete(id, name));

                card.addView(actions);
            }
        }

        // Hiển thị thông báo khi không có dữ liệu
        if (count == 0) {
            TextView empty = text(
                    "Chưa có bài luyện tập phù hợp.",
                    14,
                    MUTED,
                    false
            );

            empty.setGravity(Gravity.CENTER);
            list.addView(empty, params(-1, dp(90)));
        }
    }


    // ==================== THÊM VÀ CHỈNH SỬA BÀI LUYỆN TẬP ====================

    // Hiển thị giao diện thêm hoặc sửa bài luyện tập
    private void renderEditor(
            long id,
            String oldName,
            String oldDesc,
            int oldTime,
            long oldTopic,
            boolean oldVisible
    ) {
        page(id < 0 ? "Thêm bài luyện tập mới" : "Sửa bài luyện tập");

        ScrollView scroll = new ScrollView(this);

        LinearLayout form = vertical();
        form.setPadding(dp(12), dp(10), dp(12), dp(14));

        scroll.addView(form);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        // Nhập tên bài luyện tập
        form.addView(fieldLabel("Tên bài luyện tập"));

        EditText name = field("Nhập tên bài luyện tập", oldName, false);
        form.addView(name, fieldParams());

        // Chọn chủ đề
        form.addView(fieldLabel("Chủ đề"), topMargin(10));

        Spinner topic = new Spinner(this);

        topicIds.clear();
        topicNames.clear();

        topicIds.add(-1L);
        topicNames.add("Chưa phân loại");

        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT maChuDe,tenChuDe FROM CHUDE ORDER BY thuTu,tenChuDe",
                null
        )) {
            while (c.moveToNext()) {
                topicIds.add(c.getLong(0));
                topicNames.add(c.getString(1));
            }
        }

        topic.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                topicNames
        ));

        topic.setSelection(Math.max(0, topicIds.indexOf(oldTopic)));
        topic.setBackground(shape(0xFFFFFFFF, 8, 0xFFDCE4EC));

        form.addView(topic, fieldParams());

        // Nhập thời gian làm bài
        form.addView(fieldLabel("Thời gian làm bài (phút)"), topMargin(10));

        EditText time = field("Ví dụ: 15", String.valueOf(oldTime), false);
        time.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        form.addView(time, fieldParams());

        // Nhập mô tả
        form.addView(fieldLabel("Mô tả"), topMargin(10));

        EditText desc = field("Nhập mô tả bài luyện tập", oldDesc, false);
        desc.setMinLines(2);

        form.addView(desc, new LinearLayout.LayoutParams(-1, dp(70)));

        // Thiết lập trạng thái hiển thị
        CheckBox visible = new CheckBox(this);
        visible.setText("Hiển thị bài luyện tập với sinh viên");
        visible.setTextSize(14);
        visible.setTextColor(TEXT);
        visible.setChecked(oldVisible);

        LinearLayout.LayoutParams vp = params(-1, -2);
        vp.topMargin = dp(8);

        form.addView(visible, vp);

        // Xử lý lưu bài luyện tập
        Button save = bottomButton("Lưu bài luyện tập", BLUE);
        root.addView(save);

        save.setOnClickListener(v ->
                saveQuiz(id, name, time, desc, topic, visible)
        );
    }

    // Tạo nhãn cho các trường nhập liệu
    private TextView fieldLabel(String s) {
        return text(s, 14, TEXT, false);
    }

    // Tạo khoảng cách phía trên trường nhập liệu
    private LinearLayout.LayoutParams topMargin(int n) {
        LinearLayout.LayoutParams p = params(-1, dp(23));
        p.topMargin = dp(n);

        return p;
    }

    // Tạo ô nhập liệu
    private EditText field(String hint, String value, boolean multiline) {
        EditText e = new EditText(this);

        e.setTextSize(14);
        e.setHint(hint);
        e.setText(value);
        e.setPadding(dp(10), dp(5), dp(10), dp(5));
        e.setBackground(shape(0xFFFFFFFF, 8, 0xFFDCE4EC));

        if (multiline) {
            e.setGravity(Gravity.TOP | Gravity.START);
        }

        return e;
    }

    // Thiết lập kích thước trường nhập liệu
    private LinearLayout.LayoutParams fieldParams() {
        LinearLayout.LayoutParams p = params(-1, dp(46));
        p.bottomMargin = dp(5);

        return p;
    }

    // Lưu thông tin bài luyện tập
    private void saveQuiz(
            long id,
            EditText name,
            EditText time,
            EditText desc,
            Spinner topic,
            CheckBox visible
    ) {
        String n = name.getText().toString().trim();
        String duration = time.getText().toString().trim();

        int minutes;

        try {
            minutes = Integer.parseInt(duration);
        } catch (Exception e) {
            minutes = 0;
        }

        if (n.isEmpty() || minutes <= 0) {
            Toast.makeText(
                    this,
                    "Nhập tên bài và thời gian hợp lệ",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        ContentValues values = new ContentValues();

        values.put("tenBaiKT", n);
        values.put("moTa", desc.getText().toString().trim());
        values.put("thoiGian", minutes);

        long tid = topicIds.get(topic.getSelectedItemPosition());

        if (tid < 0) {
            values.putNull("maChuDe");
        } else {
            values.put("maChuDe", tid);
        }

        values.put("hienThi", visible.isChecked() ? 1 : 0);

        if (id < 0) {
            db.getWritableDatabase().insert("BAITRACNGHIEM", null, values);
        } else {
            db.getWritableDatabase().update(
                    "BAITRACNGHIEM",
                    values,
                    "maBaiKT=?",
                    new String[]{String.valueOf(id)}
            );
        }

        renderList("");
    }


    // ==================== XÓA BÀI LUYỆN TẬP ====================

    // Xác nhận và thực hiện xóa bài luyện tập
    private void confirmDelete(long id, String name) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa bài luyện tập")
                .setMessage("Xóa ‘" + name + "’ cùng các câu hỏi và kết quả liên quan?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) -> {
                    db.getWritableDatabase().delete(
                            "BAITRACNGHIEM",
                            "maBaiKT=?",
                            new String[]{String.valueOf(id)}
                    );

                    load(search.getText().toString());
                })
                .show();
    }


    // ==================== CÁC HÀM HỖ TRỢ ====================

    // Chuyển đổi đơn vị dp sang pixel
    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }

    // Tạo LinearLayout theo chiều dọc
    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);

        return l;
    }

    // Tạo TextView
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);

        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, android.graphics.Typeface.BOLD);
        }

        return t;
    }

    // Tạo nền có bo góc và viền
    private android.graphics.drawable.GradientDrawable shape(
            int color,
            int radius,
            int stroke
    ) {
        android.graphics.drawable.GradientDrawable d =
                new android.graphics.drawable.GradientDrawable();

        d.setColor(color);
        d.setCornerRadius(dp(radius));

        if (stroke != 0) {
            d.setStroke(dp(1), stroke);
        }

        return d;
    }

    // Tạo LinearLayout.LayoutParams
    private LinearLayout.LayoutParams params(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    // Tạo nút thao tác nhỏ
    private Button smallButton(String label) {
        Button b = new Button(this);

        b.setText(label);
        b.setTextSize(12);
        b.setAllCaps(false);
        b.setTextColor(BLUE);
        b.setBackground(shape(0xFFEAF2FC, 8, 0));

        return b;
    }

    // Tạo nút thao tác phía dưới màn hình
    private Button bottomButton(String label, int color) {
        Button b = new Button(this);

        b.setText(label);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackground(shape(color, 20, 0));

        LinearLayout.LayoutParams p = params(-1, dp(46));
        p.setMargins(dp(9), dp(4), dp(9), dp(7));

        b.setLayoutParams(p);

        return b;
    }
}