package com.burkido.home.presentation

import androidx.compose.foundation.text.input.TextFieldState
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.ui.UiText

/**
 * Data class representing the state of the Home screen.
 *
 * @property id The unique identifier for the user.
 * @property isPremium Indicates if the user has a Pro subscription.
 * @property shouldShowHomeScreenFirst Controls whether the HomeScreen should be displayed or hidden.
 * @property isLoading Indicates if the Home screen is currently loading.
 * @property isAnonymous Indicates if the user is logged in anonymously.
 * @property remainingCreditCount The number of remaining credits the user has.
 * @property adUnitId The ad unit ID for rewarded ads.
 * @property invitedFriendEmailState The state of the text field for inviting a friend via email.
 * @property redeemCodeState The state of the text field for redeeming a code.
 * @property topicItems A list of topics to be explored on the Home screen.
 * @property clickedItem Information about the currently selected topic including title, namespace and icon.
 * @property isInvitationEmailSending Indicates if an invite email is currently being sent.
 * @property isInvitationEmailSent Indicates if an invite email has been sent.
 * @property isRedeemingCode Indicates if a redeem code operation is in progress.
 * @property isRedeemCodeSuccessful Indicates if the redeem code operation was successful.
 * @property isDeletingAccount Indicates if the account deletion process is in progress.
 * @property showSuccessDialog Flag to show the success dialog.
 * @property showErrorDialog Flag to show the error dialog.
 * @property userMessage A message to be displayed to the user.
 * @property navigateToSubscription Event flag to navigate to the subscription screen.
 * @property navigateToChat Event flag to navigate to the chat screen.
 * @property navigateToHelp Event flag to navigate to the help screen.
 * @property navigateToRateUs Event flag to navigate to the rate us screen.
 * @property navigateToPrivacyPolicy Event flag to navigate to the privacy policy screen.
 * @property navigateToTermsOfService Event flag to navigate to the terms of service screen.
 * @property navigateToLogin Event flag to navigate to the login screen.
 */
data class HomeState(
    val id: String = "",
    val isLoading: Boolean = false,
    val isPremium: Boolean = false,
    val isAnonymous: Boolean = false,
    val remainingCreditCount: Short = 0,
    val adUnitId: String = "",
    val invitedFriendEmailState: TextFieldState = TextFieldState(),
    val redeemCodeState: TextFieldState = TextFieldState(),
    val topicItems: List<ExploreTopicItemUi> = emptyList(),
    val clickedItem: ClickedItem? = null,
    val isInvitationEmailSending: Boolean = false,
    val isInvitationEmailSent: Boolean = false,
    val isRedeemingCode: Boolean = false,
    val isRedeemCodeSuccessful: Boolean = false,
    val isDeletingAccount: Boolean = false,
    val showSuccessDialog: Boolean = false,
    val showErrorDialog: Boolean = false,
    val userMessage: UiText = UiText.Empty,
    // Events
    val navigateToSubscription: Boolean = false,
    val navigateToChat: Boolean = false,
    val navigateToHelp: Boolean = false,
    val navigateToRateUs: Boolean = false,
    val navigateToPrivacyPolicy: Boolean = false,
    val navigateToTermsOfService: Boolean = false,
    val navigateToLogin: Boolean = false,
    val navigateToRegister: Boolean = false
)

data class ClickedItem(
    val title: String,
    val topic: String,
    val iconId: Int
)