package com.medicineai.paywall.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.medicineai.paywall.presentation.PaywallRoute
import kotlinx.serialization.Serializable

@Serializable
data class PaywallRoute(
    val screenCode: String = "MAIN"
)

fun NavController.navigateToPaywall(
    screenCode: String = "MAIN",
    navOptions: NavOptions? = null
) {
    navigate(route = PaywallRoute(screenCode = screenCode), navOptions = navOptions)
}

fun NavController.navigateToPaywallAndClearBackStack(
    screenCode: String = "MAIN"
) {
    navigate(route = PaywallRoute(screenCode = screenCode)) {
        popUpTo(graph.id) {
            inclusive = true
        }
    }
}

fun NavGraphBuilder.paywallScreen(
    onCloseClick: (String, Boolean) -> Unit,
) {
    composable<PaywallRoute> { backStackEntry ->
        val paywallRoute = backStackEntry.toRoute<PaywallRoute>()
        PaywallRoute(
            onCloseClick = { hasPurchased -> 
                onCloseClick(paywallRoute.screenCode, hasPurchased) 
            }
        )
    }
}