package com.burkido.chat.presentation

import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.burkido.chat.domain.ChatRepository
import com.burkido.chat.domain.Inbox
import com.burkido.chat.domain.Message
import com.burkido.chat.domain.toHistoryItem
import com.burkido.chat.presentation.navigation.ChatRoute
import com.burkido.core.datastore.SecureDatastoreProvider
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getContentOrNull
import com.burkido.presentation.ui.asUiText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
    private val secureDataStoreProvider: SecureDatastoreProvider,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var inboxId: Long = savedStateHandle.toRoute<ChatRoute>().inboxId
    private val topicTitle: String = savedStateHandle.toRoute<ChatRoute>().title
    private val namespace: String = savedStateHandle.toRoute<ChatRoute>().namespace

    private val _uiState = MutableStateFlow(ChatState())
    val uiState = _uiState
        .onStart { handleParameters() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = ChatState()
        )

    fun onAction(action: ChatAction) {
        when (action) {
            ChatAction.OnChatRenamed -> onChatRenamed()
            ChatAction.OnDeleteChatClick -> onClearChat()
            is ChatAction.OnSendMessage -> onSendMessage(action.message)
            is ChatAction.OnAssistantMessageAnimationIsOver -> onAssistantMessageAnimationIsOver(action.messageId)
            is ChatAction.OnRewardEarned -> onRewardEarned(action.reward)
            is ChatAction.OnToggleMessageSelection -> onToggleMessageSelection(action.messageId)
            is ChatAction.OnDeleteSelectedMessages -> onDeleteSelectedMessages(action.selectedMessageIds)
            ChatAction.OnClearSelections -> onClearSelections()
            ChatAction.OnClickUpgrade -> onClickUpgrade()
            ChatAction.OnConsumeBackClick -> onConsumeBackClick()
            else -> Unit
        }
    }

    private fun onChatRenamed() {
        viewModelScope.launch {
            val updatedTitle = _uiState.value.updatableChatTitleState.text.toString()
            _uiState.update { it.copy(chatTitle = updatedTitle) }
            chatRepository.updateChatTitle(
                inboxId = inboxId,
                title = updatedTitle
            )
        }
    }

    private fun onClearChat() {
        viewModelScope.launch {
            chatRepository.clearChat(inboxId)
            _uiState.update { it.copy(navigateToBack = true) }
        }
    }

    private fun onSendMessage(content: String) {
        viewModelScope.launch {
            // Set loading to true when sending a message
            _uiState.update { it.copy(isLoading = true) }
            _uiState.value.messageState.clearText()

            if (content.isBlank()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val timestamp = System.currentTimeMillis()
            val userMessage = Message(content = content, timestamp = timestamp, role = "user")

            // Check if we need to create a new inbox first
            if (inboxId == -1L) {
                val inboxResult = chatRepository.generateInbox(
                    Inbox(
                        topicTitle = topicTitle,
                        chatTitle = topicTitle,     // Use the topic title as initial chat title
                        namespace = namespace,
                        lastMessage = content,      // Use the first message as initial last message
                        timestamp = timestamp,
                        isFavorite = false,
                        icon = 1
                    )
                )

                if (inboxResult is Result.Failure) {
                    _uiState.update {
                        it.copy(
                            userMessage = inboxResult.error.asUiText(),
                            isLoading = false
                        )
                    }
                    return@launch
                }

                getChatHistory()
            }

            // Save the message locally
            val localResult = chatRepository.insertMessage(inboxId, userMessage)
            if (localResult is Result.Failure) {
                Timber.e("Failed to save message locally: ${localResult.error}")
                _uiState.update {
                    it.copy(
                        userMessage = localResult.error.asUiText(),
                        isLoading = false
                    )
                }
                return@launch
            }

            // Continue with the rest of your existing message sending logic
            val localMessageId = (localResult as Result.Success).data
            val history = _uiState.value.messages.map { it.toHistoryItem() }

            // Send the message to the server
            val apiResult = chatRepository.postMessage(history, content, topicTitle, "doctor-ai")
            if (apiResult is Result.Failure) {
                _uiState.update {
                    it.copy(
                        userMessage = apiResult.error.asUiText(),
                        isLoading = false
                    )
                }
                chatRepository.updateMessageFailure(localMessageId, failed = true)
                return@launch
            }

            val messages = (apiResult as Result.Success).data
            val assistantMessage = Message(
                messages.content,
                System.currentTimeMillis(),
                role = "assistant",
                failed = false
            )

            // Update the chat title if the assistant message contains a title
            messages.title?.let { chatTitle ->
                _uiState.update { it.copy(chatTitle = chatTitle) }
                chatRepository.updateChatTitle(inboxId, chatTitle)
            }

            // Save the assistant message locally
            val insertResult = chatRepository.insertMessage(inboxId, assistantMessage)
            if (insertResult is Result.Failure) {
                _uiState.update {
                    it.copy(
                        userMessage = insertResult.error.asUiText(),
                        isLoading = false
                    )
                }
                return@launch
            }

            // If everything was successful, set isLoading to false
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun onAssistantMessageAnimationIsOver(messageId: Long) {
        viewModelScope.launch {
            chatRepository.updateMessageRead(messageId, true)
        }
    }

    private fun onRewardEarned(reward: Int) {
        viewModelScope.launch {
            chatRepository.postAddedCredit(reward)
        }
    }

    private fun onToggleMessageSelection(messageId: Long) {
        _uiState.update {
            it.copy(
                selectedMessageIds = if (it.selectedMessageIds.contains(messageId)) {
                    it.selectedMessageIds - messageId
                } else {
                    it.selectedMessageIds + messageId
                }
            )
        }
    }

    private fun onDeleteSelectedMessages(selectedMessageIds: Set<Long>) {
        viewModelScope.launch {
            chatRepository.deleteSelectedMessages(selectedMessageIds.toList())
        }
    }

    private fun onClearSelections() {
        _uiState.update { it.copy(selectedMessageIds = emptySet()) }
    }

    private fun onClickUpgrade() {
        TODO("Not yet implemented")
    }

    private fun onConsumeBackClick() {
        _uiState.update { it.copy(navigateToBack = false) }
    }

    private fun handleParameters() {
        viewModelScope.launch {
            _uiState.update { it.copy(chatTitle = topicTitle) }
            if (inboxId != -1L) {
                // Only load existing chat history if we have a valid inbox ID
                getChatHistory()
            }
            // Don't create a new inbox here - it will be created when sending the first message
        }
    }

    private fun getChatHistory() {
        viewModelScope.launch {
            Timber.d("testke getChatHistory from inbox: $inboxId")
            chatRepository.getMessagesStream(inboxId).combine(
                secureDataStoreProvider.readValueStream().map { it.isPremium }
            ) { messages, isPremium ->
                _uiState.update {
                    it.copy(
                        messages = messages,
                        isPremium = isPremium
                    )
                }
            }.collectLatest { }
        }
    }
}