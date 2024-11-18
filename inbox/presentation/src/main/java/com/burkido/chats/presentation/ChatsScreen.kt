package com.burkido.chats.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.chats.presentation.components.AllContent
import com.burkido.chats.presentation.components.FavoritesContent
import com.burkido.chats.presentation.components.ScrollableChatTabRow
import com.burkido.chats.presentation.components.TopBar
import com.burkido.presentation.designsystem.theme.MedicineAITheme

@Composable
fun ChatsRoute() {
    ChatsScreen()
}

@Composable
private fun ChatsScreen() {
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
fun ChatsPreview() {
    MedicineAITheme {
        ChatsScreen()
    }
}