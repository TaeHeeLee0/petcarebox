package com.ssafy.petcarebox.dto

data class Comment(
    val id: Long = 0,
    val userId: String,
    val productId: Long,
    val rating: Double,
    val comment: String?,
    val createdAt: Long,
    val updatedAt: Long?
)
