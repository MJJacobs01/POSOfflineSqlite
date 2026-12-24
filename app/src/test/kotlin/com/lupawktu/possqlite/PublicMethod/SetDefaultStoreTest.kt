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
 * Phase-02 spec: "SetDefaultStore: set -> get round-trip."
 *
 * SetDefaultStore shares the "Sesi" SharedPreferences file with SessionLogin
 * (legacy design) — its logoutUser() therefore also wipes the login session.
 * That quirk is locked in below; it is preserved behaviour-identically in the
 * Kotlin conversion (no caller uses logoutUser).
 */
@RunWith(RobolectricTestRunner::class)
class SetDefaultStoreTest {

    private lateinit var context: Context
    private lateinit var setDefault: SetDefaultStore

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences("Sesi", Context.MODE_PRIVATE)
            .edit().clear().commit()
        setDefault = SetDefaultStore(context)
    }

    private fun nextStartedActivity() =
        Shadows.shadowOf(RuntimeEnvironment.getApplication()).nextStartedActivity

    @Test
    fun `KEY constants match the legacy SharedPreferences keys`() {
        assertEquals("id", SetDefaultStore.KEY_ID)
        assertEquals("name", SetDefaultStore.KEY_NAME)
    }

    @Test
    fun `before setting a store the default is empty and unset`() {
        assertFalse(setDefault.isLoggedIn())
        val store = setDefault.getDefaultStore()
        assertNull(store[SetDefaultStore.KEY_ID])
        assertNull(store[SetDefaultStore.KEY_NAME])
    }

    @Test
    fun `setDefault round-trips through isLoggedIn and getDefaultStore`() {
        setDefault.setDefault("STORE-123", "My Store")
        assertTrue(setDefault.isLoggedIn())
        val store = setDefault.getDefaultStore()
        assertEquals("STORE-123", store[SetDefaultStore.KEY_ID])
        assertEquals("My Store", store[SetDefaultStore.KEY_NAME])

        val reloaded = SetDefaultStore(context)
        assertTrue(reloaded.isLoggedIn())
        assertEquals("My Store", reloaded.getDefaultStore()[SetDefaultStore.KEY_NAME])
    }

    @Test
    fun `the default store is persisted under the legacy Sesi prefs file and IsDefault key`() {
        setDefault.setDefault("STORE-123", "My Store")
        val raw = context.getSharedPreferences("Sesi", Context.MODE_PRIVATE)
        assertTrue(raw.getBoolean("IsDefault", false))
        assertEquals("STORE-123", raw.getString("id", null))
        assertEquals("My Store", raw.getString("name", null))
    }

    @Test
    fun `checkSetDefault redirects to DisplayStore only when no store is set`() {
        setDefault.checkSetDefault()
        val intent = nextStartedActivity()
        assertNotNull("checkSetDefault must start DisplayStore when unset", intent)
        assertEquals("com.lupawktu.possqlite.DisplayStore", intent!!.component?.className)
    }

    @Test
    fun `checkSetDefault does nothing when a store is set`() {
        setDefault.setDefault("STORE-123", "My Store")
        setDefault.checkSetDefault()
        assertNull(nextStartedActivity())
    }

    @Test
    fun `logoutUser clears the default store`() {
        setDefault.setDefault("STORE-123", "My Store")
        setDefault.logoutUser()
        assertFalse(setDefault.isLoggedIn())
        assertNull(setDefault.getDefaultStore()[SetDefaultStore.KEY_ID])
    }

    @Test
    fun `logoutUser also wipes the shared login session — legacy quirk locked in`() {
        // SetDefaultStore and SessionLogin share the "Sesi" prefs file and
        // logoutUser() clears ALL of it, login session included. No caller
        // uses logoutUser(); preserved as-is in phase-02 (behaviour-identical
        // rule) — flagged for the later rewrite.
        SessionLogin(context).createLoginSession("bob", "tok")
        setDefault.setDefault("STORE-123", "My Store")

        setDefault.logoutUser()

        assertFalse(SessionLogin(context).isLoggedIn())
        assertNull(SessionLogin(context).getUserDetails()[SessionLogin.KEY_USERNAME])
    }
}
