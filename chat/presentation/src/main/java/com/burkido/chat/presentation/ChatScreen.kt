package com.burkido.chat.presentation

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.chat.presentation.components.AdHandler
import com.burkido.chat.presentation.components.BottomSheetHandler
import com.burkido.chat.presentation.components.ChatMessages
import com.burkido.chat.presentation.components.ChatRenameBottomSheet
import com.burkido.chat.presentation.components.ChatTopAppBar
import com.burkido.chat.presentation.components.CreditOverBottomSheet
import com.burkido.chat.presentation.components.ImageCropperDialog
import com.burkido.chat.presentation.components.ImageSelectionBottomSheet
import com.burkido.chat.presentation.components.ImportantMedicalWarningDialog
import com.burkido.chat.presentation.components.LoadingIndicator
import com.burkido.chat.presentation.components.UserInput
import com.burkido.chat.presentation.components.rememberAdHandler
import com.burkido.chat.presentation.components.rememberBottomSheetHandler
import com.burkido.chat.presentation.util.TextExtractor
import com.burkido.chat.presentation.util.rememberCameraLauncher
import com.burkido.chat.presentation.util.rememberGalleryLauncher
import com.burkido.chat.presentation.util.rememberImageHandler
import com.burkido.presentation.designsystem.components.ConfirmDialog
import com.burkido.presentation.designsystem.theme.MedicineAITheme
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

    // Handle text extraction from cropped images
    val context = LocalContext.current
    LaunchedEffect(state.imageUriToProcess) {
        state.imageUriToProcess?.let { uri ->
            try {
                val extractedText = TextExtractor.extractTextFromImage(context, uri)
                if (extractedText != null) {
                    viewModel.onAction(ChatAction.OnTextExtractedFromImage(extractedText))
                } else {
                    // Handle case where no text was found
                    viewModel.onAction(ChatAction.OnTextExtractedFromImage("No text was detected in the image."))
                }
            } catch (e: Exception) {
                // Handle extraction error
                viewModel.onAction(ChatAction.OnTextExtractedFromImage("Failed to extract text from the image."))
            } finally {
                // Clear the processed URI after text extraction
                viewModel.onAction(ChatAction.OnTextExtractionComplete)
            }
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
private fun ChatContent(
    modifier: Modifier,
    state: ChatState,
    listState: LazyListState,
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
            onAction(ChatAction.OnImageCaptured(uri))
        },
        onError = {
            imageHandler.cleanup()
        }
    )

    val galleryLauncher = rememberGalleryLauncher(
        onImageSelected = { uri ->
            onAction(ChatAction.OnImageSelectedFromGallery(uri))
        }
    )

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(imageHandler.createTempImageUri())
        } else {
            val activity = context as ComponentActivity
            val showCameraPermissionRationale = activity.shouldShowCameraPermissionRationale()
            onAction(
                ChatAction.SubmitCameraPermissionInfo(
                    isGranted = false,
                    showCameraPermissionRationale = showCameraPermissionRationale
                )
            )
        }
    }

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
                if (context.hasCameraPermission()) {
                    val uri = imageHandler.createTempImageUri()
                    cameraLauncher.launch(uri)
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onGalleryClick = {
                galleryLauncher.launch("image/*")
            }
        )

        if (state.showCameraPermissionRationale) {
            CameraPermissionRationaleDialog(
                onDismiss = { onAction(ChatAction.OnDismissCameraRationaleDialog) },
                onConfirm = {
                    onAction(ChatAction.OnDismissCameraRationaleDialog)
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            )
        }

        if (state.showImageCropper) {
            ImageCropperDialog(
                imageUri = state.imageUriForCropping, // Use the cropping URI, not processing URI
                onImageCropped = { croppedUri ->
                    onAction(ChatAction.OnImageCropped(croppedUri))
                },
                onCropCancelled = {
                    onAction(ChatAction.OnCropCancelled)
                }
            )
        }
    }
}

@Composable
private fun MessagesList(
    state: ChatState,
    listState: LazyListState,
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

@Composable
private fun ChatDialogs(
    state: ChatState,
    onAction: (ChatAction) -> Unit
) {
    if (state.showCameraPermissionRationale) {
        CameraPermissionRationaleDialog(
            onDismiss = { onAction(ChatAction.OnDismissCameraRationaleDialog) },
            onConfirm = { onAction(ChatAction.OnDismissCameraRationaleDialog) }
        )
    }
}

@Composable
private fun CameraPermissionRationaleDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    ConfirmDialog(
        title = stringResource(R.string.camera_permission_required_title),
        description = stringResource(R.string.camera_permission_required_description),
        confirmText = stringResource(R.string.camera_permission_required_confirm_text),
        cancelText = stringResource(R.string.camera_permission_required_cancel_text),
        onConfirm = onConfirm,
        onDismiss = onDismiss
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

// Permission utility extensions
fun Context.hasCameraPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

fun ComponentActivity.shouldShowCameraPermissionRationale(): Boolean {
    return ActivityCompat.shouldShowRequestPermissionRationale(
        this,
        Manifest.permission.CAMERA
    )
}
