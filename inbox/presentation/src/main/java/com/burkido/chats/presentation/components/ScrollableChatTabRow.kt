package com.burkido.chats.presentation.components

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.chats.presentation.model.TabItem

@Composable
fun ScrollableChatTabRow(
    allContent: @Composable () -> Unit,
    favoritesContent: @Composable () -> Unit
) {
    val tabItems: List<TabItem> = TabItem.entries

    var selectedTabIndex by remember {
        mutableIntStateOf(0)
    }
    val pagerState = rememberPagerState {
        tabItems.size
    }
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
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabItems.forEachIndexed { index, item ->
                Tab(
                    selected = index == selectedTabIndex,
                    onClick = {
                        selectedTabIndex = index
                    },
                    text = {
                        Text(text = stringResource(item.title))
                    },
                    icon = {
                        Icon(
                            imageVector = if (index == selectedTabIndex) {
                                ImageVector.vectorResource(item.selectedIcon)
                            } else ImageVector.vectorResource(item.unselectedIcon),
                            contentDescription = stringResource(item.title)
                        )
                    }
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { index ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopStart
            ) {
                when (index) {
                    ALL -> {
                        allContent()
                    }
                    FAVORITES -> {
                        favoritesContent()
                    }
                }
            }
        }
    }
}

private const val ALL = 0
private const val FAVORITES = 1

@Preview
@Composable
private fun ScrollableChatTabRowPreview() {
    ScrollableChatTabRow(
        allContent = { Text(text = "All Chats") },
        favoritesContent = { Text(text = "Favorites") }
    )
}