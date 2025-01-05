package com.burkido.chat.presentation

sealed interface ChatAction {
    data object OnBackClick : ChatAction
    data class OnSendMessage(val message: String) : ChatAction
    data class OnDeleteMessage(val messageId: String) : ChatAction
    data class OnClearChat(val chatId: String) : ChatAction
    data object OnClickWatchAd : ChatAction
    data object OnClickUpgrade : ChatAction
    // Consume Events
    data object OnConsumeBackClick : ChatAction
    data object OnConsumeNavigateToInboxScreen : ChatAction
}