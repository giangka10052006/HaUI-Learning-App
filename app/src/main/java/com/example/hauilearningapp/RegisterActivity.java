package com.example.hauilearningapp;

import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {
    private EditText edtFullName;
    private EditText edtRegisterUsername;
    private EditText edtRegisterPassword;
    private EditText edtConfirmPassword;

    private Button btnRegister;
    private TextView tvGoLogin;

    private DatabaseHelper databaseHelper;
    private NguoiDungDAO nguoiDungDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        getWidget();
        // Khởi tạo cơ sở dữ liệu và DAO
        databaseHelper = new DatabaseHelper(this);
        nguoiDungDAO = new NguoiDungDAO(databaseHelper);

        btnRegister.setOnClickListener(v -> {
            xuLyDangKy();
        });

        tvGoLogin.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void xuLyDangKy() {
        // Lấy dữ liệu người dùng nhập
        String hoTen = edtFullName.getText().toString().trim();
        String tenDangNhap = edtRegisterUsername.getText().toString().trim();
        String matKhau = edtRegisterPassword.getText().toString();
        String xacNhanMatKhau = edtConfirmPassword.getText().toString();

        // Kiểm tra dữ liệu trống
        if (hoTen.isEmpty() || tenDangNhap.isEmpty()
                || matKhau.isEmpty() || xacNhanMatKhau.isEmpty()) {

            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra mật khẩu xác nhận
        if (!matKhau.equals(xacNhanMatKhau)) {

            Toast.makeText(this, "Mật khẩu xác nhận không khớp",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Kiểm tra tên đăng nhập đã tồn tại
        if (nguoiDungDAO.kiemTraTenDangNhap(tenDangNhap)) {

            Toast.makeText(this, "Tên đăng nhập đã tồn tại",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Tiến hành đăng ký
        boolean ketQua = nguoiDungDAO.dangKy(
                hoTen,
                tenDangNhap,
                matKhau
        );

        if (ketQua) {
            Toast.makeText(this, "Đăng ký thành công",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();

        } else {
            Toast.makeText(this, "Đăng ký thất bại",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void getWidget() {
        edtFullName = findViewById(R.id.edtFullName);
        edtRegisterUsername = findViewById(R.id.edtRegisterUsername);
        edtRegisterPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);

        btnRegister = findViewById(R.id.btnRegister);
        tvGoLogin = findViewById(R.id.tvGoLogin);
    }
}