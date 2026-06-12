package com.ssafy.petcarebox.dto

data class CreateReservationRequest(
    val userId: String,
    val storeId: Long,
    val service: String = "ORDER",

    // ✅ 병원 예약용
    val reservedAt: Long? = null,
    val memo: String? = null,

    // ✅ 주문 예약용(상품 예약)
    val items: List<Item>? = null
) {
    data class Item(
        val productId: Long,
        val quantity: Int
    )
}
