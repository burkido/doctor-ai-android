package com.burkido.inbox.presentation.mapper

import com.burkido.inbox.domain.Inbox
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.presentation.ui.UiText
import com.medicineai.core.presentation.designsystem.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Inbox.toUi(isPremium: Boolean): InboxUi {
    return InboxUi(
        id = id,
        appIcon = R.drawable.medicine_ai_logo,
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        lastMessage = lastMessage,
        date = timestamp.toHumanReadableDate(),
        isFavorite = isFavorite,
        isPremium = isPremium
    )
}

fun Long.toHumanReadableDate(): UiText {
    val currentDate = LocalDate.now()
    val date = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

    return when {
        date.isEqual(currentDate) -> UiText.StringResource(R.string.today)
        date.isEqual(currentDate.minusDays(1)) -> UiText.StringResource(R.string.yesterday)
        else -> UiText.DynamicString(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
    }
}