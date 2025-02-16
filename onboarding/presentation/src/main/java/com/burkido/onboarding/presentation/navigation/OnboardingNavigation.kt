package com.burkido.onboarding.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.onboarding.presentation.OnboardingRoute
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute

fun NavController.navigateToOnboarding(navOptions: NavOptions) = navigate(route = OnboardingRoute, navOptions = navOptions)

fun NavGraphBuilder.onboardingScreen(
    onOnboardingCompleted: () -> Unit
) {
    composable<OnboardingRoute> {
        OnboardingRoute(onOnboardingCompleted = onOnboardingCompleted)
    }
}