package com.burkido.auth.presentation.setpassword.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.burkido.auth.presentation.setpassword.SetPasswordRoute
import kotlinx.serialization.Serializable
import timber.log.Timber

@Serializable
data object ResetPasswordRoute

fun NavController.navigateToResetPassword(navOptions: NavOptions) = navigate(
    route = ResetPasswordRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.resetPasswordScreen(onSetPasswordSuccessfully: () -> Unit) {
    composable<ResetPasswordRoute>(
        deepLinks = listOf(navDeepLink {
            uriPattern = "https://assistlyai.space/doctor/reset-password/{token}"
        })
    ) { backStackEntry ->
        val token = backStackEntry.arguments?.getString("token") ?: ""
        Timber.d("token: $token")
        SetPasswordRoute(onSetPasswordSuccessfully = onSetPasswordSuccessfully)
    }
}