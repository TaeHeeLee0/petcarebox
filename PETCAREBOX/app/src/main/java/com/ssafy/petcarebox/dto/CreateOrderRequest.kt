package com.ssafy.petcarebox.dto

// 주문 정보를 서버로 보낼 때 쓰는 가방
data class CreateOrderRequest(
    val userId: String,
    val storeId: Long? = null, // 매장 ID (일단 null 가능)
    val orderType: String = "DELIVERY", // "DELIVERY" 또는 "PICKUP"
    val items: List<OrderItem> // 주문할 상품 목록
)

// 상품 1개의 정보 (ID와 수량)
data class OrderItem(
    val productId: Int,
    val quantity: Int
)
