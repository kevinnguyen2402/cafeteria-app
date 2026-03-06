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

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartList;

    // Interface xử lý sự kiện bấm nút Xóa/Trừ
    public interface OnCartActionListener {
        void onMinusClick(CartItem item);
    }
    private OnCartActionListener listener;

    public CartAdapter(Context context, List<CartItem> cartList, OnCartActionListener listener) {
        this.context = context;
        this.cartList = cartList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartList.get(position);

        holder.tvName.setText(item.getName());
        holder.tvPrice.setText(item.getPriceString());
        holder.tvQty.setText("x" + item.getQuantity());

        // Xử lý ảnh (giống ProductAdapter)
        try {
            int resId = Integer.parseInt(item.getImageUri());
            holder.imgThumb.setImageResource(resId);
        } catch (Exception e) {
            holder.imgThumb.setImageURI(Uri.parse(item.getImageUri()));
        }

        // Sự kiện nút xóa/trừ
        holder.btnMinus.setOnClickListener(v -> listener.onMinusClick(item));
    }

    @Override
    public int getItemCount() {
        if(cartList != null) return cartList.size();
        return 0;
    }

    public class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView imgThumb, btnMinus;
        TextView tvName, tvPrice, tvQty;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgThumb = itemView.findViewById(R.id.imgCartThumb);
            tvName = itemView.findViewById(R.id.tvCartName);
            tvPrice = itemView.findViewById(R.id.tvCartPrice);
            tvQty = itemView.findViewById(R.id.tvCartQty);
            btnMinus = itemView.findViewById(R.id.btnMinusCart);
        }
    }
}