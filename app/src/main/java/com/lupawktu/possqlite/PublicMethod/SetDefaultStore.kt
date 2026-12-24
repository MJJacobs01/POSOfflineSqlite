package com.lupawktu.possqlite.PublicMethod

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import com.lupawktu.possqlite.DisplayStore

/**
 * Legacy "default store" helper backed by SharedPreferences.
 *
 * Phase-02: converted from Java, behaviour-identical — same "Sesi" prefs
 * file, same keys (locked in by SetDefaultStoreTest), same synchronous
 * commit() writes, same Intent redirect to DisplayStore.
 *
 * Legacy quirk (preserved, no callers): the "Sesi" prefs file is SHARED with
 * [SessionLogin], so [logoutUser] also wipes the login session. The original
 * Java source had a disabled (commented-out) LoginActivity redirect inside
 * logoutUser — still disabled here.
 */
@SuppressLint("CommitPrefEdits") // legacy writes use synchronous commit() everywhere — preserved
class SetDefaultStore(context: Context) {

    private val pref = context.getSharedPreferences(PREF_NAME, PRIVATE_MODE)
    private val editor = pref.edit()
    private val ctx = context

    /** Set the default store. */
    fun setDefault(id: String, name: String) {
        // Storing default-store value as TRUE
        editor.putBoolean(IS_LOGIN, true)
        editor.putString(KEY_ID, id)
        editor.putString(KEY_NAME, name)
        editor.commit()
    }

    /**
     * Check default-store status: if no store is set, redirect to the store
     * picker. Otherwise do nothing.
     */
    fun checkSetDefault() {
        if (!this.isLoggedIn()) {
            val i = Intent(ctx, DisplayStore::class.java)
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(i)
        }
    }

    /** Get the stored default store. Values may be null before one is set. */
    fun getDefaultStore(): HashMap<String, String?> {
        val user = HashMap<String, String?>()
        user[KEY_ID] = pref.getString(KEY_ID, null)
        user[KEY_NAME] = pref.getString(KEY_NAME, null)
        return user
    }

    /**
     * Clear the default store. NOTE: clears ALL data from the shared "Sesi"
     * prefs file — including the login session (legacy quirk, locked in by
     * SetDefaultStoreTest). The original Java source had a disabled
     * (commented-out) LoginActivity redirect here; still disabled.
     */
    fun logoutUser() {
        // Clearing all data from Shared Preferences
        editor.clear()
        editor.commit()

        //        Intent i = new Intent(_context, LoginActivity.class);
        //        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        //        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        //        _context.startActivity(i);
    }

    fun isLoggedIn(): Boolean = pref.getBoolean(IS_LOGIN, false)

    companion object {
        private const val PREF_NAME = "Sesi"

        // All Shared Preferences keys — part of the legacy on-disk format;
        // do not rename (phase-02 behaviour-identical rule).
        private const val IS_LOGIN = "IsDefault"
        const val KEY_ID = "id"
        const val KEY_NAME = "name"

        private const val PRIVATE_MODE = 0
    }
}
