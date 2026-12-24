package com.lupawktu.possqlite.db

/**
 * Legacy hand-written schema statements.
 *
 * Phase-02: converted from Java, behaviour-identical — every SQL string is
 * byte-for-byte the same, and the table-name constants stay reachable from
 * Java as `TableClass.user` &c. via companion `@JvmField` vals (UserProses,
 * StoreProses and PCProses use them in hand-written joins). The SQL-string
 * accessors keep their legacy getter names (getTbUserCreate() &c.) through
 * Kotlin properties for the same interop reason.
 *
 * TODO(phase-05): the category table declares `id_category text primary_text`
 * — a typo for `PRIMARY KEY` and a REAL schema bug (SQLite tolerates the
 * unknown token, so id_category is an ordinary column, not a key). Kept
 * AS-IS per the phase-02 behaviour-identical rule; the Room migration phase
 * (specs/plan phase-05) fixes it deliberately. Do not "fix" it here.
 */
class TableClass {

    val tbUserCreate: String = "create table if not exists " + user + "(" +
        "username text PRIMARY KEY," +
        "name text," +
        "email text," +
        "level text," +
        "create_at datetime default current_timestamp," +
        "password text," +
        "secret_key text," +
        "UNIQUE (email) ON CONFLICT REPLACE)"

    val tbStoreCreate: String = "create table if not exists " + store + "(" +
        "id_store text PRIMARY KEY," +
        "username text," +
        "create_at datetime default current_timestamp)"

    val tbDetailStoreCreate: String = "create table if not exists " + store_detail + "(" +
        "id_detail_store integer PRIMARY KEY AUTOINCREMENT," +
        "id_store text," +
        "name text," +
        "address text," +
        "latitude text," +
        "longitude text," +
        "description text," +
        "image blob)"

    // TODO(phase-05): "primary_text" is a typo for "PRIMARY KEY" — real
    // schema bug, preserved behaviour-identically (see class KDoc).
    val tbCategoryProductCreate: String = "create table if not exists " + category + "(" +
        "id_category text primary_text," +
        "id_store text," +
        "name text," +
        "create_at datetime default current_timestamp)"

    val tbProductCreate: String = "create table if not exists " + product + "(" +
        "id_product text PRIMARY KEY," +
        "id_category integer," +
        "id_store text," +
        "create_at datetime default current_timestamp)"

    val tbDetailProduct: String = "create table if not exists " + product_detail + "(" +
        "id_detail_product integer primary key AUTOINCREMENT," +
        "id_product text," +
        "name text," +
        "price_buy real," +
        "price_sell real," +
        "qty integer," +
        "description text," +
        "image blob)"

    val tbOrderCreate: String = "create table if not exists " + order + "(" +
        "id_order text PRIMARY KEY," + // generate from user+timespan
        "buyer_name text," +
        "status text," + // done, not done
        "create_at datetime default current_timestamp)"

    val tbOrderDetailCreate: String = "create table if not exists " + order_detail + "(" +
        "id_order_detail integer PRIMARY KEY AUTOINCREMENT," +
        "id_order text," +
        "id_product text," +
        "name text," +
        "price_sell real," +
        "total_price real," +
        "qty integer," +
        "create_at datetime default current_timestamp)"

    val tbUserDelete: String = "drop table if exists " + user
    val tbStoreDelete: String = "drop table if exists " + store
    val tbDetailStoreDelete: String = "drop table if exists " + store_detail
    val tbDetailProductDelete: String = "drop table if exists " + product_detail
    val tbProductDelete: String = "drop table if exists " + product
    val tbOrderDelete: String = "drop table if exists " + order
    val tbOrderDetailDelete: String = "drop table if exists " + order_detail
    val tbCategoryProductDelete: String = "drop table if exists " + category

    companion object {
        // Table-name constants — Java callers read these as static fields
        // (TableClass.user &c.); @JvmField keeps that shape. The originals
        // were mutable statics, but nothing ever writes them (verified by
        // grep), so immutable is behaviour-identical.
        @JvmField val user = "user"
        @JvmField val order = "order_product"
        @JvmField val store = "store"
        @JvmField val category = "category"
        @JvmField val order_detail = "order_detail"
        @JvmField val store_detail = "store_detail"
        @JvmField val category_detail = "category_detail"
        @JvmField val product = "product"
        @JvmField val product_detail = "product_detail"
    }
}
