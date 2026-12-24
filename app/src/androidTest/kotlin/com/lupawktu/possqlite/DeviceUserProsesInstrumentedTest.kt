package com.lupawktu.possqlite

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lupawktu.possqlite.db.DBApps
import com.lupawktu.possqlite.reponse.ResponseModel
import com.lupawktu.possqlite.reponse.ResponseView
import com.lupawktu.possqlite.user.UserProses
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Device-side SQLite verification (phase-02 interview decision #4): the same
 * DBApps + UserProses paths the Robolectric suite covers, but against REAL
 * device SQLite (not the Robolectric shadow), to prove the Kotlin conversion
 * behaves identically on a real database engine.
 *
 * Covers: DB creation (onCreate → tables), user insert, duplicate-username
 * behaviour, and the login check (correct / wrong password).
 *
 * CORRECTION to the interview note (which assumed a duplicate "throws
 * SQLiteConstraintException"): a probe on the Robolectric SQLite proved
 * SQLiteDatabase.insert() — which UserProses uses, NOT insertOrThrow() —
 * returns -1 SILENTLY on a PRIMARY KEY conflict and throws nothing. So a
 * duplicate username is a SILENT FALSE SUCCESS: insertDataUser ignores the
 * -1, reports "Registration Success.", the duplicate row is dropped and the
 * first user stays intact. That real behaviour is what this test locks in
 * (behaviour-identical rule — do not "fix" it). Mirrors UserProsesTest.
 */
@RunWith(AndroidJUnit4::class)
class DeviceUserProsesInstrumentedTest {

    private val context: Context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    private var db: DBApps? = null

    /** Hand-written fake (no mocks — project rule). */
    private class FakeView : ResponseView {
        var successCount = 0
        var failureCount = 0
        var lastModel: ResponseModel? = null
        override fun success(model: ResponseModel) {
            successCount++
            lastModel = model
        }

        override fun failure(model: ResponseModel) {
            failureCount++
            lastModel = model
        }
    }

    @Before
    fun clearDatabase() {
        // Deterministic fresh start on the real device DB.
        context.deleteDatabase("dbPos")
    }

    @After
    fun closeDatabase() {
        db?.close()
        db = null
    }

    @Test
    fun createDb_insert_duplicateSilent_loginCheck() {
        db = DBApps(context)
        val writable = db!!.writableDatabase // triggers onCreate → the 8 tables

        // --- create DB: the user table exists (onCreate ran) ---
        val tableCursor = writable.rawQuery(
            "select count(*) from sqlite_master where type='table' and name='user'",
            null,
        )
        tableCursor.moveToFirst()
        assertEquals("onCreate must create the user table", 1, tableCursor.getInt(0))
        tableCursor.close()

        val unique = "dev${System.currentTimeMillis()}"
        val username = "${unique}u"

        // --- insert a user ---
        val view = FakeView()
        UserProses(view).SaveDataUserToDbLokal(
            username, "Dev User", "${unique}@e.com", "Password1",
            "2020-01-01 10:00:00", db!!,
        )
        assertEquals(1, view.successCount)
        assertEquals(0, view.failureCount)
        assertEquals(200, view.lastModel?.code)
        assertEquals("Registration Success.", view.lastModel?.pesan)

        // --- duplicate username: REAL behaviour is a SILENT false success ---
        // (insert() returns -1, no throw; the duplicate row is dropped; the
        // first user's row — and its password hash — stay intact.)
        val dupView = FakeView()
        UserProses(dupView).SaveDataUserToDbLokal(
            username, "Other Name", "${unique}2@e.com", "OtherPass1",
            "2020-01-01 10:00:00", db!!,
        )
        assertEquals("silent false success: success still fires on a duplicate", 1, dupView.successCount)
        assertEquals(0, dupView.failureCount)

        val countCursor = writable.rawQuery("select count(*) from user", null)
        countCursor.moveToFirst()
        assertEquals("duplicate row must be dropped — still exactly one user", 1, countCursor.getInt(0))
        countCursor.close()

        // The original password hash survived (login with it still works)...
        val loginView = FakeView()
        UserProses(loginView).checkLoginUser(username, "Password1", db!!)
        assertEquals(1, loginView.successCount)
        assertEquals(0, loginView.failureCount)

        // ...and a wrong password is rejected with the 422 failure.
        val wrongView = FakeView()
        UserProses(wrongView).checkLoginUser(username, "WrongPass", db!!)
        assertEquals(1, wrongView.failureCount)
        assertEquals(422, wrongView.lastModel?.code)
    }
}
