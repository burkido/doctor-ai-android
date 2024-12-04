package com.burkido.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.home.presentation.components.*
import com.burkido.presentation.designsystem.theme.*
import com.medicineai.home.presentation.R

@Composable
fun HomeRoute() {
    HomeScreen()
}

@Composable
private fun HomeScreen() {
    val exploreTopicItems = listOf(
        ExploreTopicItem(BoltIcon, "Title 1", "Description 1"),
        ExploreTopicItem(BoltIcon, "Title 2", "Description 2"),
        ExploreTopicItem(BoltIcon, "Title 3", "Description 3"),
        ExploreTopicItem(BoltIcon, "Title 4", "Description 4"),
        ExploreTopicItem(BoltIcon, "Title 5", "Description 5"),
        ExploreTopicItem(BoltIcon, "Title 6", "Description 6"),
        ExploreTopicItem(BoltIcon, "Title 7", "Description 7"),
        ExploreTopicItem(BoltIcon, "Title 8", "Description 8"),
        ExploreTopicItem(BoltIcon, "Title 9", "Description 9"),
        ExploreTopicItem(BoltIcon, "Title 10", "Description 10"),
        ExploreTopicItem(BoltIcon, "Title 11", "Description 11"),
        ExploreTopicItem(BoltIcon, "Title 12", "Description 12"),
        ExploreTopicItem(BoltIcon, "Title 13", "Description 13"),
    )
    var isProfileExpanded by remember { mutableStateOf(false) }
    var isRemainingCreditExpanded by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            UserRelatedTopBar(
                onRemainingCreditClick = {},
                onInviteFriendClick = {},
                onProfileClick = {}
            )
        }
        item { Spacer(modifier = Modifier.height(100.dp)) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            MessageWriter(onVoiceInputClick = {})
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(R.string.explore),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(MaterialTheme.spacing.medium)
            )
        }
        items(
            items = exploreTopicItems,
            key = { item -> item.title },
        ) { item ->
            ExploreTopicItem(item)
        }
    }

    ProfileBottomSheet(
        isExpanded = isProfileExpanded,
        onDismiss = { isProfileExpanded = false },
        isProAccount = false,
        creditCount = 7
    )

    RemainingCreditsBottomSheet(
        isExpanded = isRemainingCreditExpanded,
        onDismiss = { isRemainingCreditExpanded = false },
        onUpgradeClick = {}
    )
}

@PreviewLightDark
@Composable
fun HomePreview() {
    MedicineAITheme {
        HomeScreen()
    }
}