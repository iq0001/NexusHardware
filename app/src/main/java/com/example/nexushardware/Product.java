package com.example.nexushardware;

public class Product {
    private String productId;
    private String sellerId;
    private String sellerName;
    private String title;
    private String category;
    private String description;
    private double price;
    private int stock;

    // Required empty constructor for Firebase Realtime Database
    public Product() {
    }

    public Product(String productId, String sellerId, String sellerName, String title,
                   String category, String description, double price, int stock) {
        this.productId = productId;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.title = title;
        this.category = category;
        this.description = description;
        this.price = price;
        this.stock = stock;
    }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
}