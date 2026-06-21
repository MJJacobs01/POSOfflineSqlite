package com.lupawktu.possqlite.navigation

import kotlinx.serialization.Serializable

/**
 * Created by MJ Jacobs on 2024/01/01 at 10:43
 *
 * Type-safe navigation routes for Jetpack Navigation Compose. Each destination is a [Serializable]
 * object (no arguments) or data class (with arguments); the `NavHost` matches on the type and
 * arguments are read back with `backStackEntry.toRoute<Route>()`.
 */
sealed interface Screens {

    /** Login screen – the start destination. */
    @Serializable
    data object Login : Screens

    /** New-account registration. */
    @Serializable
    data object Register : Screens

    /** Post-login hub linking to the main features. */
    @Serializable
    data object Home : Screens

    /** List of the signed-in owner's stores. */
    @Serializable
    data object Stores : Screens

    /** Form to create a new store. */
    @Serializable
    data object CreateStore : Screens

    /**
     * Categories (and their products) for a given store.
     * @property storeId the store whose catalogue is shown.
     */
    @Serializable
    data class Categories(val storeId: String) : Screens

    /**
     * Form to add a product to a category.
     * @property storeId    owning store.
     * @property categoryId category the product is filed under.
     */
    @Serializable
    data class AddProduct(val storeId: String, val categoryId: String) : Screens

    /**
     * Checkout / order capture for a store.
     * @property storeId the store the sale belongs to.
     */
    @Serializable
    data class Checkout(val storeId: String) : Screens
}
