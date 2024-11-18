package com.burkido.chats.presentation.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.chats.presentation.model.inboxItems
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun AllContent(
    onFavoriteClick: (Int) -> Unit
) {
    LazyColumn {
        items(
            items = inboxItems,
            key = { item -> item.topicTitle },
        ) { item ->
            InboxListItem(item = item, onFavoriteClick = onFavoriteClick)
        }
    }
}

@Preview
@Composable
private fun AllContentPreview() {
    MedicineAITheme {
        AllContent(
            onFavoriteClick = { }
        )
    }
}