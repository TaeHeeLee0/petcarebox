package com.ssafy.petcarebox.dto

data class ProductReviewSummaryResponse(
    val average: Double,
    val count: Int,
    val comments: List<Comment>
)
