package com.lupawktu.possqlite.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lupawktu.possqlite.R

/**
 * Created by MJ Jacobs on 2024/01/01 at 14:11
 *
 * Reusable Material3 [Scaffold] wrapper shared by every screen. It standardises the top app bar
 * (title + optional back button) and snackbar host so individual screens only supply their body.
 *
 * @param title             text shown in the top app bar.
 * @param modifier          modifier applied to the scaffold root.
 * @param onNavigateBack    invoked when the back arrow is tapped; pass `null` to hide the arrow
 *                          (e.g. on top-level destinations like Login or Home).
 * @param snackbarHostState host state the caller can use to show snackbars.
 * @param actions           optional top-app-bar action items (e.g. a checkout button).
 * @param content           the screen body; receives the scaffold's content [PaddingValues] which it
 *                          must apply to its root so content is not drawn under the app bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    //  Only show the back arrow when the caller provided a handler.
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.navigate_back_icon)
                            )
                        }
                    }
                },
                actions = actions
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        content = content
    )
}
