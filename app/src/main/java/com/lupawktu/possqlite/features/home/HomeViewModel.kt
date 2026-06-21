package com.lupawktu.possqlite.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import za.co.jacobs.mj.database.prefs.UserPreferencesRepository
import javax.inject.Inject

/**
 * Immutable UI state for the Home hub.
 *
 * @property username  the signed-in user's handle, shown as a greeting (empty until resolved).
 * @property loggedOut one-shot flag set after the session is cleared so the screen can navigate to Login.
 */
data class HomeUiState(
    val username: String = "",
    val loggedOut: Boolean = false,
)

/**
 * ViewModel for the Home hub. Surfaces the logged-in username and handles logout by clearing the
 * persisted session.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    //  One-shot logout signal, merged with the observed username into the public uiState.
    private val _loggedOut = MutableStateFlow(false)

    val uiState: StateFlow<HomeUiState> = combineUsernameAndLogout()

    private fun combineUsernameAndLogout(): StateFlow<HomeUiState> {
        return kotlinx.coroutines.flow.combine(
            userPreferencesRepository.loggedInUsername,
            _loggedOut,
        ) { username, loggedOut ->
            HomeUiState(username = username.orEmpty(), loggedOut = loggedOut)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )
    }

    /** Clears the session, then flips [HomeUiState.loggedOut] so the screen navigates to Login. */
    fun logout() {
        viewModelScope.launch {
            userPreferencesRepository.clear()
            _loggedOut.update { true }
        }
    }
}
