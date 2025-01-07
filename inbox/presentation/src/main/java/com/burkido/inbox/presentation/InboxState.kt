package com.burkido.inbox.presentation

import com.burkido.inbox.presentation.model.InboxItem

data class InboxState(
    val isLoading: Boolean = false,
    val items: List<InboxItem> = emptyList(),
    val selectedItems: List<Int> = emptyList(),
    val clickedInboxId: Long = -1,
    val clickedInboxTitle: String = "",
    // Events
    val navigateToNewChat: Boolean = false,
    val navigateToChat: Boolean = false,
)