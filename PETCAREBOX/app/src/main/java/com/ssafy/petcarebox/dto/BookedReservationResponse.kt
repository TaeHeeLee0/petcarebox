package com.ssafy.petcarebox.dto

data class BookedReservationResponse(
    val reservation: ReservationDto?,
    val reservationItems: List<ReservationItemDto> = emptyList()
)


//data class ReservationDto(
//    val id: Long,
//    val userId: String,
//    val storeId: Long,
//    val service: String,
//    val reservedAt: Long,
//    val status: String,
//    val memo: String?,
//    val createdAt: Long
//)
//
//data class ReservationItemDto(
//    val id: Long,
//    val reservationId: Long,
//    val productId: Long,
//    val quantity: Int,
//    val createdAt: Long,
//    val productName: String? = null,
//    val unitPrice: Int? = null,
//    val img: String? = null
//)