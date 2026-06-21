package com.lupawktu.possqlite.features.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lupawktu.possqlite.R
import com.lupawktu.possqlite.ui.theme.halfPadding
import com.lupawktu.possqlite.ui.theme.logoSize

/**
 * Created by MJ Jacobs on 2024/01/01 at 10:46
 *
 * Stateful login route. Collects [LoginViewModel.uiState], reacts to the one-shot success flag by
 * invoking [onLoginSuccess], and delegates rendering to the stateless [LoginScreen] below.
 *
 * @param onLoginSuccess      called once authentication succeeds (navigate to Home).
 * @param onNavigateToRegister called when the user wants to create an account.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToRegister: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    //  Translate the one-shot success flag into a single navigation call.
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            onLoginSuccess()
            viewModel.onNavigationHandled()
        }
    }

    LoginScreen(
        uiState = uiState,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::login,
        onNavigateToRegister = onNavigateToRegister,
    )
}

/**
 * Stateless login UI – pure function of [uiState] plus event callbacks, so it is previewable and
 * testable without a ViewModel.
 */
@Composable
private fun LoginScreen(
    uiState: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateToRegister: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.pos),
            contentDescription = stringResource(R.string.pos_icon),
            modifier = Modifier.size(logoSize)
        )

        Spacer(modifier = Modifier.height(halfPadding))
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = uiState.username,
            onValueChange = onUsernameChange,
            singleLine = true,
            enabled = !uiState.isSubmitting,
            label = { Text(text = stringResource(R.string.username)) }
        )

        Spacer(modifier = Modifier.height(halfPadding))
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = uiState.password,
            onValueChange = onPasswordChange,
            singleLine = true,
            enabled = !uiState.isSubmitting,
            label = { Text(text = stringResource(R.string.password)) },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        //  Inline validation / authentication error.
        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(halfPadding))
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(halfPadding))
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
                Text(text = stringResource(R.string.login).uppercase())
            }
        }

        Spacer(modifier = Modifier.height(halfPadding))
        Text(text = stringResource(R.string.or))

        Spacer(modifier = Modifier.height(halfPadding))
        OutlinedButton(
            onClick = onNavigateToRegister,
            modifier = Modifier.fillMaxWidth(),
            enabled = !uiState.isSubmitting,
        ) {
            Text(text = stringResource(R.string.create_new_account).uppercase())
        }
    }
}
