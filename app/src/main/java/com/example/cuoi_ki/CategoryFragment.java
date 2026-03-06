package com.example.cuoi_ki;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class CategoryFragment extends Fragment {

    RecyclerView rcvCategory;
    DatabaseHelper db;
    int userRole; // 1: Admin
    FloatingActionButton fabAdd;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        rcvCategory = view.findViewById(R.id.rcvCategory);
        fabAdd = view.findViewById(R.id.fabAddCategory);
        rcvCategory.setLayoutManager(new GridLayoutManager(getContext(), 2));

        db = new DatabaseHelper(getContext());
        userRole = getActivity().getSharedPreferences("USER_PREF", Context.MODE_PRIVATE).getInt("ROLE", 0);

        if(userRole == 1) fabAdd.setVisibility(View.VISIBLE);

        loadCategories();

        fabAdd.setOnClickListener(v -> showAddCategoryDialog());

        return view;
    }

    private void loadCategories() {
        List<Category> list = db.getAllCategories();
        // Cần tạo CategoryAdapter (tương tự ProductAdapter nhưng đơn giản hơn)
        CategoryAdapter adapter = new CategoryAdapter(getContext(), list, new CategoryAdapter.OnCategoryClickListener() {
            @Override
            public void onClick(Category cat) {
                // Chuyển sang màn hình danh sách sản phẩm của danh mục này
                Intent intent = new Intent(getActivity(), CategoryDetailActivity.class);
                intent.putExtra("CAT_ID", cat.getId());
                intent.putExtra("CAT_NAME", cat.getName());
                startActivity(intent);
            }

            @Override
            public void onLongClick(Category cat) {
                if(userRole == 1) showEditDeleteDialog(cat);
            }
        });
        rcvCategory.setAdapter(adapter);
    }

    // Dialog Thêm Danh mục
    private void showAddCategoryDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Thêm Danh Mục Mới");
        final EditText input = new EditText(getContext());
        input.setHint("Tên danh mục");
        builder.setView(input);

        builder.setPositiveButton("Thêm", (dialog, which) -> {
            String name = input.getText().toString();
            // Tạm thời dùng ảnh mặc định, sau này có thể nâng cấp cho chọn ảnh
            db.addCategory(name, String.valueOf(R.drawable.bgr_loa));
            loadCategories();
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }

    // Dialog Sửa/Xóa Danh mục
    private void showEditDeleteDialog(Category cat) {
        String[] options = {"Sửa tên", "Xóa danh mục"};
        new AlertDialog.Builder(getContext())
                .setTitle("Quản lý: " + cat.getName())
                .setItems(options, (dialog, which) -> {
                    if(which == 0) {
                        // Logic Sửa tên (tự viết tương tự add)
                        db.updateCategory(cat.getId(), "Tên mới..."); // Demo
                        loadCategories();
                    } else {
                        db.deleteCategory(cat.getId());
                        loadCategories();
                        Toast.makeText(getContext(), "Đã xóa!", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }
}