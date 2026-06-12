package com.ssafy.petcarebox.dto

import java.io.Serializable

data class ReservationDto(
    val id: Long,
    val userId: String,
    val storeId: Long,
    val service: String,
    val reservedAt: Long,
    val status: String,
    val memo: String?,
    val createdAt: Long
) : Serializable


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
