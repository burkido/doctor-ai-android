package com.burkido.medicineai.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import com.burkido.medicineai.toKClassRoute
import com.burkido.medicineai.ui.MedicineAIAppState

@Composable
fun MedicineAINavHost(
    appState: MedicineAIAppState,
    startDestination: String,
    padding: PaddingValues
) {
    NavHost(
        navController = appState.navController,
        startDestination = startDestination.toKClassRoute(),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        onboardingGraph(appState.navController)
        authGraph(appState.navController)
        homeGraph(appState.navController)
        paywallGraph(appState.navController)
    }
}