package com.lupawktu.possqlite.features.categories

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lupawktu.possqlite.navigation.Screens
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import za.co.jacobs.mj.database.model.Category
import za.co.jacobs.mj.database.model.ProductDetail
import za.co.jacobs.mj.database.repository.CategoryRepository
import za.co.jacobs.mj.database.repository.ProductRepository
import javax.inject.Inject

/**
 * UI state for the catalogue (categories + the products of the selected category).
 *
 * @property storeId            the store being browsed.
 * @property categories         all categories in the store, alphabetical.
 * @property selectedCategoryId currently expanded category, or `null` if none selected.
 * @property products           product details for [selectedCategoryId].
 * @property isLoading          `true` until the first categories emission arrives.
 */
data class CategoriesUiState(
    val storeId: String = "",
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val products: List<ProductDetail> = emptyList(),
    val isLoading: Boolean = true,
)

/**
 * ViewModel for the catalogue screen. Reads its [Screens.Categories.storeId] argument from the
 * [SavedStateHandle], streams that store's categories, and streams the products of whichever
 * category the user has selected.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CategoriesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val categoryRepository: CategoryRepository,
    private val productRepository: ProductRepository,
) : ViewModel() {

    private val storeId: String = savedStateHandle.toRoute<Screens.Categories>().storeId

    private val selectedCategoryId = MutableStateFlow<String?>(null)

    private val productsForSelection = selectedCategoryId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else productRepository.getProductDetailsForCategory(id)
    }

    val uiState: StateFlow<CategoriesUiState> = combine(
        categoryRepository.getCategoriesForStore(storeId),
        selectedCategoryId,
        productsForSelection,
    ) { categories, selectedId, products ->
        CategoriesUiState(
            storeId = storeId,
            categories = categories,
            selectedCategoryId = selectedId,
            products = products,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CategoriesUiState(storeId = storeId),
    )

    /** Expands [idCategory] to reveal its products (or collapses it if tapped again). */
    fun selectCategory(idCategory: String) {
        selectedCategoryId.value = if (selectedCategoryId.value == idCategory) null else idCategory
    }

    /** Creates a new category named [name] in this store. */
    fun addCategory(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { categoryRepository.addCategory(storeId, name.trim()) }
    }

    /** Deletes [idCategory] (its products cascade away). */
    fun deleteCategory(idCategory: String) {
        viewModelScope.launch {
            categoryRepository.deleteCategory(idCategory)
            if (selectedCategoryId.value == idCategory) selectedCategoryId.value = null
        }
    }
}
