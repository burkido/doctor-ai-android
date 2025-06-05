package com.burkido.presentation.designsystem.components.demo

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.components.AnimatedMedicineAINavigationBar
import com.burkido.presentation.designsystem.components.MedicineAINavigationBar
import com.burkido.presentation.designsystem.components.NavigationItem
import com.burkido.presentation.designsystem.components.utils.rememberNavigationBarScrollBehavior
import com.burkido.presentation.designsystem.components.utils.rememberNavigationBarScrollBehaviorForLazyList
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme

/**
 * Demo screen showcasing all navigation bar animations
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationBarAnimationDemo() {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Basic Animations", "Advanced Animations", "Scroll Behavior")
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Tab Bar
        TabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.fillMaxWidth()
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }
        
        // Content based on selected tab
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTabIndex) {
                0 -> BasicAnimationsDemo()
                1 -> AdvancedAnimationsDemo()
                2 -> ScrollBehaviorDemo()
            }
        }
    }
}

/**
 * Demo of basic navigation bar animations
 */
@Composable
private fun BasicAnimationsDemo() {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var isVisible by remember { mutableStateOf(true) }
    
    val navigationItems = remember {
        listOf(
            NavigationItem(BoltIcon, BoltIcon, "Home"),
            NavigationItem(BoltIcon, BoltIcon, "Search"),
            NavigationItem(BoltIcon, BoltIcon, "Favorites"),
            NavigationItem(BoltIcon, BoltIcon, "Profile")
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Basic Navigation Bar",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Enhanced with slide-in animation, icon scaling, and color transitions",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Button(
                    onClick = { isVisible = !isVisible },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isVisible) "Hide Navigation" else "Show Navigation")
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Basic Navigation Bar Demo
        MedicineAINavigationBar(visible = isVisible) {
            navigationItems.forEachIndexed { index, item ->
                com.burkido.presentation.designsystem.components.MedicineAINavigationBarItem(
                    selected = selectedIndex == index,
                    onClick = { selectedIndex = index },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label
                        )
                    },
                    selectedIcon = {
                        Icon(
                            imageVector = item.selectedIcon,
                            contentDescription = item.label
                        )
                    },
                    label = { Text(item.label) }
                )
            }
        }
    }
}

/**
 * Demo of advanced navigation bar animations
 */
@Composable
private fun AdvancedAnimationsDemo() {
    var selectedIndex by remember { mutableIntStateOf(0) }
    var isVisible by remember { mutableStateOf(true) }
    
    val navigationItems = remember {
        listOf(
            NavigationItem(BoltIcon, BoltIcon, "Home"),
            NavigationItem(BoltIcon, BoltIcon, "Search"),
            NavigationItem(BoltIcon, BoltIcon, "Favorites"),
            NavigationItem(BoltIcon, BoltIcon, "Profile")
        )
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Advanced Navigation Bar",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Features staggered entry animations, pulse effects, ripple interactions, and smooth morphing",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Button(
                    onClick = { isVisible = !isVisible },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isVisible) "Hide Navigation" else "Show Navigation")
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Advanced Navigation Bar Demo
        AnimatedMedicineAINavigationBar(
            items = navigationItems,
            selectedIndex = selectedIndex,
            onItemClick = { selectedIndex = it },
            visible = isVisible
        )
    }
}

/**
 * Demo of scroll behavior with navigation bar
 */
@Composable
private fun ScrollBehaviorDemo() {
    val lazyListState = rememberLazyListState()
    val scrollBehavior = rememberNavigationBarScrollBehavior()
    val isVisible by rememberNavigationBarScrollBehaviorForLazyList(lazyListState)
    var selectedIndex by remember { mutableIntStateOf(0) }
    
    val navigationItems = remember {
        listOf(
            NavigationItem(BoltIcon, BoltIcon, "Home"),
            NavigationItem(BoltIcon, BoltIcon, "Search"),
            NavigationItem(BoltIcon, BoltIcon, "Favorites"),
            NavigationItem(BoltIcon, BoltIcon, "Profile")
        )
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Scroll Behavior Demo",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Scroll down to hide the navigation bar, scroll up to show it again. The navigation bar responds intelligently to scroll direction.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            items(50) { index ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "List Item ${index + 1}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
            
            // Add bottom padding to account for navigation bar
            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
        
        // Navigation bar that responds to scroll
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .alpha(if (isVisible) 1f else 0f)
                .graphicsLayer {
                    translationY = if (isVisible) 0f else 200f
                }
        ) {
            AnimatedMedicineAINavigationBar(
                items = navigationItems,
                selectedIndex = selectedIndex,
                onItemClick = { selectedIndex = it },
                visible = isVisible
            )
        }
    }
}

@PreviewLightDark
@Composable
fun NavigationBarAnimationDemoPreview() {
    MedicineAITheme {
        NavigationBarAnimationDemo()
    }
}
