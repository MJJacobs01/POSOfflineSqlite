package com.lupawktu.possqlite.PublicMethod

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import com.lupawktu.possqlite.LoginActivity

/**
 * Legacy login-session helper backed by SharedPreferences.
 *
 * Phase-02: converted from Java, behaviour-identical — same "Sesi" prefs
 * file, same keys (locked in by SessionLoginTest), same synchronous
 * commit() writes, same Intent redirects to LoginActivity. The prefs file is
 * SHARED with [SetDefaultStore] (legacy design); see the quirk noted there.
 */
@SuppressLint("CommitPrefEdits") // legacy writes use synchronous commit() everywhere — preserved
class SessionLogin(context: Context) {

    private val pref = context.getSharedPreferences(PREF_NAME, PRIVATE_MODE)
    private val editor = pref.edit()
    private val ctx = context

    /**
     * Create login session.
     *
     * Both params are nullable to match the legacy Java signature, which had
     * no null-checks: LoginActivity.success calls this with a null token
     * (`createLoginSession(username, null)`), and putString(key, null) just
     * removes the key. A non-null Kotlin param here would throw where Java
     * did not — caught by LegacyFlowInstrumentedTest.
     */
    fun createLoginSession(username: String?, token: String?) {
        // Storing login value as TRUE
        editor.putBoolean(IS_LOGIN, true)
        editor.putString(KEY_USERNAME, username)
        editor.putString(KEY_TOKEN, token)
        editor.commit()
    }

    /**
     * Check login status: if not logged in, redirect to the login page.
     * Otherwise do nothing.
     */
    fun checkLogin() {
        if (!this.isLoggedIn()) {
            val i = Intent(ctx, LoginActivity::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        }
    }

    /** Get stored session data. Values may be null before a session exists. */
    fun getUserDetails(): HashMap<String, String?> {
        val user = HashMap<String, String?>()
        user[KEY_USERNAME] = pref.getString(KEY_USERNAME, null)
        user[KEY_TOKEN] = pref.getString(KEY_TOKEN, null)
        return user
    }

    /** Clear session details and redirect to the login page. */
    fun logoutUser() {
        // Clearing all data from Shared Preferences
        editor.clear()
        editor.commit()

        val i = Intent(ctx, LoginActivity::class.java)
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
    }

    fun isLoggedIn(): Boolean = pref.getBoolean(IS_LOGIN, false)

    companion object {
        private const val PREF_NAME = "Sesi"

        // All Shared Preferences keys — these names are part of the legacy
        // on-disk format; do not rename (phase-02 behaviour-identical rule).
        private const val IS_LOGIN = "IsLoggedIn"
        const val KEY_USERNAME = "Username"
        const val KEY_TOKEN = "Token"

        private const val PRIVATE_MODE = 0
    }
}
