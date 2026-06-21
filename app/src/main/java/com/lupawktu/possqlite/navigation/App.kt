package com.lupawktu.possqlite.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.lupawktu.possqlite.features.addproduct.AddProductScreen
import com.lupawktu.possqlite.features.categories.CategoriesScreen
import com.lupawktu.possqlite.features.checkout.CheckoutScreen
import com.lupawktu.possqlite.features.createstore.CreateStoreScreen
import com.lupawktu.possqlite.features.home.HomeScreen
import com.lupawktu.possqlite.features.login.LoginScreen
import com.lupawktu.possqlite.features.register.RegisterScreen
import com.lupawktu.possqlite.features.stores.StoresScreen

/**
 * Created by MJ Jacobs on 2024/01/01 at 10:41
 *
 * Root composable. It waits for the persisted session to resolve (so it can auto-login), then hosts
 * the [AppNavHost]. Showing a spinner first avoids briefly flashing the Login screen for an
 * already-authenticated user.
 */
@Composable
fun App(appViewModel: AppViewModel = hiltViewModel()) {
    val session by appViewModel.sessionState.collectAsStateWithLifecycle()

    when (val state = session) {
        AppSessionState.Loading -> LoadingScreen()
        is AppSessionState.Ready -> AppNavHost(
            startDestination = if (state.loggedIn) Screens.Home else Screens.Login
        )
    }
}

/** Centered progress indicator shown while the start destination is being determined. */
@Composable
private fun LoadingScreen() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/**
 * Declares the navigation graph with type-safe routes. Each `composable<Route>` maps a [Screens]
 * route to its screen and wires navigation events; screens that need route arguments read them in
 * their ViewModel via `SavedStateHandle.toRoute()`.
 *
 * @param startDestination the first destination (Login or Home, decided by [App]).
 */
@Composable
private fun AppNavHost(
    startDestination: Screens,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable<Screens.Login> {
            LoginScreen(
                onLoginSuccess = { navController.navigateClearingBackStack(Screens.Home) },
                onNavigateToRegister = { navController.navigate(Screens.Register) },
            )
        }

        composable<Screens.Register> {
            RegisterScreen(
                onRegistered = { navController.navigateClearingBackStack(Screens.Home) },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Screens.Home> {
            HomeScreen(
                onNavigateToStores = { navController.navigate(Screens.Stores) },
                onLogout = { navController.navigateClearingBackStack(Screens.Login) },
            )
        }

        composable<Screens.Stores> {
            StoresScreen(
                onNavigateBack = { navController.popBackStack() },
                onCreateStore = { navController.navigate(Screens.CreateStore) },
                onStoreSelected = { storeId -> navController.navigate(Screens.Categories(storeId)) },
            )
        }

        composable<Screens.CreateStore> {
            CreateStoreScreen(
                onStoreCreated = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Screens.Categories> { backStackEntry ->
            val route = backStackEntry.toRoute<Screens.Categories>()
            CategoriesScreen(
                onNavigateBack = { navController.popBackStack() },
                onAddProduct = { categoryId ->
                    navController.navigate(Screens.AddProduct(route.storeId, categoryId))
                },
                onCheckout = { navController.navigate(Screens.Checkout(route.storeId)) },
            )
        }

        composable<Screens.AddProduct> {
            AddProductScreen(
                onProductAdded = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Screens.Checkout> {
            CheckoutScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}

/**
 * Navigates to [route] and removes everything currently on the back stack, so the user cannot press
 * back into a screen that no longer makes sense (e.g. returning to Login after authenticating, or to
 * a protected screen after logout).
 */
private fun NavHostController.navigateClearingBackStack(route: Screens) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
