package com.burkido.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.UserInput
import com.burkido.core.model.data.chat.Message
import com.burkido.presentation.designsystem.components.MedicineAIChatMessageInputTextField
import com.burkido.presentation.designsystem.components.MedicineAITextField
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
        state = state,
        condition = { it.navigateToBack },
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
    var isExpandedCreditBottomSheet by remember { mutableStateOf(false) }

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
                .padding(bottom = MaterialTheme.spacing.medium) // Reserve space for UserInput
        ) {
            ChatTopBar(
                topicTitle = state.topicTitle,
                onBackClick = { onAction(ChatAction.OnBackClick) },
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
            ChatMessages(
                messages = state.messages,
                isCreditOver = state.isCreditOver,
                onAssistantMessageAnimationIsOver = { messageId ->
                    onAction(ChatAction.OnAssistantMessageAnimationIsOver(messageId))
                }
            )
            if (state.isLoading) {
                AnimatedBlurryText(
                    text = stringResource(R.string.thinking),
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                )
            }
        }

        // UserInput at the bottom
        UserInput(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            userInputState = TextFieldState(),
            onClickSendMessage = { onAction(ChatAction.OnSendMessage(state.messageState.text.toString())) }
        )

        // Credit Over Bottom Sheet
        CreditOverBottomSheet(
            isExpanded = isExpandedCreditBottomSheet,
            onDismiss = { isExpandedCreditBottomSheet = false },
            onWatchAdsClick = { onAction(ChatAction.OnClickWatchAd) },
            onUpgradeClick = { onAction(ChatAction.OnClickUpgrade) }
        )
    }
}

@PreviewLightDark
@Composable
fun ChatScreenPreview() {
    MedicineAITheme {
        val sampleMessages = listOf(
            Message(
                content = "Hello!",
                timestamp = 1633036800000,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                content = "Hi there! How can I help you today?",
                timestamp = 1633036860001,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            Message(
                content = "I need some information about your services.",
                timestamp = 1633036920002,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = 1633036980003,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            Message(
                content = "I need some information about your services.",
                timestamp = System.currentTimeMillis() - 5,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = System.currentTimeMillis() - 4,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            Message(
                content = "Thanks",
                timestamp = System.currentTimeMillis() - 3,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                content = "You're welcome!döfşld dfölş dkmdf mlkdfgm dfngkjdmfngdfg",
                timestamp = System.currentTimeMillis(),
                role = "assistant",
                failed = false,
                isRead = false
            )
        )

        ChatScreen(
            state = ChatState(messages = sampleMessages),
            onAction = {}
        )
    }
}