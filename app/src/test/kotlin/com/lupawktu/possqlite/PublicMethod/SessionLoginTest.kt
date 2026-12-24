package com.lupawktu.possqlite.PublicMethod

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows

/**
 * Phase-02 spec: "SessionLogin: createLoginSession -> isLoggedIn/getUserDetails
 * round-trip; logout clears; KEY_* constants."
 *
 * Runs on Robolectric so the real SharedPreferences + Intent recording
 * (ShadowApplication) are exercised. The "Sesi" prefs file is shared with
 * SetDefaultStore, so every test starts from a cleared slate.
 */
@RunWith(RobolectricTestRunner::class)
class SessionLoginTest {

    private lateinit var context: Context
    private lateinit var session: SessionLogin

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("Sesi", Context.MODE_PRIVATE)
            .edit().clear().commit()
        session = SessionLogin(context)
    }

    private fun nextStartedActivity() =
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity

    @Test
    fun `KEY constants match the legacy SharedPreferences keys`() {
        assertEquals("Username", SessionLogin.KEY_USERNAME)
        assertEquals("Token", SessionLogin.KEY_TOKEN)
    }

    @Test
    fun `before any login the session is empty and logged out`() {
        assertFalse(session.isLoggedIn())
        val details = session.getUserDetails()
        assertNull(details[SessionLogin.KEY_USERNAME])
        assertNull(details[SessionLogin.KEY_TOKEN])
    }

    @Test
    fun `createLoginSession round-trips through isLoggedIn and getUserDetails`() {
        session.createLoginSession("bob", "tok-123")
        assertTrue(session.isLoggedIn())
        val details = session.getUserDetails()
        assertEquals("bob", details[SessionLogin.KEY_USERNAME])
        assertEquals("tok-123", details[SessionLogin.KEY_TOKEN])

        // A fresh instance sees the same persisted session.
        val reloaded = SessionLogin(context)
        assertTrue(reloaded.isLoggedIn())
        assertEquals("bob", reloaded.getUserDetails()[SessionLogin.KEY_USERNAME])
    }

    @Test
    fun `the session is persisted under the legacy Sesi prefs file and IsLoggedIn key`() {
        // Locks the SharedPreferences file name and keys: behaviour-identical
        // rule means these must not drift in the Kotlin conversion.
        session.createLoginSession("bob", "tok")
        val raw = context.getSharedPreferences("Sesi", Context.MODE_PRIVATE)
        assertTrue(raw.getBoolean("IsLoggedIn", false))
        assertEquals("bob", raw.getString("Username", null))
        assertEquals("tok", raw.getString("Token", null))
    }

    @Test
    fun `logoutUser clears the session and redirects to LoginActivity`() {
        session.createLoginSession("bob", "tok")
        session.logoutUser()

        assertFalse(session.isLoggedIn())
        assertNull(session.getUserDetails()[SessionLogin.KEY_USERNAME])

        val intent = nextStartedActivity()
        assertNotNull("logoutUser must start LoginActivity", intent)
        assertEquals("com.lupawktu.possqlite.LoginActivity", intent!!.component?.className)
    }

    @Test
    fun `checkLogin redirects to LoginActivity when not logged in`() {
        session.checkLogin()
        val intent = nextStartedActivity()
        assertNotNull("checkLogin must start LoginActivity when logged out", intent)
        assertEquals("com.lupawktu.possqlite.LoginActivity", intent!!.component?.className)
    }

    @Test
    fun `checkLogin does nothing when logged in`() {
        session.createLoginSession("bob", "tok")
        session.checkLogin()
        assertNull(nextStartedActivity())
    }
}
