package com.ssafy.petcarebox.dto

// 주문 성공 후 서버가 보내주는 응답 (주문번호 등)
data class CreateOrderResponse(
    val orderId: Long
)