package com.burkido.inbox.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.core.datastore.SecureAuthDatastoreProvider
import com.burkido.inbox.domain.InboxRepository
import com.burkido.inbox.presentation.components.TopBarContentType
import com.burkido.inbox.presentation.extension.logDeleteChats
import com.burkido.inbox.presentation.mapper.toUi
import com.burkido.inbox.presentation.model.InboxUi
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.medicineai.ad.domain.AdRepository
import com.medicineai.core.analytics.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import kotlin.coroutines.resume

@HiltViewModel
class InboxViewModel @Inject constructor(
    @ApplicationContext private val application: Context,
    private val inboxRepository: InboxRepository,
    private val adRepository: AdRepository,
    private val secureAuthDataStoreProvider: SecureAuthDatastoreProvider,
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

    private val adLoadJobs = mutableMapOf<Int, Job>()
    private lateinit var adUnitId: String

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

        val selectableItemIds = currentState.items
            .filterIsInstance<InboxListItem.Content>()
            .map { it.inboxUi.id }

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
                .filterIsInstance<InboxListItem.Content>()
                .firstOrNull { it.inboxUi.id == id }?.inboxUi?.isFavorite ?: false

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
                .filterIsInstance<InboxListItem.Content>()
                .filter { ids.contains(it.inboxUi.id) }

            val chatTitles = selectedChats.map { it.inboxUi.chatTitle }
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
            loadAdUnitId()

            combine(
                inboxRepository.getInboxStream(),
                secureAuthDataStoreProvider.readValueStream().map { it.isPremium }
            ) { inboxItems, isPremium ->
                val transformedItems = inboxItems
                    .map { it.toUi(isPremium) }
                    .transformToListWithAds(isPremium)
                InboxState(items = transformedItems, isPremium = isPremium)
            }.collect { newState ->
                _uiState.update { newState }

                newState.items.forEachIndexed { index, item ->
                    if (item is InboxListItem.NativeAd && item.nativeAd == null && !item.isLoading) {
                        loadAdForPosition(index)
                    }
                }
            }
        }
    }

    private fun List<InboxUi>.transformToListWithAds(isPremium: Boolean): List<InboxListItem> {
        if (isPremium) {
            return map { InboxListItem.Content(it) }
        }

        return chunked(3).flatMapIndexed { groupIndex, chunk ->
            buildList {
                addAll(chunk.map { InboxListItem.Content(it) })
                if (chunk.size == 3) {
                    add(InboxListItem.NativeAd(adId = "ad-position-$groupIndex"))
                }
            }
        }
    }

    private fun loadAdForPosition(position: Int) {
        if (_uiState.value.isPremium) {
            updateAdStateAtPosition(position) {
                InboxListItem.NativeAd(null, isLoading = false, error = false)
            }
            return
        }

        adLoadJobs[position]?.cancel()

        updateAdStateAtPosition(position) { InboxListItem.NativeAd(null, isLoading = true) }

        adLoadJobs[position] = viewModelScope.launch {
            try {
                val nativeAd = loadNativeAdSuspend(adUnitId)
                updateAdStateAtPosition(position) {
                    InboxListItem.NativeAd(nativeAd, isLoading = false)
                }
            } catch (_: Exception) {
                updateAdStateAtPosition(position) {
                    InboxListItem.NativeAd(null, isLoading = false, error = true)
                }
            }
        }
    }

    private fun updateAdStateAtPosition(
        position: Int,
        update: () -> InboxListItem.NativeAd
    ) {
        _uiState.update { state ->
            val newItems = state.items.toMutableList()
            val hasContentItems = state.items.filterIsInstance<InboxListItem.Content>().isNotEmpty()
            
            if (position < newItems.size && 
                newItems[position] is InboxListItem.NativeAd && 
                hasContentItems) {
                newItems[position] = update()
            }
            state.copy(items = newItems)
        }
    }

    private suspend fun loadNativeAdSuspend(adUnitId: String): NativeAd? =
        suspendCancellableCoroutine { continuation ->
            val builder = AdLoader.Builder(application, adUnitId)
                .forNativeAd { nativeAd ->
                    if (continuation.isActive) {
                        continuation.resume(nativeAd)
                    } else {
                        nativeAd.destroy()
                    }
                }

            val adLoader = builder
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        if (continuation.isActive) {
                            continuation.resume(null)
                        }
                    }
                })
                .withNativeAdOptions(NativeAdOptions.Builder().build())
                .build()

            @Suppress("MissingPermission")
            adLoader.loadAd(AdRequest.Builder().build())

            continuation.invokeOnCancellation {
            }
        }

    private suspend fun loadAdUnitId() {
        adRepository.fetchAdUnitIdStream("native-ad-inbox-item")
            .collect { adUnitId = it }
    }

    override fun onCleared() {
        super.onCleared()
        adLoadJobs.values.forEach { job -> job.cancel() }
    }
}