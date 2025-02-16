package com.burkido.auth.presentation.forgotpassword.navigation


import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.auth.presentation.forgotpassword.ForgotPasswordRoute
import kotlinx.serialization.Serializable

@Serializable data object ForgotPasswordRoute

fun NavController.navigateToForgotPassword(navOptions: NavOptions? = null) = navigate(
    route = ForgotPasswordRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.forgotPasswordScreen(
    onBackClick: () -> Unit
) {
    composable<ForgotPasswordRoute> {
        ForgotPasswordRoute(onBackClick = onBackClick)
    }
}