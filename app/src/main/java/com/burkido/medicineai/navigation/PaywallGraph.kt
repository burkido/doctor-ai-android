package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import com.burkido.home.presentation.navigation.navigateToHome
import com.medicineai.paywall.presentation.navigation.PaywallRoute
import com.medicineai.paywall.presentation.navigation.paywallScreen
import kotlinx.serialization.Serializable

@Serializable data object PaywallGraph

fun NavGraphBuilder.paywallGraph(navHostController: NavHostController) {
    navigation<PaywallGraph>(startDestination = PaywallRoute("MAIN")) {
        paywallScreen(
            onCloseClick = { screenCode ->  // screen code represents where the user is coming from
                when (screenCode) {
                    "MAIN" -> {
                        // Navigate to home and clear back stack when coming from main
                        val navOptions = NavOptions.Builder()
                            .setPopUpTo(navHostController.currentDestination?.id ?: -1, true)
                            .build()
                        navHostController.navigateToHome(navOptions)
                    }
                    "CHAT" -> {
                        navHostController.navigateUp()
                    }
                    "HOME" -> {
                        navHostController.navigateUp()
                    }
                    else -> {
                        navHostController.navigateUp()
                    }
                }
            }
        )
    }
}
