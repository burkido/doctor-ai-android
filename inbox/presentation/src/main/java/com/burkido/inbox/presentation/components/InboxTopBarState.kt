package com.burkido.inbox.presentation.components

/**
 * Represents the state of the InboxTopBar.
 * This makes it easier to manage the state in a centralized way.
 */
data class InboxTopBarState(
    val contentType: TopBarContentType = TopBarContentType.DEFAULT,
    val selectedCount: Int = 0,
    val isAllSelected: Boolean = false
)