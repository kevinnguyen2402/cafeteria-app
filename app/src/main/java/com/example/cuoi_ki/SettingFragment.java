package com.example.cuoi_ki;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

public class SettingFragment extends Fragment {

    TextView tvName, tvRole;
    Button btnEdit, btnLogout;
    DatabaseHelper db;
    String currentUsername;
    int currentRole;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_setting, container, false);

        tvName = view.findViewById(R.id.tvDisplayName);
        tvRole = view.findViewById(R.id.tvRole);
        btnEdit = view.findViewById(R.id.btnEditInfo);
        btnLogout = view.findViewById(R.id.btnLogout);

        db = new DatabaseHelper(getContext());

        // Lấy thông tin từ SharedPreferences
        SharedPreferences pref = getActivity().getSharedPreferences("USER_PREF", Context.MODE_PRIVATE);
        currentRole = pref.getInt("ROLE", 0);
        currentUsername = pref.getString("USERNAME", "");

        loadUserInfo();

        // Sự kiện Đổi thông tin
        btnEdit.setOnClickListener(v -> showEditDialog());

        // Sự kiện Đăng xuất
        btnLogout.setOnClickListener(v -> {
            // Xóa dữ liệu đăng nhập
            pref.edit().clear().apply();

            // Chuyển về màn hình đăng nhập
            Intent intent = new Intent(getActivity(), MainActivity.class);
            // Cờ này để xóa hết các activity trước đó, không cho back lại
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void loadUserInfo() {
        if (currentRole == 1) {
            tvName.setText("ADMINISTRATOR");
            tvRole.setText("Quản trị viên");
            // Admin thường không cần đổi tên, nhưng nếu muốn thì cứ để
        } else {
            // Lấy tên thật từ DB
            String fullname = db.getFullname(currentUsername);
            tvName.setText(fullname);
            tvRole.setText("Thành viên");
        }
    }

    private void showEditDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Cập nhật thông tin");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 20, 40, 20);

        final EditText edtName = new EditText(getContext());
        edtName.setHint("Tên hiển thị mới");
        edtName.setText(tvName.getText().toString());
        layout.addView(edtName);

        final EditText edtPass = new EditText(getContext());
        edtPass.setHint("Mật khẩu mới (Để trống nếu không đổi)");
        // edtPass.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD); // Nếu muốn ẩn
        layout.addView(edtPass);

        builder.setView(layout);

        builder.setPositiveButton("Lưu", (dialog, which) -> {
            String newName = edtName.getText().toString().trim();
            String newPass = edtPass.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(getContext(), "Tên không được để trống", Toast.LENGTH_SHORT).show();
                return;
            }

            // Gọi hàm update trong DB
            if (db.updateUser(currentUsername, newName, newPass)) {
                Toast.makeText(getContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                loadUserInfo(); // Load lại giao diện
            } else {
                Toast.makeText(getContext(), "Lỗi cập nhật!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
}