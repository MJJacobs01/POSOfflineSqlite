package com.lupawktu.possqlite.user

import android.content.ContentValues
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.lupawktu.possqlite.FakeResponseView
import com.lupawktu.possqlite.PublicMethod.GetDateNow
import com.lupawktu.possqlite.PublicMethod.SHA512Password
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
 * Phase-02 spec: "UserProses: SaveDataUserToDbLokal + checkLoginUser against
 * the REAL DBApps SQLiteOpenHelper on Robolectric (in-memory or temp file):
 * duplicate username rejection, wrong password, correct password."
 *
 * Interview decision (2026-12-24): the "duplicate username rejection" test
 * documents the REAL legacy behaviour. Probe-verified on Robolectric: the
 * code uses SQLiteDatabase.insert() (NOT insertOrThrow), so a username
 * PRIMARY KEY conflict makes insert() return -1 SILENTLY — no exception.
 * insertDataUser ignores that result and always returns true, so the
 * "Registration Success." callback still fires even though the duplicate
 * was dropped (first user intact). The graceful 422 path is a later phase's
 * job; here we lock the current behaviour in. The instrumented device test
 * re-verifies this against real Android SQLite.
 */
@RunWith(RobolectricTestRunner::class)
class UserProsesTest {

    private lateinit var context: Context
    private lateinit var db: DBApps
    private lateinit var view: FakeResponseView

    // Unique per test-class instance (JUnit4 creates one per test method),
    // so tests never collide even if the dbPos file survives between runs.
    private val unique = "ut-${System.currentTimeMillis()}"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = DBApps(context)
        view = FakeResponseView()
    }

    @After
    fun tearDown() {
        // Keep dbPos tidy for the other test classes sharing the file.
        val writable = db.writableDatabase
        writable.delete(
            TableClass.user, "username = ? OR username = ? OR username = ?",
            arrayOf(unique, "${unique}a", "${unique}b"),
        )
        writable.delete(TableClass.store, "username = ?", arrayOf(unique))
        writable.close()
    }

    private fun register(username: String = unique, password: String = "Password1") {
        UserProses(view).SaveDataUserToDbLokal(
            username, "Test User", "$username@test.local", password,
            GetDateNow.getDateNow()!!, db,
        )
    }

    private fun queryUser(username: String) =
        db.readableDatabase.rawQuery(
            "select name, level, create_at, password, secret_key " +
                "from ${TableClass.user} where username = ?",
            arrayOf(username),
        )

    @Test
    fun `SaveDataUserToDbLokal stores hashed credentials and reports success`() {
        val dateNow = GetDateNow.getDateNow()
        UserProses(view).SaveDataUserToDbLokal(
            unique, "Test User", "$unique@test.local", "Password1", dateNow!!, db,
        )

        assertEquals(1, view.successCount)
        assertNull(view.failureModel)
        val model = view.successModel!!
        assertEquals(200, model.code)
        assertEquals("Registration Success.", model.pesan)
        assertNull(model.data)

        val sha = SHA512Password()
        val cursor = queryUser(unique)
        assertTrue(cursor.moveToFirst())
        assertEquals("Test User", cursor.getString(0))
        assertEquals("owner", cursor.getString(1))
        assertEquals(dateNow, cursor.getString(2))
        assertEquals(sha.Hash("Password1", sha.acak()), cursor.getString(3))
        assertEquals(sha.Hash("$unique&$unique@test.local", sha.acak()), cursor.getString(4))
        cursor.close()
    }

    @Test
    fun `duplicate username silently fails but still reports success — legacy behaviour locked in`() {
        register() // first user with `unique`

        // Probe-verified: insert() returns -1 on the PK conflict instead of
        // throwing; insertDataUser ignores it, so no exception escapes.
        val thrown = runCatching {
            register(username = unique, password = "Password2")
        }.exceptionOrNull()
        assertNull(
            "legacy insert() fails silently on PK conflict — no exception expected",
            thrown,
        )

        // ...yet the caller is told "Registration Success." (silent false success).
        assertEquals(2, view.successCount)
        assertEquals(0, view.failureCount)
        assertEquals("Registration Success.", view.successModel!!.pesan)
        assertEquals(200, view.successModel!!.code)

        // But the duplicate never landed: first user intact, password unchanged.
        val sha = SHA512Password()
        val cursor = queryUser(unique)
        assertEquals(1, cursor.count)
        cursor.moveToFirst()
        assertEquals(sha.Hash("Password1", sha.acak()), cursor.getString(3))
        cursor.close()
    }

    @Test
    fun `duplicate email replaces the earlier row — legacy ON CONFLICT REPLACE locked in`() {
        // UNIQUE (email) ON CONFLICT REPLACE: a second user with the same
        // email silently DELETES the first user's row. Legacy behaviour,
        // preserved behaviour-identically; flagged for the later phases.
        val sharedEmail = "$unique-shared@test.local"
        val dateNow = GetDateNow.getDateNow()!!
        UserProses(view).SaveDataUserToDbLokal(
            "${unique}a", "A User", sharedEmail, "Password1", dateNow, db,
        )
        UserProses(view).SaveDataUserToDbLokal(
            "${unique}b", "B User", sharedEmail, "Password2", dateNow, db,
        )

        val count = db.readableDatabase.rawQuery(
            "select count(*) from ${TableClass.user} where email = ?", arrayOf(sharedEmail),
        )
        count.moveToFirst()
        assertEquals("ON CONFLICT REPLACE should leave exactly one row", 1, count.getInt(0))
        count.close()

        val survivor = db.readableDatabase.rawQuery(
            "select username from ${TableClass.user} where email = ?", arrayOf(sharedEmail),
        )
        survivor.moveToFirst()
        assertEquals("${unique}b", survivor.getString(0))
        survivor.close()
    }

    @Test
    fun `checkLoginUser accepts the correct password`() {
        register()
        val loginView = FakeResponseView()
        UserProses(loginView).checkLoginUser(unique, "Password1", db)

        assertEquals(1, loginView.successCount)
        val model = loginView.successModel!!
        assertEquals(200, model.code)
        assertEquals("1", model.pesan) // legacy: pesan carries the match count
        assertNull(model.data)
    }

    @Test
    fun `checkLoginUser rejects a wrong password with the 422 failure callback`() {
        register()
        val loginView = FakeResponseView()
        UserProses(loginView).checkLoginUser(unique, "WrongPass", db)

        assertEquals(1, loginView.failureCount)
        val model = loginView.failureModel!!
        assertEquals(422, model.code)
        assertEquals("no user 0", model.pesan)
        assertNull(model.data)
    }

    @Test
    fun `checkLoginUser rejects an unknown username`() {
        val loginView = FakeResponseView()
        UserProses(loginView).checkLoginUser("ghost-$unique", "Password1", db)

        assertEquals(1, loginView.failureCount)
        assertEquals(422, loginView.failureModel!!.code)
        assertEquals("no user 0", loginView.failureModel!!.pesan)
    }

    @Test
    fun `checkStore counts the user's stores via the user-store join`() {
        register()
        assertEquals(0, UserProses(view).checkStore(unique, db))

        db.writableDatabase.insert(
            TableClass.store, null,
            ContentValues().apply {
                put("id_store", "STORE-${unique}")
                put("username", unique)
            },
        )
        assertEquals(1, UserProses(view).checkStore(unique, db))
    }
}
