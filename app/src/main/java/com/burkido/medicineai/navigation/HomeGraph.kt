package com.burkido.medicineai.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import androidx.navigation.navigation
import com.burkido.auth.presentation.login.navigation.navigateToLogin
import com.burkido.auth.presentation.register.navigation.navigateToRegister
import com.burkido.chat.presentation.navigation.chatScreen
import com.burkido.chat.presentation.navigation.navigateToChatWithEmpty
import com.burkido.chat.presentation.navigation.navigateToChatWithInboxAndTopic
import com.burkido.chat.presentation.navigation.navigateToChatWithoutInbox
import com.burkido.home.presentation.navigation.HomeRoute
import com.burkido.home.presentation.navigation.homeScreen
import com.burkido.inbox.presentation.navigation.inboxScreen
import com.medicineai.help.presentation.navigation.helpScreen
import com.medicineai.help.presentation.navigation.navigateToHelp
import com.medicineai.legal.presentation.legalScreen
import com.medicineai.legal.presentation.navigateToLegal
import com.medicineai.paywall.presentation.navigation.navigateToPaywall
import com.medicineai.paywall.presentation.navigation.paywallScreen
import kotlinx.serialization.Serializable

@Serializable data object HomeGraph

fun NavGraphBuilder.homeGraph(navController: NavHostController) {
    navigation<HomeGraph>(startDestination = HomeRoute()) {
        homeScreen(
            onStartChatClick = navController::navigateToChatWithoutInbox,
            onSignOutClick = navController::navigateToLogin,
            onNavigateToLegal = navController::navigateToLegal,
            onHelpClick = navController::navigateToHelp,
            onConvertToNormalUser = navController::navigateToRegister,
            onShowPaywall = { navController.navigateToPaywall("HOME") }
        )
        inboxScreen(
            onNewChatClick = navController::navigateToChatWithEmpty,
            onChatClick = navController::navigateToChatWithInboxAndTopic
        )
        chatScreen(
            onBackClick = navController::popBackStack,
            onNewChatClick = {
                val navOptions = NavOptions.Builder()
                    .setPopUpTo(navController.currentDestination?.id ?: -1, true)
                    .build()
                navController.navigateToChatWithEmpty(navOptions)
            },
            onNavigateToPaywall = { navController.navigateToPaywall("CHAT") }
        )
        legalScreen(onBackClick = navController::popBackStack)
        helpScreen(onBackClick = navController::popBackStack)
    }
}