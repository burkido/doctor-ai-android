package com.burkido.inbox.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.inbox.domain.InboxRepository
import com.burkido.inbox.presentation.components.TopBarContentType
import com.burkido.inbox.presentation.extension.logDeleteChats
import com.burkido.inbox.presentation.mapper.toUi
import com.medicineai.core.analytics.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InboxViewModel @Inject constructor(
    private val inboxRepository: InboxRepository,
    private val logger: Logger
) : ViewModel() {

    private val _uiState = MutableStateFlow(InboxState())
    val uiState = _uiState
        .onStart { collectInbox() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Lazily,
            initialValue = InboxState()
        )

    fun onAction(action: InboxAction) {
        when (action) {
            InboxAction.OnBackTriggered -> onBackTriggered()
            InboxAction.OnNewChatClick -> onStartNewChat()
            InboxAction.OnSelectAllToggle -> onSelectAllToggle()
            is InboxAction.OnChatClick -> onChatClick(
                action.id,
                action.topicTitle,
                action.chatTitle,
                action.icon
            )

            is InboxAction.OnFavoriteClick -> onFavoriteClick(action.id)
            is InboxAction.OnEnterSelectionMode -> onEnterSelectionMode(action.initialSelectedId)
            InboxAction.OnExitSelectionMode -> onExitSelectionMode()
            is InboxAction.OnToggleItemSelection -> onToggleItemSelection(action.id)
            is InboxAction.OnDeleteChats -> onDeleteChats(action.ids)
            InboxAction.OnConsumeNavigateToChat -> onConsumeNavigateToChat()
            InboxAction.OnConsumeNavigateToNewChat -> onConsumeNavigateToNewChat()
        }
    }

    private fun onBackTriggered() {
        val hasSelectedItems = _uiState.value.selectedItems.isNotEmpty()
        if (hasSelectedItems) {
            onExitSelectionMode()
        }
    }

    private fun onStartNewChat() {
        _uiState.update { it.copy(navigateToNewChat = true) }
    }

    private fun onSelectAllToggle() {
        val currentState = _uiState.value

        val selectableItemIds = currentState.items.map { it.id }

        val allSelected = currentState.selectedItems.size == selectableItemIds.size

        _uiState.value = currentState.copy(
            selectedItems = if (allSelected) emptySet() else selectableItemIds.toSet(),
            selectedAll = !allSelected
        )
    }

    private fun onChatClick(inboxId: Long, topicTitle: String, chatTitle: String, icon: Int) {
        _uiState.update {
            it.copy(
                navigateToChat = true,
                clickedInboxId = inboxId,
                clickedInboxTopic = topicTitle,
                clickedInboxTitle = chatTitle,
                clickedInboxIcon = icon
            )
        }
    }

    private fun onFavoriteClick(id: Long) {
        viewModelScope.launch {
            val isFavorite = _uiState.value.items
                .firstOrNull { it.id == id }?.isFavorite ?: false

            inboxRepository.updateFavorite(id, !isFavorite)
        }
    }

    private fun onEnterSelectionMode(initialSelectedId: Long) {
        _uiState.update {
            it.copy(
                isSelectionMode = true,
                selectedItems = setOf(initialSelectedId),
                topBarContentType = TopBarContentType.SELECTION
            )
        }
    }

    private fun onExitSelectionMode() {
        _uiState.update {
            it.copy(
                isSelectionMode = false,
                selectedItems = emptySet(),
                topBarContentType = TopBarContentType.DEFAULT
            )
        }
    }

    private fun onToggleItemSelection(id: Long) {
        _uiState.update { currentState ->
            val selectedItems = currentState.selectedItems.toMutableList()

            if (selectedItems.contains(id)) selectedItems.remove(id) else selectedItems.add(id)

            if (selectedItems.isEmpty() && currentState.isSelectionMode)
                currentState.copy(
                    selectedItems = selectedItems.toSet(),
                    isSelectionMode = false,
                    topBarContentType = TopBarContentType.DEFAULT
                )
            else
                currentState.copy(
                    selectedItems = selectedItems.toSet(),
                    topBarContentType = TopBarContentType.SELECTION
                )
        }
    }

    private fun onDeleteChats(ids: Set<Long>) {
        viewModelScope.launch {
            val selectedChats = _uiState.value.items
                .filter { ids.contains(it.id) }

            val chatTitles = selectedChats.map { it.chatTitle }
            logger.logDeleteChats(ids.size, chatTitles)

            inboxRepository.deleteInboxItems(ids)
        }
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

    /* Methods to be called from above */

    private fun collectInbox() {
        viewModelScope.launch {
            inboxRepository.getInboxStream()
                .collect { inboxItems ->
                    val transformedItems = inboxItems.map { it.toUi() }
                    _uiState.update { it.copy(items = transformedItems) }
                }
        }
    }
}