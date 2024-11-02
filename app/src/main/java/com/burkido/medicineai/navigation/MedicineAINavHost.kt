package com.burkido.medicineai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.navigation
import com.burkido.medicineai.ui.MedicineAIAppState
import com.burkido.onboarding.presentation.navigation.onboardingScreen

@Composable
fun MedicineAINavHost(appState: MedicineAIAppState, startDestination: String) {

    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
//        onboardingGraph(navController)
//        authGraph(navController)
//        homeGraph(navController)
//        chatsGraph(navController)
    }
}

fun NavGraphBuilder.onboardingGraph(navHostController: NavHostController) {
    navigation(
        startDestination = "onboarding",
        route = "onboarding",
    ) {
        onboardingScreen()
    }
}

//fun NavGraphBuilder.authGraph(navHostController: NavHostController) {
//    navigation(
//        startDestination = "login",
//        route = "auth",
//    ) {
//
//    }
//}