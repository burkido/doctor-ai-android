package com.burkido.presentation.designsystem.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme

/**
 * Custom bottom navigation bar.
 */
@Composable
fun MedicineAINavigationBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    NavigationBar(
        modifier = modifier,
        contentColor = MedicineAINavigationDefaults.navigationContentColor(),
        tonalElevation = 0.dp,
        content = content,
    )
}

/**
 * Custom navigation bar item for the bottom navigation bar.
 */
@Composable
fun RowScope.MedicineAINavigationBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    alwaysShowLabel: Boolean = true,
    icon: @Composable () -> Unit,
    selectedIcon: @Composable () -> Unit = icon,
    label: @Composable (() -> Unit)? = null,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = if (selected) selectedIcon else icon,
        modifier = modifier,
        enabled = enabled,
        label = label,
        alwaysShowLabel = alwaysShowLabel,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MedicineAINavigationDefaults.navigationSelectedItemColor(),
            unselectedIconColor = MedicineAINavigationDefaults.navigationContentColor(),
            selectedTextColor = MedicineAINavigationDefaults.navigationSelectedItemColor(),
            unselectedTextColor = MedicineAINavigationDefaults.navigationContentColor(),
            indicatorColor = MedicineAINavigationDefaults.navigationIndicatorColor(),
        ),
    )
}

/**
 * Preview for the bottom navigation bar.
 */
@PreviewLightDark
@Composable
fun MedicineAINavigationBarPreview() {
    val items = listOf("For you", "Saved", "Interests")
    val icons = listOf(
        BoltIcon,
        BoltIcon,
        BoltIcon,
    )
    val selectedIcons = listOf(
        BoltIcon,
        BoltIcon,
        BoltIcon,
    )

    MedicineAITheme {
        MedicineAINavigationBar {
            items.forEachIndexed { index, item ->
                MedicineAINavigationBarItem(
                    icon = {
                        Icon(
                            imageVector = icons[index],
                            contentDescription = item,
                        )
                    },
                    selectedIcon = {
                        Icon(
                            imageVector = selectedIcons[index],
                            contentDescription = item,
                        )
                    },
                    label = { Text(item) },
                    selected = index == 0,
                    onClick = { },
                )
            }
        }
    }
}

/**
 * Default values for the navigation bar.
 */
object MedicineAINavigationDefaults {
    @Composable
    fun navigationContentColor() = MaterialTheme.colorScheme.onSurfaceVariant

    @Composable
    fun navigationSelectedItemColor() = MaterialTheme.colorScheme.onPrimaryContainer

    @Composable
    fun navigationIndicatorColor() = MaterialTheme.colorScheme.primaryContainer
}
