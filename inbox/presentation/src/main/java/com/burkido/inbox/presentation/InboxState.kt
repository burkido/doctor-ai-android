package com.burkido.inbox.presentation

import com.burkido.inbox.presentation.components.TopBarContentType
import com.burkido.inbox.presentation.model.InboxUi
import java.util.UUID
import com.google.android.gms.ads.nativead.NativeAd as GoogleNativeAd

data class InboxState(
    val isLoading: Boolean = false,
    val items: List<InboxListItem> = emptyList(),
    val selectedItems: Set<Long> = emptySet(),
    val selectedAll: Boolean = selectedItems.size == items.size,
    val isSelectionMode: Boolean = false,
    val topBarContentType: TopBarContentType= TopBarContentType.DEFAULT,
    val clickedInboxId: Long = -1,
    val clickedInboxTitle: String = "",
    val clickedInboxTopic: String = "",
    val clickedInboxIcon: Int = 0,
    val isPremium: Boolean = false,
    // Events
    val navigateToNewChat: Boolean = false,
    val navigateToChat: Boolean = false,
)

sealed class InboxListItem {
    data class Content(val inboxUi: InboxUi) : InboxListItem()
    data class NativeAd(
        val nativeAd: GoogleNativeAd? = null,
        val adId: String = UUID.randomUUID().toString(),
        val isLoading: Boolean = false,
        val error: Boolean = false
    ) : InboxListItem()
}