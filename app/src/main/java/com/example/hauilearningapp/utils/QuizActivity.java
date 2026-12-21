package com.example.hauilearningapp.utils;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hauilearningapp.R;
import com.example.hauilearningapp.database.DatabaseHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class QuizActivity extends AppCompatActivity {
    private static final String ALL_TOPICS = "Tất cả chủ đề";

    private DatabaseHelper helper;
    private int userId;
    private Stage stage = Stage.LIST;
    private long quizId;
    private String quizName;
    private Question[] currentQuestions = new Question[0];
    private long[] selected = new long[0];
    private int questionIndex;
    private int correctCount;
    private double score;
    private long startedAt;
    private long elapsedAtSubmit;
    private long selectedQuizId = -1;
    private String selectedQuizName;
    private String selectedTopic = ALL_TOPICS;

    private enum Stage { LIST, QUESTIONS, CONFIRM, RESULT }

    private static class Question {
        final long id;
        final String content;
        final long[] answerIds;
        final String[] answers;
        final int correctIndex;

        Question(long id, String content, long[] answerIds, String[] answers, int correctIndex) {
            this.id = id;
            this.content = content;
            this.answerIds = answerIds;
            this.answers = answers;
            this.correctIndex = correctIndex;
        }
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        userId = getIntent().getIntExtra("maNguoiDung", -1);
        helper = new DatabaseHelper(this);
        render();
    }

    /** Nạp layout XML tương ứng với giai đoạn hiện tại của bài làm. */
    private void render() {
        switch (stage) {
            case LIST:      showList();     break;
            case QUESTIONS: showQuestion(); break;
            case CONFIRM:   showConfirm();  break;
            default:        showResult();   break;
        }
    }

    // ===================== Màn hình danh sách bài luyện tập =====================
    private void showList() {
        setContentView(R.layout.activity_quiz);
        findViewById(R.id.btnBackQuiz).setOnClickListener(v -> onBackPressed());

        EditText search = findViewById(R.id.edtSearchQuiz);
        TextView filter = findViewById(R.id.tvTopicFilter);
        LinearLayout list = findViewById(R.id.listQuiz);
        TextView empty = findViewById(R.id.tvQuizEmpty);
        Button start = findViewById(R.id.btnStartQuiz);

        filter.setText(selectedTopic + "  ▾");
        filter.setOnClickListener(v -> chooseTopic());

        start.setOnClickListener(v -> {
            if (selectedQuizId >= 0) startQuiz(selectedQuizId, selectedQuizName);
            else Toast.makeText(this, "Chọn bài luyện tập trước", Toast.LENGTH_SHORT).show();
        });

        Runnable load = () -> loadQuizList(list, empty, search.getText().toString().trim());
        load.run();

        // Tự động tải lại danh sách khi từ khóa tìm kiếm thay đổi
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                selectedQuizId = -1;
                selectedQuizName = null;
                load.run();
            }
            @Override public void afterTextChanged(Editable e) { }
        });
    }

    private void loadQuizList(LinearLayout list, TextView empty, String term) {
        list.removeAllViews();
        int rows = 0;
        String sql = "SELECT b.maBaiKT, b.tenBaiKT, COALESCE(b.moTa,''), b.thoiGian, "
                + "COUNT(q.maCauHoi), "
                + "(SELECT COUNT(*) FROM KETQUA k WHERE k.maNguoiDung=? AND k.maBaiKT=b.maBaiKT), "
                + "(SELECT diem FROM KETQUA k WHERE k.maNguoiDung=? AND k.maBaiKT=b.maBaiKT "
                + "ORDER BY k.maKetQua DESC LIMIT 1) "
                + "FROM BAITRACNGHIEM b "
                + "LEFT JOIN CAUHOI q ON q.maBaiKT=b.maBaiKT "
                + "LEFT JOIN CHUDE ch ON ch.maChuDe=b.maChuDe "
                + "WHERE b.hienThi=1 AND b.tenBaiKT LIKE ? "
                + "AND (?='Tất cả chủ đề' OR ch.tenChuDe=? "
                + "OR b.tenBaiKT LIKE '%'||?||'%' OR b.moTa LIKE '%'||?||'%') "
                + "GROUP BY b.maBaiKT ORDER BY b.maBaiKT";

        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{
                String.valueOf(userId), String.valueOf(userId), "%" + term + "%",
                selectedTopic, selectedTopic, topicKeyword(), topicKeyword()})) {
            while (c.moveToNext()) {
                rows++;
                long id = c.getLong(0);
                String name = c.getString(1);
                String desc = c.getString(2);
                int mins = c.getInt(3), n = c.getInt(4), attempts = c.getInt(5);

                String progress = attempts == 0 ? "Chưa làm"
                        : attempts == 1 ? "Đã làm 1 lần"
                        : String.format(Locale.getDefault(), "Đã làm %d lần", attempts);
                if (!c.isNull(6)) {
                    progress = String.format(Locale.getDefault(), "Điểm gần nhất: %.1f/100", c.getDouble(6));
                }
                if (selectedQuizId == -1) {
                    selectedQuizId = id;
                    selectedQuizName = name;
                }

                View card = getLayoutInflater().inflate(R.layout.item_quiz, list, false);
                card.setTag(id);
                ((TextView) card.findViewById(R.id.tvQuizName)).setText(name);
                ((TextView) card.findViewById(R.id.tvQuizMeta)).setText(
                        (desc.isEmpty() ? "Bài luyện tập" : desc) + "\n"
                                + n + " câu hỏi · Khoảng " + mins + " phút\n"
                                + progress + "     ›");
                card.setBackgroundResource(selectedQuizId == id
                        ? R.drawable.bg_quiz_box_selected : R.drawable.bg_quiz_box);
                card.setOnClickListener(v -> {
                    selectedQuizId = id;
                    selectedQuizName = name;
                    for (int i = 0; i < list.getChildCount(); i++) {
                        View child = list.getChildAt(i);
                        boolean chosen = child.getTag() instanceof Long && (Long) child.getTag() == id;
                        child.setBackgroundResource(chosen
                                ? R.drawable.bg_quiz_box_selected : R.drawable.bg_quiz_box);
                    }
                });
                list.addView(card);
            }
        }
        empty.setVisibility(rows == 0 ? View.VISIBLE : View.GONE);
    }

    private void chooseTopic() {
        ArrayList<String> topics = new ArrayList<>();
        topics.add(ALL_TOPICS);
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT tenChuDe FROM CHUDE ORDER BY thuTu, tenChuDe", null)) {
            while (c.moveToNext()) topics.add(c.getString(0));
        }
        new AlertDialog.Builder(this).setTitle("Chọn chủ đề")
                .setItems(topics.toArray(new String[0]), (dialog, which) -> {
                    selectedTopic = topics.get(which);
                    selectedQuizId = -1;
                    selectedQuizName = null;
                    render();
                }).show();
    }

    private String topicKeyword() {
        if (ALL_TOPICS.equals(selectedTopic)) return "";
        String trimmed = selectedTopic.trim();
        int space = trimmed.indexOf(' ');
        return space < 0 ? trimmed : trimmed.substring(0, space);
    }

    // ===================== Màn hình làm bài =====================
    private void showQuestion() {
        setContentView(R.layout.activity_quiz_question);
        findViewById(R.id.btnExitQuiz).setOnClickListener(v -> onBackPressed());

        Question q = currentQuestions[questionIndex];
        ((TextView) findViewById(R.id.tvQuizTitle)).setText(quizName);
        ((TextView) findViewById(R.id.tvQuestionCount)).setText(
                "Câu " + (questionIndex + 1) + " / " + currentQuestions.length);
        ProgressBar progress = findViewById(R.id.pbQuiz);
        progress.setMax(currentQuestions.length);
        progress.setProgress(questionIndex + 1);
        ((TextView) findViewById(R.id.tvQuestionContent)).setText(q.content);
        ((TextView) findViewById(R.id.tvAnswered)).setText(
                "Đã trả lời: " + answeredCount() + " / " + currentQuestions.length);

        RadioGroup group = findViewById(R.id.rgAnswers);
        for (int i = 0; i < q.answers.length; i++) {
            RadioButton rb = (RadioButton) getLayoutInflater()
                    .inflate(R.layout.item_quiz_answer, group, false);
            rb.setId(View.generateViewId());
            rb.setText((char) ('A' + i) + ".  " + q.answers[i]);
            rb.setTag(q.answerIds[i]);
            group.addView(rb);
            if (selected[questionIndex] == q.answerIds[i]) group.check(rb.getId());
        }

        Button prev = findViewById(R.id.btnPrev);
        Button next = findViewById(R.id.btnNext);
        boolean last = questionIndex == currentQuestions.length - 1;
        next.setText(last ? "Nộp bài" : "Câu tiếp theo");
        prev.setEnabled(questionIndex > 0);
        prev.setOnClickListener(v -> {
            save(group);
            questionIndex--;
            render();
        });
        next.setOnClickListener(v -> {
            save(group);
            if (!last) {
                questionIndex++;
            } else {
                stage = Stage.CONFIRM;
            }
            render();
        });
    }

    // ===================== Màn hình xác nhận nộp bài =====================
    private void showConfirm() {
        setContentView(R.layout.activity_quiz_confirm);
        findViewById(R.id.btnBackToQuestions).setOnClickListener(v -> onBackPressed());

        int answered = answeredCount();
        int total = currentQuestions.length;
        ((TextView) findViewById(R.id.tvConfirmSubtitle)).setText(
                "Bạn đã trả lời " + answered + " trong " + total + " câu hỏi.");
        ((TextView) findViewById(R.id.tvConfirmAnswered)).setText("Đã trả lời: " + answered + " câu");
        ((TextView) findViewById(R.id.tvConfirmUnanswered)).setText(
                "Chưa trả lời: " + (total - answered) + " câu");

        findViewById(R.id.btnContinueQuiz).setOnClickListener(v -> {
            stage = Stage.QUESTIONS;
            render();
        });
        findViewById(R.id.btnSubmitQuiz).setOnClickListener(v -> submitQuiz());
    }

    // ===================== Màn hình kết quả =====================
    private void showResult() {
        setContentView(R.layout.activity_quiz_result);
        findViewById(R.id.btnBackResult).setOnClickListener(v -> onBackPressed());

        ((TextView) findViewById(R.id.tvResultQuizName)).setText(quizName);
        ((TextView) findViewById(R.id.tvScoreBadge)).setText(
                String.format(Locale.getDefault(), "%.1f / 100\nĐiểm số", score));
        ((TextView) findViewById(R.id.tvCorrectCount)).setText(String.valueOf(correctCount));
        ((TextView) findViewById(R.id.tvWrongCount)).setText(
                String.valueOf(currentQuestions.length - correctCount));
        ((TextView) findViewById(R.id.tvDuration)).setText(formatDuration(elapsedAtSubmit));

        findViewById(R.id.btnReviewAnswers).setOnClickListener(v -> reviewAnswers());
        findViewById(R.id.btnRetryQuiz).setOnClickListener(v -> startQuiz(quizId, quizName));
    }

    // ===================== Xử lý dữ liệu =====================
    private void startQuiz(long id, String name) {
        Question[] qs = loadQuestions(id);
        if (qs.length == 0) {
            Toast.makeText(this, "Bài luyện tập chưa có câu hỏi", Toast.LENGTH_SHORT).show();
            return;
        }
        quizId = id;
        quizName = name;
        currentQuestions = qs;
        selected = new long[qs.length];
        questionIndex = 0;
        startedAt = System.currentTimeMillis();
        stage = Stage.QUESTIONS;
        render();
    }

    private Question[] loadQuestions(long id) {
        ArrayList<Question> list = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT maCauHoi, noiDung FROM CAUHOI WHERE maBaiKT=? ORDER BY maCauHoi",
                new String[]{String.valueOf(id)})) {
            while (c.moveToNext()) {
                long qid = c.getLong(0);
                ArrayList<Long> aids = new ArrayList<>();
                ArrayList<String> labels = new ArrayList<>();
                int correct = -1;
                try (Cursor a = helper.getReadableDatabase().rawQuery(
                        "SELECT maDapAn, noiDung, laDapAnDung FROM DAPAN "
                                + "WHERE maCauHoi=? ORDER BY maDapAn",
                        new String[]{String.valueOf(qid)})) {
                    while (a.moveToNext()) {
                        if (a.getInt(2) == 1) correct = labels.size();
                        aids.add(a.getLong(0));
                        labels.add(a.getString(1));
                    }
                }
                long[] ids = new long[aids.size()];
                for (int i = 0; i < ids.length; i++) ids[i] = aids.get(i);
                list.add(new Question(qid, c.getString(1), ids,
                        labels.toArray(new String[0]), correct));
            }
        }
        return list.toArray(new Question[0]);
    }

    // Lưu đáp án sinh viên vừa chọn cho câu hỏi hiện tại
    private void save(RadioGroup group) {
        int id = group.getCheckedRadioButtonId();
        if (id != -1) {
            Object tag = group.findViewById(id).getTag();
            if (tag instanceof Long) selected[questionIndex] = (Long) tag;
        }
    }

    // Đếm số câu đã trả lời
    private int answeredCount() {
        int n = 0;
        for (long id : selected) if (id > 0) n++;
        return n;
    }

    private boolean isCorrect(int i) {
        Question q = currentQuestions[i];
        return selected[i] > 0 && q.correctIndex >= 0
                && q.correctIndex < q.answerIds.length
                && selected[i] == q.answerIds[q.correctIndex];
    }

    private void submitQuiz() {
        correctCount = 0;
        for (int i = 0; i < currentQuestions.length; i++) if (isCorrect(i)) correctCount++;
        score = currentQuestions.length == 0 ? 0
                : Math.round(correctCount * 1000.0 / currentQuestions.length) / 10.0;
        elapsedAtSubmit = System.currentTimeMillis() - startedAt;

        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
        ContentValues values = new ContentValues();
        values.put("maNguoiDung", userId);
        values.put("maBaiKT", quizId);
        values.put("diem", score);
        values.put("ngayLam", date);

        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            db.beginTransaction();
            long resultId = db.insertOrThrow("KETQUA", null, values);
            for (int i = 0; i < currentQuestions.length; i++) {
                ContentValues detail = new ContentValues();
                detail.put("maKetQua", resultId);
                detail.put("maCauHoi", currentQuestions[i].id);
                if (selected[i] > 0) detail.put("maDapAnChon", selected[i]);
                detail.put("laTraLoiDung", isCorrect(i) ? 1 : 0);
                db.insertOrThrow("CHITIET_KETQUA", null, detail);
            }
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Toast.makeText(this, "Không thể lưu đầy đủ kết quả bài làm", Toast.LENGTH_LONG).show();
            return;
        } finally {
            if (db.inTransaction()) db.endTransaction();
        }
        stage = Stage.RESULT;
        render();
    }

    private void reviewAnswers() {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < currentQuestions.length; i++) {
            Question q = currentQuestions[i];
            b.append(i + 1).append(". ").append(q.content).append("\nĐáp án đúng: ");
            if (q.correctIndex >= 0 && q.correctIndex < q.answers.length)
                b.append(q.answers[q.correctIndex]);
            else
                b.append("Chưa cấu hình");
            b.append("\nBạn chọn: ");
            int chosen = -1;
            for (int j = 0; j < q.answerIds.length; j++)
                if (q.answerIds[j] == selected[i]) chosen = j;
            b.append(chosen < 0 ? "Chưa trả lời" : q.answers[chosen]).append("\n\n");
        }
        new AlertDialog.Builder(this).setTitle("Xem lại đáp án")
                .setMessage(b.toString()).setPositiveButton("Đóng", null).show();
    }

    private String formatDuration(long ms) {
        long sec = ms / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d", sec / 60, sec % 60);
    }

    @Override
    public void onBackPressed() {
        if (stage == Stage.QUESTIONS) {
            new AlertDialog.Builder(this)
                    .setMessage("Thoát bài làm? Tiến độ hiện tại chưa được lưu.")
                    .setNegativeButton("Tiếp tục", null)
                    .setPositiveButton("Thoát", (d, w) -> {
                        stage = Stage.LIST;
                        render();
                    }).show();
        } else if (stage == Stage.CONFIRM) {
            stage = Stage.QUESTIONS;
            render();
        } else if (stage == Stage.RESULT) {
            stage = Stage.LIST;
            render();
        } else {
            super.onBackPressed();
        }
    }
}
