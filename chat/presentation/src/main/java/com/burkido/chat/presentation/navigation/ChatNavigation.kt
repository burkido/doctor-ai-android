package com.burkido.chat.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.burkido.chat.presentation.ChatScreen
import kotlinx.serialization.Serializable
import timber.log.Timber

@Serializable
data class ChatRoute(val inboxId: Long, val title: String, val topic: String, val iconId: Int, val hasPurchased: Boolean)

fun NavController.navigateToChatWithInboxAndTopic(
    inboxId: Long,
    topic: String,
    title: String,
    iconId: Int,
    navOptions: NavOptions? = null
) {
    navigate(route = ChatRoute(inboxId, topic, title, iconId, false), navOptions = navOptions)
}

fun NavController.navigateToChatWithoutInbox(
    title: String,
    topic: String,
    iconId: Int,
    navOptions: NavOptions? = null
) {
    navigate(route = ChatRoute(-1, title, topic, iconId, false), navOptions = navOptions)
}

fun NavController.navigateToChatWithEmpty(navOptions: NavOptions? = null) {
    navigate(route = ChatRoute(-1, "", "", 0, false), navOptions = navOptions)
}

fun NavGraphBuilder.chatScreen(
    onBackClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onNavigateToPaywall: () -> Unit
) {
    composable<ChatRoute> { backStackEntry ->
        val homeRoute = backStackEntry.toRoute<ChatRoute>()

        // Check if there's a subscription purchase result from savedStateHandle (for HOME case)
        val subscriptionFromSavedState = backStackEntry.savedStateHandle.get<Boolean>("subscription_purchased")

        ChatScreen(
            onBackClick = onBackClick,
            onNewChatClick = onNewChatClick,
            onNavigateToPaywall = onNavigateToPaywall,
            hasPurchased = subscriptionFromSavedState ?: homeRoute.hasPurchased,
        )
    }
}
