package com.ssafy.petcarebox.dto;

public class CreateOrderResponse {
    private long orderId;

    public CreateOrderResponse(long orderId) {
        this.orderId = orderId;
    }

    public long getOrderId() { return orderId; }
}
