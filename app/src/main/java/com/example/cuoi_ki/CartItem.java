package com.example.cuoi_ki;

public class CartItem {
    private int productId;
    private String name;
    private double price;
    private String imageUri;
    private int quantity;

    public CartItem(int productId, String name, double price, String imageUri, int quantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.imageUri = imageUri;
        this.quantity = quantity;
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public String getPriceString() { return String.format("%,.0f đ", price); }
    public int getQuantity() { return quantity; }
    public String getImageUri() { return imageUri; }
    public double getTotalPrice() { return price * quantity; }
}
