package com.burkido.inbox.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.ui.UiText
import com.medicineai.inbox.presentation.R

@Composable
fun FavoritesContent(
    items: List<InboxUi>,
    onFavoriteClick: (Long) -> Unit,
    onChatClick: (Long, String, String, Int) -> Unit,
    isSelectionMode: Boolean = false,
    selectedItems: Set<Long> = emptySet(),
    onLongClick: (Long) -> Unit = {},
    onToggleItemSelection: (Long) -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        items(
            items = items.filter { it.isFavorite },
            key = { item -> item.id }
        ) { item ->
            InboxListItem(
                item = item,
                onFavoriteClick = { if (!isSelectionMode) onFavoriteClick(it) },
                onChatClick = { id, topic, title, icon -> if (!isSelectionMode) onChatClick(id, topic, title, icon) },
                isSelectionMode = isSelectionMode,
                isSelected = selectedItems.contains(item.id),
                onLongClick = { onLongClick(item.id) },
                onToggleSelection = { onToggleItemSelection(item.id) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@Preview
@Composable
private fun FavoritesContentPreview() {
    val inboxListItems = listOf(
        InboxUi(
            id = 1,
            appIcon = R.drawable.ic_baseline_bookmark_24,
            topicTitle = "Topic 1",
            chatTitle = "Chat 1",
            lastMessage = "Last message in chat 1",
            date = UiText.DynamicString("01.01.2021"),
            isFavorite = true,
            isPremium = false
        ),
    )

    MedicineAITheme {
        FavoritesContent(
            items = inboxListItems,
            onFavoriteClick = { },
            onChatClick = { _, _, _, _ -> },
            onLongClick = { },
            onToggleItemSelection = { }
        )
    }
}