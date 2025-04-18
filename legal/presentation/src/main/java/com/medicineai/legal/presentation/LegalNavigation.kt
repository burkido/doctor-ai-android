package com.medicineai.legal.presentation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data class LegalRoute(val title: String, val url: String)

fun NavController.navigateToLegal(
    title: String,
    url: String,
    navOptions: NavOptions? = null
) = navigate(
    route = LegalRoute(title, url),
    navOptions = navOptions
)

fun NavGraphBuilder.legalScreen(
    onBackClick: () -> Unit
) {
    composable<LegalRoute> {
        LegalScreen(
            onBackClick = onBackClick
        )
    }
}

