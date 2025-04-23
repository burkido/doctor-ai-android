package com.medicineai.help.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.medicineai.help.presentation.HelpScreen
import kotlinx.serialization.Serializable

@Serializable
data object HelpRoute

fun NavController.navigateToHelp(navOptions: NavOptions? = null) {
    this.navigate(HelpRoute, navOptions)
}

fun NavGraphBuilder.helpScreen(
    onBackClick: () -> Unit
) {
    composable<HelpRoute>{
        HelpScreen(
            onBackClick = onBackClick,
        )
    }
}