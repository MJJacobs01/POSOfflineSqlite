package com.lupawktu.possqlite.features.createstore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import za.co.jacobs.mj.database.prefs.UserPreferencesRepository
import za.co.jacobs.mj.database.repository.StoreRepository
import javax.inject.Inject

/**
 * Immutable UI state for the create-store form.
 *
 * @property storeName/address/latitude/longitude/description form field values.
 * @property image        optional store photo bytes (`null` until the user picks one).
 * @property isSubmitting `true` while the store is being saved.
 * @property errorMessage user-facing validation/error text, or `null`.
 * @property created      one-shot flag set once the store is saved so the screen can navigate back.
 */
data class CreateStoreUiState(
    val storeName: String = "",
    val address: String = "",
    val latitude: String = "",
    val longitude: String = "",
    val description: String = "",
    val image: ByteArray? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val created: Boolean = false,
) {
    //  ByteArray needs content-based equals/hashCode for correct state comparison.
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CreateStoreUiState) return false
        return storeName == other.storeName && address == other.address &&
            latitude == other.latitude && longitude == other.longitude &&
            description == other.description && isSubmitting == other.isSubmitting &&
            errorMessage == other.errorMessage && created == other.created &&
            (image?.contentEquals(other.image ?: ByteArray(0)) ?: (other.image == null))
    }

    override fun hashCode(): Int {
        var result = storeName.hashCode()
        result = 31 * result + address.hashCode()
        result = 31 * result + latitude.hashCode()
        result = 31 * result + longitude.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + (image?.contentHashCode() ?: 0)
        result = 31 * result + isSubmitting.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + created.hashCode()
        return result
    }
}

/**
 * ViewModel for creating a store. Persists the new store (header + details) for the signed-in user
 * via [StoreRepository].
 */
@HiltViewModel
class CreateStoreViewModel @Inject constructor(
    private val storeRepository: StoreRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateStoreUiState())
    val uiState: StateFlow<CreateStoreUiState> = _uiState.asStateFlow()

    fun onStoreNameChange(value: String) = _uiState.update { it.copy(storeName = value, errorMessage = null) }
    fun onAddressChange(value: String) = _uiState.update { it.copy(address = value) }
    fun onLatitudeChange(value: String) = _uiState.update { it.copy(latitude = value) }
    fun onLongitudeChange(value: String) = _uiState.update { it.copy(longitude = value) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }

    /** Records the picked store photo. */
    fun onImagePicked(bytes: ByteArray) = _uiState.update { it.copy(image = bytes) }

    /** Validates and saves the store. */
    fun save() {
        val state = _uiState.value
        if (state.isSubmitting) return
        if (state.storeName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Store name is required.") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val username = userPreferencesRepository.loggedInUsername.first()
            if (username == null) {
                _uiState.update { it.copy(isSubmitting = false, errorMessage = "No active session.") }
                return@launch
            }
            storeRepository.createStore(
                username = username,
                storeName = state.storeName,
                address = state.address,
                latitude = state.latitude,
                longitude = state.longitude,
                description = state.description,
                image = state.image ?: ByteArray(0),
            )
            _uiState.update { it.copy(isSubmitting = false, created = true) }
        }
    }

    fun onNavigationHandled() = _uiState.update { it.copy(created = false) }
}
