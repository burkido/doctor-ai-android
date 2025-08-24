package com.burkido.chat.presentation

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.burkido.chat.domain.ChatRepository
import com.burkido.chat.domain.Inbox
import com.burkido.chat.domain.LanguageIdentifierRepository
import com.burkido.chat.domain.Message
import com.burkido.chat.domain.toHistoryItem
import com.burkido.chat.presentation.extension.logClickUpgrade
import com.burkido.chat.presentation.extension.logDeleteChatClick
import com.burkido.chat.presentation.extension.logDeleteMessages
import com.burkido.chat.presentation.extension.logJumpToBottom
import com.burkido.chat.presentation.extension.logNewChatClick
import com.burkido.chat.presentation.extension.logRenameChatClick
import com.burkido.chat.presentation.extension.logRenameChatSubmit
import com.burkido.chat.presentation.extension.logSelectMessage
import com.burkido.chat.presentation.extension.logSendMessage
import com.burkido.chat.presentation.navigation.ChatRoute
import com.burkido.chat.presentation.type.MessageType
import com.burkido.chat.presentation.type.TopBarState
import com.burkido.chat.presentation.util.TextExtractor
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getContentOrNull
import com.burkido.presentation.ui.UiText
import com.medicineai.ad.domain.AdRepository
import com.medicineai.chat.presentation.R
import com.medicineai.core.analytics.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val chatRepository: ChatRepository,
    private val languageIdentifierRepository: LanguageIdentifierRepository,
    private val secureAuthDataStoreProvider: SecureAuthDatastoreProvider,
    private val adRepository: AdRepository,
    private val logger: Logger,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var inboxId: Long = savedStateHandle.toRoute<ChatRoute>().inboxId
    private val topic: String = savedStateHandle.toRoute<ChatRoute>().topic
    private val title: String = savedStateHandle.toRoute<ChatRoute>().title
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
            ChatAction.OnBackClick -> onBackClick()
            is ChatAction.OnChatRenamed -> onChatRenamed(action.updatedChatTitle)
            ChatAction.OnDeleteChatClick -> onClearChat()
            ChatAction.OnRenameClick -> onRenameClick()
            ChatAction.OnSearchClick -> onSearchClick()
            ChatAction.OnSearchClosed -> onSearchClosed()
            is ChatAction.OnSearchQueryChanged -> onSearchQueryChanged(action.query)
            ChatAction.OnNextSearchResult -> onNextSearchResult()
            ChatAction.OnPreviousSearchResult -> onPreviousSearchResult()
            is ChatAction.OnSendMessage -> onSendMessage(action.message)
            is ChatAction.OnRefreshMessage -> onRefreshMessage(action.id, action.message)
            is ChatAction.OnAssistantMessageAnimationIsOver -> onAssistantMessageAnimationIsOver(action.messageId)
            is ChatAction.OnRewardEarned -> onRewardEarned(action.amount)
            is ChatAction.OnUseCreditToDisplayTheMessage -> onUseCreditToOpenTheMessage(action.messageId)
            is ChatAction.OnToggleMessageSelection -> onToggleMessageSelection(action.messageId)
            is ChatAction.OnDeleteSelectedMessages -> onDeleteSelectedMessages(action.selectedMessageIds)
            ChatAction.OnClearSelections -> onClearSelections()
            ChatAction.OnClickUpgrade -> onClickUpgrade()
            ChatAction.OnConsumeBackClick -> onConsumeBackClick()
            ChatAction.OnConsumeMedicalWarning -> onConsumeMedicalWarning()
            ChatAction.OnJumpToBottomClick -> onJumpToBottomClick()
            ChatAction.OnNewChatClick -> onNewChatClick()
            ChatAction.OnConsumeNavigateToUpgrade -> onConsumeNavigateToUpgrade()
            ChatAction.OnSubscriptionPurchased -> onSubscriptionPurchased()
            ChatAction.OnDocumentScannerClick -> onDocumentScannerClick()
            is ChatAction.OnImageCaptured -> onImageCaptured(action.imageUri)
            is ChatAction.OnImageSelectedFromGallery -> onImageSelectedFromGallery(action.imageUri)
            is ChatAction.OnImageCropped -> onImageCropped(action.croppedImageUri)
            ChatAction.OnCropCancelled -> onCropCancelled()
            is ChatAction.SubmitCameraPermissionInfo -> onSubmitCameraPermissionInfo(action.isGranted, action.showCameraPermissionRationale)
            ChatAction.OnDismissCameraRationaleDialog -> onDismissCameraRationaleDialog()
            ChatAction.OnConsumeUserMessage -> onConsumeUserMessage()
        }
    }

    private fun onBackClick() {
        val hasSelectedMessages = _uiState.value.selectedMessageIds.isNotEmpty()
        if (hasSelectedMessages) {
            _uiState.update {
                it.copy(
                    selectedMessageIds = emptySet(),
                    topBarState = TopBarState.DEFAULT
                )
            }
        } else {
            _uiState.update { it.copy(navigateToBack = true) }
        }
    }

    private fun onChatRenamed(updatedChatTitle: String) {
        viewModelScope.launch {
            val oldTitle = _uiState.value.chatTitle
            _uiState.update { it.copy(chatTitle = updatedChatTitle) }
            chatRepository.updateChatTitle(inboxId, updatedChatTitle)

            logger.logRenameChatSubmit(
                oldTitle = oldTitle,
                newTitle = updatedChatTitle,
                chatId = inboxId
            )
        }
    }

    private fun onClearChat() {
        viewModelScope.launch {
            val chatTitle = _uiState.value.chatTitle
            val messageCount = _uiState.value.messages.size

            logger.logDeleteChatClick(
                chatTitle = chatTitle,
                chatId = inboxId,
                messageCount = messageCount
            )

            chatRepository.clearChat(inboxId)
            _uiState.update { it.copy(navigateToBack = true) }
        }
    }

    private fun onRenameClick() {
        _uiState.update { it.copy(updatableChatTitleState = it.chatTitle) }

        logger.logRenameChatClick(
            currentTitle = _uiState.value.chatTitle,
            chatId = inboxId
        )
    }

    private fun onSearchClick() {
        _uiState.update { it.copy(topBarState = TopBarState.SEARCH) }
    }

    private fun onSearchClosed() {
        _uiState.update {
            it.copy(
                topBarState = TopBarState.DEFAULT,
                searchQuery = "",
                searchResultIds = emptyList(),
                currentSearchResultIndex = -1,
                isSearchActive = false
            )
        }
    }

    private fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            _uiState.update {
                it.copy(
                    searchResultIds = emptyList(),
                    currentSearchResultIndex = -1,
                    searchResultCount = 0
                )
            }
            return
        }

        viewModelScope.launch {
            val idsResult = chatRepository.searchMessages(query, inboxId)

            if (idsResult is Result.Success) {
                val messageIds = idsResult.data

                _uiState.update {
                    it.copy(
                        searchResultIds = messageIds,
                        currentSearchResultIndex = if (messageIds.isNotEmpty()) (messageIds.size - 1) else -1,
                        searchResultCount = messageIds.size,
                        isSearchActive = true
                    )
                }
            }
        }
    }

    private fun onNextSearchResult() {
        viewModelScope.launch(Dispatchers.Default) {
            val resultIds = _uiState.value.searchResultIds
            if (resultIds.isEmpty()) return@launch

            val currentIndex = _uiState.value.currentSearchResultIndex
            val nextIndex = if (currentIndex >= resultIds.size - 1) 0 else currentIndex + 1

            updateSearchResultIndex(nextIndex)
        }
    }

    private fun onPreviousSearchResult() {
        viewModelScope.launch(Dispatchers.Default) {
            val resultIds = _uiState.value.searchResultIds
            if (resultIds.isEmpty()) return@launch

            val currentIndex = _uiState.value.currentSearchResultIndex
            val previousIndex = if (currentIndex <= 0) resultIds.size - 1 else currentIndex - 1

            updateSearchResultIndex(previousIndex)
        }
    }

    private fun onSendMessage(content: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            if (content.isBlank()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            logger.logSendMessage(
                messageLength = content.length,
                chatTopic = _uiState.value.chatTitle,
                chatId = inboxId
            )

            val timestamp = System.currentTimeMillis()
            val userMessage = Message(
                content = content,
                timestamp = timestamp,
                role = "user",
                icon = 1,
                isRead = true
            )

            // Check if we need to create a new inbox first
            if (inboxId == -1L) {
                val inboxResult = chatRepository.generateInbox(
                    Inbox(
                        topicTitle = topic,
                        chatTitle = title,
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

                _uiState.update { it.copy(showMedicalWarning = true) }

                inboxId = (inboxResult as Result.Success).data

                getChatHistory()
            }

            _uiState.value.messageState.clearText()
            // Save the message locally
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

            val localMessageId = (localResult as Result.Success).data
            val history = _uiState.value.messages.map { it.toDomain().toHistoryItem() }

            val identifiedLanguage = languageIdentifierRepository.identifyLanguage(content)

            val apiResult = chatRepository.postMessage(
                history = history,
                message = content,
                title = topic,
                namespace = "doctor-ai",
                language = identifiedLanguage
            )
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

            val isCreditSufficient = apiResult.getContentOrNull()?.isCreditSufficient ?: true

            Timber.d("[CREDIT] Line 302 Is credit sufficient: $isCreditSufficient")

            val assistantAnswer = (apiResult as Result.Success).data
            val assistantMessage = Message(
                content = assistantAnswer.content,
                timestamp = System.currentTimeMillis(),
                role = "assistant",
                icon = iconId,
                hasSufficientCredit = isCreditSufficient,
                sources = assistantAnswer.sources.orEmpty()
            )

            Timber.d("[CREDIT] Line 314 Assistant message: $assistantMessage")

            // Update the chat title if the assistant message contains a title
            assistantAnswer.title?.let { chatTitle ->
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

            _uiState.update { it.copy(isLoading = false, isCreditSufficient = isCreditSufficient) }
        }
    }

    private fun onRefreshMessage(failedMessageId: Long, message: String) {
        viewModelScope.launch {
            var resendMessageId: Long = 0

            _uiState.update { it.copy(isLoading = true) }

            if (message.isBlank()) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val currentMessages = _uiState.value.messages
            val isLatestUserMessage = currentMessages.first().content == message

            val timestamp = System.currentTimeMillis()

            if (isLatestUserMessage) {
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
                val userMessage = Message(
                    content = message,
                    timestamp = timestamp,
                    role = "user",
                    icon = 1,
                    isRead = true
                )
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

            val history = _uiState.value.messages.map { it.toDomain().toHistoryItem() }

            // Identify language for the message being resent
            val identifiedLanguage = languageIdentifierRepository.identifyLanguage(message)

            Timber.d("[LANGUAGE] Identified language for resend: $identifiedLanguage")

            val apiResult = chatRepository.postMessage(
                history = history,
                message = message,
                title = topic,
                namespace = "doctor-ai",
                language = identifiedLanguage
            )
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
                icon = iconId,
            )

            assistantResponse.title?.let { chatTitle ->
                _uiState.update { it.copy(chatTitle = chatTitle) }
                chatRepository.updateChatTitle(inboxId, chatTitle)
            }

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
            val latestAssistantMessageId = _uiState.value.messages
                .firstOrNull { it.role == MessageType.ASSISTANT }
                ?.id ?: 0L
            chatRepository.updateMessageCreditSufficiency(latestAssistantMessageId, true)
            chatRepository.postAddCredit(amount)
        }
    }

    private fun onUseCreditToOpenTheMessage(messageId: Long) {
        viewModelScope.launch {
            chatRepository.updateMessageCreditSufficiency(messageId, true)
            chatRepository.updateMessageRead(messageId, true)
            secureAuthDataStoreProvider.setRemainingCredits(remainingCredits = (_uiState.value.remainingCredit - 1).toShort())
        }
    }

    private fun onToggleMessageSelection(messageId: Long) {
        val message = _uiState.value.messages.find { it.id == messageId }
        message?.let {
            if (!_uiState.value.selectedMessageIds.contains(messageId)) {
                logger.logSelectMessage(
                    messageId = messageId,
                    messageType = message.role.name.lowercase()
                )
            }
        }

        _uiState.update {
            val newSelectedIds = if (it.selectedMessageIds.contains(messageId)) {
                it.selectedMessageIds - messageId
            } else {
                it.selectedMessageIds + messageId
            }

            val newTopBarState = when {
                newSelectedIds.isEmpty() -> TopBarState.DEFAULT
                else -> TopBarState.SELECTION
            }

            it.copy(
                selectedMessageIds = newSelectedIds,
                topBarState = newTopBarState
            )
        }
    }

    private fun onDeleteSelectedMessages(selectedMessageIds: Set<Long>) {
        viewModelScope.launch {
            logger.logDeleteMessages(
                count = selectedMessageIds.size,
                messageIds = selectedMessageIds.toList()
            )

            chatRepository.deleteSelectedMessages(selectedMessageIds.toList())
        }
    }

    private fun onClearSelections() {
        _uiState.update {
            it.copy(
                selectedMessageIds = emptySet(),
                topBarState = TopBarState.DEFAULT
            )
        }
    }

    private fun onClickUpgrade() {
        _uiState.update { it.copy(navigateToUpgrade = true) }
        logger.logClickUpgrade()
    }

    private fun onConsumeBackClick() {
        _uiState.update { it.copy(navigateToBack = false) }
    }

    private fun onConsumeMedicalWarning() {
        _uiState.update { it.copy(showMedicalWarning = false) }
    }

    private fun onJumpToBottomClick() {
        logger.logJumpToBottom()
    }

    private fun onNewChatClick() {
        logger.logNewChatClick(currentChatId = inboxId)
    }

    private fun onConsumeNavigateToUpgrade() {
        _uiState.update { it.copy(navigateToUpgrade = false) }
    }

    private fun onSubscriptionPurchased() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreditSufficient = true) }
            secureAuthDataStoreProvider.setIsPremium(true)

            val latestAssistantMessageId = _uiState.value.messages
                .firstOrNull { it.role == MessageType.ASSISTANT }
                ?.id ?: 0L
            chatRepository.updateMessageCreditSufficiency(latestAssistantMessageId, true)
        }
    }

    // NON USER ACTION RELATED FUNCTIONS

    private fun handleParameters() {
        viewModelScope.launch {
            _uiState.update { it.copy(chatTitle = title.ifEmpty { topic }) }

            launch { loadAdUnitId() }

            if (inboxId != -1L) {
                // Only load existing chat history if we have a valid inbox ID
                getChatHistory()
            }
        }
    }

    private fun getChatHistory() {
        viewModelScope.launch {
            // combine requires all flows to emit at least once to return the first value. So fetch adUnitId out of the combine
            combine(
                chatRepository.getMessagesStream(inboxId),
                secureAuthDataStoreProvider.readValueStream()
            ) { messages, authInfo ->
                val isCreditSufficient = messages
                    .firstOrNull { it.role == "assistant" }
                    ?.hasSufficientCredit ?: true

                _uiState.update { state ->
                    state.copy(
                        messages = messages.map { it.toUi() },
                        isPremium = authInfo.isPremium,
                        isCreditSufficient = isCreditSufficient,
                        remainingCredit = authInfo.remainingCredits
                    )
                }
            }.collectLatest { /* No-op, just collect the flow */ }
        }
    }

    private suspend fun loadAdUnitId() {
        val adUnitId = adRepository.fetchAdUnitId("reward-message-display")
        _uiState.update { state ->
            state.copy(adUnitId = adUnitId)
        }
    }

    private fun updateSearchResultIndex(newIndex: Int) {
        val resultId = _uiState.value.searchResultIds.getOrNull(newIndex)
        val messageIndex = _uiState.value.messages.indexOfFirst { it.id == resultId }

        _uiState.update {
            it.copy(
                currentSearchResultIndex = newIndex,
                currentSearchResultMessageIndex = messageIndex
            )
        }
    }

    private fun onDocumentScannerClick() {
        _uiState.update { state ->
            state.copy(showImageSelectionBottomSheet = true)
        }
    }

    private fun onImageCaptured(imageUri: Uri) {
        _uiState.update { state ->
            state.copy(
                showImageSelectionBottomSheet = false,
                imageUriForCropping = imageUri,
                showImageCropper = true
            )
        }
    }

    private fun onImageSelectedFromGallery(imageUri: Uri) {
        _uiState.update { state ->
            state.copy(
                showImageSelectionBottomSheet = false,
                imageUriForCropping = imageUri,
                showImageCropper = true
            )
        }
    }

    private fun onImageCropped(croppedImageUri: Uri) {
        _uiState.update { state ->
            state.copy(
                showImageCropper = false,
                imageUriForCropping = null
            )
        }

        viewModelScope.launch {
            try {
                val extractedText = TextExtractor.extractTextFromImage(context, croppedImageUri)

                if (extractedText != null) {
                    _uiState.value.messageState.setTextAndPlaceCursorAtEnd(extractedText)

                    _uiState.update { state ->
                        state.copy(userMessage = UiText.Empty)
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(userMessage = UiText.StringResource(R.string.no_text_found))
                    }
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(userMessage = UiText.StringResource(R.string.text_extraction_failed))
                }
            }
        }
    }

    private fun onCropCancelled() {
        _uiState.update { state ->
            state.copy(
                showImageCropper = false,
                imageUriForCropping = null

            )
        }
    }

    private fun onSubmitCameraPermissionInfo(
        isGranted: Boolean,
        showCameraPermissionRationale: Boolean
    ) {
        _uiState.update { it.copy(showCameraPermissionRationale = showCameraPermissionRationale) }
    }

    private fun onDismissCameraRationaleDialog() {
        _uiState.update { it.copy(showCameraPermissionRationale = false) }
    }

    private fun onConsumeUserMessage() {
        _uiState.update { it.copy(userMessage = UiText.Empty) }
    }
}