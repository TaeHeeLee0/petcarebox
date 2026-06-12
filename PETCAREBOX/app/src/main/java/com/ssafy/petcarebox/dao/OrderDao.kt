package com.ssafy.petcarebox.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.util.Log
import com.ssafy.petcarebox.dto.Order
import com.ssafy.petcarebox.dto.OrderDetail

private const val TAG = "OrderService_싸피"

class OrderDao(context: Context) : AbstractDao(context) {

    companion object {
        const val TABLE = "t_order"
        val COLUMNS = arrayOf("o_id", "user_id", "order_table", "order_time", "completed")

        const val DETAIL_TABLE = "t_order_detail"
        val DETAIL_COLUMNS = arrayOf("d_id", "order_id", "product_id", "quantity")

        const val STAMP_TABLE = "t_stamp"
        val STAMP_COLUMNS = arrayOf("id", "user_id", "order_id", "quantity", "used")
    }

    /**
     * 주문번호에 해당하는 주문 + 주문 상세 + 상품 정보까지 한 번에 조회
     *  - MypageOrderDetailFragment 에서 사용
     */
    fun getOrderWithDetails(orderId: Int): Order {
        var order = Order()

        readableDatabase.use { db ->
            // 1) 주문 기본 정보
            db.query(
                TABLE,
                COLUMNS,
                "o_id = ?",
                arrayOf(orderId.toString()),
                null,
                null,
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    order = Order(
                        id = cursor.getInt(0),
                        userId = cursor.getString(1),
                        orderTable = cursor.getString(2),
                        orderTime = cursor.getLong(3),
                        completed = cursor.getString(4)
                    )
                }
            }

            if (order.id == 0) {
                Log.w(TAG, "getOrderWithDetails: no order found id=$orderId")
                return order
            }

            // 2) 주문 상세 + 상품 정보 join
            val sql = """
                SELECT  od.d_id,
                        od.order_id,
                        od.product_id,
                        od.quantity,
                        p.price,
                        p.img,
                        p.name,
                        p.type
                FROM    t_order_detail od
                        JOIN t_product p 
                            ON od.product_id = p.id
                WHERE   od.order_id = ?
            """.trimIndent()

            db.rawQuery(sql, arrayOf(orderId.toString())).use { cursor: Cursor ->
                var totalQty = 0
                var totalPrice = 0
                var topName = ""
                var topImg = ""

                if (cursor.moveToFirst()) {
                    do {
                        val detailId = cursor.getInt(0)
                        val oId = cursor.getInt(1)
                        val productId = cursor.getInt(2)
                        val quantity = cursor.getInt(3)
                        val unitPrice = cursor.getInt(4)
                        val img = cursor.getString(5)
                        val name = cursor.getString(6)
                        val type = cursor.getString(7)

                        val detail = OrderDetail(
                            id = detailId,
                            orderId = oId,
                            productId = productId,
                            quantity = quantity
                        ).apply {
                            this.unitPrice = unitPrice
                            this.img = img
                            this.productName = name
                            this.productType = type
                        }

                        order.details.add(detail)

                        totalQty += quantity
                        totalPrice += quantity * unitPrice

                        if (topName.isEmpty()) {
                            topName = name
                            topImg = img
                        }
                    } while (cursor.moveToNext())
                }

                order.totalQnanty = totalQty
                order.totalPrice = totalPrice
                order.topProductName = topName
                order.topImg = topImg
            }
        }

        Log.d(TAG, "getOrderWithDetails: order=$order")
        return order
    }

    /**
     * 주문 생성
     *  - ShoppingListFragment 에서 사용
     *  - 1) t_order 에 주문 행 추가
     *  - 2) t_order_detail 에 상세 행들 추가
     *  - 3) t_stamp 에 스탬프 적립 + t_user.stamps 업데이트
     */
    fun makeOrder(order: Order) {
        writableDatabase.use { db ->
            db.beginTransaction()
            try {
                val now = System.currentTimeMillis()

                // 1. t_order insert
                val orderValues = ContentValues().apply {
                    put("user_id", order.userId)
                    put("order_table", order.orderTable)   // "SHOP", "DELIVERY" 등
                    put("order_time", now)
                    put("completed", "N")
                }

                val orderId = db.insert(TABLE, null, orderValues)
                if (orderId <= 0) {
                    throw RuntimeException("makeOrder: order insert failed")
                }

                var totalQuantity = 0

                // 2. t_order_detail insert
                for (detail in order.details) {
                    val detailValues = ContentValues().apply {
                        put("order_id", orderId.toInt())
                        put("product_id", detail.productId)
                        put("quantity", detail.quantity)
                    }
                    val detailRowId = db.insert(DETAIL_TABLE, null, detailValues)
                    if (detailRowId <= 0) {
                        throw RuntimeException("makeOrder: order_detail insert failed")
                    }
                    totalQuantity += detail.quantity
                }

                // 3. 스탬프 적립 (수량 = 총 주문 수량)
                val stampValues = ContentValues().apply {
                    put("user_id", order.userId)
                    put("order_id", orderId.toInt())
                    put("quantity", totalQuantity)
                    put("used", "N")
                }
                val stampRowId = db.insert(STAMP_TABLE, null, stampValues)
                if (stampRowId <= 0) {
                    throw RuntimeException("makeOrder: stamp insert failed")
                }

                // 4. 사용자 stamps 필드 증가
                db.execSQL(
                    "UPDATE t_user SET stamps = stamps + ? WHERE id = ?",
                    arrayOf(totalQuantity, order.userId)
                )

                db.setTransactionSuccessful()
                Log.d(TAG, "makeOrder: success orderId=$orderId, totalQty=$totalQuantity")

            } catch (e: Exception) {
                Log.e(TAG, "makeOrder: 주문 실패", e)
            } finally {
                db.endTransaction()
            }
        }
    }
}
