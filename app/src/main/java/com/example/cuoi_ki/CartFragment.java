package com.example.cuoi_ki;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class CartFragment extends Fragment {

    private RecyclerView rcvCart;
    private TextView tvTotal;
    private Button btnThanhToan;
    private DatabaseHelper dbHelper;
    private CartAdapter adapter;
    private List<CartItem> cartList;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Lưu ý: Layout này phải có RecyclerView (rcvCart), TextView (tvTotal) và Button
        // Nếu chưa có, hãy cập nhật lại file fragment_cart.xml (xem Bước 4)
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        rcvCart = view.findViewById(R.id.rcvCart);
        tvTotal = view.findViewById(R.id.tvTotal);
        btnThanhToan = view.findViewById(R.id.btnThanhToan);

        dbHelper = new DatabaseHelper(getContext());

        // 1. Cài đặt LayoutManager (QUAN TRỌNG - thiếu dòng này sẽ không hiện gì)
        rcvCart.setLayoutManager(new LinearLayoutManager(getContext()));

        // 2. Load dữ liệu
        loadCartData();

        // 3. Sự kiện thanh toán
        btnThanhToan.setOnClickListener(v -> {
            if (cartList != null && cartList.size() > 0) {
                dbHelper.clearCart();
                loadCartData(); // Load lại (lúc này sẽ rỗng)
                Toast.makeText(getContext(), "Thanh toán thành công!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Giỏ hàng trống!", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    // Hàm load dữ liệu và gán vào Adapter
    private void loadCartData() {
        cartList = dbHelper.getCartItems();

        // Debug: Kiểm tra xem có lấy được dữ liệu không
        // Toast.makeText(getContext(), "Số món: " + cartList.size(), Toast.LENGTH_SHORT).show();

        // Tính tổng tiền
        double totalMoney = 0;
        for (CartItem item : cartList) {
            totalMoney += item.getTotalPrice();
        }
        tvTotal.setText("Tổng tiền: " + String.format("%,.0f đ", totalMoney));

        // Setup Adapter
        adapter = new CartAdapter(getContext(), cartList, new CartAdapter.OnCartActionListener() {
            @Override
            public void onMinusClick(CartItem item) {
                // Xử lý khi bấm nút trừ/xóa
                dbHelper.removeFromCart(item.getProductId());
                loadCartData(); // Load lại giao diện
            }
        });

        rcvCart.setAdapter(adapter);
    }

    // Đảm bảo khi quay lại tab này thì dữ liệu được cập nhật
    @Override
    public void onResume() {
        super.onResume();
        loadCartData();
    }
}