package com.burkido.inbox.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.inbox.presentation.extension.logTabSwitch
import com.burkido.inbox.presentation.model.TabItem
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.medicineai.core.analytics.LocalAnalyticsHelper

@Composable
fun ScrollableChatTabRow(
    allContent: @Composable () -> Unit,
    favoritesContent: @Composable () -> Unit,
) {
    val tabItems: List<TabItem> = TabItem.entries
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState { tabItems.size }
    val logger = LocalAnalyticsHelper.current

    LaunchedEffect(selectedTabIndex) {
        pagerState.animateScrollToPage(selectedTabIndex)
    }
    LaunchedEffect(pagerState.currentPage, pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress) {
            selectedTabIndex = pagerState.currentPage
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TabRow(
            selectedTabIndex = selectedTabIndex,
            modifier = Modifier.fillMaxWidth(),
        ) {
            tabItems.forEachIndexed { index, tabItem ->
                Tab(
                    selected = index == selectedTabIndex,
                    onClick = { 
                        if (index != selectedTabIndex) {
                            val tabName = when (index) {
                                ALL -> "all"
                                FAVORITES -> "favorites"
                                else -> "unknown"
                            }
                            logger.logTabSwitch(tabName)
                            selectedTabIndex = index 
                        }
                    },
                    text = {
                        Text(text = stringResource(tabItem.title))
                    },
                    icon = {
                        Icon(
                            imageVector = if (index == selectedTabIndex) ImageVector.vectorResource(tabItem.selectedIcon)
                            else ImageVector.vectorResource(tabItem.unselectedIcon),
                            contentDescription = stringResource(tabItem.title)
                        )
                    }
                )
            }
        }
        Box {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { index ->
                when (index) {
                    ALL -> allContent()
                    FAVORITES -> favoritesContent()
                }
            }
        }
    }
}

private const val ALL = 0
private const val FAVORITES = 1

@PreviewLightDark
@Composable
private fun ScrollableChatTabRowPreview() {
    MedicineAITheme {
        ScrollableChatTabRow(
            allContent = { Text(text = "All Chats") },
            favoritesContent = { Text(text = "Favorites") }
        )
    }
}