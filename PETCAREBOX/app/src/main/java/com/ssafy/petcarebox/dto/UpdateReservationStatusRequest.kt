package com.ssafy.petcarebox.dto

data class UpdateReservationStatusRequest(
    val id: Long,
    val status: String
)
