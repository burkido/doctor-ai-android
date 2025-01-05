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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.medicineai.chat.presentation.R

@Composable
fun ChatScreen(
    onBackClick: () -> Unit,
    onChatCleared: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state.navigateToBack,
        condition = { it },
        onEvent = onBackClick,
        onClear = { viewModel.onAction(ChatAction.OnConsumeBackClick) }
    )

    HandleOneTimeEvent(
        state = state.navigateToInboxScreen,
        condition = { it },
        onEvent = onChatCleared,
        onClear = { viewModel.onAction(ChatAction.OnConsumeNavigateToInboxScreen) }
    )

    ChatScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun ChatScreen(
    state: ChatState,
    onAction: (ChatAction) -> Unit
) {
    var isExpandedCreditBottomSheet = false

    LaunchedEffect(state.isCreditOver) {
        if (state.isCreditOver) {
            isExpandedCreditBottomSheet = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            ChatTopBar(
                onBackClick = { onAction(ChatAction.OnBackClick) },
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            ChatMessages(
                messages = state.messages,
                isCreditOver = state.isCreditOver
            )
            if (state.isLoading) {
                AnimatedBlurryText(
                    text = stringResource(R.string.thinking),
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                )
            }
        }
    }
    CreditOverBottomSheet(
        isExpanded = isExpandedCreditBottomSheet,
        onDismiss = { isExpandedCreditBottomSheet = false },
        onWatchAdsClick = { onAction(ChatAction.OnClickWatchAd) },
        onUpgradeClick = { onAction(ChatAction.OnClickUpgrade) }
    )
}

@PreviewLightDark
@Composable
fun ChatScreenPreview() {
    MedicineAITheme {
        ChatScreen(
            onBackClick = {},
            onChatCleared = {}
        )
    }
}