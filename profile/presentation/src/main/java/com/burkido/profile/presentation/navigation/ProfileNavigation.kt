package com.burkido.profile.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.profile.presentation.ProfileRoute
import kotlinx.serialization.Serializable

@Serializable data object ProfileRoute

fun NavController.navigateToProfile(navOptions: NavOptions) = navigate(
    route = ProfileRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.profileScreen() {
    composable<ProfileRoute> {
        ProfileRoute()
    }
}