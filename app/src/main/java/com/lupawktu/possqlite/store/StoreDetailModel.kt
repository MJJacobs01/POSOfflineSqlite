package com.lupawktu.possqlite.store

/**
 * Legacy store-detail-row holder (the `store_detail` table).
 *
 * Phase-02: converted from Java. JavaBean → Kotlin data class with nullable
 * properties; same Java getters/setters and legacy field names preserved for
 * interop. Note the legacy `descripition` misspelling is kept AS-IS — it is
 * the JavaBean property behind getDescripition()/setDescripition(), used by
 * [StoreProses] for the `description` column, and read by the Java
 * DisplayStoreAdapter (unchanged until phase 03).
 *
 * Java UI (DisplayStore/DisplayStoreAdapter) only reads getName() and uses
 * this type as a list element — it never constructs instances, so the data
 * class shape is safe.
 */
data class StoreDetailModel(
    var id_store: String? = null,
    var name: String? = null,
    var address: String? = null,
    var descripition: String? = null,
    var latitude: String? = null,
    var longitude: String? = null,
    var image: ByteArray? = null,
)
