package com.ssafy.petcarebox.dao

import android.content.Context
import android.database.Cursor
import com.ssafy.petcarebox.dto.Comment
import com.ssafy.petcarebox.dto.Product

private const val TAG = "ProductDao_싸피"

class ProductDao(context: Context) : AbstractDao(context) {

    companion object {
        // 상품 테이블
        const val TABLE = "t_product"
        val COLUMNS = arrayOf("id", "name", "type", "price", "img")

        // 댓글 테이블
        const val COMMENT_TABLE = "t_comment"
        val COMMENT_COLUMNS = arrayOf("id", "user_id", "product_id", "rating", "comment")
    }

    /** 전체 상품 목록 조회 */
    fun getProductList(): List<Product> {
        val list = arrayListOf<Product>()

        readableDatabase.use { db ->
            db.query(
                TABLE,
                COLUMNS,
                null,
                null,
                null,
                null,
                "id ASC"
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    do {
                        list.add(
                            Product(
                                id = cursor.getInt(0),
                                name = cursor.getString(1),
                                type = cursor.getString(2),
                                price = cursor.getInt(3),
                                img = cursor.getString(4)
                            )
                        )
                    } while (cursor.moveToNext())
                }
            }
        }

        return list
    }

    /** 상품 1개 조회 (댓글 제외 버전) */
    fun getProduct(id: Int): Product {
        var product = Product()

        readableDatabase.use { db ->
            db.query(
                TABLE,
                COLUMNS,
                "id = ?",
                arrayOf(id.toString()),
                null,
                null,
                null
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    product = Product(
                        id = cursor.getInt(0),
                        name = cursor.getString(1),
                        type = cursor.getString(2),
                        price = cursor.getInt(3),
                        img = cursor.getString(4)
                    )
                }
            }
        }

        return product
    }

    /** 상품 1개 + 해당 상품에 달린 댓글까지 모두 조회 */
//    fun getProductWithComments(productId: Int): Product {
//        // 1) 우선 상품 정보부터 채우고
//        val product = getProduct(productId)
//
//        // 2) 댓글 목록 붙이기
//        readableDatabase.use { db ->
//            db.query(
//                COMMENT_TABLE,
//                COMMENT_COLUMNS,
//                "product_id = ?",
//                arrayOf(productId.toString()),
//                null,
//                null,
//                "id DESC"   // 최신 댓글 먼저 보고 싶으면 DESC
//            ).use { cursor: Cursor ->
//                if (cursor.moveToFirst()) {
//                    do {
//                        product.comment.add(
//                            Comment(
//                                id = cursor.getInt(0),
//                                userId = cursor.getString(1),
//                                productId = cursor.getInt(2),
//                                rating = cursor.getFloat(3),
//                                comment = cursor.getString(4)
//                            )
//                        )
//                    } while (cursor.moveToNext())
//                }
//            }
//        }
//
//        return product
//    }
}
