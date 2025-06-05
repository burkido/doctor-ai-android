package com.burkido.presentation.designsystem.components.utils

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.flow.collectLatest

/**
 * Creates a nested scroll connection that hides/shows the navigation bar based on scroll direction
 */
@Composable
fun rememberNavigationBarScrollBehavior(): NavigationBarScrollBehavior {
    return remember { NavigationBarScrollBehavior() }
}

class NavigationBarScrollBehavior {
    private var _isVisible = mutableStateOf(true)
    val isVisible: State<Boolean> = _isVisible
    
    private var scrollOffset = 0f
    private val scrollThreshold = 100f
    
    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val delta = available.y
            scrollOffset += delta
            
            when {
                scrollOffset > scrollThreshold -> {
                    _isVisible.value = true
                    scrollOffset = scrollThreshold
                }
                scrollOffset < -scrollThreshold -> {
                    _isVisible.value = false
                    scrollOffset = -scrollThreshold
                }
            }
            
            return Offset.Zero
        }
        
        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            // Reset scroll offset after fling to prevent issues
            if (available.y == 0f) {
                scrollOffset = 0f
            }
            return super.onPostFling(consumed, available)
        }
    }
    
    fun show() {
        _isVisible.value = true
        scrollOffset = scrollThreshold
    }
    
    fun hide() {
        _isVisible.value = false
        scrollOffset = -scrollThreshold
    }
}

/**
 * Creates a scroll behavior that observes LazyListState and automatically hides/shows navigation
 */
@Composable
fun rememberNavigationBarScrollBehaviorForLazyList(
    lazyListState: LazyListState
): State<Boolean> {
    val isVisible = remember { mutableStateOf(true) }
    var lastScrollIndex by remember { mutableStateOf(0) }
    var lastScrollOffset by remember { mutableStateOf(0) }
    
    LaunchedEffect(lazyListState) {
        snapshotFlow {
            lazyListState.firstVisibleItemIndex to lazyListState.firstVisibleItemScrollOffset
        }.collectLatest { (currentIndex, currentOffset) ->
            val isScrollingDown = when {
                currentIndex > lastScrollIndex -> true
                currentIndex < lastScrollIndex -> false
                else -> currentOffset > lastScrollOffset
            }
            
            // Only hide/show if there's significant scroll movement
            val scrollDelta = kotlin.math.abs(currentOffset - lastScrollOffset)
            if (scrollDelta > 50 || currentIndex != lastScrollIndex) {
                isVisible.value = !isScrollingDown || currentIndex == 0
            }
            
            lastScrollIndex = currentIndex
            lastScrollOffset = currentOffset
        }
    }
    
    return isVisible
}

/**
 * Animated float for smooth navigation bar transitions
 */
@Composable
fun animatedNavigationBarVisibility(
    visible: Boolean,
    animationDurationMs: Int = 300
): Float {
    return animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(animationDurationMs),
        label = "navigationBarVisibility"
    ).value
}
