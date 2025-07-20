package com.burkido.inbox.presentation.model

import androidx.annotation.DrawableRes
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