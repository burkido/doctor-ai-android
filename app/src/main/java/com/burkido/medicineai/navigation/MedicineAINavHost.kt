package com.burkido.medicineai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import com.burkido.medicineai.ui.MedicineAIAppState
import com.burkido.onboarding.presentation.navigation.OnboardingRoute

@Composable
fun MedicineAINavHost(appState: MedicineAIAppState, startDestination: String) {

    val navController = appState.navController

    NavHost(
        navController = navController,
        startDestination = OnboardingGraph
    ) {
        onboardingGraph(navController)
        authGraph(navController)
        homeGraph(navController)
        chatsGraph(navController)
    }
}