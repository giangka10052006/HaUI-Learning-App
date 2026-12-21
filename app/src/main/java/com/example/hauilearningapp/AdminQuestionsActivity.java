package com.example.hauilearningapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.database.DatabaseHelper;

import java.util.ArrayList;

public class AdminQuestionsActivity extends AppCompatActivity {

    // ==================== KHAI BÁO BIẾN ====================

    private DatabaseHelper db;

    private LinearLayout list;
    private Button btnAdd;

    private long quizId;
    private String quizName;


    // ==================== KHỞI TẠO ACTIVITY ====================

    // Khởi tạo dữ liệu và giao diện quản lý câu hỏi
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        // Khởi tạo cơ sở dữ liệu
        db = new DatabaseHelper(this);

        // Nhận thông tin bài kiểm tra từ màn hình trước
        quizId = getIntent().getLongExtra("maBaiKT", -1);
        quizName = getIntent().getStringExtra("tenBaiKT");

        // Ánh xạ giao diện
        getWidget();

        // Thiết lập sự kiện
        setEvent();

        // Hiển thị danh sách câu hỏi
        load();
    }


    // ==================== ÁNH XẠ GIAO DIỆN ====================

    // Khởi tạo và ánh xạ các thành phần giao diện
    private void getWidget() {
        // Layout chính
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFF1F5F9);

        // Thanh tiêu đề
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(12), dp(16), dp(12));
        header.setBackgroundResource(R.drawable.bg_header_gradient);

        // Nút quay lại
        TextView back = text("‹", 32, 0xFFFFFFFF, false);
        back.setPadding(0, 0, dp(14), 0);

        header.addView(back);

        // Tiêu đề màn hình
        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);

        titles.addView(
                text("Danh sách câu hỏi", 19, 0xFFFFFFFF, true)
        );

        titles.addView(
                text(quizName == null ? "" : quizName, 13, 0xFFDBEAFE, false)
        );

        header.addView(titles);
        root.addView(header);

        // Danh sách câu hỏi
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), dp(12), dp(16), dp(12));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);

        root.addView(
                scroll,
                new LinearLayout.LayoutParams(-1, 0, 1)
        );

        // Nút thêm câu hỏi
        btnAdd = new Button(this);
        btnAdd.setText("+ Thêm câu hỏi");
        btnAdd.setAllCaps(false);

        root.addView(btnAdd);

        setContentView(root);
    }


    // ==================== XỬ LÝ SỰ KIỆN ====================

    // Thiết lập sự kiện cho các nút trên màn hình
    private void setEvent() {
        // Quay lại màn hình trước
        // Nút được tạo trong getWidget()
        // Gắn sự kiện thông qua thành phần giao diện tương ứng

        // Thêm câu hỏi mới
        btnAdd.setOnClickListener(v ->
                editQuestion(-1, "", new String[]{"", "", "", ""}, 0)
        );
    }


    // ==================== HIỂN THỊ DANH SÁCH CÂU HỎI ====================

    // Tải danh sách câu hỏi và các phương án trả lời
    private void load() {
        list.removeAllViews();

        int count = 0;

        try (Cursor c = db.getReadableDatabase().rawQuery(
                "SELECT maCauHoi,noiDung FROM CAUHOI WHERE maBaiKT=? ORDER BY maCauHoi",
                new String[]{String.valueOf(quizId)}
        )) {

            while (c.moveToNext()) {
                count++;

                long id = c.getLong(0);
                String question = c.getString(1);

                ArrayList<String> answers = new ArrayList<>();
                int correct = -1;

                // Lấy danh sách phương án trả lời của câu hỏi
                try (Cursor a = db.getReadableDatabase().rawQuery(
                        "SELECT noiDung,laDapAnDung FROM DAPAN WHERE maCauHoi=? ORDER BY maDapAn",
                        new String[]{String.valueOf(id)}
                )) {

                    while (a.moveToNext()) {
                        answers.add(a.getString(0));

                        if (a.getInt(1) == 1) {
                            correct = answers.size() - 1;
                        }
                    }
                }

                // Tạo nội dung hiển thị câu hỏi và đáp án
                StringBuilder summary = new StringBuilder(question);

                for (int i = 0; i < answers.size(); i++) {
                    summary.append("\n")
                            .append(i == correct ? "✓ " : "• ")
                            .append((char) ('A' + i))
                            .append(". ")
                            .append(answers.get(i));
                }

                // Tạo khung hiển thị câu hỏi
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(16), dp(14), dp(16), dp(12));
                card.setBackgroundResource(R.drawable.bg_home_card);

                card.addView(
                        text(count + ". " + summary, 15, 0xFF1E293B, false)
                );

                // Khu vực chứa các nút thao tác
                LinearLayout actions = new LinearLayout(this);

                // Nút sửa câu hỏi
                Button edit = new Button(this);
                edit.setText("Sửa");
                edit.setAllCaps(false);

                String[] answerArray = answers.toArray(new String[0]);
                int correctIndex = correct;

                edit.setOnClickListener(v ->
                        editQuestion(id, question, answerArray, correctIndex)
                );

                actions.addView(
                        edit,
                        new LinearLayout.LayoutParams(0, -2, 1)
                );

                // Nút xóa câu hỏi
                Button delete = new Button(this);
                delete.setText("Xóa");
                delete.setAllCaps(false);

                delete.setOnClickListener(v -> confirmDelete(id));

                actions.addView(
                        delete,
                        new LinearLayout.LayoutParams(0, -2, 1)
                );

                card.addView(actions);

                // Thêm thẻ câu hỏi vào danh sách
                LinearLayout.LayoutParams p =
                        new LinearLayout.LayoutParams(-1, -2);

                p.bottomMargin = dp(12);

                list.addView(card, p);
            }
        }

        // Hiển thị thông báo khi chưa có câu hỏi
        if (count == 0) {
            list.addView(
                    text("Bài luyện tập chưa có câu hỏi.", 15, 0xFF64748B, false)
            );
        }
    }


    // ==================== THÊM VÀ SỬA CÂU HỎI ====================

    // Hiển thị biểu mẫu thêm mới hoặc chỉnh sửa câu hỏi
    private void editQuestion(
            long id,
            String oldQuestion,
            String[] oldAnswers,
            int oldCorrect
    ) {

        // Tạo biểu mẫu nhập liệu
        LinearLayout form = new LinearLayout(this);
        form.setPadding(dp(8), 0, dp(8), 0);
        form.setOrientation(LinearLayout.VERTICAL);

        // Ô nhập nội dung câu hỏi
        EditText question = new EditText(this);
        question.setHint("Nội dung câu hỏi");
        question.setMinLines(2);
        question.setText(oldQuestion);

        form.addView(question);

        // Các ô nhập phương án trả lời
        EditText[] options = new EditText[4];

        // Nhóm lựa chọn đáp án đúng
        RadioGroup correctGroup = new RadioGroup(this);
        correctGroup.setOrientation(RadioGroup.VERTICAL);

        for (int i = 0; i < 4; i++) {
            // Ô nhập phương án
            options[i] = new EditText(this);
            options[i].setHint("Phương án " + (char) ('A' + i));

            if (i < oldAnswers.length) {
                options[i].setText(oldAnswers[i]);
            }

            form.addView(options[i]);

            // Nút chọn đáp án đúng
            RadioButton radio = new RadioButton(this);
            radio.setId(View.generateViewId());

            radio.setText(
                    "Đáp án " + (char) ('A' + i) + " là đáp án đúng"
            );

            correctGroup.addView(radio);

            if (i == oldCorrect) {
                correctGroup.check(radio.getId());
            }
        }

        form.addView(correctGroup);

        // Hiển thị hộp thoại nhập câu hỏi
        new AlertDialog.Builder(this)
                .setTitle(id < 0 ? "Thêm câu hỏi" : "Sửa câu hỏi")
                .setView(form)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (d, w) -> {

                    // Lấy nội dung câu hỏi
                    String prompt = question.getText().toString().trim();

                    String[] values = new String[4];
                    boolean valid = !prompt.isEmpty();

                    // Kiểm tra các phương án trả lời
                    for (int i = 0; i < 4; i++) {
                        values[i] = options[i].getText().toString().trim();
                        valid &= !values[i].isEmpty();
                    }

                    // Xác định vị trí đáp án đúng
                    int selected = -1;

                    for (int i = 0; i < 4; i++) {
                        RadioButton rb = (RadioButton) correctGroup.getChildAt(i);

                        if (rb.getId() == correctGroup.getCheckedRadioButtonId()) {
                            selected = i;
                        }
                    }

                    // Kiểm tra dữ liệu trước khi lưu
                    if (!valid || selected < 0) {
                        Toast.makeText(
                                this,
                                "Nhập câu hỏi, đủ 4 phương án và chọn 1 đáp án đúng",
                                Toast.LENGTH_LONG
                        ).show();

                        return;
                    }

                    // Lưu câu hỏi và các phương án vào cơ sở dữ liệu
                    saveQuestion(id, prompt, values, selected);
                })
                .show();
    }


    // ==================== LƯU CÂU HỎI ====================

    // Thêm mới hoặc cập nhật câu hỏi và các phương án trả lời
    private void saveQuestion(
            long id,
            String prompt,
            String[] values,
            int selected
    ) {

        SQLiteDatabase writable = db.getWritableDatabase();

        writable.beginTransaction();

        try {
            long questionId = id;

            // Thêm câu hỏi mới
            if (id < 0) {
                ContentValues q = new ContentValues();

                q.put("maBaiKT", quizId);
                q.put("noiDung", prompt);

                questionId = writable.insertOrThrow("CAUHOI", null, q);

            } else {
                // Cập nhật câu hỏi cũ
                ContentValues q = new ContentValues();

                q.put("noiDung", prompt);

                writable.update(
                        "CAUHOI",
                        q,
                        "maCauHoi=?",
                        new String[]{String.valueOf(id)}
                );

                // Xóa các phương án cũ trước khi thêm phương án mới
                writable.delete(
                        "DAPAN",
                        "maCauHoi=?",
                        new String[]{String.valueOf(id)}
                );
            }

            // Thêm bốn phương án trả lời
            for (int i = 0; i < 4; i++) {
                ContentValues a = new ContentValues();

                a.put("maCauHoi", questionId);
                a.put("noiDung", values[i]);
                a.put("laDapAnDung", i == selected ? 1 : 0);

                writable.insertOrThrow("DAPAN", null, a);
            }

            writable.setTransactionSuccessful();

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Không thể lưu câu hỏi",
                    Toast.LENGTH_LONG
            ).show();

        } finally {
            writable.endTransaction();
        }

        // Cập nhật lại danh sách câu hỏi
        load();
    }


    // ==================== XÓA CÂU HỎI ====================

    // Hiển thị hộp thoại xác nhận trước khi xóa câu hỏi
    private void confirmDelete(long id) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa câu hỏi")
                .setMessage("Bạn có chắc muốn xóa câu hỏi này?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) -> {

                    db.getWritableDatabase().delete(
                            "CAUHOI",
                            "maCauHoi=?",
                            new String[]{String.valueOf(id)}
                    );

                    // Tải lại danh sách sau khi xóa
                    load();
                })
                .show();
    }

    // Tạo TextView với nội dung, kích thước, màu sắc và kiểu chữ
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


    // Chuyển đổi đơn vị dp sang pixel
    private int dp(int n) {
        return Math.round(n * getResources().getDisplayMetrics().density);
    }
}
