package com.ssafy.petcarebox.dto;

public class UserOrderDetail {
    private int orderId;
    private long orderDate;
    private int sumQuantity;
    private int sumPrice;
    private String img;
    private int productId;
    private String productName;

    public UserOrderDetail() {}

    public UserOrderDetail(int orderId, long orderDate, int sumQuantity, int sumPrice, String img, int productId, String productName) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.sumQuantity = sumQuantity;
        this.sumPrice = sumPrice;
        this.img = img;
        this.productId = productId;
        this.productName = productName;
    }

    // Getters and Setters
    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }
    public long getOrderDate() { return orderDate; }
    public void setOrderDate(long orderDate) { this.orderDate = orderDate; }
    public int getSumQuantity() { return sumQuantity; }
    public void setSumQuantity(int sumQuantity) { this.sumQuantity = sumQuantity; }
    public int getSumPrice() { return sumPrice; }
    public void setSumPrice(int sumPrice) { this.sumPrice = sumPrice; }
    public String getImg() { return img; }
    public void setImg(String img) { this.img = img; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
}