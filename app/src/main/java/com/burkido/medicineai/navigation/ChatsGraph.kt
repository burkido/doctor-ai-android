package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.navigation
import com.burkido.chats.presentation.navigation.ChatsRoute
import com.burkido.chats.presentation.navigation.chatsScreen
import kotlinx.serialization.Serializable

@Serializable data object ChatsGraph

fun NavGraphBuilder.chatsGraph(navController: NavHostController) {
    navigation<ChatsGraph>(startDestination = ChatsRoute) {
        chatsScreen()
    }
}