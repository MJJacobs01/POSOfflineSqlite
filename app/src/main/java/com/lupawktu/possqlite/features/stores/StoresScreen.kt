package com.lupawktu.possqlite.features.stores

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lupawktu.possqlite.R
import com.lupawktu.possqlite.ui.components.AppScaffold
import za.co.jacobs.mj.database.model.Store

/**
 * Stateful store-list route.
 *
 * @param onNavigateBack  return to Home.
 * @param onCreateStore   open the create-store form.
 * @param onStoreSelected open a store's catalogue; receives the selected store id.
 */
@Composable
fun StoresScreen(
    onNavigateBack: () -> Unit,
    onCreateStore: () -> Unit,
    onStoreSelected: (storeId: String) -> Unit,
    viewModel: StoresViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StoresScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onCreateStore = onCreateStore,
        onStoreSelected = onStoreSelected,
    )
}

/** Stateless store-list UI. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoresScreen(
    uiState: StoresUiState,
    onNavigateBack: () -> Unit,
    onCreateStore: () -> Unit,
    onStoreSelected: (String) -> Unit,
) {
    AppScaffold(
        title = stringResource(R.string.my_stores),
        onNavigateBack = onNavigateBack,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (uiState) {
                StoresUiState.Loading ->
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                is StoresUiState.Success ->
                    if (uiState.stores.isEmpty()) {
                        Text(
                            text = stringResource(R.string.no_stores),
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 16.dp),
                        ) {
                            items(uiState.stores, key = { it.idStore }) { store ->
                                StoreRow(store = store, onClick = { onStoreSelected(store.idStore) })
                            }
                        }
                    }
            }

            //  FAB to create a new store.
            FloatingActionButton(
                onClick = onCreateStore,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.create_store))
            }
        }
    }
}

/** A single tappable store row. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoreRow(store: Store, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = store.storeName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(16.dp),
        )
    }
}
