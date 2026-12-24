package com.lupawktu.possqlite.db

import android.content.ContentValues
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Locks DBApps behaviour: the "dbPos" v1 database creates all eight legacy
 * tables, and the (typo-tolerated) category schema is actually usable.
 *
 * Robolectric runs the real native SQLite engine against a temp-directory
 * database file (phase-02 gotcha: never :memory: across connections).
 * onUpgrade is not exercised here — with version 1 there is no older schema
 * to upgrade from; the drop-and-recreate path is unchanged from the Java
 * original and reviewed line-by-line in the conversion.
 */
@RunWith(RobolectricTestRunner::class)
class DBAppsTest {

    @Test
    fun `onCreate creates all eight legacy tables`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = DBApps(context).writableDatabase

        val cursor = db.rawQuery(
            "select name from sqlite_master where type = 'table'", null,
        )
        val names = mutableListOf<String>()
        while (cursor.moveToNext()) names.add(cursor.getString(0))
        cursor.close()

        assertTrue(
            "missing tables, found: $names",
            names.containsAll(
                listOf(
                    "user", "order_product", "store", "store_detail",
                    "category", "product", "product_detail", "order_detail",
                ),
            ),
        )
    }

    @Test
    fun `the category table accepts inserts despite the primary_text typo`() {
        // The typo'd column declaration ("id_category text primary_text") is
        // tolerated by SQLite — inserting proves the schema is usable
        // end-to-end, which is all the legacy app relies on.
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = DBApps(context).writableDatabase
        db.insert(
            TableClass.category, null,
            ContentValues().apply {
                put("id_category", "C-typo-check")
                put("id_store", "STORE-typo-check")
                put("name", "Fruits")
            },
        )

        val cursor = db.rawQuery(
            "select count(*) from category where id_category = ?",
            arrayOf("C-typo-check"),
        )
        cursor.moveToFirst()
        assertEquals(1, cursor.getInt(0))
        cursor.close()
    }
}
