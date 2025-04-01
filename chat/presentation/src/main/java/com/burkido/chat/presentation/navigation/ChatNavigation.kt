package com.burkido.chat.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.chat.presentation.ChatScreen
import kotlinx.serialization.Serializable

@Serializable
data class ChatRoute(val inboxId: Long, val title: String, val topic: String, val iconId: Int)

fun NavController.navigateToChatWithInboxId(
    inboxId: Long,
    navOptions: NavOptions? = null
) {
    navigate(route = ChatRoute(inboxId, "", "", 0), navOptions = navOptions)
}

fun NavController.navigateToChatWithInboxAndTopic(
    inboxId: Long,
    topic: String,
    title: String,
    iconId: Int,
    navOptions: NavOptions? = null
) {
    navigate(route = ChatRoute(inboxId, topic, title, iconId), navOptions = navOptions)
}

fun NavController.navigateToChatWithoutInbox(
    title: String,
    topic: String,
    iconId: Int,
    navOptions: NavOptions? = null
) {
    navigate(route = ChatRoute(-1, title, topic, iconId), navOptions = navOptions)
}

fun NavController.navigateToChatWithEmpty(navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(-1, "", "", 0), navOptions = navOptions)
}

fun NavGraphBuilder.chatScreen(
    onBackClick: () -> Unit,
    onNewChatClick: () -> Unit
) {
    composable<ChatRoute> {
        ChatScreen(
            onBackClick = onBackClick,
            onNewChatClick = onNewChatClick
        )
    }
}
