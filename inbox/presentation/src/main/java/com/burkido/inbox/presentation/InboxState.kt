package com.burkido.inbox.presentation

import com.burkido.inbox.presentation.model.InboxUi
import com.google.android.gms.ads.nativead.NativeAd as GoogleNativeAd

data class InboxState(
    val isLoading: Boolean = false,
    val items: List<InboxListItem> = emptyList(),
    val selectedItems: List<Int> = emptyList(),
    val clickedInboxId: Long = -1,
    val clickedInboxTitle: String = "",
    // Events
    val navigateToNewChat: Boolean = false,
    val navigateToChat: Boolean = false,
)

sealed class InboxListItem {
    data class Content(val inboxUi: InboxUi) : InboxListItem()
    data class NativeAd(
        val nativeAd: GoogleNativeAd? = null,
        val isLoading: Boolean = false,
        val error: Boolean = false
    ) : InboxListItem()
}