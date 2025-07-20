package com.burkido.inbox.presentation.mapper

import com.burkido.inbox.domain.Inbox
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.presentation.ui.UiText
import com.burkido.presentation.ui.toIconUi
import com.medicineai.core.presentation.designsystem.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

fun Inbox.toUi(isPremium: Boolean): InboxUi {
    return InboxUi(
        id = id,
        appIcon = icon.toIconUi(),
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
    val timestamp = Instant.ofEpochMilli(this)
    val dateTime = timestamp.atZone(ZoneId.systemDefault())
    val date = dateTime.toLocalDate()

    return when {
        date.isEqual(currentDate) -> {
            // Use localized time format that respects user preferences (12h vs 24h)
            val timeFormatter = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
            UiText.DynamicString(dateTime.format(timeFormatter))
        }
        date.isEqual(currentDate.minusDays(1)) -> UiText.StringResource(R.string.yesterday)
        else -> UiText.DynamicString(date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")))
    }
}