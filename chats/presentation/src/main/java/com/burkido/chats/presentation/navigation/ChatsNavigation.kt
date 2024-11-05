package com.burkido.chats.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.chats.presentation.ChatsRoute
import kotlinx.serialization.Serializable

@Serializable data object ChatsRoute

fun NavController.navigateToChats(navOptions: NavOptions) = navigate(
    route = ChatsRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.chatsScreen() {
    composable<ChatsRoute> {
        ChatsRoute()
    }
}