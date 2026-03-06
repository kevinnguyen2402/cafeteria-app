package com.example.cuoi_ki;

import android.os.Bundle;
import android.widget.LinearLayout;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

public class Home extends AppCompatActivity {

    private LinearLayout btnHome, btnCategory, btnCart, btnSetting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ánh xạ các nút menu
        btnHome = findViewById(R.id.btnMenuHome);
        btnCategory = findViewById(R.id.btnMenuCategory);
        btnCart = findViewById(R.id.btnMenuCart);
        btnSetting = findViewById(R.id.btnMenuSetting);

        // Mặc định khi mở app sẽ load HomeFragment
        loadFragment(new HomeFragment());

        // Bắt sự kiện click menu
        btnHome.setOnClickListener(v -> loadFragment(new HomeFragment()));

        btnCart.setOnClickListener(v -> loadFragment(new CartFragment()));

        btnCategory.setOnClickListener(v -> loadFragment(new CategoryFragment()));

        btnSetting.setOnClickListener(v -> loadFragment(new SettingFragment()));
        // Bạn hãy tạo thêm CategoryFragment và SettingFragment tương tự CartFragment nhé
        // btnCategory.setOnClickListener(v -> loadFragment(new CategoryFragment()));
        // btnSetting.setOnClickListener(v -> loadFragment(new SettingFragment()));
    }

    // Hàm thay đổi nội dung ở giữa (Quan trọng)
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.content_frame, fragment) // Thay thế nội dung trong FrameLayout
                .commit();
    }
}