package com.burkido.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.home.presentation.components.ExploreTopicItem
import com.burkido.home.presentation.components.InviteFriendBottomSheet
import com.burkido.home.presentation.components.MessageWriter
import com.burkido.home.presentation.components.ProfileBottomSheet
import com.burkido.home.presentation.components.RemainingCreditsBottomSheet
import com.burkido.home.presentation.components.UserRelatedTopBar
import com.burkido.home.presentation.model.ExploreTopicItem
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.medicineai.home.presentation.R

@Composable
fun HomeRoute(
    onStartChatClick: (String, String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state.clickedTopicItem,
        condition = { it.isNotEmpty() },
        onEvent = { onStartChatClick(state.clickedTopicItem, state.clickedNamespaceItem) },
        onClear = { viewModel.onAction(HomeAction.OnConsumeChat) }
    )

    HomeScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit
) {
    val exploreTopicItems = listOf(
    ExploreTopicItem(BoltIcon, "Title 1", "Description 1", "Namespace 1"),
    ExploreTopicItem(BoltIcon, "Title 2", "Description 2", "Namespace 2"),
    ExploreTopicItem(BoltIcon, "Title 3", "Description 3", "Namespace 3"),
    ExploreTopicItem(BoltIcon, "Title 4", "Description 4", "Namespace 4"),
    ExploreTopicItem(BoltIcon, "Title 5", "Description 5", "Namespace 5"),
    ExploreTopicItem(BoltIcon, "Title 6", "Description 6", "Namespace 6"),
    ExploreTopicItem(BoltIcon, "Title 7", "Description 7", "Namespace 7"),
    ExploreTopicItem(BoltIcon, "Title 8", "Description 8", "Namespace 8"),
    ExploreTopicItem(BoltIcon, "Title 9", "Description 9", "Namespace 9"),
    ExploreTopicItem(BoltIcon, "Title 10", "Description 10", "Namespace 10"),
    ExploreTopicItem(BoltIcon, "Title 11", "Description 11", "Namespace 11"),
    ExploreTopicItem(BoltIcon, "Title 12", "Description 12", "Namespace 12"),
    ExploreTopicItem(BoltIcon, "Title 13", "Description 13", "Namespace 13"),
)

    var isRemainingCreditExpanded by remember { mutableStateOf(false) }
    var isInviteFriendExpanded by remember { mutableStateOf(false) }
    var isProfileExpanded by remember { mutableStateOf(false) }

    LazyVerticalGrid(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            UserRelatedTopBar(
                onRemainingCreditClick = { isRemainingCreditExpanded = true },
                onInviteFriendClick = { isInviteFriendExpanded = true },
                onProfileClick = { isProfileExpanded = true }
            )
        }
        item { Spacer(modifier = Modifier.height(100.dp)) }
        item(span = { GridItemSpan(maxLineSpan) }) {
            MessageWriter(
                onVoiceInputClick = { /* Not yet implemented */},
                onStartChatClick = { onAction(HomeAction.OnStartChatClick(state.clickedTopicItem, state.clickedNamespaceItem)) }
            )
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
            ExploreTopicItem(
                item = item,
                onClick = { onAction(HomeAction.OnStartChatClick(item.title, item.namespace)) }
            )
        }
    }

    RemainingCreditsBottomSheet(
        isExpanded = isRemainingCreditExpanded,
        onDismiss = { isRemainingCreditExpanded = false },
        onUpgradeClick = { onAction(HomeAction.OnUpgradeClick) }
    )
    InviteFriendBottomSheet(
        emailState = remember { TextFieldState() },
        isExpanded = isInviteFriendExpanded,
        onDismiss = { isInviteFriendExpanded = false },
        onInviteClick = { onAction(HomeAction.OnInviteFriendClick(state.invitedFriendEmailState.text.toString())) }
    )
    ProfileBottomSheet(
        isExpanded = isProfileExpanded,
        onDismiss = { isProfileExpanded = false },
        isProAccount = state.isPro,
        creditCount = state.remainingCreditCount,
        onFreeCreditClick = { onAction(HomeAction.OnFreeCreditClick) },
        onEnterRedeemCodeClick = { onAction(HomeAction.OnEnterRedeemCodeClick) },
        onHelpClick = { onAction(HomeAction.OnHelpClick) },
        onRateUsClick = { onAction(HomeAction.OnRateUsClick) },
        onPrivacyPolicyClick = { onAction(HomeAction.OnPrivacyPolicyClick) },
        onTermsOfServiceClick = { onAction(HomeAction.OnTermsOfServiceClick) }
    )
}

@PreviewLightDark
@Composable
fun HomePreview() {
    MedicineAITheme {
        HomeScreen(
            state = HomeState(),
            onAction = {}
        )
    }
}