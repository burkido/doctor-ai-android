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
import com.burkido.chat.domain.MessageRead
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatRenameBottomSheet
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.UserInput
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.admanager.AdManagerAdRequest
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

    // UI State specific to this screen
    var isCreditBottomSheetExpanded by remember { mutableStateOf(false) }
    var isChatRenameBottomSheetExpanded by remember { mutableStateOf(false) }

    // Ad State
    var rewardedAdInstance by remember { mutableStateOf<RewardedAd?>(null) }
    var isAdLoading by remember { mutableStateOf(false) }
    var showAdTrigger by remember { mutableStateOf(false) }

    LaunchedEffect(state.isCreditOver) {
        if (state.isCreditOver) {
            isCreditBottomSheetExpanded = true
        }
    }

    // Load the Rewarded Ad only if the user is not premium and an ad isn't already loaded/loading
    LaunchedEffect(state.isPremium, rewardedAdInstance, isAdLoading) {
        if (!state.isPremium && rewardedAdInstance == null && !isAdLoading) {
            isAdLoading = true
            val adRequest = AdManagerAdRequest.Builder().build()
            RewardedAd.load(
                context,
                "ca-app-pub-3940256099942544/5224354917",
                adRequest,
                object : RewardedAdLoadCallback() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        rewardedAdInstance = null
                        isAdLoading = false
                    }

                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAdInstance = ad
                        isAdLoading = false
                        ad.fullScreenContentCallback =
                            object : com.google.android.gms.ads.FullScreenContentCallback() {
                                override fun onAdDismissedFullScreenContent() {
                                    // Ad dismissed. Reload? Clear instance?
                                    // Log.d("ChatScreenAd", "Ad dismissed.")
                                    rewardedAdInstance = null // Crucial: Ad can only be shown once.
                                    // Consider reloading ad here if needed for next time
                                }

                                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                                    // Ad failed to show.
                                    // Log.d("ChatScreenAd", "Ad failed to show: ${adError.message}")
                                    rewardedAdInstance = null
                                }

                                override fun onAdShowedFullScreenContent() {
                                    // Ad shown. No action needed here usually, reward handled in show() callback
                                    // Log.d("ChatScreenAd", "Ad shown.")
                                }
                            }
                    }
                }
            )
        }
    }

    // Effect to show the ad when triggered
    LaunchedEffect(showAdTrigger) {
        if (showAdTrigger) {
            rewardedAdInstance?.let { ad ->
                ad.show(context as Activity) { rewardItem ->
                    val rewardAmount = rewardItem.amount
                    // Log.d("ChatScreenAd", "User earned the reward: $rewardAmount")
                    onAction(ChatAction.OnRewardEarned(rewardAmount))
                }
                // Reset the trigger *after* attempting to show
                showAdTrigger = false
            } ?: run {
                // Handle case where ad is not ready (e.g., show a Toast)
                // Log.d("ChatScreenAd", "Attempted to show ad, but it wasn't ready.")
                // Optionally try loading again or inform the user
                showAdTrigger = false // Reset trigger even if ad wasn't ready
            }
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
                // Only compose ChatMessages if messages exist
                val messages = state.messages
                if (messages.isNotEmpty()) {
                    ChatMessages(
                        modifier = Modifier.fillMaxSize(),
                        isCreditOver = state.isCreditOver,
                        messages = messages,
                        selectedMessageIds = state.selectedMessageIds,
                        listState = listState,
                        onToggleSelection = { messageId ->
                            onAction(ChatAction.OnToggleMessageSelection(messageId))
                        },
                        onAssistantMessageAnimationIsOver = { messageId ->
                            onAction(ChatAction.OnAssistantMessageAnimationIsOver(messageId))
                        },
                        onWatchAdsClick = { showAdTrigger = true },
                        onRefreshClick = { messageId, content ->
                            onAction(ChatAction.OnRefreshMessage(messageId, content))
                        }
                    )
                } else {
                    // TODO: Display sample messages
                }
            }

            if (state.isLoading) {
                AnimatedBlurryText(
                    text = stringResource(R.string.thinking),
                    modifier = Modifier.padding(
                        horizontal = MaterialTheme.spacing.medium,
                        vertical = MaterialTheme.spacing.small
                    )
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
                },
            )

            CreditOverBottomSheet(
                isExpanded = isCreditBottomSheetExpanded,
                onDismiss = { isCreditBottomSheetExpanded = false },
                onWatchAdsClick = {
                    showAdTrigger = true
                    isCreditBottomSheetExpanded = false
                },
                onUpgradeClick = {
                    onAction(ChatAction.OnClickUpgrade)
                    isCreditBottomSheetExpanded = false
                }
            )

            ChatRenameBottomSheet(
                isExpanded = isChatRenameBottomSheetExpanded,
                onDismiss = { isChatRenameBottomSheetExpanded = false },
                onRenameClick = {
                    onAction(ChatAction.OnChatRenamed)
                    isChatRenameBottomSheetExpanded = false
                },
                renameInputState = state.updatableChatTitleState
            )
        }
    }
}

@PreviewLightDark
@Composable
fun ChatScreenPreview() {
    MedicineAITheme {
        val sampleMessages = listOf(
            MessageRead(
                id = 1,
                content = "Hello!",
                timestamp = 1633036800000,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 2,
                content = "Hi there! How can I help you today?",
                timestamp = 1633036860001,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 3,
                content = "I need some information about your services.",
                timestamp = 1633036920002,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 4,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = 1633036980003,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            MessageRead(
                id = 5,
                content = "I need some information about your services.",
                timestamp = System.currentTimeMillis() - 5,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 6,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                timestamp = System.currentTimeMillis() - 4,
                role = "assistant",
                failed = false,
                isRead = false
            ),
            MessageRead(
                id = 7,
                content = "Thanks",
                timestamp = System.currentTimeMillis() - 3,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 8,
                content = "You're welcome! If you have any other questions, feel free to ask.",
                timestamp = System.currentTimeMillis() - 2,
                role = "assistant",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 9,
                content = "What should I do if I have an emergency? The story is that I have a severe headache and I don't know what to do. It's been going on for a few hours now.",
                timestamp = System.currentTimeMillis() - 1,
                role = "user",
                failed = false,
                isRead = true
            ),
            MessageRead(
                id = 10,
                content = "I'm sorry to hear that. If you're experiencing a severe headache that's been going on for a few hours, it's important to seek medical attention immediately. You can call emergency services or go to the nearest hospital for help. It's better to be safe than sorry. I hope you feel better soon.",
                timestamp = System.currentTimeMillis(),
                role = "assistant",
                failed = false,
                isRead = false
            )
        )
        val sampleEmptyMessages = emptyList<MessageRead>()

        ChatScreen(
            state = ChatState(
                messages = sampleMessages,
                isCreditOver = true,
            ),
            onAction = {}
        )
    }
}