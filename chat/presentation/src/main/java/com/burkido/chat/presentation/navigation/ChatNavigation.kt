package com.burkido.chat.presentation.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.chat.presentation.ChatScreen
import kotlinx.serialization.Serializable

@Serializable data class ChatRoute(val inboxId: Long, val title: String, val namespace: String)

fun NavController.navigateToChatWithInboxAndTopic(inboxId: Long, topicTitle: String, namespace: String, navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(inboxId, topicTitle, namespace), navOptions = navOptions)
}

fun NavController.navigateToChatWithoutInbox(topicTitle: String, namespace: String, navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(-1, topicTitle, namespace), navOptions = navOptions)
}

fun NavController.navigateToChatWithEmpty(navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(-1, "", ""), navOptions = navOptions)
}

fun NavGraphBuilder.chatScreen(
    onBackClick: () -> Unit,
    onChatCleared: () -> Unit
) {
    composable<ChatRoute>(
        enterTransition = {
            fadeIn(
                animationSpec = tween(300, easing = FastOutSlowInEasing)
            ) + slideIntoContainer(
                animationSpec = tween(300, easing = EaseIn),
                towards = AnimatedContentTransitionScope.SlideDirection.Start
            )
        },
    ) {
        ChatScreen(
            onBackClick = onBackClick,
            onChatCleared = onChatCleared
        )
    }
}
