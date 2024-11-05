package com.burkido.medicineai.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.navigation
import com.burkido.auth.presentation.login.navigation.LoginRoute
import com.burkido.auth.presentation.login.navigation.loginScreen
import com.burkido.auth.presentation.register.navigation.registerScreen
import com.burkido.chats.presentation.navigation.ChatsRoute
import com.burkido.chats.presentation.navigation.chatsScreen
import com.burkido.home.presentation.navigation.HomeRoute
import com.burkido.home.presentation.navigation.homeScreen
import com.burkido.medicineai.ui.MedicineAIAppState
import com.burkido.onboarding.presentation.navigation.OnboardingRoute
import com.burkido.onboarding.presentation.navigation.onboardingScreen
import kotlinx.serialization.Serializable

@Composable
fun MedicineAINavHost(appState: MedicineAIAppState, startDestination: String) {

    val navController = appState.navController

    NavHost(
        navController = navController,
        startDestination = ForYouRoute
    ) {
        onboardingGraph(navController)
        authGraph(navController)
        homeGraph(navController)
        chatsGraph(navController)
    }
}

@Serializable data object OnboardingGraph
fun NavGraphBuilder.onboardingGraph(navHostController: NavHostController) {
    navigation<OnboardingGraph>(startDestination = OnboardingRoute) {
        onboardingScreen()
    }
}

@Serializable data object AuthGraph
fun NavGraphBuilder.authGraph(navHostController: NavHostController) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        loginScreen()
        registerScreen()
    }
}

@Serializable data object HomeGraph
private fun NavGraphBuilder.homeGraph(navController: NavHostController) {
    navigation<HomeGraph>(startDestination = HomeRoute) {
        homeScreen()
    }
}

@Serializable data object ChatsGraph
private fun NavGraphBuilder.chatsGraph(navController: NavHostController) {
    navigation<ChatsGraph>(startDestination = ChatsRoute) {
        chatsScreen()
    }
}