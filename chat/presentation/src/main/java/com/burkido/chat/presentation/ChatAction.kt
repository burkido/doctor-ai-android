package com.burkido.chat.presentation

sealed interface ChatAction {
    data object OnBackClick : ChatAction
    data object OnChatRenamed : ChatAction
    data object OnDeleteChatClick : ChatAction
    data object OnNewChatClick : ChatAction
    data class OnSendMessage(val message: String) : ChatAction
    data class OnAssistantMessageAnimationIsOver(val messageId: Long) : ChatAction
    data class OnRewardEarned(val reward: Int) : ChatAction
    data class OnDeleteMessage(val messageId: Long) : ChatAction
    data class OnDeleteSelectedMessages(val selectedMessageIds: List<Long>) : ChatAction
    data object OnClickUpgrade : ChatAction
    // Consume Events
    data object OnConsumeBackClick : ChatAction
    data object OnConsumeNavigateToInboxScreen : ChatAction
    data object OnConsumeNavigateToNewChatScreen : ChatAction
}