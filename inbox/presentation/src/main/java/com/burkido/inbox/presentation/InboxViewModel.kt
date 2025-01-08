package com.burkido.inbox.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

class InboxViewModel @Inject constructor(

) : ViewModel() {

    private val _uiState = MutableStateFlow(InboxState())
    val uiState: StateFlow<InboxState> = _uiState.asStateFlow()

    fun onAction(action: InboxAction) {
        when (action) {
            InboxAction.OnNewChatClick -> onStartNewChat()
            is InboxAction.OnChatClick -> onChatClick(action.id, action.topicTitle)
            is InboxAction.OnFavoriteClick -> onFavoriteClick(action.id)
            is InboxAction.OnDeleteChats -> onDeleteChats(action.ids)
            InboxAction.OnConsumeNavigateToChat -> onConsumeNavigateToChat()
            InboxAction.OnConsumeNavigateToNewChat -> onConsumeNavigateToNewChat()
        }
    }

    private fun onStartNewChat() {
        _uiState.update { it.copy(navigateToNewChat = true) }
    }

    private fun onChatClick(inboxId: Long, topicTitle: String) {
        _uiState.update {
            it.copy(
                navigateToChat = true,
                clickedInboxId = inboxId,
                clickedInboxTitle = topicTitle
            )
        }
    }

    private fun onFavoriteClick(id: Long) {
        TODO("Not yet implemented")
    }

    private fun onDeleteChats(ids: List<Long>) {
        TODO("Not yet implemented")
    }

    private fun onConsumeNavigateToChat() {
        _uiState.update {
            it.copy(
                navigateToChat = false,
                clickedInboxId = -1,
                clickedInboxTitle = ""
            )
        }
    }

    private fun onConsumeNavigateToNewChat() {
        _uiState.update { it.copy(navigateToNewChat = false) }
    }
}