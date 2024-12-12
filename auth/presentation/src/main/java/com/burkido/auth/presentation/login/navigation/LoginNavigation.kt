package com.burkido.auth.presentation.login.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.auth.presentation.login.LoginRoute
import kotlinx.serialization.Serializable

@Serializable data object LoginRoute

fun NavController.navigateToLogin(navOptions: NavOptions? = null) {
    navigate(route = LoginRoute, navOptions = navOptions)
}

fun NavController.navigateToLoginAndClearBackStack() {
    navigate(route = LoginRoute) {
        popUpTo(graph.startDestinationId) {
            inclusive = true
        }
    }
}

fun NavGraphBuilder.loginScreen(
    onForgotPasswordClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onSuccessfullyLoggedIn: () -> Unit
) {
    composable<LoginRoute> {
        LoginRoute(
            onForgotPasswordClick = onForgotPasswordClick,
            onSignUpClick = onSignUpClick,
            onSuccessfullyLoggedIn = onSuccessfullyLoggedIn
        )
    }
}