package com.burkido.inbox.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.inbox.presentation.components.AllContent
import com.burkido.inbox.presentation.components.FavoritesContent
import com.burkido.inbox.presentation.components.InboxTopBar
import com.burkido.inbox.presentation.components.ScrollableChatTabRow
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.ui.HandleOneTimeEvent

@Composable
fun InboxRoute(
    onNewChatClick: () -> Unit,
    onChatClick: (Long, String, String, Int) -> Unit,
    viewModel: InboxViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state.navigateToNewChat,
        condition = { it },
        onEvent = onNewChatClick,
        onClear = { viewModel.onAction(InboxAction.OnConsumeNavigateToNewChat) }
    )

    HandleOneTimeEvent(
        state = state.navigateToChat,
        condition = { it },
        onEvent = { onChatClick(state.clickedInboxId, state.clickedInboxTitle, state.clickedInboxTopic, state.clickedInboxIcon) },
        onClear = { viewModel.onAction(InboxAction.OnConsumeNavigateToChat) }
    )

    InboxScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun InboxScreen(
    state: InboxState,
    onAction: (InboxAction) -> Unit
) {
    Column {
        InboxTopBar(
            topBarContentType = state.topBarContentType,
            onNewChatClick = { onAction(InboxAction.OnNewChatClick) },
            selectedCount = state.selectedItems.size,
            onDeleteClick = { onAction(InboxAction.OnDeleteChats(state.selectedItems)) },
            onCancelClick = { onAction(InboxAction.OnExitSelectionMode) },
            onSelectAllClick = { onAction(InboxAction.OnSelectAllToggle) },
            isAllSelected = state.selectedItems.size == state.items.size
        )
        ScrollableChatTabRow(
            allContent = {
                AllContent(
                    items = state.items,
                    onFavoriteClick = { id -> onAction(InboxAction.OnFavoriteClick(id)) },
                    onChatClick = { id, topic, title, icon -> onAction(InboxAction.OnChatClick(id, topic, title, icon)) },
                    isSelectionMode = state.isSelectionMode,
                    selectedItems = state.selectedItems,
                    onLongClick = { id -> onAction(InboxAction.OnEnterSelectionMode(id)) },
                    onToggleItemSelection = { id -> onAction(InboxAction.OnToggleItemSelection(id)) }
                )
            },
            favoritesContent = {
                FavoritesContent(
                    items = state.items,
                    onFavoriteClick = { id -> onAction(InboxAction.OnFavoriteClick(id)) },
                    onChatClick = { id, topic, title, icon -> onAction(InboxAction.OnChatClick(id, topic, title, icon)) },
                    isSelectionMode = state.isSelectionMode,
                    selectedItems = state.selectedItems,
                    onLongClick = { id -> onAction(InboxAction.OnEnterSelectionMode(id)) },
                    onToggleItemSelection = { id -> onAction(InboxAction.OnToggleItemSelection(id)) }
                )
            }
        )
    }

    BackHandler(state.isSelectionMode) {
        onAction(InboxAction.OnBackTriggered)
    }
}

@PreviewLightDark
@Composable
fun InboxPreview() {
    MedicineAITheme {
        InboxScreen(
            state = InboxState(),
            onAction = {}
        )
    }
}