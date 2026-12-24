package com.lupawktu.possqlite.store

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.lupawktu.possqlite.FakeResponseView
import com.lupawktu.possqlite.PublicMethod.SetDefaultStore
import com.lupawktu.possqlite.db.DBApps
import com.lupawktu.possqlite.db.TableClass
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Phase-02 spec: "StoreProses: createNewStore + displayStore round-trip;
 * checkStore counts." (checkStore itself lives on UserProses and is covered
 * in UserProsesTest.)
 *
 * Also locks two legacy quirks preserved behaviour-identically:
 *  - id_store = "STORE-" + millis parsed from a SECOND-granularity dateNow,
 *    so two stores created within the same second collide on the store table's
 *    PRIMARY KEY. Probe-verified: SQLiteDatabase.insert() (not insertOrThrow)
 *    returns -1 silently, insertStoreData ignores it, and the flow continues —
 *    the detail row IS inserted (no PK on id_store there), the default store
 *    repoints at the colliding id, and displayStore's join then surfaces BOTH
 *    details. A silent data-shape corruption, locked in here, fixed (deliberately)
 *    in a later phase.
 *  - displayStore appends into the caller's list and hands that same list to
 *    the success callback.
 */
@RunWith(RobolectricTestRunner::class)
class StoreProsesTest {

    private lateinit var context: Context
    private lateinit var db: DBApps
    private lateinit var view: FakeResponseView

    private val username = "st-${System.currentTimeMillis()}"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = DBApps(context)
        view = FakeResponseView()
        // createNewStore writes the default store into the shared "Sesi"
        // prefs — start (and end) clean so other test classes are unaffected.
        context.getSharedPreferences("Sesi", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @After
    fun tearDown() {
        val writable = db.writableDatabase
        writable.delete(
            TableClass.store_detail,
            "id_store IN (select id_store from ${TableClass.store} where username = ?)",
            arrayOf(username),
        )
        writable.delete(TableClass.store, "username = ?", arrayOf(username))
        writable.close()
        context.getSharedPreferences("Sesi", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    private fun createStore(name: String, dateNow: String) {
        StoreProses(view).createNewStore(
            name, "description of $name", "address of $name", username, db, dateNow,
            SetDefaultStore(context),
        )
    }

    private fun queryStoreIds(): List<String> {
        val cursor = db.readableDatabase.rawQuery(
            "select id_store from ${TableClass.store} where username = ?", arrayOf(username),
        )
        val ids = mutableListOf<String>()
        while (cursor.moveToNext()) ids.add(cursor.getString(0))
        cursor.close()
        return ids
    }

    @Test
    fun `createNewStore writes store and detail rows, sets the default store and reports success`() {
        val dateNow = "2020-01-01 10:00:00"
        createStore("My Store", dateNow)

        assertEquals(1, view.successCount)
        assertNull(view.failureModel)
        val model = view.successModel!!
        assertEquals(200, model.code)
        assertEquals("success", model.pesan)
        assertNull(model.data)

        val ids = queryStoreIds()
        assertEquals(1, ids.size)
        val idStore = ids[0]
        assertTrue("expected STORE- prefix, got $idStore", idStore.startsWith("STORE-"))

        // store row
        val storeCursor = db.readableDatabase.rawQuery(
            "select username, create_at from ${TableClass.store} where id_store = ?",
            arrayOf(idStore),
        )
        storeCursor.moveToFirst()
        assertEquals(username, storeCursor.getString(0))
        assertEquals(dateNow, storeCursor.getString(1))
        storeCursor.close()

        // store_detail row
        val detailCursor = db.readableDatabase.rawQuery(
            "select name, address, description, latitude, longitude, image " +
                "from ${TableClass.store_detail} where id_store = ?",
            arrayOf(idStore),
        )
        detailCursor.moveToFirst()
        assertEquals("My Store", detailCursor.getString(0))
        assertEquals("address of My Store", detailCursor.getString(1))
        assertEquals("description of My Store", detailCursor.getString(2))
        assertEquals("0", detailCursor.getString(3))
        assertEquals("0", detailCursor.getString(4))
        assertNull(detailCursor.getBlob(5))
        detailCursor.close()

        // default-store prefs point at the new store
        val setDefault = SetDefaultStore(context)
        assertTrue(setDefault.isLoggedIn())
        assertEquals(idStore, setDefault.getDefaultStore()[SetDefaultStore.KEY_ID])
        assertEquals("My Store", setDefault.getDefaultStore()[SetDefaultStore.KEY_NAME])
    }

    @Test
    fun `two stores for one user round-trip through displayStore`() {
        createStore("Store A", "2020-01-01 10:00:00")
        createStore("Store B", "2020-01-01 10:00:01")
        assertEquals(2, queryStoreIds().size)

        val data = arrayListOf<StoreDetailModel>()
        val displayView = FakeResponseView()
        StoreProses(displayView).displayStore(data, db, username)

        assertEquals(1, displayView.successCount)
        assertNull(displayView.failureModel)
        val model = displayView.successModel!!
        assertEquals(200, model.code)
        assertEquals("success", model.pesan)
        assertTrue("the callback data must be the caller's list", model.data === data)

        assertEquals(2, data.size)
        val a = data.first { it.name == "Store A" }
        assertEquals("address of Store A", a.address)
        assertEquals("description of Store A", a.descripition)
        assertEquals("0", a.latitude)
        assertEquals("0", a.longitude)
        assertNull(a.image)
        val b = data.first { it.name == "Store B" }
        assertEquals("address of Store B", b.address)
        assertEquals("description of Store B", b.descripition)

        // the most recent createNewStore set the default store
        assertEquals(
            b.id_store,
            SetDefaultStore(context).getDefaultStore()[SetDefaultStore.KEY_ID],
        )
    }

    @Test
    fun `displayStore with no stores reports the 422 failure`() {
        val data = arrayListOf<StoreDetailModel>()
        StoreProses(view).displayStore(data, db, "nobody-$username")

        assertEquals(1, view.failureCount)
        val model = view.failureModel!!
        assertEquals(422, model.code)
        assertEquals("data not found.", model.pesan)
        assertNull(model.data)
        assertTrue(data.isEmpty())
    }

    @Test
    fun `creating two stores within the same second collides silently — legacy bug locked in`() {
        // id_store = "STORE-" + millis parsed from a SECOND-granularity
        // dateNow → two stores created in the same second produce the same
        // PRIMARY KEY. Probe-verified legacy behaviour: insert() returns -1
        // silently (no throw), the result is ignored, and everything after
        // it in createNewStore still runs.
        createStore("First", "2020-01-01 10:00:00")

        val thrown = runCatching {
            createStore("Second", "2020-01-01 10:00:00")
        }.exceptionOrNull()
        assertNull("legacy insert() fails silently on PK collision — no exception expected", thrown)

        // store table: still exactly one row...
        val ids = queryStoreIds()
        assertEquals(1, ids.size)

        // ...but store_detail picked up a SECOND row under the same id_store
        // (no PK/constraint there), so the join in displayStore now surfaces
        // both stores.
        val details = db.readableDatabase.rawQuery(
            "select name from ${TableClass.store_detail} where id_store = ? order by id_detail_store",
            arrayOf(ids[0]),
        )
        val detailNames = mutableListOf<String>()
        while (details.moveToNext()) detailNames.add(details.getString(0))
        details.close()
        assertEquals(listOf("First", "Second"), detailNames)

        // The default store repointed at the colliding id (name = last write).
        val setDefault = SetDefaultStore(context)
        assertEquals(ids[0], setDefault.getDefaultStore()[SetDefaultStore.KEY_ID])
        assertEquals("Second", setDefault.getDefaultStore()[SetDefaultStore.KEY_NAME])

        // displayStore's join multiplies the single store row across both
        // detail rows — the caller sees two "stores" sharing one id.
        val data = arrayListOf<StoreDetailModel>()
        val displayView = FakeResponseView()
        StoreProses(displayView).displayStore(data, db, username)
        assertEquals(1, displayView.successCount)
        assertEquals(2, data.size)
        assertEquals(setOf("First", "Second"), data.map { it.name }.toSet())
        assertEquals(1, data.map { it.id_store }.toSet().size)
    }
}
