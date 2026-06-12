package com.ssafy.petcarebox.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class CreateOrderRequest {
    @NotBlank
    private String userId;

    private Long storeId;
    private String orderType = "DELIVERY";

    @NotEmpty
    private List<Item> items;

    public static class Item {
        private long productId;
        @Min(1)
        private int quantity;

        public Item() {}

        public long getProductId() { return productId; }
        public int getQuantity() { return quantity; }
        public void setProductId(long productId) { this.productId = productId; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
    }

    public CreateOrderRequest() {}

    public String getUserId() { return userId; }
    public Long getStoreId() { return storeId; }
    public String getOrderType() { return orderType; }
    public List<Item> getItems() { return items; }

    public void setUserId(String userId) { this.userId = userId; }
    public void setStoreId(Long storeId) { this.storeId = storeId; }
    public void setOrderType(String orderType) { this.orderType = orderType; }
    public void setItems(List<Item> items) { this.items = items; }
}
