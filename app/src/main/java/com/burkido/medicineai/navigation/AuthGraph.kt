package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.auth.presentation.forgotpassword.navigation.forgotPasswordScreen
import com.burkido.auth.presentation.login.navigation.LoginRoute
import com.burkido.auth.presentation.login.navigation.loginScreen
import com.burkido.auth.presentation.register.navigation.registerScreen
import com.burkido.auth.presentation.setpassword.navigation.setPasswordScreen
import kotlinx.serialization.Serializable

@Serializable data object AuthGraph

fun NavGraphBuilder.authGraph(navHostController: NavHostController) {
    navigation<AuthGraph>(startDestination = LoginRoute) {
        loginScreen()
        registerScreen()
        forgotPasswordScreen()
        setPasswordScreen()
    }
}