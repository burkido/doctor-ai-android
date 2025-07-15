package com.medicineai.paywall.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.medicineai.paywall.presentation.PaywallRoute
import kotlinx.serialization.Serializable

@Serializable
data object PaywallRoute

fun NavController.navigateToPaywall(
    navOptions: NavOptions? = null
) {
    navigate(route = PaywallRoute, navOptions = navOptions)
}

fun NavGraphBuilder.paywallScreen(
    onCloseClick: () -> Unit,
) {
    composable<PaywallRoute> {
        PaywallRoute(
            onCloseClick = onCloseClick
        )
    }
}