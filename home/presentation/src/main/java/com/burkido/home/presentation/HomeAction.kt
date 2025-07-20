package com.burkido.home.presentation

// TODO: Think to handle consume actions with a key
sealed interface HomeAction {
    data object OnSubscriptionActionTaken : HomeAction
    data object OnUpgradeClick : HomeAction
    data class OnInviteFriendClick(val invitedFriendEmail: String) : HomeAction
    data object OnFreeCreditClick : HomeAction
    data class OnRewardEarned(val earnedRewardValue: Int) : HomeAction
    data class OnEnterRedeemCodeClick(val redeemCode: String) : HomeAction
    data object OnHelpClick : HomeAction
    data object OnRateUsClick : HomeAction
    data object OnPrivacyPolicyClick : HomeAction
    data object OnTermsOfServiceClick : HomeAction
    data object OnDeleteAccountClick : HomeAction
    data object OnSignOutClick : HomeAction
    data object OnConvertToNormalUserClick : HomeAction
    data class OnStartChatClick(val topicTitle: String = "", val namespace: String = "", val iconId: Int = 0) : HomeAction
    data object OnConsumeSubscription : HomeAction
    data object OnConsumeChat : HomeAction
    data object OnConsumeHelp : HomeAction
    data object OnConsumeRateUs : HomeAction
    data object OnConsumePrivacyPolicy : HomeAction
    data object OnConsumeTermsOfService : HomeAction
    data object OnConsumeLogin : HomeAction
    data object OnConsumeConvertToNormalUser : HomeAction
    data object OnConsumeAllUserRelatedEvents : HomeAction
}