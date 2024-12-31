package com.burkido.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.messages
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun ChatScreen(
    onBackClick: () -> Unit,
) {
    ChatScreen()
}

@Composable
private fun ChatScreen() {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            ChatTopBar(
                onBackClick = {},
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            ChatMessages(messages = messages)
            if (false) {
                AnimatedBlurryText(
                    text = "Thinking",
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                )
            }
        }
    }
    CreditOverBottomSheet(
        isExpanded = false,
        onDismiss = {},
        onWatchAdsClick = {},
        onUpgradeClick = {}
    )
}

@PreviewLightDark
@Composable
fun ChatScreenPreview() {
    MedicineAITheme {
        ChatScreen()
    }
}