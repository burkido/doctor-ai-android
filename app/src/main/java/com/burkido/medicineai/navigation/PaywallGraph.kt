package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.medicineai.paywall.presentation.navigation.PaywallRoute
import com.medicineai.paywall.presentation.navigation.paywallScreen
import kotlinx.serialization.Serializable

@Serializable data object PaywallGraph

fun NavGraphBuilder.paywallGraph(navHostController: NavHostController) {
    navigation<PaywallGraph>(startDestination = PaywallRoute) {
        paywallScreen(
            onCloseClick = {
                // When user completes purchase or dismisses paywall, navigate to home
                //navHostController.navigateToHomeAndClearBackStack()
            }
        )
    }
}
