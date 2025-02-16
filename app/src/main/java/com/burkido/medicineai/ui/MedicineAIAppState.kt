package com.burkido.medicineai.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navOptions
import com.burkido.inbox.presentation.navigation.navigateToInbox
import com.burkido.home.presentation.navigation.navigateToHome
import com.burkido.medicineai.navigation.TopLevelDestination
import com.burkido.core.domain.AuthenticationManager
import com.burkido.core.domain.AuthState

@Composable
fun rememberMedicineAIAppState(
    navController: NavHostController = rememberNavController(),
    authenticationManager: AuthenticationManager
): MedicineAIAppState {
    return remember(navController, authenticationManager) {
        MedicineAIAppState(navController, authenticationManager)
    }
}

@Stable
class MedicineAIAppState(
    val navController: NavHostController,
    private val authenticationManager: AuthenticationManager
) {

    val currentDestination: NavDestination?
        @Composable get() = navController.currentBackStackEntryAsState().value?.destination

    val currentTopLevelDestination: TopLevelDestination?
        @Composable get() {
            return TopLevelDestination.entries.firstOrNull { topLevelDestination ->
                currentDestination?.hasRoute(route = topLevelDestination.route) ?: false
            }
        }

    val topLevelDestinations: List<TopLevelDestination> = TopLevelDestination.entries

    fun navigateToTopLevelDestination(topLevelDestination: TopLevelDestination) {
        val topLevelNavOptions = navOptions {
            // Pop up to the start destination of the graph to
            // avoid building up a large stack of destinations
            // on the back stack as users select items
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            // Avoid multiple copies of the same destination when
            // reselecting the same item
            launchSingleTop = true
            // Restore state when re-selecting a previously selected item
            restoreState = true
        }

        when (topLevelDestination) {
            TopLevelDestination.HOME -> navController.navigateToHome(topLevelNavOptions)
            TopLevelDestination.INBOX -> navController.navigateToInbox(topLevelNavOptions)
        }
    }

    @Composable
    fun HandleAuthenticationEvents() {
        val authState = authenticationManager.authState.collectAsStateWithLifecycle()
        
        LaunchedEffect(authState.value) {
            when (authState.value) {
                is AuthState.Invalid -> {
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) {
                            inclusive = true
                        }
                    }
                    authenticationManager.resetState()
                }
                else -> Unit
            }
        }
    }
}
