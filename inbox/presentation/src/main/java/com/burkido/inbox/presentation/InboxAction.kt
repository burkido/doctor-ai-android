package com.burkido.inbox.presentation

sealed interface InboxAction {
    data object OnBackTriggered : InboxAction
    data object OnNewChatClick : InboxAction
    data object OnSelectAllToggle : InboxAction
    data class OnChatClick(val id: Long, val topicTitle: String, val chatTitle: String, val icon: Int) : InboxAction
    data class OnFavoriteClick(val id: Long) : InboxAction
    data class OnEnterSelectionMode(val initialSelectedId: Long) : InboxAction
    data object OnExitSelectionMode : InboxAction
    data class OnToggleItemSelection(val id: Long) : InboxAction
    data class OnDeleteChats(val ids: Set<Long>) : InboxAction
    data object OnClearInbox : InboxAction
    data object OnConsumeNavigateToChat : InboxAction
    data object OnConsumeNavigateToNewChat : InboxAction
}