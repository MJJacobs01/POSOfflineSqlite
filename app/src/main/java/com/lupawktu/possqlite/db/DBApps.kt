package com.lupawktu.possqlite.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Legacy SQLiteOpenHelper: database file "dbPos", version 1, eight tables.
 *
 * Phase-02: converted from Java, behaviour-identical — same db name/version,
 * same create order in onCreate, same drop-and-recreate order in onUpgrade.
 * (onUpgrade is never exercised in practice: the app has only ever shipped
 * version 1.)
 */
class DBApps(context: Context) : SQLiteOpenHelper(context, "dbPos", null, 1) {

    private val tableClass = TableClass()

    override fun onCreate(sqLiteDatabase: SQLiteDatabase) {
        sqLiteDatabase.execSQL(tableClass.tbUserCreate)
        sqLiteDatabase.execSQL(tableClass.tbStoreCreate)
        sqLiteDatabase.execSQL(tableClass.tbDetailStoreCreate)
        sqLiteDatabase.execSQL(tableClass.tbOrderCreate)
        sqLiteDatabase.execSQL(tableClass.tbOrderDetailCreate)
        sqLiteDatabase.execSQL(tableClass.tbCategoryProductCreate)
        sqLiteDatabase.execSQL(tableClass.tbProductCreate)
        sqLiteDatabase.execSQL(tableClass.tbDetailProduct)
    }

    override fun onUpgrade(sqLiteDatabase: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        sqLiteDatabase.execSQL(tableClass.tbUserDelete)
        sqLiteDatabase.execSQL(tableClass.tbOrderDelete)
        sqLiteDatabase.execSQL(tableClass.tbProductDelete)
        sqLiteDatabase.execSQL(tableClass.tbOrderDetailDelete)
        sqLiteDatabase.execSQL(tableClass.tbCategoryProductDelete)
        sqLiteDatabase.execSQL(tableClass.tbStoreDelete)
        sqLiteDatabase.execSQL(tableClass.tbDetailStoreDelete)
        sqLiteDatabase.execSQL(tableClass.tbDetailProductDelete)
        onCreate(sqLiteDatabase)
    }
}
