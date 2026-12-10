package com.example.hauilearningapp;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hauilearningapp.dao.NguoiDungDAO;
import com.example.hauilearningapp.database.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {
    private EditText edtUsername;
    private EditText edtPassword;

    private Button btnLogin;
    private TextView tvForgotPassword;
    private TextView tvGoRegister;

    private DatabaseHelper databaseHelper;
    private NguoiDungDAO nguoiDungDAO;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWidget();
        databaseHelper = new DatabaseHelper(this);
        nguoiDungDAO = new NguoiDungDAO(databaseHelper);

        btnLogin.setOnClickListener(v -> {
            xuLyDangNhap();
        });

        tvGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void xuLyDangNhap() {
        // Lấy dữ liệu người dùng nhập
        String tenDangNhap = edtUsername.getText().toString().trim();
        String matKhau = edtPassword.getText().toString();

        // Kiểm tra dữ liệu trống
        if (tenDangNhap.isEmpty() || matKhau.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên đăng nhập và mật khẩu",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra tài khoản và mật khẩu trong SQLite
        Cursor cursor = nguoiDungDAO.dangNhap(tenDangNhap, matKhau);

        if (cursor == null) {
            Toast.makeText(this, "Tên đăng nhập hoặc mật khẩu không đúng",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Lấy thông tin người dùng
        int maNguoiDung = cursor.getInt(
                cursor.getColumnIndexOrThrow("maNguoiDung")
        );

        String hoTen = cursor.getString(
                cursor.getColumnIndexOrThrow("hoTen")
        );

        String vaiTro = cursor.getString(
                cursor.getColumnIndexOrThrow("vaiTro")
        );

        // Đóng Cursor sau khi lấy dữ liệu
        cursor.close();

        Intent intent;

        // Kiểm tra vai trò tài khoản
        if ("ADMIN".equals(vaiTro)) {
            // Chuyển đến giao diện Admin
            intent = new Intent(LoginActivity.this, AdminActivity.class);
        } else {
            // Chuyển đến giao diện Sinh viên
            intent = new Intent(LoginActivity.this, MainActivity.class);
        }

        // Truyền thông tin người dùng
        intent.putExtra("maNguoiDung", maNguoiDung);
        intent.putExtra("hoTen", hoTen);
        intent.putExtra("vaiTro", vaiTro);

        // Mở giao diện tương ứng
        startActivity(intent);
        finish();
    }

    private void getWidget() {
        edtUsername = findViewById(R.id.edtUsername);
        edtPassword = findViewById(R.id.edtPassword);

        btnLogin = findViewById(R.id.btnLogin);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvGoRegister = findViewById(R.id.tvGoRegister);
    }

}