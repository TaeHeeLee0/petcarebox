package com.ssafy.petcarebox.dto

import com.google.gson.annotations.SerializedName

data class UserOrderDetail (
    val orderId : Int, // 주문번호
    val orderDate : Long, //일자
    val sumQuantity : Int,  //주문수량 함계
    val sumPrice : Int,  //합계 금액
    @SerializedName("img")
    val img: String,  //대표 주문 이미지
    val productId : Int, // 대표 주문 번호
    val productName :String //대표 주문 상품
)
