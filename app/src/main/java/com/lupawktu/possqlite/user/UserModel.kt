package com.lupawktu.possqlite.user

/**
 * Legacy user-row holder.
 *
 * Phase-02: converted from Java. The legacy shape was a JavaBean with
 * nullable String fields + getters/setters; a Kotlin data class with
 * nullable properties generates the same Java getters/setters
 * (getUsername()/setUsername() &c.) and keeps the legacy field names
 * (create_at, secret_key) for Java interop. Only [UserProses] references
 * this class (verified by grep), so there are no external construction
 * sites to worry about.
 */
data class UserModel(
    var username: String? = null,
    var name: String? = null,
    var email: String? = null,
    var level: String? = null,
    var create_at: String? = null,
    var password: String? = null,
    var secret_key: String? = null,
)
