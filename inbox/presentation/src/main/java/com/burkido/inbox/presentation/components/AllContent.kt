package com.burkido.inbox.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.inbox.presentation.InboxListItem
import com.burkido.inbox.presentation.model.InboxUi
import com.burkido.inbox.presentation.model.inboxUis
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun AllContent(
    items: List<InboxListItem>,
    onFavoriteClick: (Long) -> Unit,
    onChatClick: (Long, String) -> Unit
) {
    LazyColumn {
        items(
            items = items,
            key = { item ->
                when (item) {
                    is InboxListItem.Content -> item.inboxUi.id
                    is InboxListItem.NativeAd -> "ad-${items.indexOf(item)}"
                }
            }
        ) { item ->
            when (item) {
                is InboxListItem.Content -> {
                    InboxListItem(
                        item = item.inboxUi,
                        onFavoriteClick = onFavoriteClick,
                        onChatClick = onChatClick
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
private fun AllContentPreview() {
    MedicineAITheme {
        AllContent(
            items = inboxUis.map { InboxListItem.Content(it) },
            onFavoriteClick = { },
            onChatClick = { _, _ -> }
        )
    }
}