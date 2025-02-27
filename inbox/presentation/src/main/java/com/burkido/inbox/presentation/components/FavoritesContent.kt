package com.burkido.inbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.inbox.presentation.InboxListItem
import com.burkido.inbox.presentation.model.inboxUis
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun FavoritesContent(
    items: List<InboxListItem>,
    onFavoriteClick: (Long) -> Unit,
    onChatClick: (Long, String) -> Unit,
    isSelectionMode: Boolean = false,
    selectedItems: List<Long> = emptyList(),
    onLongClick: (Long) -> Unit = {},
    onToggleItemSelection: (Long) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        items(
            items = items.filter {
                (it is InboxListItem.Content && it.inboxUi.isFavorite) || it is InboxListItem.NativeAd
            },
            key = { item ->
                when (item) {
                    is InboxListItem.Content -> item.inboxUi.id
                    is InboxListItem.NativeAd -> item.adId
                }
            }
        ) { item ->
            when (item) {
                is InboxListItem.Content -> {
                    InboxListItem(
                        item = item.inboxUi,
                        onFavoriteClick = { if (!isSelectionMode) onFavoriteClick(it) },
                        onChatClick = { id, title -> if (!isSelectionMode) onChatClick(id, title) },
                        isSelectionMode = isSelectionMode,
                        isSelected = selectedItems.contains(item.inboxUi.id),
                        onLongClick = { onLongClick(item.inboxUi.id) },
                        onToggleSelection = { onToggleItemSelection(item.inboxUi.id) },
                        modifier = Modifier.animateItem()
                    )
                }
                is InboxListItem.NativeAd -> {
                    when {
                        item.isLoading -> {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(MaterialTheme.spacing.medium)
                                    .wrapContentWidth(Alignment.CenterHorizontally)
                            )
                        }
                        item.error -> {
                            // Show error state or nothing
                        }
                        item.nativeAd != null -> {
                            CallNativeAd(nativeAd = item.nativeAd)
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun FavoritesContentPreview() {
    MedicineAITheme {
        FavoritesContent(
            items = inboxUis.map { InboxListItem.Content(it) },
            onFavoriteClick = { },
            onChatClick = { _, _ -> }
        )
    }
}