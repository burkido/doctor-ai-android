package com.burkido.inbox.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.burkido.inbox.presentation.InboxRoute
import kotlinx.serialization.Serializable

@Serializable data object InboxRoute

fun NavController.navigateToInbox(navOptions: NavOptions? = null) = navigate(
    route = InboxRoute,
    navOptions = navOptions
)

fun NavGraphBuilder.inboxScreen(
    onNewChatClick : () -> Unit,
    onChatClick: (Long, String, String, Int) -> Unit
) {
    composable<InboxRoute> {
        InboxRoute(
            onNewChatClick = onNewChatClick,
            onChatClick = onChatClick
        )
    }
}