package com.burkido.home.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

fun NavController.navigateToHome(navOptions: NavOptions) = navigate(
    route = HomeRoute,
    navOptions = navOptions
)

fun NavController.navigateToHomeAndClearBackStack() = navigate(route = HomeRoute) {
    popUpTo(graph.id) {
        inclusive = true
    }
}

fun NavGraphBuilder.homeScreen(
    onStartChatClick: (String, String, Int) -> Unit,
    onSignOutClick: () -> Unit,
    onNavigateToLegal: (String, String) -> Unit,
    onHelpClick: () -> Unit,
    onConvertToNormalUser: () -> Unit,
    onShowPaywall: () -> Unit = {}
) {
    composable<HomeRoute> {
        HomeRoute(
            onStartChatClick = onStartChatClick,
            onSignOutClick = onSignOutClick,
            onNavigateToLegal = onNavigateToLegal,
            onHelpClick = onHelpClick,
            onConvertToNormalUser = onConvertToNormalUser,
            onShowPaywall = onShowPaywall
        )
    }
}