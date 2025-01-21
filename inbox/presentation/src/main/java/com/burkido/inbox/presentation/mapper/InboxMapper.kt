package com.burkido.inbox.presentation.mapper

import com.burkido.inbox.domain.Inbox
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.presentation.ui.UiText
import com.medicineai.core.presentation.designsystem.R
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Inbox.toUi(): InboxUi {
    return InboxUi(
        id = id,
        appIcon = R.drawable.medicine_ai_logo,
        topicTitle = topicTitle,
        chatTitle = chatTitle,
        lastMessage = lastMessage,
        date = timestamp.toHumanReadableDate(),
        isFavorite = isFavorite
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

fun main() {
    val timestampDate = 1619000000000
    val timestampYesterday = 1737286267000
    val timestampToday = 1737286267000
    println("Timestamp date: ${timestampDate.toHumanReadableDate()}")
    println("Timestamp yesterday: ${timestampYesterday.toHumanReadableDate()}")
    println("Timestamp today: ${timestampToday.toHumanReadableDate()}")

}