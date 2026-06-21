package com.lupawktu.possqlite.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import za.co.jacobs.mj.database.prefs.UserPreferencesRepository
import javax.inject.Inject

/**
 * The app's startup session state, used to pick the navigation start destination.
 */
sealed interface AppSessionState {
    /** Still reading the persisted session from DataStore. */
    data object Loading : AppSessionState

    /**
     * Session resolved.
     * @property loggedIn `true` if a user is already signed in (→ start at Home), else start at Login.
     */
    data class Ready(val loggedIn: Boolean) : AppSessionState
}

/**
 * Root-level ViewModel that observes the persisted session so [App] can choose whether to start on
 * the Login screen or jump straight to Home (auto-login after process death).
 */
@HiltViewModel
class AppViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    /** Emits [AppSessionState.Loading] until the first DataStore read, then [AppSessionState.Ready]. */
    val sessionState: StateFlow<AppSessionState> =
        userPreferencesRepository.loggedInUsername
            .map { AppSessionState.Ready(loggedIn = it != null) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppSessionState.Loading,
            )
}
