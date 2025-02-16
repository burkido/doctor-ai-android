package com.burkido.inbox.presentation.model

import androidx.annotation.DrawableRes
import com.burkido.presentation.designsystem.theme.MedicineAIICons
import com.burkido.presentation.ui.UiText

data class InboxUi(
    @DrawableRes val appIcon: Int,
    val topicTitle: String,
    val chatTitle: String,
    val lastMessage: String,
    val date: UiText,
    val isFavorite: Boolean,
    val isPremium: Boolean,
    val id: Long
)

val inboxUis = listOf(
    InboxUi(
        id = 1,
        appIcon = MedicineAIICons.Bolt,
        topicTitle = "Topic 1",
        chatTitle = "Chat 1",
        lastMessage = "Last message in chat 1",
        date = UiText.DynamicString("21 April"),
        isPremium = true,
        isFavorite = true
    ),
    InboxUi(
        id = 2,
        appIcon = MedicineAIICons.Bolt,
        topicTitle = "Topic 2",
        chatTitle = "Chat 2",
        lastMessage = "Last message in chat 2",
        date = UiText.DynamicString("20 April"),
        isPremium = true,
        isFavorite = false
    ),
)