package com.burkido.auth.presentation.register.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.burkido.auth.presentation.register.RegisterRoute
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRoute(val userId: String? = null, val inviteCode: String? = null)

fun NavController.navigateToRegister(
    userId: String? = null,
    inviteCode: String? = null,
    navOptions: NavOptions? = null
) {
    val route = "register?inviterId=${userId ?: ""}&inviteCode=${inviteCode ?: ""}"
    navigate(route = route, navOptions = navOptions)
}

fun NavGraphBuilder.registerScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    composable<RegisterRoute>(
        deepLinks = listOf(navDeepLink<RegisterRoute>(basePath = "https://$DEEPLINK_DOMAIN/register"))
    ) {
        val userId = it.arguments?.getString("inviterId")
        val inviteCode = it.arguments?.getString("inviteCode")
        RegisterRoute(
            onNavigateToLogin = onNavigateToLogin,
            onNavigateToHome = onNavigateToHome
        )
    }
}

private const val DEEPLINK_DOMAIN = "doctor.assistant.ai"