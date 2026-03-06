package com.example.cuoi_ki;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DangKyActivity extends AppCompatActivity {

    private EditText edtUser, edtPass, edtPassConfirm, edtName;
    private Button btnDk;
    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dang_ky); // Đảm bảo tên layout đúng

        // Ánh xạ View
        edtName = findViewById(R.id.edtTen);
        edtUser = findViewById(R.id.edtTaiKhoan);
        edtPass = findViewById(R.id.edtMatKhau);
        edtPassConfirm = findViewById(R.id.edtXacThucMK); // Cần có ID này trong XML
        btnDk = findViewById(R.id.dangky);

        db = new DatabaseHelper(this);

        btnDk.setOnClickListener(v -> {
            String u = edtUser.getText().toString().trim();
            String p = edtPass.getText().toString().trim();
            String pConfirm = edtPassConfirm.getText().toString().trim();
            String n = edtName.getText().toString().trim();

            // 1. Kiểm tra tính hợp lệ (Tên tk thường + MK bảo mật cao)
            if (!validateInput(u, p)) {
                return;
            }

            // 2. Kiểm tra xác nhận mật khẩu
            if (!p.equals(pConfirm)) {
                edtPassConfirm.setError("Mật khẩu xác nhận không khớp");
                return;
            }

            // 3. Lưu vào Database
            if(db.register(u, p, n)) {
                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Tài khoản đã tồn tại!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- CÁC HÀM KIỂM TRA (VALIDATION) ---

    private boolean validateInput(String username, String password){
        if(!isValidUser(username)){
            return false;
        }
        if(!isValidPassword(password)){
            return false;
        }
        return true;
    }

    // CHỈNH SỬA: Chỉ kiểm tra rỗng, cho phép nhập tên bất kỳ
    private boolean isValidUser(String username){
        if(username.isEmpty()){
            edtUser.setError("Tài khoản không được để trống");
            return false;
        }
        // Đã bỏ phần check Regex Email
        edtUser.setError(null);
        return true;
    }

    // GIỮ NGUYÊN: Kiểm tra mật khẩu chặt chẽ theo code của bạn
    private boolean isValidPassword(String password){
        if(password.isEmpty()){
            edtPass.setError("Mật khẩu không được để trống");
            return false;
        }
        if(password.length() < 8){
            edtPass.setError("Mật khẩu phải có ít nhất 8 kí tự");
            return false;
        }
        Pattern pattern;
        Matcher matcher;

        pattern = Pattern.compile("[0-9]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtPass.setError("Mật khẩu phải có ít nhất 1 chữ số");
            return false;
        }
        pattern = Pattern.compile("[a-z]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtPass.setError("Mật khẩu phải có ít nhất 1 chữ thường");
            return false;
        }
        pattern = Pattern.compile("[A-Z]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtPass.setError("Mật khẩu phải có ít nhất 1 chữ hoa");
            return false;
        }
        pattern = Pattern.compile("[@#$%!*]");
        matcher = pattern.matcher(password);
        if(!matcher.find()){
            edtPass.setError("Mật khẩu phải có ít nhất 1 kí tự đặc biệt");
            return false;
        }
        edtPass.setError(null);
        return true;
    }
}