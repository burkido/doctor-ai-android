package com.burkido.inbox.presentation

import com.burkido.inbox.presentation.components.TopBarContentType
import com.burkido.inbox.presentation.model.InboxUi

data class InboxState(
    val isLoading: Boolean = false,
    val items: List<InboxUi> = emptyList(),
    val selectedItems: Set<Long> = emptySet(),
    val selectedAll: Boolean = selectedItems.size == items.size,
    val isSelectionMode: Boolean = false,
    val topBarContentType: TopBarContentType= TopBarContentType.DEFAULT,
    val clickedInboxId: Long = -1,
    val clickedInboxTitle: String = "",
    val clickedInboxTopic: String = "",
    val clickedInboxIcon: Int = 0,
    // Events
    val navigateToNewChat: Boolean = false,
    val navigateToChat: Boolean = false,
)