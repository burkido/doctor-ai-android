package com.burkido.chat.presentation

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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.burkido.chat.presentation.components.AdHandler
import com.burkido.chat.presentation.components.AnimatedBlurryText
import com.burkido.chat.presentation.components.BottomSheetHandler
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatRenameBottomSheet
import com.burkido.chat.presentation.components.ChatTopBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.ImageSelectionBottomSheet
import com.burkido.chat.presentation.components.ImportantMedicalWarningDialog
import com.burkido.chat.presentation.components.UserInput
import com.burkido.chat.presentation.components.rememberAdHandler
import com.burkido.chat.presentation.components.rememberBottomSheetHandler
import com.burkido.chat.presentation.util.TextExtractor
import com.burkido.chat.presentation.util.rememberCameraLauncher
import com.burkido.chat.presentation.util.rememberGalleryLauncher
import com.burkido.chat.presentation.util.rememberImageHandler
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.medicineai.chat.presentation.R
import com.medicineai.core.analytics.TrackScreenViewEvent

@Composable
fun ChatScreen(
    hasPurchased: Boolean,
    onBackClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onNavigateToPaywall: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    TrackScreenViewEvent(screenName = "Chat")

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
            ImportantMedicalWarningDialog(onDismiss = { viewModel.onAction(ChatAction.OnConsumeMedicalWarning) })
        }
    )

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToUpgrade },
        onEvent = onNavigateToPaywall,
        onClear = { viewModel.onAction(ChatAction.OnConsumeNavigateToUpgrade) }
    )

    LaunchedEffect(hasPurchased) {
        if (hasPurchased) {
            viewModel.onAction(ChatAction.OnSubscriptionPurchased)
        }
    }

    ChatScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is ChatAction.OnNewChatClick -> {
                    viewModel.onAction(action)
                    onNewChatClick()
                }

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
    val listState = rememberLazyListState()
    val bottomSheetHandler = rememberBottomSheetHandler()
    val adHandler = rememberAdHandler(
        adUnitId = state.adUnitId,
        isPremium = state.isPremium,
        onRewardEarned = { rewardAmount -> onAction(ChatAction.OnRewardEarned(rewardAmount)) }
    )

    LaunchedEffect(state.isCreditSufficient) {
        if (!state.isCreditSufficient) {
            bottomSheetHandler.showCreditBottomSheet()
        }
    }

    LaunchedEffect(state.isPremium, adHandler.rewardedAd, adHandler.isAdLoading) {
        adHandler.loadRewardedAd()
    }

    LaunchedEffect(adHandler.showAdTrigger) {
        if (adHandler.showAdTrigger) {
            bottomSheetHandler.hideCreditBottomSheet()
            adHandler.handleAdShow()
        }
    }

    Scaffold(
        topBar = {
            ChatTopAppBar(
                state = state,
                onAction = {
                    when (it) {
                        ChatAction.OnRenameClick -> bottomSheetHandler.showChatRenameBottomSheet()
                        else -> onAction(it)
                    }
                },
            )
        },
        contentWindowInsets = ScaffoldDefaults
            .contentWindowInsets
            .exclude(WindowInsets.navigationBars)
            .exclude(WindowInsets.ime),
    ) { innerPadding ->
        ChatContent(
            modifier = Modifier.padding(innerPadding),
            state = state,
            listState = listState,
            onAction = onAction,
            bottomSheetHandler = bottomSheetHandler,
            adHandler = adHandler
        )
    }

    BackHandler { onAction(ChatAction.OnBackClick) }
}

@Composable
private fun ChatTopAppBar(
    state: ChatState,
    onAction: (ChatAction) -> Unit,
) {
    ChatTopBar(
        topicTitle = state.chatTitle,
        selectedCount = state.selectedMessageIds.size,
        topBarState = state.topBarState,
        onBackClick = { onAction(ChatAction.OnBackClick) },
        onRenameClick = { onAction(ChatAction.OnRenameClick) },
        onDeleteChatClick = { onAction(ChatAction.OnDeleteChatClick) },
        onNewChatClick = { onAction(ChatAction.OnNewChatClick) },
        onSearchClick = { onAction(ChatAction.OnSearchClick) },
        onSearchQueryChanged = { query -> onAction(ChatAction.OnSearchQueryChanged(query)) },
        onNextSearchResult = { onAction(ChatAction.OnNextSearchResult) },
        onPreviousSearchResult = { onAction(ChatAction.OnPreviousSearchResult) },
        onSearchClosed = { onAction(ChatAction.OnSearchClosed) },
        searchQuery = state.searchQuery,
        searchResultCount = state.searchResultCount,
        currentSearchResultIndex = state.currentSearchResultIndex,
        isSearchActive = state.isSearchActive,
        onDeleteSelectedMessages = {
            onAction(ChatAction.OnDeleteSelectedMessages(state.selectedMessageIds))
        },
        onClearSelection = { onAction(ChatAction.OnClearSelections) }
    )
}

@Composable
private fun ChatContent(
    modifier: Modifier,
    state: ChatState,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onAction: (ChatAction) -> Unit,
    bottomSheetHandler: BottomSheetHandler,
    adHandler: AdHandler
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val imageHandler = rememberImageHandler()
    
    val cameraLauncher = rememberCameraLauncher(
        imageHandler = imageHandler,
        onImageCaptured = { uri ->
            coroutineScope.launch {
                TextExtractor.extractTextFromImage(context, uri)?.let { extractedText ->
                    onAction(ChatAction.OnImageSelected(extractedText))
                    imageHandler.cleanup()
                }
            }
        },
        onError = {
            imageHandler.cleanup()
        }
    )
    
    val galleryLauncher = rememberGalleryLauncher(
        onImageSelected = { uri ->
            coroutineScope.launch {
                TextExtractor.extractTextFromImage(context, uri)?.let { extractedText ->
                    onAction(ChatAction.OnImageSelected(extractedText))
                }
            }
        }
    )
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (state.messages.isNotEmpty()) {
                MessagesList(
                    state = state,
                    listState = listState,
                    onAction = onAction,
                    onWatchAdsClick = { adHandler.showAd() }
                )
            } else {
                // TODO: Display sample messages
            }
        }

        if (state.isLoading) {
            LoadingIndicator()
        }

        UserInput(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            userInputState = state.messageState,
            onClickSendMessage = {
                onAction(ChatAction.OnSendMessage(state.messageState.text.toString()))
            },
            onDocumentScannerClick = {
                bottomSheetHandler.showImageSelectionBottomSheet()
            }
        )

        BottomSheets(
            state = state,
            bottomSheetHandler = bottomSheetHandler,
            onAction = onAction,
            onWatchAdsClick = { adHandler.showAd() },
            onCameraClick = {
                val uri = imageHandler.createTempImageUri()
                cameraLauncher.launch(uri)
            },
            onGalleryClick = {
                galleryLauncher.launch("image/*")
            }
        )
    }
}

@Composable
private fun MessagesList(
    state: ChatState,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onAction: (ChatAction) -> Unit,
    onWatchAdsClick: (Long) -> Unit
) {
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    ChatMessages(
        modifier = Modifier.fillMaxSize(),
        isCreditSufficient = state.isCreditSufficient,
        remainingCredit = state.remainingCredit,
        messages = state.messages,
        selectedMessageIds = state.selectedMessageIds,
        listState = listState,
        searchQuery = state.searchQuery,
        searchResultIds = state.searchResultIds,
        currentSearchResultIndex = state.currentSearchResultIndex,
        onToggleSelection = { messageId ->
            onAction(ChatAction.OnToggleMessageSelection(messageId))
        },
        onAssistantMessageAnimationIsOver = { messageId ->
            onAction(ChatAction.OnAssistantMessageAnimationIsOver(messageId))
        },
        onRefreshClick = { messageId, content ->
            onAction(ChatAction.OnRefreshMessage(messageId, content))
        },
        onWatchAdsClick = onWatchAdsClick,
        onUseCreditToDisplayMessageClick = { messageId ->
            onAction(ChatAction.OnUseCreditToDisplayTheMessage(messageId))
        },
        onJumpToBottomClick = {
            onAction(ChatAction.OnJumpToBottomClick)
        }
    )
}

@Composable
private fun LoadingIndicator() {
    AnimatedBlurryText(
        text = stringResource(R.string.thinking),
        modifier = Modifier.padding(
            horizontal = MaterialTheme.spacing.medium,
            vertical = MaterialTheme.spacing.small
        )
    )
}

@Composable
private fun BottomSheets(
    state: ChatState,
    bottomSheetHandler: BottomSheetHandler,
    onAction: (ChatAction) -> Unit,
    onWatchAdsClick: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    CreditOverBottomSheet(
        isExpanded = bottomSheetHandler.isCreditBottomSheetExpanded,
        onDismiss = { bottomSheetHandler.hideCreditBottomSheet() },
        onWatchAdsClick = onWatchAdsClick,
        onUpgradeClick = {
            onAction(ChatAction.OnClickUpgrade)
            bottomSheetHandler.hideCreditBottomSheet()
        }
    )

    ChatRenameBottomSheet(
        isExpanded = bottomSheetHandler.isChatRenameBottomSheetExpanded,
        onDismiss = { bottomSheetHandler.hideChatRenameBottomSheet() },
        onRenameClick = {
            onAction(ChatAction.OnChatRenamed(it))
            bottomSheetHandler.hideChatRenameBottomSheet()
        },
        renameInputState = state.updatableChatTitleState
    )

    ImageSelectionBottomSheet(
        isExpanded = bottomSheetHandler.isImageSelectionBottomSheetExpanded,
        onDismiss = { bottomSheetHandler.hideImageSelectionBottomSheet() },
        onCameraClick = onCameraClick,
        onGalleryClick = onGalleryClick
    )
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
                chatTitle = "Chat with AI",
            ),
            onAction = {}
        )
    }
}
