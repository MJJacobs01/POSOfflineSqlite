package com.lupawktu.possqlite.productcategory

/**
 * Legacy product-row holder (the `product` table).
 *
 * Phase-02: converted from Java. JavaBean → Kotlin data class with nullable
 * properties; same Java getters/setters and legacy field names preserved.
 * Only [PCProses] references this class (verified by grep), and it is not
 * even used there yet (the product CRUD UI is a later phase).
 */
data class ProductModel(
    var id_product: String? = null,
    var id_category: String? = null,
    var id_store: String? = null,
    var create_at: String? = null,
)
