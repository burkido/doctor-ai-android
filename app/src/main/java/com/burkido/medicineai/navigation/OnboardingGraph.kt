package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.auth.presentation.login.navigation.navigateToLoginAndClearBackStack
import com.burkido.onboarding.presentation.navigation.OnboardingRoute
import com.burkido.onboarding.presentation.navigation.onboardingScreen
import kotlinx.serialization.Serializable

@Serializable data object OnboardingGraph

fun NavGraphBuilder.onboardingGraph(navHostController: NavHostController) {
    navigation<OnboardingGraph>(startDestination = OnboardingRoute) {
        onboardingScreen(
            onOnboardingCompleted = {
                navHostController.navigateToLoginAndClearBackStack()
            }
        )
    }
}