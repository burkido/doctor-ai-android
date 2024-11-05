package com.burkido.onboarding.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable data object OnboardingRoute

fun NavController.navigateToOnboarding(navOptions: NavOptions) = navigate(route = OnboardingRoute, navOptions = navOptions)

fun NavGraphBuilder.onboardingScreen() {
    composable<OnboardingRoute>() {
        //OnboardingScreen()
    }
}