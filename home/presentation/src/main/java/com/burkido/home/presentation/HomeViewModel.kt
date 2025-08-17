package com.burkido.home.presentation

import android.util.Log
import android.util.Patterns
import androidx.compose.foundation.text.input.clearText
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.burkido.core.domain.UserPreferences
import com.burkido.core.domain.orFallback
import com.burkido.core.domain.result.Result
import com.burkido.core.domain.result.getContentOrFallback
import com.burkido.core.domain.result.getServerErrorAsStringOrEmpty
import com.burkido.home.domain.HomeRepository
import com.burkido.home.presentation.extension.logConvertToNormalUserClick
import com.burkido.home.presentation.extension.logDeleteAccountClick
import com.burkido.home.presentation.extension.logDeleteAccountConfirm
import com.burkido.home.presentation.extension.logFreeCreditView
import com.burkido.home.presentation.extension.logHelpClick
import com.burkido.home.presentation.extension.logInviteFriendClick
import com.burkido.home.presentation.extension.logInviteFriendSend
import com.burkido.home.presentation.extension.logPrivacyPolicyClick
import com.burkido.home.presentation.extension.logRateUsClick
import com.burkido.home.presentation.extension.logRedeemCodeClick
import com.burkido.home.presentation.extension.logSignOut
import com.burkido.home.presentation.extension.logTermsOfServiceClick
import com.burkido.home.presentation.extension.logTopicClick
import com.burkido.home.presentation.extension.logUpgradeClick
import com.burkido.home.presentation.mapper.toUi
import com.burkido.presentation.ui.UiText
import com.burkido.presentation.ui.toIconId
import com.medicineai.ad.domain.AdRepository
import com.medicineai.core.analytics.Logger
import com.medicineai.home.presentation.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val userPreferences: UserPreferences,
    private val adRepository: AdRepository,
    private val logger: Logger
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeState())
    val uiState = _uiState
        .onStart { fetchInitialData() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = HomeState()
        )

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnSubscriptionActionTaken -> fetchInitialData()
            HomeAction.OnUpgradeClick -> onUpgradeClick()
            is HomeAction.OnInviteFriendClick -> onInviteFriendClick(action.invitedFriendEmail)
            HomeAction.OnFreeCreditClick -> onFreeCreditClick()
            is HomeAction.OnRewardEarned -> onRewardEarned(action.earnedRewardValue)
            is HomeAction.OnEnterRedeemCodeClick -> onEnterRedeemCodeClick(action.redeemCode)
            HomeAction.OnHelpClick -> onHelpClick()
            HomeAction.OnRateUsClick -> onRateUsClick()
            HomeAction.OnPrivacyPolicyClick -> onPrivacyPolicyClick()
            HomeAction.OnTermsOfServiceClick -> onTermsOfServiceClick()
            is HomeAction.OnDeleteAccountClick -> onDeleteAccountClick()
            HomeAction.OnSignOutClick -> onSignOutClick()
            HomeAction.OnConvertToNormalUserClick -> onConvertToNormalUserClick()
            is HomeAction.OnStartChatClick -> onStartChatClick(action.topicTitle, action.namespace, action.iconId)
            HomeAction.OnConsumeSubscription -> onConsumeSubscription()
            HomeAction.OnConsumeChat -> onConsumeChat()
            HomeAction.OnConsumeHelp -> onConsumeHelp()
            HomeAction.OnConsumeRateUs -> onConsumeRateUs()
            HomeAction.OnConsumePrivacyPolicy -> onConsumePrivacyPolicy()
            HomeAction.OnConsumeTermsOfService -> onConsumeTermsOfService()
            HomeAction.OnConsumeLogin -> onConsumeLogin()
            HomeAction.OnConsumeConvertToNormalUser -> onConsumeConvertToNormalUser()
            HomeAction.OnConsumeAllUserRelatedEvents -> onConsumeAllUserRelatedEvents()
        }
    }

    private fun onUpgradeClick() {
        logger.logUpgradeClick()
        if (!_uiState.value.isPremium) {
            _uiState.update { it.copy(navigateToSubscription = true) }
        }
    }

    private fun onInviteFriendClick(invitedFriendEmail: String) {
        logger.logInviteFriendClick()
        
        if (!isValidEmail(invitedFriendEmail)) {
            _uiState.update { 
                it.copy(
                    showErrorDialog = true,
                    userMessage = UiText.StringResource(R.string.invalid_email_format)
                )
            }
            return
        }
        
        _uiState.update { it.copy(isInvitationEmailSending = true) }
        viewModelScope.launch {
            when (val result = homeRepository.postInviteFriend(invitedFriendEmail)) {
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            showErrorDialog = true,
                            userMessage = UiText.DynamicString(result.getServerErrorAsStringOrEmpty()),
                            isInvitationEmailSending = false
                        )
                    }
                }

                is Result.Success -> {
                    logger.logInviteFriendSend(invitedFriendEmail)
                    _uiState.update {
                        _uiState.value.invitedFriendEmailState.clearText()
                        it.copy(
                            isInvitationEmailSending = false,
                            isInvitationEmailSent = true,
                            showSuccessDialog = true,
                            userMessage = UiText.StringResource(R.string.invite_friend_success_message)
                        )
                    }
                }
            }
        }
    }

    private fun onFreeCreditClick() {
        logger.logFreeCreditView()
        // TODO("Not yet implemented")
    }

    private fun onRewardEarned(amount: Int) {
        viewModelScope.launch {
            when (val result = homeRepository.postAddCredit(amount)) {
                is Result.Success -> {
                    val newCreditCount = (_uiState.value.remainingCreditCount + result.data).toShort()
                    _uiState.update { 
                        it.copy(
                            remainingCreditCount = newCreditCount,
                            showSuccessDialog = true,
                            userMessage = UiText.StringResource(R.string.credit_earned_successfully, arrayOf(amount))
                        )
                    }
                }
                is Result.Failure -> {
                    _uiState.update { 
                        it.copy(
                            showErrorDialog = true,
                            userMessage = UiText.DynamicString(result.getServerErrorAsStringOrEmpty().orFallback("Failed to earn credit"))
                        )
                    }
                }
            }
        }
    }

    private fun onEnterRedeemCodeClick(redeemCode: String) {
        logger.logRedeemCodeClick()
        _uiState.update { it.copy(isRedeemingCode = true) }
        viewModelScope.launch {
            when (val result = homeRepository.postRedeemCode(redeemCode)) {
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            showErrorDialog = true,
                            userMessage = UiText.StringResource(R.string.invalid_redeem_code),
                            isRedeemingCode = false
                        )
                    }
                }

                is Result.Success -> {
                    _uiState.update {
                        it.copy(
                            isRedeemingCode = false,
                            isRedeemCodeSuccessful = true,
                            showSuccessDialog = true,
                            userMessage = UiText.StringResource(R.string.redeem_code_success_message)
                        )
                    }
                }
            }
        }
    }

    private fun onHelpClick() {
        logger.logHelpClick()
        _uiState.update { it.copy(navigateToHelp = true) }
    }

    private fun onRateUsClick() {
        logger.logRateUsClick()
        _uiState.update { it.copy(navigateToRateUs = true) }
    }

    private fun onPrivacyPolicyClick() {
        logger.logPrivacyPolicyClick()
        _uiState.update { it.copy(navigateToPrivacyPolicy = true) }
    }

    private fun onTermsOfServiceClick() {
        logger.logTermsOfServiceClick()
        _uiState.update { it.copy(navigateToTermsOfService = true) }
    }

    private fun onDeleteAccountClick() {
        logger.logDeleteAccountClick()
        _uiState.update { it.copy(isDeletingAccount = true) }
        viewModelScope.launch {
            when (val result = homeRepository.deleteAccount()) {
                is Result.Failure -> {
                    _uiState.update {
                        it.copy(
                            showErrorDialog = true,
                            userMessage = UiText.DynamicString(result.getServerErrorAsStringOrEmpty()),
                            isDeletingAccount = false
                        )
                    }
                }

                is Result.Success -> {
                    logger.logDeleteAccountConfirm()
                    userPreferences.setStartDestination("LOGIN")
                    _uiState.update { it.copy(isDeletingAccount = false, navigateToLogin = true) }
                }
            }
        }
    }

    private fun onSignOutClick() {
        logger.logSignOut()
        if (_uiState.value.isAnonymous) {
            viewModelScope.launch {
                homeRepository.deleteAccount()
                logger.logDeleteAccountConfirm()
            }
        }
        
        _uiState.update { it.copy(navigateToLogin = true) }
        viewModelScope.launch {
            userPreferences.setStartDestination("LOGIN")
        }
    }

    private fun onConvertToNormalUserClick() {
        logger.logConvertToNormalUserClick()
        _uiState.update { it.copy(navigateToRegister = true) }
    }

    private fun onStartChatClick(topicTitle: String, namespace: String, iconId: Int) {
        val topic = _uiState.value.topicItems.find { it.topic == namespace }
        topic?.let {
            logger.logTopicClick(topicTitle, namespace)
        }

        _uiState.update {
            it.copy(
                clickedItem = ClickedItem(
                    title = topicTitle.orFallback("DoctorAI"),
                    topic = namespace,
                    iconId = iconId.toIconId()
                ),
                navigateToChat = true
            )
        }
    }

    private fun onConsumeSubscription() {
        _uiState.update { it.copy(navigateToSubscription = false) }
    }

    private fun onConsumeChat() {
        _uiState.update {
            it.copy(
                navigateToChat = false,
                clickedItem = null
            )
        }
    }

    private fun onConsumeHelp() {
        _uiState.update { it.copy(navigateToHelp = false) }
    }

    private fun onConsumeRateUs() {
        _uiState.update { it.copy(navigateToRateUs = false) }
    }

    private fun onConsumePrivacyPolicy() {
        _uiState.update { it.copy(navigateToPrivacyPolicy = false) }
    }

    private fun onConsumeTermsOfService() {
        _uiState.update { it.copy(navigateToTermsOfService = false) }
    }

    private fun onConsumeLogin() {
        _uiState.update { it.copy(navigateToLogin = false) }
    }

    private fun onConsumeConvertToNormalUser() {
        _uiState.update { it.copy(navigateToRegister = false) }
    }

    private fun onConsumeAllUserRelatedEvents() {
        _uiState.update { 
            it.copy(
                showSuccessDialog = false,
                showErrorDialog = false,
                userMessage = UiText.Empty,
                isInvitationEmailSent = false,
                isRedeemCodeSuccessful = false
            )
        }
    }

    private fun fetchInitialData() {
        viewModelScope.launch {
            val userInfoResultDeferred = async { homeRepository.fetchUserInfo() }
            val topicsResultDeferred = async { homeRepository.fetchAvailableTopics() }
            val adUnitIdDeferred = async { loadAdUnitId() }

            val userInfoResult = userInfoResultDeferred.await()
            val topicsResult = topicsResultDeferred.await()
            adUnitIdDeferred.await()

            val topicItems = topicsResult.getContentOrFallback(emptyList()).map { it.toUi() }
            _uiState.update { it.copy(topicItems = topicItems) }

            if (userInfoResult is Result.Success) {
                _uiState.update { currentState ->
                    currentState.copy(
                        id = userInfoResult.data.id,
                        isLoading = false,
                        isPremium = userInfoResult.data.isPremium,
                        isAnonymous = userInfoResult.data.isAnonymous,
                        remainingCreditCount = userInfoResult.data.remainingCredits,
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private suspend fun loadAdUnitId() {
        val adUnitId = adRepository.fetchAdUnitId("reward-home-display")
        Log.d("HomeViewModel", "[AD HANDLER HOME] Ad Unit ID: $adUnitId")
        _uiState.update { state ->
            state.copy(adUnitId = adUnitId)
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return email.isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}