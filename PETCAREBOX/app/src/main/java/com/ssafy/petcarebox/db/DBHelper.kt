package com.ssafy.petcarebox.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

private const val TAG = "DBHelper_싸피"

/**
 * smartstore.db
 *
 * 테이블 목록
 *  - t_user        : 회원
 *  - t_product     : 상품(펫용품)
 *  - t_order       : 주문
 *  - t_order_detail: 주문 상세
 *  - t_stamp       : 스탬프(적립 이력)
 *  - t_comment     : 상품 리뷰
 */
class DBHelper(val ctx: Context) :
    SQLiteOpenHelper(ctx, "smartstore.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        Log.d(TAG, "onCreate: create tables")

        // 1. 회원 테이블
        db.execSQL(
            """
            CREATE TABLE t_user (
                id      TEXT PRIMARY KEY,
                name    TEXT NOT NULL,
                pass    TEXT NOT NULL,
                stamps  INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )

        // 2. 상품(펫용품) 테이블
        db.execSQL(
            """
            CREATE TABLE t_product (
                id      INTEGER PRIMARY KEY AUTOINCREMENT,
                name    TEXT NOT NULL,
                type    TEXT NOT NULL,
                price   INTEGER NOT NULL,
                img     TEXT NOT NULL
            )
            """.trimIndent()
        )

        // 3. 주문 테이블
        db.execSQL(
            """
            CREATE TABLE t_order (
                o_id        INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id     TEXT NOT NULL,
                order_table TEXT NOT NULL,     -- 매장/택배 등
                order_time  INTEGER NOT NULL,  -- timeMillis
                completed   TEXT NOT NULL      -- 'Y' / 'N'
            )
            """.trimIndent()
        )

        // 4. 주문 상세 테이블
        db.execSQL(
            """
            CREATE TABLE t_order_detail (
                d_id        INTEGER PRIMARY KEY AUTOINCREMENT,
                order_id    INTEGER NOT NULL,
                product_id  INTEGER NOT NULL,
                quantity    INTEGER NOT NULL
            )
            """.trimIndent()
        )

        // 5. 스탬프 테이블
        db.execSQL(
            """
            CREATE TABLE t_stamp (
                id      INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id TEXT NOT NULL,
                order_id INTEGER NOT NULL,
                quantity INTEGER NOT NULL,
                used    TEXT NOT NULL
            )
            """.trimIndent()
        )

        // 6. 리뷰(댓글) 테이블
        db.execSQL(
            """
            CREATE TABLE t_comment (
                id         INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id    TEXT NOT NULL,
                product_id INTEGER NOT NULL,
                rating     REAL NOT NULL,
                comment    TEXT NOT NULL
            )
            """.trimIndent()
        )

        insertInitialData(db)
    }

    /**
     * 초기 데이터(테스트용 계정 + 상품) 삽입
     */
    private fun insertInitialData(db: SQLiteDatabase) {
        Log.d(TAG, "insertInitialData: insert default user & products")

        // 기본 유저: id=petlover / pw=1234
        db.execSQL(
            """
            INSERT INTO t_user(id, name, pass, stamps)
            VALUES('petlover', '펫케어 보호자', '1234', 0)
            """.trimIndent()
        )

        // 펫용품 기본 데이터 (이미지는 일단 기존 drawable 사용)
        db.execSQL(
            """
            INSERT INTO t_product(name, type, price, img) VALUES
            ('대형견 사료 퍼피 10kg', 'food', 88500, 'large_dog_puppy'),
            ('대형견 사료 어덜트 10kg', 'food', 90700, 'large_dog_adult'),
            ('소형견 사료 퍼피 3kg', 'food', 39900, 'small_dog_puppy'),
            ('소형견 사료 어덜트 3kg', 'food', 41800, 'small_dog_adult'),
            ('소형견 사료 시니어 3kg', 'food', 41800, 'small_dog_senior'),
            ('고양이 사료 4kg', 'food', 61500, 'cat'),
            ('고양이 사료 어덜트 3.5kg', 'food', 54800, 'cat_adult'),
            ('고양이 사료 시니어 4kg', 'food', 65500, 'cat_senior'),
            ('사슴고기 져키 10봉', 'snack', 19800, 'deer_snack'),
            ('말고기 육포 10봉', 'snack', 9920, 'horse_snack'),
            ('명태칩스 10봉', 'snack', 24800, 'pollack_snack'),
            ('소고기볼 10봉', 'snack', 19800, 'cow_snack')
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        Log.d(TAG, "onUpgrade: from $oldVersion to $newVersion")

        // 간단하게 전체 드랍 후 재생성 (관통 과제 수준에서는 충분)
        db.execSQL("DROP TABLE IF EXISTS t_comment")
        db.execSQL("DROP TABLE IF EXISTS t_stamp")
        db.execSQL("DROP TABLE IF EXISTS t_order_detail")
        db.execSQL("DROP TABLE IF EXISTS t_order")
        db.execSQL("DROP TABLE IF EXISTS t_product")
        db.execSQL("DROP TABLE IF EXISTS t_user")

        onCreate(db)
    }

    override fun onOpen(db: SQLiteDatabase?) {
        super.onOpen(db)
        Log.d(TAG, "onOpen: database ready = ${db?.isOpen}")
    }

    override fun close() {
        super.close()
        Log.d(TAG, "close: database closed")
    }
}
