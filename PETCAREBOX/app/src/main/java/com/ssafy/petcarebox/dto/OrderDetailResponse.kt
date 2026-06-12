package com.ssafy.petcarebox.dto

import com.google.gson.annotations.SerializedName

data class OrderDetailResponse(
    @SerializedName("items")
    val items: List<OrderDetail>,

    // ✅ 로그 확인 결과, orderTime은 'order' 객체 안에 있습니다.
    @SerializedName("order")
    val order: OrderInfo? = null
)

// ✅ 추가: order 정보를 받기 위한 클래스
data class OrderInfo(
    @SerializedName("orderTime")
    val orderTime: Long = 0,
    @SerializedName("oid")
    val oid: Int = 0
)