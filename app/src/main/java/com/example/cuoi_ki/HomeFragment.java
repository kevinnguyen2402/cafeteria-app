package com.example.cuoi_ki;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// Lớp Fragment chịu trách nhiệm hiển thị trang Home
public class HomeFragment extends Fragment {

    private RecyclerView rcvProduct; // Thành phần hiển thị danh sách sản phẩm
    private ProductAdapter adapter;
    private DatabaseHelper dbHelper;
    private int userRole; // Vai trò người dùng (1=Admin, 0=User)

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Ánh xạ layout fragment_home
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Thiết lập RecyclerView hiển thị sản phẩm theo dạng lưới 2 cột
        rcvProduct = view.findViewById(R.id.rcvProduct);
        rcvProduct.setLayoutManager(new GridLayoutManager(getContext(), 2));

        // Khởi tạo DatabaseHelper để tương tác với CSDL
        dbHelper = new DatabaseHelper(getContext());

        // Lấy Role của người dùng từ SharedPreferences
        userRole = getActivity().getSharedPreferences("USER_PREF", Context.MODE_PRIVATE).getInt("ROLE", 0);

        // Tải dữ liệu sản phẩm để hiển thị
        loadData();

        return view;
    }

    // Chức năng tải dữ liệu sản phẩm và thiết lập Adapter
    private void loadData() {
        // Lấy tất cả sản phẩm từ CSDL (chức năng lấy dữ liệu cho trang Home)
        List<Product> list = dbHelper.getAllProducts();
        boolean isAdmin = (userRole == 1);

        // Khởi tạo Adapter và thiết lập các sự kiện click
        adapter = new ProductAdapter(getContext(), list, isAdmin, new ProductAdapter.OnItemClickListener() {
            @Override
            public void onClick(Product product) {
                // Chức năng: Thêm sản phẩm vào giỏ hàng (dành cho User)
                dbHelper.addToCart(product.getId());
                Toast.makeText(getContext(), "Đã thêm " + product.getName(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditClick(Product product) {
                // Chức năng: Mở Dialog sửa sản phẩm (dành cho Admin)
                showEditDialog(product);
            }

            @Override
            public void onDeleteClick(Product product) {
                // Chức năng: Xác nhận và Xóa sản phẩm (dành cho Admin)
                new AlertDialog.Builder(getContext())
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn muốn xóa " + product.getName() + "?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            // Thực hiện xóa sản phẩm khỏi CSDL
                            dbHelper.deleteProduct(product.getId());
                            loadData(); // Tải lại danh sách sau khi xóa
                            Toast.makeText(getContext(), "Đã xóa!", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        // Gán Adapter vào RecyclerView để hiển thị
        rcvProduct.setAdapter(adapter);
    }

    // Chức năng: Hiển thị Dialog cho phép Admin sửa tên và giá sản phẩm
    private void showEditDialog(Product p) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Sửa: " + p.getName());

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 10, 30, 10);

        // Input sửa tên
        final EditText edtName = new EditText(getContext());
        edtName.setText(p.getName());
        layout.addView(edtName);

        // Input sửa giá (chỉ cho phép nhập số)
        final EditText edtPrice = new EditText(getContext());
        String cleanPrice = p.getPriceString().replaceAll("[^0-9]", "");
        edtPrice.setText(cleanPrice);
        edtPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(edtPrice);

        builder.setView(layout);
        // Nút Cập nhật
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            try {
                String name = edtName.getText().toString();
                double price = Double.parseDouble(edtPrice.getText().toString());
                // Chức năng: Cập nhật thông tin sản phẩm vào CSDL
                dbHelper.updateProduct(p.getId(), name, price);
                loadData(); // Tải lại danh sách sau khi cập nhật
                Toast.makeText(getContext(), "Đã cập nhật!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {}
        });
        builder.show();
    }
}
