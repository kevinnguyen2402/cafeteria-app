package com.example.cuoi_ki;

public class Category {
    private int id;
    private String name;
    private String imageUri;

    public Category(int id, String name, String imageUri) {
        this.id = id;
        this.name = name;
        this.imageUri = imageUri;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getImageUri() { return imageUri; }
}