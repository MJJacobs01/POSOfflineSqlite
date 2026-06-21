package com.lupawktu.possqlite.features.stores

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import za.co.jacobs.mj.database.model.Store
import za.co.jacobs.mj.database.prefs.UserPreferencesRepository
import za.co.jacobs.mj.database.repository.StoreRepository
import javax.inject.Inject

/**
 * UI state for the store list.
 */
sealed interface StoresUiState {
    /** Stores are being loaded. */
    data object Loading : StoresUiState

    /** Load complete; [stores] may be empty (handled with an empty-state message in the UI). */
    data class Success(val stores: List<Store>) : StoresUiState
}

/**
 * ViewModel for the store list. Streams the signed-in user's stores by first observing the session
 * username and then switching to that user's store [kotlinx.coroutines.flow.Flow].
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StoresViewModel @Inject constructor(
    userPreferencesRepository: UserPreferencesRepository,
    storeRepository: StoreRepository,
) : ViewModel() {

    val uiState: StateFlow<StoresUiState> =
        userPreferencesRepository.loggedInUsername
            .flatMapLatest { username ->
                if (username == null) flowOf(emptyList()) else storeRepository.getStoresForUser(username)
            }
            .map<List<Store>, StoresUiState> { StoresUiState.Success(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = StoresUiState.Loading,
            )
}
