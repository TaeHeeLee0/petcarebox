package com.ssafy.petcarebox.dto

data class Order (
    var id: Int,
    var userId: String,
    var orderTable: String,
    var orderTime: Long,
    var completed: String,
    var details: MutableList<OrderDetail> = mutableListOf() ){

        var totalQnanty:Int = 0
        var totalPrice:Int = 0
        var topProductName:String = ""
        var topImg:String = ""

    constructor():this(0,"","",-1L,"")
}
