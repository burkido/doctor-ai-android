package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.home.presentation.navigation.navigateToHomeAndClearBackStack
import com.burkido.onboarding.presentation.navigation.OnboardingRoute
import com.burkido.onboarding.presentation.navigation.onboardingScreen
import com.medicineai.paywall.presentation.navigation.navigateToPaywall
import kotlinx.serialization.Serializable

@Serializable data object OnboardingGraph

fun NavGraphBuilder.onboardingGraph(navHostController: NavHostController) {
    navigation<OnboardingGraph>(startDestination = OnboardingRoute) {
        onboardingScreen(
            onOnboardingCompleted = {
                navHostController.navigateToPaywall(
                    screenCode = "ONBOARDING",
                    navOptions = null
                )
            }
        )
    }
}