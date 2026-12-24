package com.lupawktu.possqlite.productcategory

/**
 * Legacy category-row holder (the `category` table).
 *
 * Phase-02: converted from Java. JavaBean → Kotlin data class with nullable
 * properties; same Java getters/setters and legacy field names preserved.
 * Java UI (CategoryAdapter/FragmentCategory) only reads getName() and uses
 * this as a list element — never constructs it — so the data class is safe.
 *
 * Note: the `category` table itself has a real schema bug (`primary_text`
 * typo for PRIMARY KEY) — see TableClass; the column shape here is unaffected.
 */
data class CategoryModel(
    var id_category: String? = null,
    var id_store: String? = null,
    var name: String? = null,
    var create_at: String? = null,
)
