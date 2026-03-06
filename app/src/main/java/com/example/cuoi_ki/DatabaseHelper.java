package com.example.cuoi_ki;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Đổi tên DB để đảm bảo tạo mới sạch sẽ
    private static final String DATABASE_NAME = "CoffeeShop_Final.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // 1. Bảng User
        db.execSQL("CREATE TABLE User (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE, password TEXT, role INTEGER, fullname TEXT)");
        // Admin mặc định của bạn
        db.execSQL("INSERT INTO User (username, password, role, fullname) VALUES ('admin', 'Admin1234@', 1, 'Admin')");

        // 2. Bảng Category (Danh mục) - MỚI
        db.execSQL("CREATE TABLE Category (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, imageUri TEXT)");

        // Thêm 2 danh mục mẫu (Bạn có thể thay hình khác nếu muốn)
        // ID 1: Cà phê
        db.execSQL("INSERT INTO Category (name, imageUri) VALUES ('Cà phê', '" + R.drawable.ca_phe_den + "')");
        // ID 2: Trà & Trà sữa
        db.execSQL("INSERT INTO Category (name, imageUri) VALUES ('Trà & Trà sữa', '" + R.drawable.tra_sua + "')");

        // 3. Bảng Product (Thêm cột categoryId để biết món thuộc danh mục nào) - CẬP NHẬT
        db.execSQL("CREATE TABLE Product (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, price REAL, imageUri TEXT, categoryId INTEGER)");

        // --- DỮ LIỆU MẪU (Đã gắn categoryId) ---

        // Nhóm Cà phê (categoryId = 1)
        db.execSQL("INSERT INTO Product (name, price, imageUri, categoryId) VALUES ('Cà phê đá', 20000, '" + R.drawable.ca_phe_den + "', 1)");
        db.execSQL("INSERT INTO Product (name, price, imageUri, categoryId) VALUES ('Bạc xỉu', 25000, '" + R.drawable.bac_xiu + "', 1)");
        db.execSQL("INSERT INTO Product (name, price, imageUri, categoryId) VALUES ('Cà phê sữa', 25000, '" + R.drawable.ca_phe_sua + "', 1)");
        db.execSQL("INSERT INTO Product (name, price, imageUri, categoryId) VALUES ('Capuchino', 40000, '" + R.drawable.cafe_capuchino + "', 1)");

        // Nhóm Trà (categoryId = 2)
        db.execSQL("INSERT INTO Product (name, price, imageUri, categoryId) VALUES ('Trà sữa', 25000, '" + R.drawable.tra_sua + "', 2)");
        db.execSQL("INSERT INTO Product (name, price, imageUri, categoryId) VALUES ('Trà đào', 25000, '" + R.drawable.tra_dao + "', 2)");

        // 4. Bảng Cart
        db.execSQL("CREATE TABLE Cart (productId INTEGER PRIMARY KEY, quantity INTEGER)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int old, int newV) {
        db.execSQL("DROP TABLE IF EXISTS User");
        db.execSQL("DROP TABLE IF EXISTS Category");
        db.execSQL("DROP TABLE IF EXISTS Product");
        db.execSQL("DROP TABLE IF EXISTS Cart");
        onCreate(db);
    }

    // ==========================================
    // PHẦN 1: XỬ LÝ DANH MỤC (CATEGORY) - MỚI
    // ==========================================

    public List<Category> getAllCategories() {
        List<Category> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Category", null);
        if (c.moveToFirst()) {
            do {
                // Giả sử bạn đã tạo class Category(id, name, imageUri)
                list.add(new Category(c.getInt(0), c.getString(1), c.getString(2)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void addCategory(String name, String uri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("imageUri", uri);
        db.insert("Category", null, cv);
    }

    public void updateCategory(int id, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        db.update("Category", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteCategory(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Xóa danh mục thì xóa luôn món thuộc danh mục đó
        db.delete("Product", "categoryId=?", new String[]{String.valueOf(id)});
        db.delete("Category", "id=?", new String[]{String.valueOf(id)});
    }

    // ==========================================
    // PHẦN 2: XỬ LÝ SẢN PHẨM (PRODUCT) - CẬP NHẬT
    // ==========================================

    // Lấy tất cả (Cho trang Home chung)
    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        // Câu lệnh SQL: Chọn tất cả các cột từ bảng Product
        Cursor c = db.rawQuery("SELECT * FROM Product", null);
        if (c.moveToFirst()) {
            do {
                // Tạo đối tượng Product từ dữ liệu lấy được
                // Constructor Product(id, name, price, imageUri)
                list.add(new Product(c.getInt(0), c.getString(1), c.getDouble(2), c.getString(3)));
            } while (c.moveToNext());
        }
        c.close();
        return list; // Trả về danh sách tất cả sản phẩm
    }

    // [MỚI] Lấy sản phẩm theo ID Danh mục
    public List<Product> getProductsByCategory(int catId) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM Product WHERE categoryId=?", new String[]{String.valueOf(catId)});
        if (c.moveToFirst()) {
            do {
                list.add(new Product(c.getInt(0), c.getString(1), c.getDouble(2), c.getString(3)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    // [CẬP NHẬT] Thêm sản phẩm cần có categoryId
    public void addProduct(String name, double price, String uri, int catId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("price", price);
        cv.put("imageUri", uri);
        cv.put("categoryId", catId);
        db.insert("Product", null, cv);
    }

    public void updateProduct(int id, String name, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("price", price);
        db.update("Product", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteProduct(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Product", "id=?", new String[]{String.valueOf(id)});
    }

    // ==========================================
    // PHẦN 3: USER & GIỎ HÀNG (GIỮ NGUYÊN)
    // ==========================================

    public int checkLogin(String user, String pass) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT role FROM User WHERE username=? AND password=?", new String[]{user, pass});
        int role = -1;
        if (c.moveToFirst()) role = c.getInt(0);
        c.close();
        return role;
    }

    public boolean register(String user, String pass, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("username", user);
        cv.put("password", pass);
        cv.put("role", 0);
        cv.put("fullname", name);
        long res = db.insert("User", null, cv);
        return res != -1;
    }

    // --- MỚI: Lấy tên hiển thị theo username ---
    public String getFullname(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT fullname FROM User WHERE username=?", new String[]{username});
        String name = "User";
        if (c.moveToFirst()) {
            name = c.getString(0);
        }
        c.close();
        return name;
    }

    // --- MỚI: Cập nhật thông tin User ---
    public boolean updateUser(String username, String newName, String newPass) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("fullname", newName);
        if (!newPass.isEmpty()) {
            cv.put("password", newPass);
        }
        long res = db.update("User", cv, "username=?", new String[]{username});
        return res != -1;
    }


    public void addToCart(int productId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT quantity FROM Cart WHERE productId=?", new String[]{String.valueOf(productId)});
        if (c.moveToFirst()) {
            int qty = c.getInt(0) + 1;
            ContentValues cv = new ContentValues();
            cv.put("quantity", qty);
            db.update("Cart", cv, "productId=?", new String[]{String.valueOf(productId)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("productId", productId);
            cv.put("quantity", 1);
            db.insert("Cart", null, cv);
        }
        c.close();
    }

    public List<CartItem> getCartItems() {
        List<CartItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT p.id, p.name, p.price, p.imageUri, c.quantity FROM Cart c JOIN Product p ON c.productId = p.id";
        Cursor c = db.rawQuery(sql, null);
        if (c.moveToFirst()) {
            do {
                list.add(new CartItem(c.getInt(0), c.getString(1), c.getDouble(2), c.getString(3), c.getInt(4)));
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void removeFromCart(int productId) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor c = db.rawQuery("SELECT quantity FROM Cart WHERE productId=?", new String[]{String.valueOf(productId)});
        if (c.moveToFirst()) {
            int qty = c.getInt(0);
            if (qty > 1) {
                ContentValues cv = new ContentValues();
                cv.put("quantity", qty - 1);
                db.update("Cart", cv, "productId=?", new String[]{String.valueOf(productId)});
            } else {
                db.delete("Cart", "productId=?", new String[]{String.valueOf(productId)});
            }
        }
        c.close();
    }

    public void clearCart() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("Cart", null, null);
    }
}