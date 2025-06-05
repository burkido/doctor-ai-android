package com.burkido.presentation.designsystem.components.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import com.burkido.medicineai.navigation.TopLevelDestination
import com.burkido.presentation.designsystem.components.NavigationItem

/**
 * Utility functions for navigation bar animations
 */

/**
 * Navigation bar style options
 */
enum class NavigationBarStyle {
    BASIC,      // Enhanced basic navigation with slide-in and scaling
    ADVANCED,   // Full animation suite with staggered entry and pulse effects
    MINIMAL     // Standard Material 3 navigation without custom animations
}

/**
 * Convert TopLevelDestination list to NavigationItem list for advanced navigation bar
 */
@Composable
fun List<TopLevelDestination>.toNavigationItems(): List<NavigationItem> {
    return remember(this) {
        map { destination ->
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
}

/**
 * Get the selected index from current destination and top level destinations
 */
fun findSelectedIndex(
    currentDestination: androidx.navigation.NavDestination?,
    topLevelDestinations: List<TopLevelDestination>
): Int {
    return topLevelDestinations.indexOfFirst { destination ->
        currentDestination?.hasRoute(destination.route) ?: false
    }.takeIf { it >= 0 } ?: 0
}

/**
 * Animation configuration presets
 */
object NavigationAnimationPresets {
    
    /**
     * Subtle animations - minimal but polished
     */
    val Subtle = NavigationAnimationConfig(
        slideAnimationDuration = 400,
        scaleAnimationDuration = 200,
        colorTransitionDuration = 150,
        staggerDelay = 50,
        enablePulse = false,
        enableRipple = true,
        maxScale = 1.05f
    )
    
    /**
     * Standard animations - balanced feel
     */
    val Standard = NavigationAnimationConfig(
        slideAnimationDuration = 500,
        scaleAnimationDuration = 300,
        colorTransitionDuration = 300,
        staggerDelay = 100,
        enablePulse = true,
        enableRipple = true,
        maxScale = 1.1f
    )
    
    /**
     * Energetic animations - more pronounced effects
     */
    val Energetic = NavigationAnimationConfig(
        slideAnimationDuration = 600,
        scaleAnimationDuration = 400,
        colorTransitionDuration = 250,
        staggerDelay = 150,
        enablePulse = true,
        enableRipple = true,
        maxScale = 1.15f
    )
}

/**
 * Configuration for navigation animations
 */
data class NavigationAnimationConfig(
    val slideAnimationDuration: Int = 500,
    val scaleAnimationDuration: Int = 300,
    val colorTransitionDuration: Int = 300,
    val staggerDelay: Long = 100L,
    val enablePulse: Boolean = true,
    val enableRipple: Boolean = true,
    val maxScale: Float = 1.1f
)

/**
 * Quick style switcher for development/testing
 */
@Composable
fun rememberNavigationBarStyleManager(
    initialStyle: NavigationBarStyle = NavigationBarStyle.BASIC
): NavigationBarStyleManager {
    return remember { NavigationBarStyleManager(initialStyle) }
}

class NavigationBarStyleManager(
    initialStyle: NavigationBarStyle
) {
    private var _currentStyle = androidx.compose.runtime.mutableStateOf(initialStyle)
    val currentStyle: androidx.compose.runtime.State<NavigationBarStyle> = _currentStyle
    
    fun setStyle(style: NavigationBarStyle) {
        _currentStyle.value = style
    }
    
    fun cycleStyle() {
        _currentStyle.value = when (_currentStyle.value) {
            NavigationBarStyle.BASIC -> NavigationBarStyle.ADVANCED
            NavigationBarStyle.ADVANCED -> NavigationBarStyle.MINIMAL
            NavigationBarStyle.MINIMAL -> NavigationBarStyle.BASIC
        }
    }
}
