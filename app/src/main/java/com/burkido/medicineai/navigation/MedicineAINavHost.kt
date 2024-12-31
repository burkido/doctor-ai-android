package com.burkido.medicineai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import com.burkido.medicineai.toKClassRoute
import com.burkido.medicineai.ui.MedicineAIAppState

@Composable
fun MedicineAINavHost(appState: MedicineAIAppState, startDestination: String) {

    val navController = appState.navController

    NavHost(
        navController = navController,
        startDestination = startDestination.toKClassRoute()
    ) {
        onboardingGraph(navController)
        authGraph(navController)
        homeGraph(navController)
        //inboxGraph(navController)
    }
}