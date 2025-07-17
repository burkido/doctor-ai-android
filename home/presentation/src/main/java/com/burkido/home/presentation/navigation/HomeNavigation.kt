package com.burkido.home.presentation.navigation

import android.util.Log
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.burkido.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data class HomeRoute(
    val subscriptionPurchased: Boolean = false
)

fun NavController.navigateToHome(
    subscriptionPurchased: Boolean = false,
    navOptions: NavOptions? = null
) = navigate(
    route = HomeRoute(subscriptionPurchased = subscriptionPurchased),
    navOptions = navOptions
)

fun NavController.navigateToHomeAndClearBackStack(
    subscriptionPurchased: Boolean = false
) = navigate(route = HomeRoute(subscriptionPurchased = subscriptionPurchased)) {
    popUpTo(graph.id) {
        inclusive = true
    }
}

fun NavGraphBuilder.homeScreen(
    onStartChatClick: (String, String, Int) -> Unit,
    onSignOutClick: () -> Unit,
    onNavigateToLegal: (String, String) -> Unit,
    onHelpClick: () -> Unit,
    onConvertToNormalUser: () -> Unit,
    onShowPaywall: () -> Unit = {}
) {
    composable<HomeRoute> { backStackEntry ->
        val homeRoute = backStackEntry.toRoute<HomeRoute>()
        
        // Check if there's a subscription purchase result from savedStateHandle (for HOME case)
        val subscriptionFromSavedState = backStackEntry.savedStateHandle.get<Boolean>("subscription_purchased")
        val finalSubscriptionPurchased = subscriptionFromSavedState ?: homeRoute.subscriptionPurchased
        
        Log.d("HomeNavigation", "Subscription purchased from route: ${homeRoute.subscriptionPurchased}")
        Log.d("HomeNavigation", "Subscription purchased from savedState: $subscriptionFromSavedState")
        Log.d("HomeNavigation", "Final subscription purchased: $finalSubscriptionPurchased")
        
        HomeRoute(
            subscriptionPurchased = finalSubscriptionPurchased,
            onStartChatClick = onStartChatClick,
            onSignOutClick = onSignOutClick,
            onNavigateToLegal = onNavigateToLegal,
            onHelpClick = onHelpClick,
            onConvertToNormalUser = onConvertToNormalUser,
            onShowPaywall = onShowPaywall,
        )
    }
}