package com.burkido.chat.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.chat.presentation.ChatScreen
import kotlinx.serialization.Serializable

@Serializable
data class ChatRoute(val topicTitle: String)

fun NavController.navigateToChat(topicTitle: String, navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(topicTitle), navOptions = navOptions)
}

fun NavGraphBuilder.chatScreen(
    onBackClick: () -> Unit,
) {
    composable<ChatRoute> {
        ChatScreen(
            onBackClick = onBackClick
        )
    }
}
