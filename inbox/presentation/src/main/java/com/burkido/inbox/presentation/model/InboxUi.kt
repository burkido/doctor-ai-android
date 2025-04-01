package com.burkido.inbox.presentation.model

import androidx.annotation.DrawableRes
import com.burkido.inbox.presentation.components.icons.BookmarkBorderIcon
import com.burkido.presentation.designsystem.theme.MedicineAIICons
import com.burkido.presentation.ui.UiText
import com.medicineai.inbox.presentation.R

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