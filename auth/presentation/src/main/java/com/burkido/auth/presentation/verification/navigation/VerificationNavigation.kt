package com.burkido.auth.presentation.verification.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.burkido.auth.presentation.verification.VerificationScreen
import kotlinx.serialization.Serializable
import timber.log.Timber

@Serializable
data class VerificationRoute(val token: String? = null)

fun NavController.navigateToVerification(
    token: String? = null,
    navOptions: NavOptions? = null
) {
    navigate(route = VerificationRoute(token), navOptions = navOptions)
}

fun NavGraphBuilder.verificationScreen(
    onVerificationSuccess: () -> Unit
) {
    composable<VerificationRoute>(
        deepLinks = listOf(
            navDeepLink {
                uriPattern = "https://assistlyai.space/doctor/verify/{otp}"
            }
        )
    ) { backStackEntry ->
        val token = backStackEntry.arguments?.getString("otp")
        Timber.d("Verification token: $token")
        VerificationScreen(
            onVerificationSuccess = onVerificationSuccess
        )
    }
}