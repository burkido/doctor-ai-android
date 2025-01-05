package com.burkido.chat.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import com.burkido.chat.presentation.navigation.ChatRoute
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class ChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val inboxId: Int = savedStateHandle.toRoute<ChatRoute>().inboxId
    val topicTitle: String = savedStateHandle.toRoute<ChatRoute>().title

    private val _uiState = MutableStateFlow(ChatState())
    val uiState: StateFlow<ChatState> = _uiState.asStateFlow()

    fun onAction(action: ChatAction) {
        when (action) {
            ChatAction.OnBackClick -> onBackClick()
            is ChatAction.OnSendMessage -> onSendMessage(action.message)
            is ChatAction.OnClearChat -> onDeleteChat(action.chatId)
            is ChatAction.OnDeleteMessage -> onDeleteMessage(action.messageId)
            ChatAction.OnClickWatchAd -> onClickWatchAd()
            ChatAction.OnClickUpgrade -> onClickUpgrade()
            ChatAction.OnConsumeBackClick -> onConsumeBackClick()
            ChatAction.OnConsumeNavigateToInboxScreen -> onConsumeNavigateToInboxScreen()
        }
    }

    private fun onBackClick() {
        _uiState.update { it.copy(navigateToBack = true) }
    }

    private fun onSendMessage(message: String) {
        // TODO: Not yet implemented
    }

    private fun onDeleteChat(chatId: String) {
        // TODO: Not yet implemented
    }

    private fun onDeleteMessage(messageId: String) {
        // TODO: Not yet implemented
    }

    private fun onClickWatchAd() {
        TODO("Not yet implemented")
    }

    private fun onClickUpgrade() {
        TODO("Not yet implemented")
    }

    private fun onConsumeBackClick() {
        _uiState.update { it.copy(navigateToBack = false) }
    }

    private fun onConsumeNavigateToInboxScreen() {
        _uiState.update { it.copy(navigateToInboxScreen = false) }
    }
}