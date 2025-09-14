package com.burkido.auth.presentation.register.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.burkido.auth.presentation.register.RegisterRoute as RegisterScreen
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRoute(val inviterId: String? = null, val inviteCode: String? = null)

fun NavController.navigateToRegister(
    inviterId: String? = null,
    inviteCode: String? = null,
    navOptions: NavOptions? = null
) {
    navigate(route = RegisterRoute(inviterId, inviteCode), navOptions = navOptions)
}

fun NavGraphBuilder.registerScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToVerification: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    composable<RegisterRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "https://$DEEPLINK_DOMAIN/doctor/register/{inviterId}/{inviteCode}"
            }
        )
    ) { _ ->
        RegisterScreen(
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToVerification = onNavigateToVerification,
            onNavigateToHome = onNavigateToHome
        )
    }
}

private const val DEEPLINK_DOMAIN = "assistlyai.space"