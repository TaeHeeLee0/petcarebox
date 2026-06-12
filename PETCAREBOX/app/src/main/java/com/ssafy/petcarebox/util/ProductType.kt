package com.ssafy.petcarebox.util

enum class ProductType(val dbValue: String, val label: String) {
    ALL("all", "전체"),
    FOOD("food", "사료"),
    SNACK("snack", "간식"),
    DAILY("daily", "용품"),
    SUPPLEMENT("supplement", "영양제");

    companion object {
        fun fromDb(value: String?): ProductType {
            if (value.isNullOrBlank()) return ALL
            return entries.firstOrNull { it.dbValue.equals(value, ignoreCase = true) } ?: ALL
        }
    }
}
