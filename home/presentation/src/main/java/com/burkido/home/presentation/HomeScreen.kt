package com.burkido.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.home.presentation.components.CircleWithDynamicBorderAndContent
import com.burkido.home.presentation.components.ExploreTopicItem
import com.burkido.home.presentation.components.ExploreTopics
import com.burkido.home.presentation.components.ProfileBottomSheet
import com.burkido.home.presentation.components.RemainingCreditsBottomSheet
import com.burkido.home.presentation.components.UserRelatedTopBar
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun HomeRoute() {
    HomeScreen()
}

@Composable
private fun HomeScreen() {
    var isProfileExpanded by remember { mutableStateOf(false) }
    var isRemainingCreditExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer),
    ) {
        UserRelatedTopBar(
            onRemainingCreditClick = {},
            onInviteFriendClick = {},
            onProfileClick = {}
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircleWithDynamicBorderAndContent()
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
            ExploreTopics(
                items = listOf(
                    ExploreTopicItem(BoltIcon, "Title 1", "Description 1"),
                    ExploreTopicItem(BoltIcon, "Title 2", "Description 2"),
                    ExploreTopicItem(BoltIcon, "Title 3", "Description 3"),
                )
            )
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
        onUpgradeClick = { }
    )
}

@PreviewLightDark
@Composable
fun HomePreview() {
    MedicineAITheme {
        HomeScreen()
    }
}