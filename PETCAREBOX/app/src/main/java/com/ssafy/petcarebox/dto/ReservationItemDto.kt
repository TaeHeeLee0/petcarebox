package com.ssafy.petcarebox.dto

data class ReservationItemDto(
    val id: Long,
    val reservationId: Long,
    val productId: Long,
    val quantity: Int,
    val createdAt: Long,
    val productName: String? = null,
    val unitPrice: Int? = null,
    val img: String? = null
)
