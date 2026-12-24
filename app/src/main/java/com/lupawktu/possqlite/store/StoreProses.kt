package com.lupawktu.possqlite.store

import android.content.ContentValues
import android.database.Cursor
import com.lupawktu.possqlite.PublicMethod.GetTimeMiliSecond
import com.lupawktu.possqlite.PublicMethod.SetDefaultStore
import com.lupawktu.possqlite.db.DBApps
import com.lupawktu.possqlite.db.TableClass
import com.lupawktu.possqlite.reponse.ResponseModel
import com.lupawktu.possqlite.reponse.ResponseView

/**
 * Legacy store creation / display logic.
 *
 * Phase-02: converted from Java, behaviour-identical — same SQL, same
 * "STORE-" + millis id scheme, same ResponseView success/failure flow with
 * the same pesan strings and codes, same default-store write.
 *
 * Conversion notes (behaviour-identical, no restructuring):
 *  - The legacy private fields `model` / `storeModel` / `storeDetailModel`
 *    were only ever used within a single method call (private, nothing
 *    reflects on them) → they became method locals / per-iteration locals.
 *  - Parameters stay non-null: the only caller (CreateNewStore) reads
 *    EditTexts, whose getText().toString() is never null, and dateNow comes
 *    from GetDateNow.getDateNow() which always succeeds.
 *  - Legacy quirks kept AS-IS (locked in by StoreProsesTest):
 *    1. insertStoreData / insertStoreDetailData ignore insert()'s return
 *       value and always return true — an id_store collision within the same
 *       second fails SILENTLY (insert() returns -1, no exception) yet
 *       "success" still fires and a second store_detail row is written.
 *    2. displayStore appends into the CALLER's list and hands that same list
 *       to the success callback (DisplayStore relies on this).
 *    3. getDataStore's Cursor is closed on the non-empty path but LEAKED on
 *       the empty path — kept; cleanup belongs to a later phase.
 */
class StoreProses(private val view: ResponseView) {

    fun createNewStore(
        _storename: String,
        description: String,
        address: String,
        username: String,
        dbApps: DBApps,
        dateNow: String,
        setDefult: SetDefaultStore,
    ) {
        val idStore = "STORE-" + GetTimeMiliSecond().timeMiliSecond(dateNow)
        val storeModel = StoreModel(
            id_store = idStore,
            username = username,
            create_at = dateNow,
        )

        val hasInsert = insertStoreData(storeModel, dbApps)
        val model = ResponseModel()
        if (hasInsert) {
            val storeDetailModel = StoreDetailModel(
                id_store = idStore,
                name = _storename,
                address = address,
                descripition = description,
                latitude = "0",
                longitude = "0",
                image = null,
            )
            val successInsert = insertStoreDetailData(storeDetailModel, dbApps)
            if (successInsert) {
                setDefult.setDefault(idStore, _storename)
                model.data = null
                model.pesan = "success"
                model.code = 200
                view.success(model)
            } else {
                model.data = null
                model.pesan = "cannot create store"
                model.code = 400
                view.failure(model)
            }
        } else {
            model.data = null
            model.pesan = "cannot create store"
            model.code = 400
            view.failure(model)
        }
    }

    private fun insertStoreDetailData(storeDetailModel: StoreDetailModel, dbApps: DBApps): Boolean {
        val sql = dbApps.writableDatabase
        val values = ContentValues()
        values.put("id_store", storeDetailModel.id_store)
        values.put("name", storeDetailModel.name)
        values.put("address", storeDetailModel.address)
        values.put("latitude", storeDetailModel.latitude)
        values.put("longitude", storeDetailModel.longitude)
        values.put("description", storeDetailModel.descripition)
        values.put("image", storeDetailModel.image)
        // Legacy: the insert result is IGNORED — always reports success
        // (quirk #1 above).
        sql.insert(TableClass.store_detail, null, values)
        return true
    }

    private fun insertStoreData(storeModel: StoreModel, dbApps: DBApps): Boolean {
        val sql = dbApps.writableDatabase
        val values = ContentValues()
        values.put("id_store", storeModel.id_store)
        values.put("username", storeModel.username)
        values.put("create_at", storeModel.create_at)
        // Legacy: the insert result is IGNORED — always reports success
        // (quirk #1 above). This is what makes a same-second id collision
        // silent instead of throwing.
        sql.insert(TableClass.store, null, values)
        return true
    }

    fun displayStore(data: ArrayList<StoreDetailModel>, dbApps: DBApps, username: String) {
        val cursor = getDataStore(dbApps, username)
        val model = ResponseModel()
        if (cursor.count > 0) {
            cursor.moveToFirst()
            while (!cursor.isAfterLast) {
                val storeDetailModel = StoreDetailModel(
                    id_store = cursor.getString(cursor.getColumnIndex("id_store")),
                    name = cursor.getString(cursor.getColumnIndex("name")),
                    address = cursor.getString(cursor.getColumnIndex("address")),
                    descripition = cursor.getString(cursor.getColumnIndex("description")),
                    latitude = cursor.getString(cursor.getColumnIndex("latitude")),
                    longitude = cursor.getString(cursor.getColumnIndex("longitude")),
                    image = cursor.getBlob(cursor.getColumnIndex("image")),
                )
                data.add(storeDetailModel) // quirk #2: appends into the caller's list
                cursor.moveToNext()
            }
            cursor.close()
            model.data = data // quirk #2: the same list instance goes to the callback
            model.pesan = "success"
            model.code = 200
            view.success(model)
        } else {
            // Legacy: the Cursor is NOT closed on the empty path (quirk #3).
            model.data = null
            model.pesan = "data not found."
            model.code = 422
            view.failure(model)
        }
    }

    private fun getDataStore(dbApps: DBApps, username: String): Cursor {
        val db = dbApps.readableDatabase
        val sqlQuery = "" +
            "select * from " + TableClass.store + " " +
            "join " + TableClass.store_detail + " on " +
            "" + TableClass.store + ".id_store = " + TableClass.store_detail + ".id_store " +
            "where " + TableClass.store + ".username = ?"
        return db.rawQuery(sqlQuery, arrayOf(username))
    }
}
