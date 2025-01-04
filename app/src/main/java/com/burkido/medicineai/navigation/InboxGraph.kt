package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.chat.presentation.navigation.navigateToChat
import com.burkido.inbox.presentation.navigation.InboxRoute
import com.burkido.inbox.presentation.navigation.inboxScreen
import kotlinx.serialization.Serializable
@Serializable data object InboxGraph
//
//fun NavGraphBuilder.inboxGraph(navController: NavHostController) {
//    navigation<InboxGraph>(startDestination = InboxRoute) {
//        inboxScreen(
//            onChatClick = navController::navigateToChat
//        )
//    }
//}
//