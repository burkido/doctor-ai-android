package com.burkido.chat.presentation

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.chat.domain.Message
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatRenameBottomSheet
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.UserInput
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.medicineai.chat.presentation.R
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    onBackClick: () -> Unit,
    onNewChatClick: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToBack },
        onEvent = onBackClick,
        onClear = { viewModel.onAction(ChatAction.OnConsumeBackClick) }
    )

    ChatScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ChatAction.OnBackClick -> onBackClick()
                is ChatAction.OnNewChatClick -> onNewChatClick()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun ChatScreen(
    state: ChatState,
    onAction: (ChatAction) -> Unit
) {
    val context = LocalContext.current

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var isCreditBottomSheetExpanded by remember { mutableStateOf(false) }
    var isChatRenameBottomSheetExpanded by remember { mutableStateOf(false) }

    var watchAdClicked by remember { mutableStateOf(false) }
    var rewardedAd by remember { mutableStateOf<RewardedAd?>(null) }

    LaunchedEffect(state.isCreditOver) {
        if (state.isCreditOver) {
            isCreditBottomSheetExpanded = true
        }
    }

    if (!state.isPremium) {
        LaunchedEffect(true) {
            val adRequest = AdRequest.Builder().build()

            RewardedAd.load(
                context,
                "ca-app-pub-3940256099942544/5224354917",
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        rewardedAd = null
                    }

                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }
                })
        }
    }

    Scaffold(
        topBar = {
            ChatTopBar(
                topicTitle = state.chatTitle,
                selectedCount = state.selectedMessageIds.size,
                onBackClick = { onAction(ChatAction.OnBackClick) },
                onRenameClick = { isChatRenameBottomSheetExpanded = true },
                onDeleteChatClick = { onAction(ChatAction.OnDeleteChatClick) },
                onNewChatClick = { onAction(ChatAction.OnNewChatClick) },
                onDeleteSelectedMessages = { onAction(ChatAction.OnDeleteSelectedMessages(state.selectedMessageIds)) },
                onClearSelection = { onAction(ChatAction.OnClearSelections) }
            )
        },
        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.navigationBars)
            .exclude(WindowInsets.ime),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(innerPadding)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (state.messages.isNotEmpty()) {
                    ChatMessages(
                        modifier = Modifier.fillMaxSize(),
                        isCreditOver = state.isCreditOver,
                        messages = state.messages,
                        selectedMessageIds = state.selectedMessageIds,
                        listState = listState,
                        onToggleSelection = { messageId ->
                            onAction(ChatAction.OnToggleMessageSelection(messageId))
                        },
                        onAssistantMessageAnimationIsOver = { messageId ->
                            onAction(ChatAction.OnAssistantMessageAnimationIsOver(messageId))
                        },
                        onWatchAdsClick = { watchAdClicked = true },
                        onRefreshClick = { messageId, content ->
                            onAction(ChatAction.OnRefreshMessage(messageId, content))
//                            scope.launch {
//                                listState.animateScrollToItem(0)
//                            }
                        }
                    )
                }
            }

            if (state.isLoading) {
                AnimatedBlurryText(
                    text = stringResource(R.string.thinking),
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                )
            }

            UserInput(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding(),
                userInputState = state.messageState,
                onClickSendMessage = {
                    onAction(ChatAction.OnSendMessage(state.messageState.text.toString()))
                    scope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
            )

            CreditOverBottomSheet(
                isExpanded = isCreditBottomSheetExpanded,
                onDismiss = { isCreditBottomSheetExpanded = false },
                onWatchAdsClick = { watchAdClicked = true },
                onUpgradeClick = { onAction(ChatAction.OnClickUpgrade) }
            )

            ChatRenameBottomSheet(
                isExpanded = isChatRenameBottomSheetExpanded,
                onDismiss = { isChatRenameBottomSheetExpanded = false },
                onRenameClick = { onAction(ChatAction.OnChatRenamed) },
                renameInputState = state.updatableChatTitleState
            )
        }

        if (watchAdClicked) {
            rewardedAd?.show(context as Activity) { rewardItem ->
                val rewardAmount = rewardItem.amount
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
                id = 1,
                content = "Hello!",
                timestamp = 1633036800000,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                id = 2,
                content = "Hi there! How can I help you today?",
                timestamp = 1633036860001,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            Message(
                id = 3,
                content = "I need some information about your services.",
                timestamp = 1633036920002,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                id = 4,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = 1633036980003,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            Message(
                id = 5,
                content = "I need some information about your services.",
                timestamp = System.currentTimeMillis() - 5,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                id = 6,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = System.currentTimeMillis() - 4,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            Message(
                id = 7,
                content = "Thanks",
                timestamp = System.currentTimeMillis() - 3,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                id = 8,
                content = "You're welcome! If you have any other questions, feel free to ask.",
                timestamp = System.currentTimeMillis() - 2,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            Message(
                id = 9,
                content = "What should I do if I have an emergency? The story is that I have a severe headache and I don't know what to do. It's been going on for a few hours now.",
                timestamp = System.currentTimeMillis() - 1,
                role = "user",
                failed = false,
                isRead = true
            ),
            Message(
                id = 10,
                content = "I'm sorry to hear that. If you're experiencing a severe headache that's been going on for a few hours, it's important to seek medical attention immediately. You can call emergency services or go to the nearest hospital for help. It's better to be safe than sorry. I hope you feel better soon.",
                timestamp = System.currentTimeMillis(),
                role = "assistant",
                failed = false,
                isRead = false
            )
        )
        val sampleEmptyMessages = emptyList<Message>()

        ChatScreen(
            state = ChatState(
                messages = sampleMessages,
                isCreditOver = true,
            ),
            onAction = {}
        )
    }
}