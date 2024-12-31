package com.burkido.chat.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.chat.presentation.ChatRoute
import kotlinx.serialization.Serializable

@Serializable data class ChatRoute(val topicTitle: String)

fun NavController.navigateToChat(navOptions: NavOptions) = navigate(
    route = ChatRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.chatScreen() {
    composable<ChatRoute> {
        ChatRoute()
    }
}