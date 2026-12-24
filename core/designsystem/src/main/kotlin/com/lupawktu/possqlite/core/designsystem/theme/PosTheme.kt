package com.lupawktu.possqlite.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * App theme entry point — phase-01 placeholder.
 *
 * Currently a pass-through to stock Material 3 light/dark defaults. Real
 * theming (brand colours, typography) lands with the Compose UI phases;
 * features should already call `PosTheme { … }` so the swap is a one-file
 * change later.
 */
@Composable
fun PosTheme(content: @Composable () -> Unit) {
    MaterialTheme(content = content)
}