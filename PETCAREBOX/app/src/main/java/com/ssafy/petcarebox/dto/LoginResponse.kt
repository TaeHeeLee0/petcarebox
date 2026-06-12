package com.ssafy.petcarebox.dto

// [Android] LoginResponse.kt
data class LoginResponse(
    val id: String,
    val name: String,
    val stamps: Int,
    val petName: String?, // 추가
    val petType: String?,  // 추가
    val petHealthIssue: String?
)