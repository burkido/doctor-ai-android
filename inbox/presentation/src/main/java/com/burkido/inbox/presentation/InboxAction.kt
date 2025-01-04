package com.burkido.inbox.presentation

sealed interface InboxAction {
    data object OnNewChatClick : InboxAction
    data class OnChatClick(val id: Int, val topicTitle: String) : InboxAction
    data class OnFavoriteClick(val id: Int) : InboxAction
    data class OnDeleteChats(val ids: List<Int>) : InboxAction
    data object OnConsumeNavigateToChat : InboxAction
    data object OnConsumeNavigateToNewChat : InboxAction
}