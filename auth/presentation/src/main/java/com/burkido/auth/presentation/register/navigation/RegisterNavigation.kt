package com.burkido.auth.presentation.register.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.auth.presentation.register.RegisterRoute
import kotlinx.serialization.Serializable

@Serializable object RegisterRoute

fun NavController.navigateToRegister(navOptions: NavOptions? = null) =
    navigate(route = RegisterRoute, navOptions = navOptions)

fun NavGraphBuilder.registerScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    composable<RegisterRoute> {
        RegisterRoute(
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToHome = onNavigateToHome
        )
    }
}