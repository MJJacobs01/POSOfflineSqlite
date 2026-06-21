package com.lupawktu.possqlite.features.addproduct

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lupawktu.possqlite.R
import com.lupawktu.possqlite.ui.components.AppScaffold

/**
 * Stateful add-product route.
 *
 * @param onProductAdded called after a successful save.
 * @param onNavigateBack called to cancel and return.
 */
@Composable
fun AddProductScreen(
    onProductAdded: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: AddProductViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                viewModel.onImagePicked(stream.readBytes())
            }
        }
    }

    LaunchedEffect(uiState.created) {
        if (uiState.created) {
            onProductAdded()
            viewModel.onNavigationHandled()
        }
    }

    AddProductScreen(
        uiState = uiState,
        onNameChange = viewModel::onNameChange,
        onPriceBuyChange = viewModel::onPriceBuyChange,
        onPriceSellChange = viewModel::onPriceSellChange,
        onQtyChange = viewModel::onQtyChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onPickImage = { imagePicker.launch("image/*") },
        onSubmit = viewModel::save,
        onNavigateBack = onNavigateBack,
    )
}

/** Stateless add-product form. */
@Composable
private fun AddProductScreen(
    uiState: AddProductUiState,
    onNameChange: (String) -> Unit,
    onPriceBuyChange: (String) -> Unit,
    onPriceSellChange: (String) -> Unit,
    onQtyChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    AppScaffold(
        title = stringResource(R.string.add_product),
        onNavigateBack = onNavigateBack,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.name,
                onValueChange = onNameChange,
                singleLine = true,
                enabled = !uiState.isSubmitting,
                label = { Text(stringResource(R.string.product_name)) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = uiState.priceBuy,
                    onValueChange = onPriceBuyChange,
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text(stringResource(R.string.price_buy)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = uiState.priceSell,
                    onValueChange = onPriceSellChange,
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text(stringResource(R.string.price_sell)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.qty,
                onValueChange = onQtyChange,
                singleLine = true,
                enabled = !uiState.isSubmitting,
                label = { Text(stringResource(R.string.quantity)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.description,
                onValueChange = onDescriptionChange,
                enabled = !uiState.isSubmitting,
                label = { Text(stringResource(R.string.description)) }
            )

            OutlinedButton(
                onClick = onPickImage,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSubmitting,
            ) {
                val label = if (uiState.image == null) R.string.pick_image else R.string.image_selected
                Text(stringResource(label))
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSubmitting,
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text(stringResource(R.string.save))
                }
            }
        }
    }
}
