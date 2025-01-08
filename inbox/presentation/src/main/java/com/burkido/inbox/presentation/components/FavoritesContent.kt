package com.burkido.inbox.presentation.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.inbox.presentation.model.InboxItem
import com.burkido.inbox.presentation.model.inboxItems
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun FavoritesContent(
    inboxItems: List<InboxItem>,
    onFavoriteClick: (Long) -> Unit,
    onChatClick: (Long, String) -> Unit
) {
    LazyColumn {
        items(
            items = inboxItems,
            key = { item -> item.topicTitle },
        ) { item ->
            InboxListItem(item = item, onFavoriteClick = onFavoriteClick, onChatClick = onChatClick)
        }
    }
}

@Preview
@Composable
private fun FavoritesContentPreview() {
    MedicineAITheme {
        FavoritesContent(
            inboxItems = inboxItems,
            onFavoriteClick = { },
            onChatClick = { _, _ -> }
        )
    }
}