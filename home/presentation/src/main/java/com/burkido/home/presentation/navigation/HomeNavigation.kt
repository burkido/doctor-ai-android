package com.burkido.home.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

fun NavController.navigateToHome(navOptions: NavOptions? = null) = navigate(
    route = HomeRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.homeScreen(
    onStartChatClick: (String, String) -> Unit,
    onSignOutClick: () -> Unit
) {
    composable<HomeRoute> {
        HomeRoute(
            onStartChatClick = onStartChatClick,
            onSignOutClick = onSignOutClick
        )
    }
}