package com.lupawktu.possqlite.features.register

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
import za.co.jacobs.mj.database.repository.RegisterResult
import javax.inject.Inject

/**
 * Immutable UI state for the registration screen.
 *
 * @property username     desired login handle.
 * @property name         display name.
 * @property email        contact e-mail.
 * @property password     chosen password (hashed before storage).
 * @property isSubmitting `true` while the request is in flight.
 * @property errorMessage user-facing error, or `null`.
 * @property registered   one-shot flag set once the account is created and the session persisted.
 */
data class RegisterUiState(
    val username: String = "",
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val registered: Boolean = false,
)

/**
 * ViewModel for account registration. Creates the owner via [AuthRepository] and, on success,
 * persists the session so the new user is logged straight in.
 */
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) = _uiState.update { it.copy(username = value, errorMessage = null) }
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, errorMessage = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, errorMessage = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, errorMessage = null) }

    /** Validates the form and attempts to create the account. */
    fun register() {
        val state = _uiState.value
        if (state.isSubmitting) return
        if (state.username.isBlank() || state.name.isBlank() ||
            state.email.isBlank() || state.password.isBlank()
        ) {
            _uiState.update { it.copy(errorMessage = "All fields are required.") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = authRepository.register(
                username = state.username,
                name = state.name,
                email = state.email,
                password = state.password,
            )) {
                is RegisterResult.Success -> {
                    userPreferencesRepository.setLoggedInUser(result.user.username)
                    _uiState.update { it.copy(isSubmitting = false, registered = true) }
                }

                is RegisterResult.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    /** Resets the one-shot [RegisterUiState.registered] flag once the screen has navigated away. */
    fun onNavigationHandled() = _uiState.update { it.copy(registered = false) }
}
