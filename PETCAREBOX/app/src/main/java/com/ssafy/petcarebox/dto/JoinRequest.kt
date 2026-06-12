package com.ssafy.petcarebox.dto

data class JoinRequest(
    val id: String,
    val pass: String,
    val name: String,
    val petName: String,
    val petType: String,
    val petBreed: String, // [New] 품종 필드 추가
    val petAge: Int,
    val petWeight: Double,
    val petHealthIssue: String = ""
)