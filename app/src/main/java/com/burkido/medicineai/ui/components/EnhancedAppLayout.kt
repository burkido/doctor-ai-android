package com.burkido.medicineai.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavDestination.Companion.hasRoute
import com.burkido.medicineai.navigation.TopLevelDestination
import com.burkido.medicineai.ui.MedicineAIAppState
import com.burkido.presentation.designsystem.components.AnimatedMedicineAINavigationBar
import com.burkido.presentation.designsystem.components.NavigationItem

/**
 * Enhanced app layout with animated navigation bar
 */
@Composable
fun EnhancedMedicineAIAppLayout(
    appState: MedicineAIAppState,
    isTopLevelDestination: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // Convert top level destinations to navigation items
    val navigationItems = remember(appState.topLevelDestinations) {
        appState.topLevelDestinations.map { destination ->
            NavigationItem(
                icon = ImageVector.vectorResource(destination.unselectedIcon),
                selectedIcon = ImageVector.vectorResource(destination.selectedIcon),
                label = when (destination) {
                    TopLevelDestination.HOME -> "Home"
                    TopLevelDestination.INBOX -> "Inbox"
                }
            )
        }
    }
    
    // Find current selected index
    val selectedIndex = remember(appState.currentDestination, appState.topLevelDestinations) {
        appState.topLevelDestinations.indexOfFirst { destination ->
            appState.currentDestination?.hasRoute(destination.route) ?: false
        }.takeIf { it >= 0 } ?: 0
    }
    
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (isTopLevelDestination) {
                AnimatedMedicineAINavigationBar(
                    items = navigationItems,
                    selectedIndex = selectedIndex,
                    onItemClick = { index ->
                        appState.topLevelDestinations.getOrNull(index)?.let { destination ->
                            appState.navigateToTopLevelDestination(destination)
                        }
                    },
                    visible = isTopLevelDestination
                )
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            content()
        }
    }
}
