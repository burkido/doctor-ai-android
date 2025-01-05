package com.burkido.chat.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.chat.presentation.ChatScreen
import kotlinx.serialization.Serializable

@Serializable
data class ChatRoute(val inboxId: Int, val title: String)

fun NavController.navigateToChatWithInboxAndTopic(inboxId: Int, topicTitle: String, navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(inboxId, topicTitle), navOptions = navOptions)
}

fun NavController.navigateToChatWithEmpty(navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(-1, ""), navOptions = navOptions)
}

fun NavGraphBuilder.chatScreen(
    onBackClick: () -> Unit,
    onChatCleared: () -> Unit
) {
    composable<ChatRoute> {
        ChatScreen(
            onBackClick = onBackClick,
            onChatCleared = onChatCleared
        )
    }
}
