package com.lupawktu.possqlite.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.lupawktu.possqlite.navigation.App
import com.lupawktu.possqlite.ui.theme.POSOfflineSqlite
import dagger.hilt.android.AndroidEntryPoint

/**
 * Created by MJ Jacobs on 2024/01/01 at 10:35
 *
 * The single Activity hosting the Compose UI. [AndroidEntryPoint] lets Hilt inject into this
 * Activity and makes `hiltViewModel()` available to the Composables it hosts.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            POSOfflineSqlite {
                App()
            }
        }
    }
}
