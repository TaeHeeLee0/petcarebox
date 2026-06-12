package com.ssafy.petcarebox.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.util.Log
import com.ssafy.petcarebox.dto.User
import com.ssafy.petcarebox.dto.UserOrderDetail

private const val TAG = "UserService_싸피"

class UserDao(context: Context) : AbstractDao(context) {

    companion object {
        const val TABLE = "t_user"
        val COLUMNS = arrayOf("id", "name", "pass", "stamps")
    }

    /**
     * 로그인
     *  - 성공 : User 반환
     *  - 실패 : 빈 User( id="" ) 반환
     */
    fun login(id: String, password: String): User {
        var user = User()

        readableDatabase.use { db ->
            db.query(
                TABLE,
                COLUMNS,
                "id = ? AND pass = ?",
                arrayOf(id, password),
                null,
                null,
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    user = User(
                        id = cursor.getString(0),
                        name = cursor.getString(1),
                        pass = cursor.getString(2),
                        stamps = cursor.getInt(3)
                    )
                }
            }
        }

        Log.d(TAG, "login: result = $user")
        return user
    }

    /**
     * 아이디 중복 여부
     *  - true  : 사용 가능
     *  - false : 이미 존재
     */
    fun isAvailableId(id: String): Boolean {
        var available = true

        readableDatabase.use { db ->
            db.query(
                TABLE,
                arrayOf("id"),
                "id = ?",
                arrayOf(id),
                null,
                null,
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    available = false
                }
            }
        }

        Log.d(TAG, "isAvailableId: $id -> $available")
        return available
    }

    /**
     * 회원가입
     *  - 성공 : rowId 반환
     *  - 실패 : -1 반환
     */
    fun join(id: String, name: String, password: String): Long {
        var rowId = -1L

        writableDatabase.use { db ->
            db.beginTransaction()
            try {
                val values = ContentValues().apply {
                    put("id", id)
                    put("name", name)
                    put("pass", password)
                    put("stamps", 0)
                }

                rowId = db.insert(TABLE, null, values)
                if (rowId > 0) {
                    db.setTransactionSuccessful()
                }
            } catch (e: Exception) {
                Log.e(TAG, "join: error", e)
            } finally {
                db.endTransaction()
            }
        }

        Log.d(TAG, "join: result rowId = $rowId")
        return rowId
    }

    /**
     * 사용자 정보 조회 (MyPage 등에서 사용)
     */
    fun getUser(id: String): User {
        var user = User()

        readableDatabase.use { db ->
            db.query(
                TABLE,
                COLUMNS,
                "id = ?",
                arrayOf(id),
                null,
                null,
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    user = User(
                        id = cursor.getString(0),
                        name = cursor.getString(1),
                        pass = cursor.getString(2),
                        stamps = cursor.getInt(3)
                    )
                }
            }
        }

        Log.d(TAG, "getUser: $user")
        return user
    }

    /**
     * 특정 기간(예: 최근 6개월, 최근 1개월) 주문 내역 조회
     *  - HomeFragment / MypageFragment 에서 사용
     *
     * @param id         사용자 id
     * @param now        기준 시각 (timeMillis, 뒤쪽 경계)
     * @param before6Mon 시작 시각 (timeMillis, 앞쪽 경계)
     */
    fun getOrderList(
        id: String,
        now: Long,
        before6Mon: Long
    ): ArrayList<UserOrderDetail> {

        val list = ArrayList<UserOrderDetail>()

        // t_order(o_id, user_id, order_table, order_time, completed)
        // t_order_detail(d_id, order_id, product_id, quantity)
        // t_product(id, name, type, price, img)
        val sql = """
            SELECT  o.o_id,
                    o.order_time,
                    SUM(od.quantity)            AS sumQuantity,
                    SUM(od.quantity * p.price)  AS sumPrice,
                    p.img,
                    p.id                        AS productId,
                    p.name                      AS productName
            FROM    t_order o
                    JOIN t_order_detail od ON o.o_id = od.order_id
                    JOIN t_product      p  ON od.product_id = p.id
            WHERE   o.user_id = ?
            AND     o.order_time BETWEEN ? AND ?
            GROUP BY o.o_id
        """.trimIndent()

        readableDatabase.use { db ->
            db.rawQuery(
                sql,
                arrayOf(id, before6Mon.toString(), now.toString())
            ).use { cursor: Cursor ->
                if (cursor.moveToFirst()) {
                    do {
                        val orderId = cursor.getInt(0)
                        val orderTime = cursor.getLong(1)
                        val sumQuantity = cursor.getInt(2)
                        val sumPrice = cursor.getInt(3)
                        val img = cursor.getString(4)
                        val productId = cursor.getInt(5)
                        val productName = cursor.getString(6)

                        list.add(
                            UserOrderDetail(
                                orderId = orderId,
                                orderDate = orderTime,
                                sumQuantity = sumQuantity,
                                sumPrice = sumPrice,
                                img = img,
                                productId = productId,
                                productName = productName
                            )
                        )
                    } while (cursor.moveToNext())
                }
            }
        }

        Log.d(TAG, "getOrderList: size = ${list.size}")
        return list
    }

    /**
     * 스탬프 적립 (주문 시 호출할 수 있음)
     */
    fun addStamps(userId: String, quantity: Int) {
        writableDatabase.use { db ->
            db.execSQL(
                "UPDATE t_user SET stamps = stamps + ? WHERE id = ?",
                arrayOf(quantity, userId)
            )
        }
        Log.d(TAG, "addStamps: user=$userId, quantity=$quantity")
    }
}
