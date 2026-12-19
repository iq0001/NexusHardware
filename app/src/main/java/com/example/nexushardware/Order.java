package com.example.nexushardware;

public class Order {

    private String orderId;
    private String buyerId;
    private String buyerEmail;
    private String shippingAddress;
    private String itemsSummary;
    private double total;
    private String status;
    private String date;

    public Order() {
        // Required empty constructor for Firebase Realtime Database
    }

    public Order(String orderId,
                 String buyerId,
                 String buyerEmail,
                 String shippingAddress,
                 String itemsSummary,
                 double total,
                 String status,
                 String date) {
        this.orderId = orderId;
        this.buyerId = buyerId;
        this.buyerEmail = buyerEmail;
        this.shippingAddress = shippingAddress;
        this.itemsSummary = itemsSummary;
        this.total = total;
        this.status = status;
        this.date = date;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getBuyerId() {
        return buyerId;
    }

    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public String getBuyerEmail() {
        return buyerEmail;
    }

    public void setBuyerEmail(String buyerEmail) {
        this.buyerEmail = buyerEmail;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getItemsSummary() {
        return itemsSummary;
    }

    public void setItemsSummary(String itemsSummary) {
        this.itemsSummary = itemsSummary;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}