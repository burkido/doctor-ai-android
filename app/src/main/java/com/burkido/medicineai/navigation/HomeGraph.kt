package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.chat.presentation.navigation.navigateToChat
import com.burkido.chat.presentation.navigation.navigateToChatStart
import com.burkido.home.presentation.navigation.HomeRoute
import com.burkido.home.presentation.navigation.homeScreen
import com.burkido.inbox.presentation.navigation.inboxScreen
import com.burkido.profile.presentation.navigation.profileScreen
import kotlinx.serialization.Serializable

@Serializable data object HomeGraph

fun NavGraphBuilder.homeGraph(navController: NavHostController) {
    navigation<HomeGraph>(startDestination = HomeRoute) {
        homeScreen(
            onStartChatClick = navController::navigateToChat
        )
        inboxScreen(
            onNewChatClick = navController::navigateToChatStart,
            onChatClick = navController::navigateToChat
        )
        profileScreen()
    }
}