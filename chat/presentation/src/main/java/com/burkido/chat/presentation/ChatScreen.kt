package com.burkido.chat.presentation

import android.app.Activity
import androidx.activity.compose.BackHandler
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatRenameBottomSheet
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.ImportantMedicalWarningDialog
import com.burkido.chat.presentation.components.UserInput
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.medicineai.chat.presentation.R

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

    HandleOneTimeEventContent(
        state = state,
        shouldRender = { it.showMedicalWarning },
        content = {
            ImportantMedicalWarningDialog(onDismiss = { viewModel.onAction(ChatAction.OnMedicalWarningDismiss) })
        }
    )

    ChatScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ChatAction.OnNewChatClick -> onNewChatClick()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
private fun ChatScreen(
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
                                    rewardedAdInstance = null
                                }

                                override fun onAdFailedToShowFullScreenContent(adError: com.google.android.gms.ads.AdError) {
                                    rewardedAdInstance = null
                                }

                                override fun onAdShowedFullScreenContent() {
                                    // Ad shown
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
                    onAction(ChatAction.OnRewardEarned(rewardAmount))
                }
                showAdTrigger = false
            } ?: run {
                showAdTrigger = false
            }
        }
    }

    // Add this LaunchedEffect to watch for new messages to scroll to bottom
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            // When messages list changes, scroll to the latest message
            listState.animateScrollToItem(0)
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
                // Use messages from ChatUi instead of the old state.messages
                val chatMessages = state.messages
                if (chatMessages.isNotEmpty()) {
                    ChatMessages(
                        modifier = Modifier.fillMaxSize(),
                        isCreditOver = state.isCreditOver,
                        messages = chatMessages,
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
                onClickSendMessage = { onAction(ChatAction.OnSendMessage(state.messageState.text.toString())) },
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

    BackHandler { onAction(ChatAction.OnBackClick) }
}

@PreviewLightDark
@Composable
fun ChatScreenPreview() {
    MedicineAITheme {
        val sampleSources = listOf(
            SourceUi(
                authors = "John Doe",
                bookTitle = "AI in Medicine",
                source = "PubMed",
                score = 0.98,
                similarityPercentage = 95.0
            )
        )

        val sampleMessages: List<MessageUi> = listOf(
            UserMessageUi(
                id = 1,
                content = "Hello!",
                date = "1633036800000",
                icon = R.drawable.ic_baseline_person_24,
                failed = false,
                read = true
            ),
            AssistantMessageUi(
                id = 2,
                content = "Hi there! How can I help you today?",
                date = "1633036860001",
                icon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                failed = false,
                read = true,
                sources = sampleSources
            ),
            UserMessageUi(
                id = 3,
                content = "I need some information about your services.",
                date = "1633036920002",
                icon = R.drawable.ic_baseline_person_24,
                failed = false,
                read = true
            ),
            AssistantMessageUi(
                id = 4,
                content = "Sure, we offer a variety of services including consultations, prescriptions, and more. How can I assist you further?",
                date = "1633036980003",
                icon = com.medicineai.core.presentation.ui.R.drawable.ic_anatomy_24,
                failed = false,
                read = false,
                sources = sampleSources
            )
        )

        ChatScreen(
            state = ChatState(
                messages = sampleMessages,
                isCreditOver = false,
            ),
            onAction = {}
        )
    }
}
