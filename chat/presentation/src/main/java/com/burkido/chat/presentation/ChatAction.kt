package com.burkido.chat.presentation

import android.net.Uri

sealed interface ChatAction {
    data object OnBackClick : ChatAction
    data class OnChatRenamed(val updatedChatTitle: String) : ChatAction
    data object OnDeleteChatClick : ChatAction
    data object OnNewChatClick : ChatAction
    data object OnRenameClick : ChatAction
    data object OnSearchClick : ChatAction
    data object OnSearchClosed : ChatAction
    data object OnNextSearchResult : ChatAction
    data object OnPreviousSearchResult : ChatAction
    data class OnSearchQueryChanged(val query: String) : ChatAction
    data class OnSendMessage(val message: String) : ChatAction
    data class OnRefreshMessage(val id: Long, val message: String) : ChatAction
    data class OnAssistantMessageAnimationIsOver(val messageId: Long) : ChatAction
    data class OnToggleMessageSelection(val messageId: Long) : ChatAction
    data class OnDeleteSelectedMessages(val selectedMessageIds: Set<Long>) : ChatAction
    data object OnClearSelections : ChatAction
    data object OnClickUpgrade : ChatAction
    data class OnRewardEarned(val amount: Int) : ChatAction
    data class OnUseCreditToDisplayTheMessage(val messageId: Long) : ChatAction
    data object OnConsumeBackClick : ChatAction
    data object OnConsumeMedicalWarning : ChatAction
    data object OnJumpToBottomClick : ChatAction
    data object OnConsumeNavigateToUpgrade : ChatAction
    data object OnSubscriptionPurchased : ChatAction
    data object OnDocumentScannerClick : ChatAction
    data class OnImageCaptured(val imageUri: Uri) : ChatAction
    data class OnImageSelectedFromGallery(val imageUri: Uri) : ChatAction
    data class OnImageCropped(val croppedImageUri: Uri) : ChatAction
    data object OnCropCancelled : ChatAction
    data class OnTextExtractedFromImage(val extractedText: String) : ChatAction
    data object OnTextExtractionComplete : ChatAction // New action to clear processed image
    data class SubmitCameraPermissionInfo(val isGranted: Boolean, val showCameraPermissionRationale: Boolean) : ChatAction
    data object OnDismissCameraRationaleDialog : ChatAction
}