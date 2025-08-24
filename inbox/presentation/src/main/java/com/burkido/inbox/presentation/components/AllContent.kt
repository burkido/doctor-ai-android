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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.inbox.presentation.InboxListItem
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.UiText
import com.medicineai.inbox.presentation.R
import timber.log.Timber

@Composable
fun AllContent(
    items: List<InboxListItem>,
    onFavoriteClick: (Long) -> Unit,
    onChatClick: (Long, String, String, Int) -> Unit,
    isSelectionMode: Boolean = false,
    selectedItems: Set<Long> = emptySet(),
    onLongClick: (Long) -> Unit,
    onToggleItemSelection: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        items(
            items = items,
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
                        onChatClick = { id, topic, title, icon -> if (!isSelectionMode) onChatClick(id, topic, title, icon) },
                        isSelectionMode = isSelectionMode,
                        isSelected = selectedItems.contains(item.inboxUi.id),
                        onLongClick = { onLongClick(item.inboxUi.id) },
                        onToggleSelection = { onToggleItemSelection(item.inboxUi.id) },
                        modifier = Modifier.animateItem(),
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
                            Timber.d("[AD] Displaying native ad with headline: ${item.nativeAd.headline}")
                            CallNativeAd(nativeAd = item.nativeAd)
                        }
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AllContentPreview() {
    val inboxListItems = listOf(
        InboxListItem.Content(
            inboxUi = InboxUi(
                id = 1,
                appIcon = R.drawable.ic_baseline_bookmark_border_24,
                topicTitle = "Topic 1",
                chatTitle = "Chat 1",
                lastMessage = "Last message in chat 1",
                date = UiText.DynamicString("01.01.2021"),
                isFavorite = true,
                isPremium = false
            )
        ),
    )

    MedicineAITheme {
        AllContent(
            items = inboxListItems,
            onFavoriteClick = { },
            onChatClick = { _, _, _, _ -> },
            onLongClick = { },
            onToggleItemSelection = { }
        )
    }
}