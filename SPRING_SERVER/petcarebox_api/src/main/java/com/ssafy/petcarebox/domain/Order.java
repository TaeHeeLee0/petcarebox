package com.ssafy.petcarebox.domain;

public class Order {
    private long oId;           // auto increment
    private String userId;
    private Long storeId;
    private String orderType;
    private long orderTime;     // millis
    private String completed;
    private String status;

    public Order() {}

    public Order(String userId, Long storeId, String orderType, long orderTime) {
        this.userId = userId;
        this.storeId = storeId;
        this.orderType = orderType;
        this.orderTime = orderTime;
        this.completed = "N";
        this.status = "CREATED";
    }

    public long getOId() { return oId; }
    public String getUserId() { return userId; }
    public Long getStoreId() { return storeId; }
    public String getOrderType() { return orderType; }
    public long getOrderTime() { return orderTime; }
    public String getCompleted() { return completed; }
    public String getStatus() { return status; }

    public void setOId(long oId) { this.oId = oId; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public void setOrderTime(long orderTime) { this.orderTime = orderTime; }
    public void setCompleted(String completed) { this.completed = completed; }
    public void setStatus(String status) { this.status = status; }
}
