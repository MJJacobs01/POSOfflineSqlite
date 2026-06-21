package com.lupawktu.possqlite.features.addproduct

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lupawktu.possqlite.navigation.Screens
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import za.co.jacobs.mj.database.repository.ProductRepository
import javax.inject.Inject

/**
 * Immutable UI state for the add-product form. Prices/quantity are kept as text while editing and
 * parsed on save.
 *
 * @property image        optional product photo bytes.
 * @property isSubmitting `true` while saving.
 * @property errorMessage validation/error text, or `null`.
 * @property created      one-shot flag set after a successful save.
 */
data class AddProductUiState(
    val name: String = "",
    val priceBuy: String = "",
    val priceSell: String = "",
    val qty: String = "",
    val description: String = "",
    val image: ByteArray? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val created: Boolean = false,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AddProductUiState) return false
        return name == other.name && priceBuy == other.priceBuy && priceSell == other.priceSell &&
            qty == other.qty && description == other.description &&
            isSubmitting == other.isSubmitting && errorMessage == other.errorMessage &&
            created == other.created &&
            (image?.contentEquals(other.image ?: ByteArray(0)) ?: (other.image == null))
    }

    override fun hashCode(): Int {
        var result = name.hashCode()
        result = 31 * result + priceBuy.hashCode()
        result = 31 * result + priceSell.hashCode()
        result = 31 * result + qty.hashCode()
        result = 31 * result + description.hashCode()
        result = 31 * result + (image?.contentHashCode() ?: 0)
        result = 31 * result + isSubmitting.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + created.hashCode()
        return result
    }
}

/**
 * ViewModel for adding a product. Reads its [Screens.AddProduct] route arguments (store + category)
 * from the [SavedStateHandle] and persists the product via [ProductRepository].
 */
@HiltViewModel
class AddProductViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screens.AddProduct>()

    private val _uiState = MutableStateFlow(AddProductUiState())
    val uiState: StateFlow<AddProductUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, errorMessage = null) }
    fun onPriceBuyChange(value: String) = _uiState.update { it.copy(priceBuy = value, errorMessage = null) }
    fun onPriceSellChange(value: String) = _uiState.update { it.copy(priceSell = value, errorMessage = null) }
    fun onQtyChange(value: String) = _uiState.update { it.copy(qty = value, errorMessage = null) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }
    fun onImagePicked(bytes: ByteArray) = _uiState.update { it.copy(image = bytes) }

    /** Validates and saves the product (header + detail). */
    fun save() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val priceBuy = state.priceBuy.toDoubleOrNull() ?: 0.0
        val priceSell = state.priceSell.toDoubleOrNull()
        val qty = state.qty.toIntOrNull() ?: 0
        if (state.name.isBlank() || priceSell == null) {
            _uiState.update { it.copy(errorMessage = "Name and a valid selling price are required.") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            productRepository.addProduct(
                idStore = route.storeId,
                idCategory = route.categoryId,
                name = state.name.trim(),
                priceBuy = priceBuy,
                priceSell = priceSell,
                qty = qty,
                description = state.description,
                image = state.image ?: ByteArray(0),
            )
            _uiState.update { it.copy(isSubmitting = false, created = true) }
        }
    }

    fun onNavigationHandled() = _uiState.update { it.copy(created = false) }
}
