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
data object SetPasswordRoute

fun NavController.navigateToSetPassword(navOptions: NavOptions) = navigate(
    route = SetPasswordRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.setPasswordScreen(onSetPasswordSuccessfully: () -> Unit) {
    composable<SetPasswordRoute>(
        deepLinks = listOf(navDeepLink {
            uriPattern = "https://assistlyai.space/doctor/reset-password?token={token}"
        })
    ) { backStackEntry ->
        val token = backStackEntry.arguments?.getString("token") ?: ""
        Timber.d("token: $token")
        SetPasswordRoute(onSetPasswordSuccessfully = onSetPasswordSuccessfully)
    }
}