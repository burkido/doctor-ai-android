package com.burkido.inbox.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.inbox.presentation.components.AllContent
import com.burkido.inbox.presentation.components.FavoritesContent
import com.burkido.inbox.presentation.components.ScrollableChatTabRow
import com.burkido.inbox.presentation.components.TopBar
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun InboxRoute() {
    InboxScreen()
}

@Composable
private fun InboxScreen() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopBar(onNewChatClick = { })
        ScrollableChatTabRow(
            allContent = { AllContent(onFavoriteClick = {}) },
            favoritesContent = { FavoritesContent(onFavoriteClick = {}) }
        )
    }
}

@PreviewLightDark
@Composable
fun InboxPreview() {
    MedicineAITheme {
        InboxScreen()
    }
}