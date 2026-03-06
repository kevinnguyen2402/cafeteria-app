package com.example.cuoi_ki;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private Context context;
    private List<Category> mList;
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onClick(Category cat);
        void onLongClick(Category cat);
    }

    public CategoryAdapter(Context context, List<Category> mList, OnCategoryClickListener listener) {
        this.context = context;
        this.mList = mList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.product_item, parent, false); // Tái sử dụng layout item_product
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category cat = mList.get(position);
        holder.tvName.setText(cat.getName());
        holder.tvPrice.setVisibility(View.GONE); // Ẩn giá đi vì Category ko có giá

        try {
            int resId = Integer.parseInt(cat.getImageUri());
            holder.imgProduct.setImageResource(resId);
        } catch (Exception e) {
            holder.imgProduct.setImageURI(Uri.parse(cat.getImageUri()));
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(cat));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(cat);
            return true;
        });
    }

    @Override
    public int getItemCount() { return mList.size(); }

    public class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView imgProduct;
        TextView tvName, tvPrice;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            tvName = itemView.findViewById(R.id.tvProductName);
            tvPrice = itemView.findViewById(R.id.tvProductPrice);
        }
    }
}