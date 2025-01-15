package com.burkido.chat.presentation

import android.app.Activity
import android.util.Log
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
import androidx.compose.ui.platform.LocalContext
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
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.medicineai.chat.presentation.R
import timber.log.Timber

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
fun ChatScreen(
    state: ChatState,
    onAction: (ChatAction) -> Unit
) {
    val context = LocalContext.current

    var isCreditBottomSheetExpanded by remember { mutableStateOf(false) }
    var watchAdClicked by remember { mutableStateOf(false) }
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }

    LaunchedEffect(true) {
        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            context,
            "ca-app-pub-3940256099942544/5224354917",
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Timber.e("Ad failed to load: ${adError.message}")
                    rewardedAd = null
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    Timber.d("Ad loaded successfully Amount is: ${ad.rewardItem.amount}")
                    rewardedAd = ad
                }
            })
    }

    LaunchedEffect(state.isCreditOver) {
        if (state.isCreditOver) {
            isCreditBottomSheetExpanded = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            ChatTopBar(
                topicTitle = state.topicTitle,
                onBackClick = { onAction(ChatAction.OnBackClick) },
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

            // Add a weight to allow ChatMessages to use available space
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = MaterialTheme.spacing.large) // Reserve space for UserInput
            ) {
                ChatMessages(
                    messages = state.messages,
                    isCreditOver = state.isCreditOver,
                    onAssistantMessageAnimationIsOver = { messageId ->
                        onAction(ChatAction.OnAssistantMessageAnimationIsOver(messageId))
                    },
                    onWatchAdsClick = { watchAdClicked = true },
                    onRefreshClick = { }
                )
            }

            if (state.isLoading) {
                AnimatedBlurryText(
                    text = stringResource(R.string.thinking),
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                )
            }
        }

//        UserInput(
//            modifier = Modifier
//                .align(Alignment.BottomCenter)
//                .fillMaxWidth(),
//            userInputState = TextFieldState(),
//            onClickSendMessage = {
//                val messageText = state.messageState.text.toString()
//                if (messageText.isNotBlank()) {
//                    onAction(ChatAction.OnSendMessage(messageText))
//                }
//            }
//        )

        CreditOverBottomSheet(
            isExpanded = isCreditBottomSheetExpanded,
            onDismiss = { isCreditBottomSheetExpanded = false },
            onWatchAdsClick = { watchAdClicked = true },
            onUpgradeClick = { onAction(ChatAction.OnClickUpgrade) }
        )

        if (watchAdClicked) {
            rewardedAd?.show(context as Activity) { rewardItem ->
                val rewardAmount = rewardItem.amount
                val rewardType = rewardItem.type
                Timber.d("User earned the reward: $rewardAmount $rewardType")
                onAction(ChatAction.OnRewardEarned(rewardAmount))
            }
        }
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
                content = "You're welcome! If you have any other questions, feel free to ask.",
                timestamp = System.currentTimeMillis() - 2,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            Message(
                content = "What should I do if I have an emergency? The story is that I have a severe headache and I don't know what to do. It's been going on for a few hours now.",
                timestamp = System.currentTimeMillis() - 1,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                content = "I'm sorry to hear that. If you're experiencing a severe headache that's been going on for a few hours, it's important to seek medical attention immediately. You can call emergency services or go to the nearest hospital for help. It's better to be safe than sorry. I hope you feel better soon.",
                timestamp = System.currentTimeMillis(),
                role = "assistant",
                failed = false,
                isRead = false
            )
        )

        ChatScreen(
            state = ChatState(
                messages = sampleMessages,
                isCreditOver = true,
            ),
            onAction = {}
        )
    }
}