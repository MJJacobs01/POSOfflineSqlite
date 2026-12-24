package com.lupawktu.possqlite.productcategory

/**
 * Legacy product-detail-row holder (the `product_detail` table).
 *
 * Phase-02: converted from Java. JavaBean → Kotlin data class; same Java
 * getters/setters and legacy field names preserved (price_buy/price_sell/
 * qty). Primitive fields keep their legacy zero defaults (0.0 / 0). Only
 * [PCProses] references this class (verified by grep); it is not used there
 * yet (the product CRUD UI is a later phase).
 */
data class ProductDetailModel(
    var id_product: String? = null,
    var name: String? = null,
    var price_buy: Double = 0.0,
    var price_sell: Double = 0.0,
    var qty: Int = 0,
    var description: String? = null,
    var image: ByteArray? = null,
)
