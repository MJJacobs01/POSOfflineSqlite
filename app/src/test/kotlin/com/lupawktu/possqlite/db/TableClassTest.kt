package com.lupawktu.possqlite.db

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Locks the legacy schema vocabulary: table-name constants (used by the
 * hand-written joins in UserProses/StoreProses/PCProses), the shape of the
 * create/drop statements, and — deliberately — the `primary_text` typo in
 * the category table (phase-02 rule: behaviour-identical; the Room migration
 * phase-05 fixes it on purpose).
 */
class TableClassTest {

    private val t = TableClass()

    @Test
    fun `table name constants match the legacy schema`() {
        assertEquals("user", TableClass.user)
        assertEquals("order_product", TableClass.order)
        assertEquals("store", TableClass.store)
        assertEquals("category", TableClass.category)
        assertEquals("order_detail", TableClass.order_detail)
        assertEquals("store_detail", TableClass.store_detail)
        assertEquals("category_detail", TableClass.category_detail)
        assertEquals("product", TableClass.product)
        assertEquals("product_detail", TableClass.product_detail)
    }

    @Test
    fun `create statements create-if-not-exists and delete statements drop-if-exists`() {
        assertTrue(t.tbUserCreate.startsWith("create table if not exists user("))
        assertTrue(t.tbStoreCreate.startsWith("create table if not exists store("))
        assertTrue(t.tbDetailStoreCreate.startsWith("create table if not exists store_detail("))
        assertTrue(t.tbOrderCreate.startsWith("create table if not exists order_product("))
        assertTrue(t.tbOrderDetailCreate.startsWith("create table if not exists order_detail("))
        assertTrue(t.tbCategoryProductCreate.startsWith("create table if not exists category("))
        assertTrue(t.tbProductCreate.startsWith("create table if not exists product("))
        assertTrue(t.tbDetailProduct.startsWith("create table if not exists product_detail("))

        assertEquals("drop table if exists user", t.tbUserDelete)
        assertEquals("drop table if exists store", t.tbStoreDelete)
        assertEquals("drop table if exists store_detail", t.tbDetailStoreDelete)
        assertEquals("drop table if exists order_product", t.tbOrderDelete)
        assertEquals("drop table if exists order_detail", t.tbOrderDetailDelete)
        assertEquals("drop table if exists category", t.tbCategoryProductDelete)
        assertEquals("drop table if exists product", t.tbProductDelete)
        assertEquals("drop table if exists product_detail", t.tbDetailProductDelete)
    }

    @Test
    fun `user table keeps its legacy column contract`() {
        // username is the PRIMARY KEY (no conflict handler — duplicates throw),
        // email is UNIQUE with ON CONFLICT REPLACE (duplicates replace the row).
        assertTrue(t.tbUserCreate.contains("username text PRIMARY KEY"))
        assertTrue(t.tbUserCreate.contains("UNIQUE (email) ON CONFLICT REPLACE"))
        assertTrue(t.tbUserCreate.contains("secret_key text"))
    }

    @Test
    fun `category id_category keeps the legacy primary_text typo — TODO phase-05`() {
        // Real schema bug: "primary_text" is not "PRIMARY KEY", so
        // id_category is an ordinary column. SQLite tolerates it, so the app
        // works; phase-02 keeps it behaviour-identical and the Room migration
        // (specs/plan phase-05) fixes it deliberately. Do NOT "fix" it here.
        assertTrue(t.tbCategoryProductCreate.contains("primary_text"))
        assertFalse(t.tbCategoryProductCreate.contains("PRIMARY KEY"))
    }
}
