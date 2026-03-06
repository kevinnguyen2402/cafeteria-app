package com.example.cuoi_ki;

import android.content.Intent;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private EditText edtTaiKhoan, edtMatKhau;
    private Button btnLogin, btnDangKy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        edtTaiKhoan = findViewById(R.id.edtTaiKhoan);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        btnLogin = findViewById(R.id.login);
        btnDangKy = findViewById(R.id.dangky);

        DatabaseHelper dbHelper = new DatabaseHelper(this);

        // Nút Đăng nhập
        btnLogin.setOnClickListener(v -> {
            String tk = edtTaiKhoan.getText().toString().trim();
            String mk = edtMatKhau.getText().toString().trim();

            // Kiểm tra định dạng (Tài khoản thường + Mật khẩu khó)
            if (validateInput(tk, mk)) {
                int role = dbHelper.checkLogin(tk, mk);
                if (role != -1) {
                    SharedPreferences.Editor editor = getSharedPreferences("USER_PREF", MODE_PRIVATE).edit();
                    editor.putInt("ROLE", role);
                    editor.putString("USERNAME", tk); // Quan trọng: Lưu username để qua trang Setting dùng
                    editor.apply();
                    Intent intent = new Intent(MainActivity.this, MainActivity2.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Sai tài khoản hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Nút Đăng ký
        btnDangKy.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, DangKyActivity.class));
        });
    }

    private boolean validateInput(String username, String password){
        if(!isValidUser(username)) return false;
        if(!isValidPassword(password)) return false;
        return true;
    }

    // CHỈNH SỬA: Chỉ check rỗng
    private boolean isValidUser(String username){
        if(username.isEmpty()){
            edtTaiKhoan.setError("Tài khoản không được để trống");
            return false;
        }
        edtTaiKhoan.setError(null);
        return true;
    }

    // GIỮ NGUYÊN: Check mật khẩu khó
    private boolean isValidPassword(String password){
        if(password.isEmpty()){
            edtMatKhau.setError("Mật khẩu không được để trống");
            return false;
        }
        // Lúc đăng nhập có thể check đơn giản hơn, nhưng nếu muốn chặt chẽ như lúc đăng ký thì giữ nguyên đoạn này
        if(password.length() < 8){
            edtMatKhau.setError("Mật khẩu phải có ít nhất 8 kí tự");
            return false;
        }
        Pattern pattern;
        Matcher matcher;

        pattern = Pattern.compile("[0-9]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtMatKhau.setError("Mật khẩu phải có số");
            return false;
        }
        pattern = Pattern.compile("[a-z]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtMatKhau.setError("Mật khẩu phải có chữ thường");
            return false;
        }
        pattern = Pattern.compile("[A-Z]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtMatKhau.setError("Mật khẩu phải có chữ hoa");
            return false;
        }
        pattern = Pattern.compile("[@#$%!*]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtMatKhau.setError("Mật khẩu phải có kí tự đặc biệt");
            return false;
        }

        edtMatKhau.setError(null);
        return true;
    }
}