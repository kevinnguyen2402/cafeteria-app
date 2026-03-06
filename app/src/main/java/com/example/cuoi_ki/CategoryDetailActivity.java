package com.example.cuoi_ki;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView; // <-- Nhớ import ImageView
import android.widget.LinearLayout;
import android.widget.TextView; // <-- Nhớ import TextView
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CategoryDetailActivity extends AppCompatActivity {

    RecyclerView rcvProductDetail;
    DatabaseHelper db;
    int catId;
    String catName;
    int userRole;
    LinearLayout layoutAdminTools;
    Button btnAddProduct;

    // Khai báo thêm biến cho Header
    ImageView btnBack;
    TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_detail);

        // Nhận dữ liệu
        catId = getIntent().getIntExtra("CAT_ID", -1);
        catName = getIntent().getStringExtra("CAT_NAME");

        // Ánh xạ View
        rcvProductDetail = findViewById(R.id.rcvProductDetail);
        layoutAdminTools = findViewById(R.id.layoutAdminTools);
        btnAddProduct = findViewById(R.id.btnAddProduct);

        // Ánh xạ Header mới
        btnBack = findViewById(R.id.btnBack);
        tvTitle = findViewById(R.id.tvTitleCategory);

        // Setup tiêu đề
        tvTitle.setText(catName);

        // --- XỬ LÝ SỰ KIỆN QUAY LẠI ---
        btnBack.setOnClickListener(v -> {
            finish(); // Đóng Activity này để quay về CategoryFragment
        });
        // ------------------------------

        rcvProductDetail.setLayoutManager(new GridLayoutManager(this, 2));
        db = new DatabaseHelper(this);
        userRole = getSharedPreferences("USER_PREF", Context.MODE_PRIVATE).getInt("ROLE", 0);

        // Ẩn hiện nút Admin
        if (userRole == 1) {
            layoutAdminTools.setVisibility(View.VISIBLE);
        } else {
            layoutAdminTools.setVisibility(View.GONE);
        }

        loadProducts();

        btnAddProduct.setOnClickListener(v -> showAddProductDialog());
    }

    // ... Giữ nguyên các hàm loadProducts, showAddProductDialog, showEditDialog cũ ...
    private void loadProducts() {
        List<Product> list = db.getProductsByCategory(catId);
        boolean isAdmin = (userRole == 1);

        ProductAdapter adapter = new ProductAdapter(this, list, isAdmin, new ProductAdapter.OnItemClickListener() {
            @Override
            public void onClick(Product product) {
                db.addToCart(product.getId());
                Toast.makeText(CategoryDetailActivity.this, "Đã thêm vào giỏ", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditClick(Product product) {
                showEditDialog(product);
            }

            @Override
            public void onDeleteClick(Product product) {
                new AlertDialog.Builder(CategoryDetailActivity.this)
                        .setTitle("Xác nhận xóa")
                        .setMessage("Bạn muốn xóa " + product.getName() + "?")
                        .setPositiveButton("Xóa", (dialog, which) -> {
                            db.deleteProduct(product.getId());
                            loadProducts();
                            Toast.makeText(CategoryDetailActivity.this, "Đã xóa!", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            }
        });
        rcvProductDetail.setAdapter(adapter);
    }

    // ... Copy lại các hàm dialog add/edit từ bài trước nếu chưa có ...
    private void showAddProductDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm món mới");
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 10, 30, 10);

        final EditText edtName = new EditText(this);
        edtName.setHint("Tên món");
        layout.addView(edtName);

        final EditText edtPrice = new EditText(this);
        edtPrice.setHint("Giá tiền");
        edtPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(edtPrice);

        builder.setView(layout);
        builder.setPositiveButton("Lưu", (dialog, which) -> {
            try {
                String name = edtName.getText().toString();
                double price = Double.parseDouble(edtPrice.getText().toString());
                db.addProduct(name, price, String.valueOf(R.drawable.bgr_loa), catId);
                loadProducts();
            } catch (Exception e) {}
        });
        builder.show();
    }

    private void showEditDialog(Product p) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Sửa: " + p.getName());

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 10, 30, 10);

        final EditText edtName = new EditText(this);
        edtName.setText(p.getName());
        layout.addView(edtName);

        final EditText edtPrice = new EditText(this);
        String cleanPrice = p.getPriceString().replaceAll("[^0-9]", "");
        edtPrice.setText(cleanPrice);
        edtPrice.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(edtPrice);

        builder.setView(layout);
        builder.setPositiveButton("Cập nhật", (dialog, which) -> {
            try {
                String name = edtName.getText().toString();
                double price = Double.parseDouble(edtPrice.getText().toString());
                db.updateProduct(p.getId(), name, price);
                loadProducts();
                Toast.makeText(this, "Đã cập nhật!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {}
        });
        builder.show();
    }
}