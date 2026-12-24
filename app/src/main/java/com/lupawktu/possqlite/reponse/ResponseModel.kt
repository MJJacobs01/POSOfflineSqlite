package com.lupawktu.possqlite.reponse

/**
 * Legacy response payload (data / pesan / code).
 *
 * Phase-02: converted from Java. `data` was a RAW java.util.ArrayList in
 * Java; Kotlin cannot express raw types, so it becomes `ArrayList<*>?` —
 * Java callers see `ArrayList<?>`. The three Java UI call sites that pass
 * this into a typed `ArrayList<X>` parameter (DisplayStore, FragmentCategory
 * x2) gained an explicit cast (interview decision 2026-12-24); erasure makes
 * those casts no-ops, so runtime behaviour is unchanged.
 *
 * Getters/setters keep their legacy names (getPesan/setPesan/getCode/...)
 * via Kotlin properties for Java interop.
 */
class ResponseModel {
    var data: ArrayList<*>? = null
    var pesan: String? = null
    var code: Int = 0
}
