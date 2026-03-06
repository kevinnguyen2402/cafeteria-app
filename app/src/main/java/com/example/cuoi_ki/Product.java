package com.example.cuoi_ki;

public class Product {
    private int id;
    private String name;
    private double price;
    private String imageUri;

    public Product(int id, String name, double price, String imageUri) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUri = imageUri;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPriceString() { return String.format("%,.0f đ", price); }
    public String getImageUri() { return imageUri; }
}