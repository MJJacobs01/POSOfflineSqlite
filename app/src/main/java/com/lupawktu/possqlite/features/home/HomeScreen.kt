package com.lupawktu.possqlite.features.home

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lupawktu.possqlite.R
import com.lupawktu.possqlite.ui.components.AppScaffold

/**
 * Stateful Home route. The post-login hub linking to the main features.
 *
 * @param onNavigateToStores called to open the store list.
 * @param onLogout           called once the session has been cleared (navigate to Login).
 */
@Composable
fun HomeScreen(
    onNavigateToStores: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.loggedOut) {
        if (uiState.loggedOut) onLogout()
    }

    HomeScreen(
        uiState = uiState,
        onNavigateToStores = onNavigateToStores,
        onLogout = viewModel::logout,
    )
}

/** Stateless Home UI. */
@Composable
private fun HomeScreen(
    uiState: HomeUiState,
    onNavigateToStores: () -> Unit,
    onLogout: () -> Unit,
) {
    AppScaffold(title = stringResource(R.string.app_name)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.home_greeting, uiState.username),
                style = MaterialTheme.typography.headlineSmall,
            )

            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onNavigateToStores,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Filled.Store, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.my_stores))
            }

            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.logout))
            }
        }
    }
}
