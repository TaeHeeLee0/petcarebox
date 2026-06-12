package com.ssafy.petcarebox.dto

data class Pet(
    val id: Int = 0,
    val ownerId: String = "",
    val name: String = "",
    val type: String = "DOG",   // "DOG" or "CAT"
    val breed: String = "믹스",
    val age: Int = 1,
    val weight: Double = 0.0,
    val healthIssue: String = ""
)
