package com.lupawktu.possqlite.features.createstore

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
 * Stateful create-store route. Hosts the image picker (which needs a Context) and forwards picked
 * bytes to the ViewModel, then navigates back once the store is created.
 *
 * @param onStoreCreated called after a successful save.
 * @param onNavigateBack called to cancel and return.
 */
@Composable
fun CreateStoreScreen(
    onStoreCreated: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CreateStoreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    //  System photo picker; reads the chosen image's bytes and hands them to the ViewModel.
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
            onStoreCreated()
            viewModel.onNavigationHandled()
        }
    }

    CreateStoreScreen(
        uiState = uiState,
        onStoreNameChange = viewModel::onStoreNameChange,
        onAddressChange = viewModel::onAddressChange,
        onLatitudeChange = viewModel::onLatitudeChange,
        onLongitudeChange = viewModel::onLongitudeChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onPickImage = { imagePicker.launch("image/*") },
        onSubmit = viewModel::save,
        onNavigateBack = onNavigateBack,
    )
}

/** Stateless create-store form. */
@Composable
private fun CreateStoreScreen(
    uiState: CreateStoreUiState,
    onStoreNameChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onLatitudeChange: (String) -> Unit,
    onLongitudeChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onPickImage: () -> Unit,
    onSubmit: () -> Unit,
    onNavigateBack: () -> Unit,
) {
    AppScaffold(
        title = stringResource(R.string.create_store),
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
                value = uiState.storeName,
                onValueChange = onStoreNameChange,
                singleLine = true,
                enabled = !uiState.isSubmitting,
                label = { Text(stringResource(R.string.store_name)) }
            )
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = uiState.address,
                onValueChange = onAddressChange,
                enabled = !uiState.isSubmitting,
                label = { Text(stringResource(R.string.address)) }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = uiState.latitude,
                    onValueChange = onLatitudeChange,
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text(stringResource(R.string.latitude)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    modifier = Modifier.weight(1f),
                    value = uiState.longitude,
                    onValueChange = onLongitudeChange,
                    singleLine = true,
                    enabled = !uiState.isSubmitting,
                    label = { Text(stringResource(R.string.longitude)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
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
                //  Reflect whether a photo has already been chosen.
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
