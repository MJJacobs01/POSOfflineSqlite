package com.lupawktu.possqlite.store

/**
 * Legacy store-row holder (the `store` table).
 *
 * Phase-02: converted from Java. JavaBean → Kotlin data class with nullable
 * properties; same Java getters/setters (getId_store()/setUsername() &c.)
 * and legacy field names preserved for interop. Only [StoreProses] uses it
 * (verified by grep).
 */
data class StoreModel(
    var id_store: String? = null,
    var username: String? = null,
    var create_at: String? = null,
)
