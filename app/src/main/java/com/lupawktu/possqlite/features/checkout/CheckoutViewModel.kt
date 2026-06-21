package com.lupawktu.possqlite.features.checkout

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.lupawktu.possqlite.navigation.Screens
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import za.co.jacobs.mj.database.model.ProductDetail
import za.co.jacobs.mj.database.prefs.UserPreferencesRepository
import za.co.jacobs.mj.database.repository.CartItem
import za.co.jacobs.mj.database.repository.OrderRepository
import za.co.jacobs.mj.database.repository.ProductRepository
import javax.inject.Inject

/**
 * UI state for the checkout screen.
 *
 * @property products    sellable products for the store.
 * @property cart        map of product id → quantity in the cart.
 * @property buyerName   customer name entered for the order.
 * @property total       running order total (sum of price × qty).
 * @property isPlacing   `true` while the order is being saved.
 * @property orderPlaced one-shot flag set once the order is persisted.
 * @property errorMessage validation/error text, or `null`.
 */
data class CheckoutUiState(
    val products: List<ProductDetail> = emptyList(),
    val cart: Map<String, Int> = emptyMap(),
    val buyerName: String = "",
    val total: Double = 0.0,
    val isPlacing: Boolean = false,
    val orderPlaced: Boolean = false,
    val errorMessage: String? = null,
)

/** Mutable, user-driven part of the checkout state (cart contents + submission status). */
private data class CheckoutForm(
    val cart: Map<String, Int> = emptyMap(),
    val buyerName: String = "",
    val isPlacing: Boolean = false,
    val orderPlaced: Boolean = false,
    val errorMessage: String? = null,
)

/**
 * ViewModel for the checkout / order-capture screen. Streams the store's products, tracks an
 * in-memory cart, and persists the completed order via [OrderRepository].
 */
@HiltViewModel
class CheckoutViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val userPreferencesRepository: UserPreferencesRepository,
    productRepository: ProductRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val storeId: String = savedStateHandle.toRoute<Screens.Checkout>().storeId

    private val products: StateFlow<List<ProductDetail>> =
        productRepository.getProductDetailsForStore(storeId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val form = MutableStateFlow(CheckoutForm())

    val uiState: StateFlow<CheckoutUiState> = combine(products, form) { products, form ->
        val total = products.sumOf { product ->
            val qty = form.cart[product.idProduct] ?: 0
            product.priceSell * qty
        }
        CheckoutUiState(
            products = products,
            cart = form.cart,
            buyerName = form.buyerName,
            total = total,
            isPlacing = form.isPlacing,
            orderPlaced = form.orderPlaced,
            errorMessage = form.errorMessage,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckoutUiState())

    /** Adds one unit of [idProduct] to the cart. */
    fun increment(idProduct: String) = form.update {
        it.copy(cart = it.cart + (idProduct to (it.cart[idProduct] ?: 0) + 1), errorMessage = null)
    }

    /** Removes one unit of [idProduct] from the cart (dropping it at zero). */
    fun decrement(idProduct: String) = form.update {
        val current = it.cart[idProduct] ?: 0
        val updated = if (current <= 1) it.cart - idProduct else it.cart + (idProduct to current - 1)
        it.copy(cart = updated)
    }

    fun onBuyerNameChange(value: String) = form.update { it.copy(buyerName = value, errorMessage = null) }

    /** Validates the cart and persists the order. */
    fun placeOrder() {
        val current = uiState.value
        if (current.isPlacing) return
        if (current.cart.isEmpty()) {
            form.update { it.copy(errorMessage = "Add at least one item.") }
            return
        }
        if (current.buyerName.isBlank()) {
            form.update { it.copy(errorMessage = "Enter the buyer's name.") }
            return
        }

        form.update { it.copy(isPlacing = true, errorMessage = null) }
        viewModelScope.launch {
            val username = userPreferencesRepository.loggedInUsername.first()
            if (username == null) {
                form.update { it.copy(isPlacing = false, errorMessage = "No active session.") }
                return@launch
            }
            val items = current.products.mapNotNull { product ->
                val qty = current.cart[product.idProduct] ?: return@mapNotNull null
                CartItem(
                    idProduct = product.idProduct,
                    name = product.name,
                    priceSell = product.priceSell,
                    qty = qty,
                )
            }
            orderRepository.placeOrder(username, current.buyerName.trim(), items)
            form.update { it.copy(isPlacing = false, orderPlaced = true) }
        }
    }

    fun onNavigationHandled() = form.update { it.copy(orderPlaced = false) }
}
