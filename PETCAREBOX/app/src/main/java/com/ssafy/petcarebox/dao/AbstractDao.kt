package com.ssafy.petcarebox.dao

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.ssafy.petcarebox.db.DBHelper

abstract class AbstractDao(val context:Context) {

    val writableDatabase: SQLiteDatabase
        get() = DBHelper(context).writableDatabase

    val readableDatabase: SQLiteDatabase
        get() = DBHelper(context).readableDatabase

}
