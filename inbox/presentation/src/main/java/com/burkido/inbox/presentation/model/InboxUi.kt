package com.burkido.inbox.presentation.model

import androidx.annotation.DrawableRes
import com.burkido.presentation.designsystem.theme.MedicineAIICons

data class InboxItem(
    @DrawableRes val appIcon: Int,
    val topicTitle: String,
    val chatTitle: String,
    val lastMessage: String,
    val date: String,
    val isFavorite: Boolean,
    val id: Long
)

val inboxItems = listOf(
    InboxItem(
        id = 1,
        appIcon = MedicineAIICons.Bolt,
        topicTitle = "Topic 1",
        chatTitle = "Chat 1",
        lastMessage = "Last message in chat 1",
        date = "21 April",
        isFavorite = true
    ),
    InboxItem(
        id = 2,
        appIcon = MedicineAIICons.Bolt,
        topicTitle = "Topic 2",
        chatTitle = "Chat 2",
        lastMessage = "Last message in chat 2",
        date = "21 April",
        isFavorite = false
    ),
)