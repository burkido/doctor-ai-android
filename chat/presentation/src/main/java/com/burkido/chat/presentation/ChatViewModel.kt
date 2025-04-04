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
import com.burkido.presentation.ui.UiText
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
    private val iconId: Int = savedStateHandle.toRoute<ChatRoute>().iconId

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
            is ChatAction.OnRefreshMessage -> onRefreshMessage(action.id, action.message)
            is ChatAction.OnAssistantMessageAnimationIsOver -> onAssistantMessageAnimationIsOver(action.messageId)
            is ChatAction.OnRewardEarned -> onRewardEarned(action.amount)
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

            if (content.isBlank()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val timestamp = System.currentTimeMillis()
            val userMessage = Message(content = content, timestamp = timestamp, role = "user", isRead = true)

            // Check if we need to create a new inbox first
            if (inboxId == -1L) {
                val inboxResult = chatRepository.generateInbox(
                    Inbox(
                        topicTitle = topicTitle,
                        chatTitle = topicTitle,     // Use the topic title as initial chat title
                        isFavorite = false,
                        icon = iconId
                    )
                )

                if (inboxResult is Result.Failure) {
                    _uiState.update {
                        it.copy(
                            userMessage = UiText.DynamicString(inboxResult.error.toString()),
                            isLoading = false
                        )
                    }
                    return@launch
                }

                inboxId = (inboxResult as Result.Success).data

                getChatHistory()
            }

            // Save the message locally
            val localResult = chatRepository.insertMessage(inboxId, userMessage)
            _uiState.value.messageState.clearText()
            if (localResult is Result.Failure) {
                Timber.e("Failed to save message locally: ${localResult.error}")
                _uiState.update {
                    it.copy(
                        userMessage = UiText.DynamicString(localResult.error.toString()),
                        isLoading = false
                    )
                }
                return@launch
            }

            val localMessageId = (localResult as Result.Success).data

            // Convert UI messages back to domain for history
            val domainMessages = _uiState.value.chat.messages.map { messageUi ->
                Message(
                    id = messageUi.id,
                    content = messageUi.content,
                    timestamp = messageUi.date.toLong(),
                    role = messageUi.role.toString().lowercase(),
                    failed = messageUi.failed,
                    isRead = messageUi.read
                )
            }
            val history = domainMessages.map { it.toHistoryItem() }

            // Send the message to the server
            val apiResult = chatRepository.postMessage(history, content, topicTitle, "doctor-ai-test")
            if (apiResult is Result.Failure) {
                _uiState.update {
                    it.copy(
                        userMessage = UiText.DynamicString(apiResult.error.toString()),
                        isLoading = false
                    )
                }
                chatRepository.updateMessageFailure(localMessageId, failed = true)
                return@launch
            }

            val messages = (apiResult as Result.Success).data
            val assistantMessage = Message(
                content = messages.content,
                timestamp = System.currentTimeMillis(),
                role = "assistant",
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
                        userMessage = UiText.DynamicString(insertResult.error.toString()),
                        isLoading = false
                    )
                }
                return@launch
            }

            // If everything was successful, set isLoading to false
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun onRefreshMessage(failedMessageId: Long, message: String) {
        viewModelScope.launch {
            var resendMessageId: Long = 0

            // Set loading to true when refreshing a message
            _uiState.update { it.copy(isLoading = true) }

            if (message.isBlank()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val currentMessages = _uiState.value.chat.messages
            val isLatestUserMessage = currentMessages.firstOrNull()?.content == message

            val timestamp = System.currentTimeMillis()

            if (isLatestUserMessage) {
                // Update the existing message
                val updateResult = chatRepository.updateMessage(failedMessageId, message, timestamp)
                if (updateResult is Result.Failure) {
                    _uiState.update {
                        it.copy(
                            userMessage = UiText.DynamicString(updateResult.error.toString()),
                            isLoading = false
                        )
                    }
                    return@launch
                }
            } else {
                // Insert as a new message
                val userMessage = Message(content = message, timestamp = timestamp, role = "user", isRead = true)
                val localResult = chatRepository.insertMessage(inboxId, userMessage)

                if (localResult is Result.Failure) {
                    _uiState.update {
                        it.copy(
                            userMessage = UiText.DynamicString(localResult.error.toString()),
                            isLoading = false
                        )
                    }
                    return@launch
                }
                resendMessageId = (localResult as Result.Success).data
            }

            // Convert UI messages back to domain for history
            val domainMessages = _uiState.value.chat.messages.map { messageUi ->
                Message(
                    id = messageUi.id,
                    content = messageUi.content,
                    timestamp = messageUi.date.toLong(),
                    role = messageUi.role.toString().lowercase(),
                    failed = messageUi.failed,
                    isRead = messageUi.read
                )
            }
            val history = domainMessages.map { it.toHistoryItem() }

            // Send the message to the server
            val apiResult = chatRepository.postMessage(history, message, topicTitle, "doctor-ai-test")
            if (apiResult is Result.Failure) {
                chatRepository.updateMessageFailure(resendMessageId, failed = true)
                _uiState.update {
                    it.copy(
                        userMessage = UiText.DynamicString(apiResult.error.toString()),
                        isLoading = false
                    )
                }
                return@launch
            }

            val assistantResponse = (apiResult as Result.Success).data
            val assistantMessage = Message(
                content = assistantResponse.content,
                timestamp = System.currentTimeMillis(),
                role = "assistant",
            )

            // Update the chat title if the assistant message contains a title
            assistantResponse.title?.let { chatTitle ->
                _uiState.update { it.copy(chatTitle = chatTitle) }
                chatRepository.updateChatTitle(inboxId, chatTitle)
            }

            // Save the assistant message locally
            val insertResult = chatRepository.insertMessage(inboxId, assistantMessage)
            if (insertResult is Result.Failure) {
                _uiState.update {
                    it.copy(
                        userMessage = UiText.DynamicString(insertResult.error.toString()),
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

    private fun onRewardEarned(amount: Int) {
        viewModelScope.launch {
            chatRepository.postAddCredit(amount)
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
            chatRepository.getChatStream(inboxId).combine(
                secureDataStoreProvider.readValueStream().map { it.isPremium }
            ) { chat, isPremium ->
                _uiState.update {
                    it.copy(
                        chat = chat.toUi(),
                        isPremium = isPremium
                    )
                }
            }.collectLatest { }
        }
    }
}