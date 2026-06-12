// [Server] com.ssafy.petcarebox.domain.OrderDetail.java

package com.ssafy.petcarebox.domain;

public class OrderDetail {
    private long dId;
    private long orderId;
    private long productId;
    private int quantity;

    // ✅ [추가됨] 안드로이드 장바구니 표시를 위한 부가 정보
    private String productName;
    private int unitPrice;
    private String img;

    public OrderDetail() {}

    public OrderDetail(long orderId, long productId, int quantity) {
        this.orderId = orderId;
        this.productId = productId;
        this.quantity = quantity;
    }

    // Getters & Setters
    public long getDId() { return dId; }
    public void setDId(long dId) { this.dId = dId; }
    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }
    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    // ✅ [추가된 Getter/Setter]
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public int getUnitPrice() { return unitPrice; }
    public void setUnitPrice(int unitPrice) { this.unitPrice = unitPrice; }
    public String getImg() { return img; }
    public void setImg(String img) { this.img = img; }
}