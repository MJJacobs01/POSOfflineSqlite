package com.lupawktu.possqlite.productcategory

import android.content.ContentValues
import android.util.Log
import com.lupawktu.possqlite.PublicMethod.GetDateNow
import com.lupawktu.possqlite.PublicMethod.GetTimeMiliSecond
import com.lupawktu.possqlite.db.DBApps
import com.lupawktu.possqlite.db.TableClass
import com.lupawktu.possqlite.reponse.ResponseModel
import com.lupawktu.possqlite.reponse.ResponseView

/**
 * Legacy product-category CRUD logic.
 *
 * Phase-02: converted from Java, behaviour-identical — same SQL, same
 * "C-" + millis id scheme, same ResponseView flow with the same pesan
 * strings and codes, same Log tag ("Count").
 *
 * Conversion notes (behaviour-identical, no restructuring):
 *  - The legacy private fields `model` / `categoryModel` became method
 *    locals. The `productModel` / `productDetailModel` fields were declared
 *    but NEVER used (dead legacy fields) → dropped; private and unused, so
 *    no behaviour change.
 *  - Nullability mirrors the real callers (ProductCategory / FragmentCategory,
 *    still Java): `name` comes from an EditText (never null), while
 *    `id_store` / `id_category` come from HashMap.get() / model getters and
 *    CAN be null — legacy passed those through to SQL as NULL (matching
 *    nothing), so those parameters stay nullable instead of using `!!`.
 *  - Legacy quirks kept AS-IS (locked in by PCProsesTest):
 *    1. saveCategory's failure branch delivers the 422 through view.SUCCESS()
 *       (not failure()) — unreachable because addCategory always returns true.
 *    2. addCategory/editCategory/deleteCategory ignore the DB result and
 *       always return true — a failed/absent update or delete still reports
 *       success.
 */
class PCProses(private val view: ResponseView) {

    fun saveCategory(name: String, id_store: String?, dbApps: DBApps) {
        // Legacy calls GetDateNow.getDateNow() twice (id + create_at); kept —
        // the two calls can straddle a second boundary, exactly as before.
        val idCategory = "C-" + GetTimeMiliSecond().timeMiliSecond(GetDateNow.getDateNow())
        val categoryModel = CategoryModel(
            id_category = idCategory,
            id_store = id_store,
            name = name,
            create_at = GetDateNow.getDateNow(),
        )
        val hasSave = addCategory(categoryModel, dbApps)
        val model = ResponseModel()
        if (hasSave) {
            model.code = 200
            model.data = null
            model.pesan = "success"
            view.success(model)
        } else {
            // Legacy bug, preserved: the FAILURE branch delivers a 422 via
            // view.success() — not view.failure(). Unreachable in practice
            // (addCategory always returns true).
            model.code = 422
            model.data = null
            model.pesan = "add category failed."
            view.success(model)
        }
    }

    private fun addCategory(categoryModel: CategoryModel, dbApps: DBApps): Boolean {
        val db = dbApps.writableDatabase
        val values = ContentValues()
        values.put("id_category", categoryModel.id_category)
        values.put("id_store", categoryModel.id_store)
        values.put("name", categoryModel.name)
        values.put("create_at", categoryModel.create_at)
        // Legacy: insert result ignored — always reports success (quirk #2).
        db.insert(TableClass.category, null, values)
        return true
    }

    fun showCategory(data: ArrayList<CategoryModel>, id_store: String?, dbApps: DBApps) {
        val db = dbApps.readableDatabase
        val sqlQuery = "select * from " + TableClass.category + " " +
            "where id_store =?"
        val detailData = db.rawQuery(sqlQuery, arrayOf(id_store))
        Log.e("Count", detailData.count.toString())
        val model = ResponseModel()
        if (detailData.count > 0) {
            detailData.moveToFirst()
            while (!detailData.isAfterLast) {
                val categoryModel = CategoryModel(
                    id_category = detailData.getString(detailData.getColumnIndex("id_category")),
                    id_store = detailData.getString(detailData.getColumnIndex("id_store")),
                    name = detailData.getString(detailData.getColumnIndex("name")),
                    create_at = detailData.getString(detailData.getColumnIndex("create_at")),
                )
                data.add(categoryModel)
                detailData.moveToNext()
            }
            detailData.close()
            model.code = 200
            model.data = data
            model.pesan = "success"
            view.success(model)
        } else {
            model.code = 422
            model.data = null
            model.pesan = "No data category."
            view.failure(model)
        }
    }

    fun editCategory(id_category: String?, name: String, dbApps: DBApps): Boolean {
        val db = dbApps.writableDatabase
        val values = ContentValues()
        values.put("name", name)
        // Legacy: update result ignored — always true even when id_category
        // matches nothing (e.g. is null).
        db.update(TableClass.category, values, "id_category=?", arrayOf(id_category))
        return true
    }

    fun deleteCategory(id_category: String?, dbApps: DBApps): Boolean {
        val db = dbApps.writableDatabase
        // Legacy: delete result ignored — always true (quirk #2).
        db.delete(TableClass.category, "id_category=?", arrayOf(id_category))
        return true
    }
}
