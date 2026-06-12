package com.ssafy.petcarebox.dto

data class CommentCreateRequest(
    val userId: String,
    val rating: Double,
    val comment: String?
)
