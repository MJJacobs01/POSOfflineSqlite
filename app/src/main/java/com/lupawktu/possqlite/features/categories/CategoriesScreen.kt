package com.lupawktu.possqlite.features.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lupawktu.possqlite.R
import com.lupawktu.possqlite.ui.components.AppScaffold
import za.co.jacobs.mj.database.model.Category
import za.co.jacobs.mj.database.model.ProductDetail

/**
 * Stateful catalogue route (categories + products for a store).
 *
 * @param onNavigateBack return to the store list.
 * @param onAddProduct   open the add-product form for a category id.
 * @param onCheckout     open the checkout screen for this store.
 */
@Composable
fun CategoriesScreen(
    onNavigateBack: () -> Unit,
    onAddProduct: (categoryId: String) -> Unit,
    onCheckout: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CategoriesScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onCategoryClick = viewModel::selectCategory,
        onAddCategory = viewModel::addCategory,
        onDeleteCategory = viewModel::deleteCategory,
        onAddProduct = onAddProduct,
        onCheckout = onCheckout,
    )
}

/** Stateless catalogue UI. */
@Composable
private fun CategoriesScreen(
    uiState: CategoriesUiState,
    onNavigateBack: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onAddCategory: (String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddProduct: (String) -> Unit,
    onCheckout: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }

    AppScaffold(
        title = stringResource(R.string.products),
        onNavigateBack = onNavigateBack,
        actions = {
            IconButton(onClick = onCheckout) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = stringResource(R.string.checkout))
            }
        },
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                uiState.categories.isEmpty() ->
                    Text(
                        text = stringResource(R.string.no_categories),
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge,
                    )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                ) {
                    items(uiState.categories, key = { it.idCategory }) { category ->
                        CategoryItem(
                            category = category,
                            expanded = category.idCategory == uiState.selectedCategoryId,
                            products = if (category.idCategory == uiState.selectedCategoryId) uiState.products else emptyList(),
                            onClick = { onCategoryClick(category.idCategory) },
                            onDelete = { onDeleteCategory(category.idCategory) },
                            onAddProduct = { onAddProduct(category.idCategory) },
                        )
                    }
                }
            }

            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.add_category))
            }
        }
    }

    if (showAddDialog) {
        AddCategoryDialog(
            onConfirm = { name ->
                onAddCategory(name)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false },
        )
    }
}

/** An expandable category row that reveals its products and an "add product" action when selected. */
@Composable
private fun CategoryItem(
    category: Category,
    expanded: Boolean,
    products: List<ProductDetail>,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onAddProduct: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.delete))
                }
            }

            if (expanded) {
                HorizontalDivider()
                if (products.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_products),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                    )
                } else {
                    products.forEach { product ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(text = product.name, modifier = Modifier.weight(1f))
                            Text(text = formatPrice(product.priceSell))
                        }
                    }
                }
                TextButton(onClick = onAddProduct, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.add_product))
                }
            }
        }
    }
}

/** Simple dialog that collects a new category name. */
@Composable
private fun AddCategoryDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_category)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text(stringResource(R.string.category_name)) },
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = name.isNotBlank()) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

/** Formats a price for display (two decimals). */
private fun formatPrice(value: Double): String = "%.2f".format(value)
