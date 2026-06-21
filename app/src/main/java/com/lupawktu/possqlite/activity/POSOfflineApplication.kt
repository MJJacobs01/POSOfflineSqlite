package com.lupawktu.possqlite.activity

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Created by MJ Jacobs on 2024/01/01 at 13:47
 *
 * Application entry point. [HiltAndroidApp] triggers Hilt code generation and creates the
 * application-level dependency container that every [dagger.hilt.android.AndroidEntryPoint]
 * (e.g. [MainActivity]) and `@HiltViewModel` draws from.
 */
@HiltAndroidApp
class POSOfflineApplication : Application()
