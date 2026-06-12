package com.ssafy.petcarebox.dto;

import java.util.List;

public class CreateReservationRequest {
    private String userId;
    private Long storeId;
    private String service;
    private List<Item> items;
    private Long reservedAt; // ✅ 선택한 날짜/시간(epoch millis)
    private String memo;     // ✅ 증상/특이사항


    public CreateReservationRequest() {}

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Long getStoreId() { return storeId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }

    public String getService() { return service; }
    public void setService(String service) { this.service = service; }

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items = items; }

    public Long getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(Long reservedAt) {
        this.reservedAt = reservedAt;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    public static class Item {
        private Long productId;
        private int quantity;

        public Item() {}

        public Long getProductId() { return productId; }
        public void setProductId(Long productId) { this.productId = productId; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }
}
