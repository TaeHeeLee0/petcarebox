package com.ssafy.petcarebox.dto

data class Store(
    val id: Int,
    val name: String,
    val type: String,    // HOSPITAL, SHOP
    val phone: String,
    val address: String,
    val lat: Double,
    val lng: Double,
    val openTime: String,
    val closeTime: String
)