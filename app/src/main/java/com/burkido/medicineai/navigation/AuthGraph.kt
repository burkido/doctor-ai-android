package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.auth.presentation.forgotpassword.navigation.forgotPasswordScreen
import com.burkido.auth.presentation.forgotpassword.navigation.navigateToForgotPassword
import com.burkido.auth.presentation.login.navigation.LoginRoute
import com.burkido.auth.presentation.login.navigation.loginScreen
import com.burkido.auth.presentation.login.navigation.navigateToLogin
import com.burkido.auth.presentation.register.navigation.navigateToRegister
import com.burkido.auth.presentation.register.navigation.registerScreen
import com.burkido.auth.presentation.setpassword.navigation.resetPasswordScreen
import com.burkido.auth.presentation.verification.navigation.navigateToVerification
import com.burkido.auth.presentation.verification.navigation.verificationScreen
import com.burkido.home.presentation.navigation.navigateToHomeAndClearBackStack
import kotlinx.serialization.Serializable

@Serializable
data object AuthGraph

// TODO: Update navigate to home graph after updated code in HomeGraph
fun NavGraphBuilder.authGraph(navHostController: NavHostController) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        loginScreen(
            onForgotPasswordClick = navHostController::navigateToForgotPassword,
            onSignUpClick = navHostController::navigateToRegister,
            onSuccessfullyLoggedIn = navHostController::navigateToHomeAndClearBackStack /*{ navHostController.navigate(route = HomeGraph) }*/
        )
        registerScreen(
            onNavigateToLogin = navHostController::navigateToLogin,
            onNavigateToVerification = navHostController::navigateToVerification,
            onNavigateToHome = navHostController::navigateToHomeAndClearBackStack
        )
        forgotPasswordScreen(onBackClick = navHostController::navigateUp)
        resetPasswordScreen(onSetPasswordSuccessfully = navHostController::navigateToLogin)
        verificationScreen(onVerificationSuccess = navHostController::navigateToLogin)
    }
}