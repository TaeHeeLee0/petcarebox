package com.ssafy.petcarebox.dto

data class FcmTokenUpsertRequest(
    val userId: String,
    val fcmToken: String
)