package com.lupawktu.possqlite.features.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lupawktu.possqlite.R
import com.lupawktu.possqlite.ui.components.AppScaffold
import za.co.jacobs.mj.database.model.ProductDetail

/**
 * Stateful checkout route.
 *
 * @param onNavigateBack return to the catalogue (also used after an order is placed).
 */
@Composable
fun CheckoutScreen(
    onNavigateBack: () -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.orderPlaced) {
        if (uiState.orderPlaced) {
            onNavigateBack()
            viewModel.onNavigationHandled()
        }
    }

    CheckoutScreen(
        uiState = uiState,
        onIncrement = viewModel::increment,
        onDecrement = viewModel::decrement,
        onBuyerNameChange = viewModel::onBuyerNameChange,
        onPlaceOrder = viewModel::placeOrder,
        onNavigateBack = onNavigateBack,
    )
}

/** Stateless checkout UI. */
@Composable
private fun CheckoutScreen(
    uiState: CheckoutUiState,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onBuyerNameChange: (String) -> Unit,
    onPlaceOrder: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    AppScaffold(
        title = stringResource(R.string.checkout),
        onNavigateBack = onNavigateBack,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (uiState.products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.no_products), style = MaterialTheme.typography.bodyLarge)
                }
                return@Column
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
            ) {
                items(uiState.products, key = { it.idProduct }) { product ->
                    CheckoutRow(
                        product = product,
                        qty = uiState.cart[product.idProduct] ?: 0,
                        onIncrement = { onIncrement(product.idProduct) },
                        onDecrement = { onDecrement(product.idProduct) },
                    )
                }
            }

            //  Order summary + submission, pinned to the bottom.
            HorizontalDivider()
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = uiState.buyerName,
                    onValueChange = onBuyerNameChange,
                    singleLine = true,
                    enabled = !uiState.isPlacing,
                    label = { Text(stringResource(R.string.buyer_name)) }
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.total),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = formatPrice(uiState.total),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Button(
                    onClick = onPlaceOrder,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isPlacing,
                ) {
                    if (uiState.isPlacing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(stringResource(R.string.place_order))
                    }
                }
            }
        }
    }
}

/** A product row with a quantity stepper. */
@Composable
private fun CheckoutRow(
    product: ProductDetail,
    qty: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = product.name, style = MaterialTheme.typography.titleMedium)
                Text(text = formatPrice(product.priceSell), style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDecrement, enabled = qty > 0) {
                Icon(Icons.Filled.Remove, contentDescription = stringResource(R.string.decrease))
            }
            Text(text = qty.toString(), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onIncrement) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.increase))
            }
        }
    }
}

/** Formats a price for display (two decimals). */
private fun formatPrice(value: Double): String = "%.2f".format(value)
