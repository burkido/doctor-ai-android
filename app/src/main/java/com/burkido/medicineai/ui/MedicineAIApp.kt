package com.burkido.medicineai.ui

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import com.burkido.auth.presentation.login.navigation.navigateToLoginAndClearBackStack
import com.burkido.core.datastore.DatastoreProvider
import com.burkido.medicineai.auth.AuthStateObserver
import com.burkido.medicineai.navigation.MedicineAINavHost
import com.burkido.presentation.designsystem.components.MedicineAINavigationBar
import com.burkido.presentation.designsystem.components.MedicineAINavigationBarItem
import kotlin.reflect.KClass

@Composable
fun MedicineAIApp(
    appState: MedicineAIAppState,
    startDestination: String,
    modifier: Modifier = Modifier,
    deepLinkUri: Uri?,
    datastoreProvider: DatastoreProvider
) {
    val currentDestination = appState.currentDestination
    val isTopLevelDestination = appState.topLevelDestinations.any { destination ->
        currentDestination.isRouteInHierarchy(destination.route)
    }

    val appLinkHandler = remember(appState.navController) {
        AppLinkHandler(appState.navController)
    }

    AuthStateObserver(
        datastoreProvider = datastoreProvider,
        onNavigateToLogin = { appState.navController.navigateToLoginAndClearBackStack() }
    )

    LaunchedEffect(deepLinkUri) {
        deepLinkUri?.let {
            appLinkHandler.handleAppLink(it)
        }
    }

    Scaffold(
        modifier = modifier.navigationBarsPadding(),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedContent(
                targetState = isTopLevelDestination,
                transitionSpec = {
                    slideInVertically { height -> height } togetherWith slideOutVertically { height -> height }
                }
            ) { showBottomBar ->
                if (showBottomBar) {
                    MedicineAINavigationBar {
                        appState.topLevelDestinations.forEach { destination ->
                            val selected = currentDestination.isRouteInHierarchy(destination.route)
                            MedicineAINavigationBarItem(
                                selected = selected,
                                onClick = { appState.navigateToTopLevelDestination(destination) },
                                icon = {
                                    Icon(
                                        imageVector = ImageVector.vectorResource(destination.unselectedIcon),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                selectedIcon = {
                                    Icon(
                                        imageVector = ImageVector.vectorResource(destination.selectedIcon),
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = { Text(stringResource(destination.titleTextId)) },
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier.padding(padding)
        ) {
            MedicineAINavHost(appState = appState, startDestination, padding)
        }
    }
}


private fun NavDestination?.isRouteInHierarchy(route: KClass<*>) =
    this?.hierarchy?.any { it.hasRoute(route) } ?: false