package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import com.burkido.home.presentation.navigation.navigateToHome
import com.medicineai.paywall.presentation.navigation.PaywallRoute
import com.medicineai.paywall.presentation.navigation.paywallScreen
import kotlinx.serialization.Serializable
import timber.log.Timber

@Serializable
data object PaywallGraph

fun NavGraphBuilder.paywallGraph(navHostController: NavHostController) {
    navigation<PaywallGraph>(startDestination = PaywallRoute("MAIN")) {
        paywallScreen(
            onCloseClick = { screenCode, hasPurchased ->  // screen code represents where the user is coming from
                when (screenCode) {
                    "MAIN" -> {
                        Timber.d("Subscription Navigating to home from main screen with hasPurchased: $hasPurchased")

                        val navOptions = NavOptions.Builder()
                            .setPopUpTo(navHostController.currentDestination?.id ?: -1, true)
                            .build()
                        navHostController.navigateToHome(
                            subscriptionPurchased = hasPurchased,
                            navOptions = navOptions
                        )
                    }

                    "ONBOARDING" -> {
                        val navOptions = NavOptions.Builder()
                            .setPopUpTo(navHostController.currentDestination?.id ?: -1, true)
                            .build()
                        navHostController.navigateToHome(
                            subscriptionPurchased = hasPurchased,
                            navOptions = navOptions
                        )
                    }

                    "HOME" -> {
                        navHostController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("subscription_purchased", hasPurchased)
                        navHostController.navigateUp()
                    }

                    "CHAT" -> {
                        navHostController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("subscription_purchased", hasPurchased)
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
