package com.burkido.auth.presentation.setpassword.navigation


import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.auth.presentation.setpassword.SetPasswordRoute
import kotlinx.serialization.Serializable

@Serializable data object SetPasswordRoute

fun NavController.navigateToSetPassword(navOptions: NavOptions) = navigate(
    route = SetPasswordRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.setPasswordScreen(onSetPasswordSuccessfully: () -> Unit) {
    composable<SetPasswordRoute> {
        SetPasswordRoute(onSetPasswordSuccessfully = onSetPasswordSuccessfully)
    }
}