package com.lupawktu.possqlite.features.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import za.co.jacobs.mj.database.prefs.UserPreferencesRepository
import za.co.jacobs.mj.database.repository.AuthRepository
import za.co.jacobs.mj.database.repository.LoginResult
import javax.inject.Inject

/**
 * Created by MJ Jacobs on 2024/01/01 at 12:41
 *
 * Immutable UI state for the login screen.
 *
 * @property username     current value of the username field.
 * @property password     current value of the password field.
 * @property isSubmitting `true` while a login request is in flight (disables the button).
 * @property errorMessage user-facing error to show, or `null` when there is none.
 * @property loginSuccess one-shot flag flipped to `true` once authentication succeeds; the screen
 *                        observes it to trigger navigation, then it is reset via [onNavigationHandled].
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val loginSuccess: Boolean = false,
)

/**
 * ViewModel for the login screen. Talks to [AuthRepository] to verify credentials and persists the
 * session via [UserPreferencesRepository] on success. The View never touches these repositories
 * directly – it only renders [uiState] and forwards events.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    /** Observable login screen state. */
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    /** Updates the username field, clearing any stale error. */
    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username, errorMessage = null) }
    }

    /** Updates the password field, clearing any stale error. */
    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    /** Attempts to authenticate with the current field values. */
    fun login() {
        val state = _uiState.value
        if (state.isSubmitting) return
        if (state.username.isBlank() || state.password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a username and password.") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.login(state.username, state.password)) {
                is LoginResult.Success -> {
                    userPreferencesRepository.setLoggedInUser(result.user.username)
                    _uiState.update { it.copy(isSubmitting = false, loginSuccess = true) }
                }

                LoginResult.InvalidCredentials -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = "Invalid username or password.")
                }
            }
        }
    }

    /** Resets the one-shot [LoginUiState.loginSuccess] flag once the screen has navigated away. */
    fun onNavigationHandled() {
        _uiState.update { it.copy(loginSuccess = false) }
    }
}
