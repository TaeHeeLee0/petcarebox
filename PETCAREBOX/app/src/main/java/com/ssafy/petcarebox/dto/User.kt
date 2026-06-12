package com.ssafy.petcarebox.dto

import java.io.Serializable

data class User(
    val id: String,
    val name: String,
    val pass: String,
    val stamps: Int,
    // ✅ [수정] 펫 이름과 종류(petType)를 모두 추가해야 합니다.
    val petName: String = "",
    val petType: String = "dog",
    val petHealthIssue: String = "",
    val stampList: ArrayList<Stamp> = ArrayList()
) {
    // ✅ [수정] 기본 생성자도 필드 개수에 맞춰야 에러가 안 납니다.
    constructor() : this("", "", "", 0, "", "dog", "", ArrayList())
}