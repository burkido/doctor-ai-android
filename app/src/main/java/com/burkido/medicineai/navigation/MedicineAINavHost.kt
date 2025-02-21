package com.burkido.medicineai.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import com.burkido.medicineai.toKClassRoute
import com.burkido.medicineai.ui.MedicineAIAppState
import timber.log.Timber

@Composable
fun MedicineAINavHost(
    appState: MedicineAIAppState,
    startDestination: String,
    padding: PaddingValues
) {

    val navController = appState.navController

    // Handle authentication events
    // TODO: move to data store preferences
    //appState.HandleAuthenticationEvents()

    val startDestinationns = startDestination.toKClassRoute()

    Timber.d("startDestinationns: $startDestinationns")

    NavHost(
        navController = navController,
        startDestination = startDestination.toKClassRoute(),
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
    ) {
        onboardingGraph(navController)
        authGraph(navController)
        homeGraph(navController)
        //inboxGraph(navController)
    }
}