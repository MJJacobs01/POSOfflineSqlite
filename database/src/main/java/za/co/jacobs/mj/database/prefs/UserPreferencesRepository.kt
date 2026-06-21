package za.co.jacobs.mj.database.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Session/preference storage backed by Preferences DataStore. Replaces the legacy
 * `SessionLogin`/`SetDefaultStore` SharedPreferences helpers.
 *
 * Holds two pieces of state that must survive process death:
 *  - the currently logged-in username (drives auto-login on launch), and
 *  - the user's currently selected store.
 *
 * Reads are exposed as [Flow]s (emit on every change); writes are `suspend`.
 */
class UserPreferencesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    /** Emits the logged-in username, or `null` when nobody is signed in. */
    val loggedInUsername: Flow<String?> = dataStore.data.map { it[KEY_USERNAME] }

    /** Emits the selected store id, or `null` when none is selected. */
    val selectedStoreId: Flow<String?> = dataStore.data.map { it[KEY_SELECTED_STORE] }

    /** Records [username] as the active session (call after a successful login/registration). */
    suspend fun setLoggedInUser(username: String) {
        dataStore.edit { it[KEY_USERNAME] = username }
    }

    /** Persists the user's currently selected store. */
    suspend fun setSelectedStore(idStore: String) {
        dataStore.edit { it[KEY_SELECTED_STORE] = idStore }
    }

    /** Clears the entire session (logout). */
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_USERNAME = stringPreferencesKey("logged_in_username")
        val KEY_SELECTED_STORE = stringPreferencesKey("selected_store_id")
    }
}
