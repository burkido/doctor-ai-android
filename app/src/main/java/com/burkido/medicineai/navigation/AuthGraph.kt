package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navOptions
import androidx.navigation.navigation
import com.burkido.auth.presentation.forgotpassword.navigation.forgotPasswordScreen
import com.burkido.auth.presentation.forgotpassword.navigation.navigateToForgotPassword
import com.burkido.auth.presentation.login.navigation.LoginRoute
import com.burkido.auth.presentation.login.navigation.loginScreen
import com.burkido.auth.presentation.login.navigation.navigateToLogin
import com.burkido.auth.presentation.register.navigation.navigateToRegister
import com.burkido.auth.presentation.register.navigation.registerScreen
import com.burkido.auth.presentation.setpassword.navigation.SetPasswordRoute
import com.burkido.auth.presentation.setpassword.navigation.setPasswordScreen
import com.burkido.home.presentation.navigation.navigateToHome
import kotlinx.serialization.Serializable

@Serializable data object AuthGraph

// TODO: Update navigate to home graph after updated code in HomeGraph
fun NavGraphBuilder.authGraph(navHostController: NavHostController) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        loginScreen(
            onForgotPasswordClick = navHostController::navigateToForgotPassword,
            onSignUpClick = navHostController::navigateToRegister,
            onSuccessfullyLoggedIn = { navHostController.navigate(route = HomeGraph) }
        )
        registerScreen(
            onNavigateToLogin = navHostController::navigateUp,
            onNavigateToHome = navHostController::navigateToHome
        )
        forgotPasswordScreen(onBackClick = navHostController::navigateUp)
        setPasswordScreen(
            onSetPasswordSuccessfully = {
                val navOptions = navOptions {
                    popUpTo<SetPasswordRoute>()
                }
                navHostController.navigateToLogin(navOptions)
            }
        )
    }
}