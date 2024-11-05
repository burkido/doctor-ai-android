package com.burkido.chats.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ChatsRoute() {
    ChatsScreen()
}

@Composable
private fun ChatsScreen() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(text = "Home Screen")
    }
}

@Preview
@Composable
fun ChatsPreview() {
    ChatsScreen()
}