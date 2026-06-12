package com.ssafy.petcarebox.domain;

public class ReservationItem {
    private Long id;
    private Long reservationId;
    private Long productId;
    private int quantity;
    private Long createdAt;

    // join 조회용(선택)
    private String productName;
    private Integer unitPrice;
    private String img;

    public ReservationItem() {}

    public ReservationItem(Long id, Long reservationId, Long productId, int quantity, Long createdAt) {
        this.id = id;
        this.reservationId = reservationId;
        this.productId = productId;
        this.quantity = quantity;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReservationId() { return reservationId; }
    public void setReservationId(Long reservationId) { this.reservationId = reservationId; }

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public Long getCreatedAt() { return createdAt; }
    public void setCreatedAt(Long createdAt) { this.createdAt = createdAt; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Integer unitPrice) { this.unitPrice = unitPrice; }

    public String getImg() { return img; }
    public void setImg(String img) { this.img = img; }
}
