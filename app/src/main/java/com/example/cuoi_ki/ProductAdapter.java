package com.example.cuoi_ki;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

// Lớp Adapter chịu trách nhiệm hiển thị từng item sản phẩm trong RecyclerView
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private Context context;
    private List<Product> mList;
    private boolean isAdmin; // Biến kiểm tra Admin (Chức năng phân quyền)
    private OnItemClickListener listener;

    // Interface định nghĩa các sự kiện click trên một item sản phẩm
    public interface OnItemClickListener {
        void onClick(Product product); // Chức năng: Click ảnh/tên để thêm giỏ (User)
        void onEditClick(Product product); // Chức năng: Click nút Sửa (Admin)
        void onDeleteClick(Product product); // Chức năng: Click nút Xóa (Admin)
    }

    // Constructor nhận thêm tham số isAdmin để biết có phải Admin hay không
    public ProductAdapter(Context context, List<Product> mList, boolean isAdmin, OnItemClickListener listener) {
        this.context = context;
        this.mList = mList;
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    @NonNull
    @Override
    // Chức năng: Tạo ViewHolder (ánh xạ layout product_item)
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.product_item, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    // Chức năng: Gán dữ liệu từ đối tượng Product vào các View trong ViewHolder , Gán dữ liệu sản phẩm lên giao diện (cốt lõi hiển thị)
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = mList.get(position);
        holder.tvName.setText(product.getName());
        holder.tvPrice.setText(product.getPriceString());

        // Xử lý hiển thị hình ảnh (có thể là resource ID hoặc Uri)
        try {
            int resId = Integer.parseInt(product.getImageUri());
            holder.imgProduct.setImageResource(resId);
        } catch (Exception e) {
            holder.imgProduct.setImageURI(Uri.parse(product.getImageUri()));
        }

        // --- CHỨC NĂNG PHÂN QUYỀN: XỬ LÝ ẨN HIỆN NÚT SỬA/XÓA ---
        if (isAdmin) {
            holder.layoutButtons.setVisibility(View.VISIBLE); // Hiển thị nút cho Admin
        } else {
            holder.layoutButtons.setVisibility(View.GONE); // Ẩn nút cho User
        }

        // --- CHỨC NĂNG XỬ LÝ SỰ KIỆN CLICK ---

        // Click vào hình/tên -> Kích hoạt sự kiện thêm vào giỏ (onClick)
        holder.imgProduct.setOnClickListener(v -> listener.onClick(product));

        // Click nút Sửa -> Kích hoạt sự kiện sửa (onEditClick)
        holder.btnEdit.setOnClickListener(v -> listener.onEditClick(product));

        // Click nút Xóa -> Kích hoạt sự kiện xóa (onDeleteClick)
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(product));
    }

    @Override
    // Chức năng: Trả về tổng số lượng sản phẩm
    public int getItemCount() { return mList.size(); }

    // Lớp ViewHolder chứa các thành phần giao diện của một item
    public class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvPrice;
        LinearLayout layoutButtons; // Layout chứa nút Sửa/Xóa
        Button btnEdit, btnDelete;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            // Ánh xạ các View từ layout product_item
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);

            // Ánh xạ các nút quản lý (Admin)
            layoutButtons = itemView.findViewById(R.id.layoutAdminButtons);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
