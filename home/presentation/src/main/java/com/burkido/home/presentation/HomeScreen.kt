package com.burkido.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.home.presentation.components.ExploreTopicItem
import com.burkido.home.presentation.components.InviteFriendBottomSheet
import com.burkido.home.presentation.components.MessageWriter
import com.burkido.home.presentation.components.ProfileBottomSheet
import com.burkido.home.presentation.components.RemainingCreditsBottomSheet
import com.burkido.home.presentation.components.UserRelatedTopBar
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.designsystem.components.MedicineAIDialog
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import com.burkido.presentation.ui.LoadingContainer
import com.burkido.presentation.ui.UiText
import com.medicineai.core.analytics.TrackScreenViewEvent
import com.medicineai.home.presentation.R

@Composable
fun HomeRoute(
    subscriptionPurchased: Boolean = false,
    onStartChatClick: (String, String, Int) -> Unit,
    onSignOutClick: () -> Unit,
    onNavigateToLegal: (String, String) -> Unit,
    onHelpClick: () -> Unit,
    onConvertToNormalUser: () -> Unit,
    onShowPaywall: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    TrackScreenViewEvent(screenName = "Home")

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(subscriptionPurchased) {
        if (subscriptionPurchased) {
            viewModel.onAction(HomeAction.OnSubscriptionActionTaken)
        }
    }

    HandleOneTimeEvent(
        state = state.navigateToChat,
        condition = { it },
        onEvent = {
            state.clickedItem?.let {
                onStartChatClick(it.title, it.topic, it.iconId)
            }
        },
        onClear = { viewModel.onAction(HomeAction.OnConsumeChat) }
    )

    HandleOneTimeEvent(
        state = state.navigateToLogin,
        condition = { it },
        onEvent = onSignOutClick,
        onClear = { viewModel.onAction(HomeAction.OnConsumeLogin) }
    )

    HandleOneTimeEvent(
        state = state.navigateToPrivacyPolicy,
        condition = { it },
        onEvent = { onNavigateToLegal("Privacy Policy", "https://legal.assistlyai.space") },
        onClear = { viewModel.onAction(HomeAction.OnConsumePrivacyPolicy) }
    )

    HandleOneTimeEvent(
        state = state.navigateToTermsOfService,
        condition = { it },
        onEvent = { onNavigateToLegal("Terms of Service", "https://legal.assistlyai.space") },
        onClear = { viewModel.onAction(HomeAction.OnConsumeTermsOfService) }
    )

    HandleOneTimeEvent(
        state = state.navigateToHelp,
        condition = { it },
        onEvent = onHelpClick,
        onClear = { viewModel.onAction(HomeAction.OnConsumeHelp) }
    )

    HandleOneTimeEventContent(
        state = state.showErrorDialog,
        shouldRender = { it },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.error),
                onDismiss = { viewModel.onAction(HomeAction.OnConsumeAllUserRelatedEvents) },
                description = state.userMessage.asString(),
            )
        }
    )

    HandleOneTimeEventContent(
        state = state.showSuccessDialog,
        shouldRender = { it },
        content = {
            MedicineAIDialog(
                title = stringResource(id = R.string.congratulations),
                onDismiss = { viewModel.onAction(HomeAction.OnConsumeAllUserRelatedEvents) },
                description = state.userMessage.asString(),
            )
        }
    )

    HandleOneTimeEvent(
        state = state.navigateToRegister,
        condition = { it },
        onEvent = onConvertToNormalUser,
        onClear = { viewModel.onAction(HomeAction.OnConsumeConvertToNormalUser) }
    )

    HandleOneTimeEvent(
        state = state.navigateToSubscription,
        condition = { it },
        onEvent = {
            onShowPaywall()
        },
        onClear = {
            viewModel.onAction(HomeAction.OnConsumeSubscription)
        }
    )

    HomeScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun HomeScreen(
    state: HomeState,
    onAction: (HomeAction) -> Unit
) {
    val context = LocalContext.current

    var isRemainingCreditExpanded by remember { mutableStateOf(false) }
    var isInviteFriendExpanded by remember { mutableStateOf(false) }
    var isProfileExpanded by remember { mutableStateOf(false) }

    InAppReviewHandler(
        shouldLaunch = state.shouldLaunchInAppReview,
        onConsumeReview = { onAction(HomeAction.OnConsumeInAppReview) }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            columns = GridCells.Fixed(2),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                UserRelatedTopBar(
                    isLoading = state.isLoading,
                    isPremium = state.isPremium,
                    isAnonymous = state.isAnonymous,
                    remainingCredit = state.remainingCreditCount.toString(),
                    onRemainingCreditClick = { isRemainingCreditExpanded = true },
                    onInviteFriendClick = { isInviteFriendExpanded = true },
                    onProfileClick = { isProfileExpanded = true },
                    onRegisterClick = { onAction(HomeAction.OnConvertToNormalUserClick) }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(16.dp))
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                MessageWriter(
                    onVoiceInputClick = { /* Not yet implemented */ },
                    onStartChatClick = {
                        onAction(HomeAction.OnStartChatClick())
                    }
                )
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                LoadingContainer(
                    isLoading = state.isLoading,
                    backgroundModifier = Modifier,
                    loadingPrimaryColor = MaterialTheme.colorScheme.surface,
                    loadingContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.padding(MaterialTheme.spacing.medium)
                ) {
                    Text(
                        text = stringResource(R.string.explore),
                        color = MaterialTheme.colorScheme.onBackground,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            items(
                items = state.topicItems,
                key = { item -> item.title.asString(context) },
            ) { item ->
                ExploreTopicItem(
                    item = item,
                    isLoading = state.isLoading,
                    onClick = {
                        onAction(
                            HomeAction.OnStartChatClick(
                                item.title.asString(context),
                                item.topic,
                                item.icon
                            )
                        )
                    }
                )
            }
        }

        RemainingCreditsBottomSheet(
            isPremium = state.isPremium,
            isExpanded = isRemainingCreditExpanded,
            onDismiss = { isRemainingCreditExpanded = false },
            onUpgradeClick = { onAction(HomeAction.OnUpgradeClick) }
        )
        InviteFriendBottomSheet(
            emailState = state.invitedFriendEmailState,
            isInviteEmailSending = state.isInvitationEmailSending,
            isExpanded = isInviteFriendExpanded,
            onDismiss = { isInviteFriendExpanded = false },
            onInviteClick = { onAction(HomeAction.OnInviteFriendClick(state.invitedFriendEmailState.text.toString())) }
        )
        ProfileBottomSheet(
            id = state.id,
            isExpanded = isProfileExpanded,
            onDismiss = { isProfileExpanded = false },
            isPremium = state.isPremium,
            isAnonymous = state.isAnonymous,
            creditCount = state.remainingCreditCount,
            isRedeemCodeLoading = state.isRedeemingCode,
            onUpgradeClick = { onAction(HomeAction.OnUpgradeClick) },
            onEnterRedeemCodeClick = { onAction(HomeAction.OnEnterRedeemCodeClick(it)) },
            onHelpClick = { onAction(HomeAction.OnHelpClick) },
            onRateUsClick = { onAction(HomeAction.OnRateUsClick) },
            onPrivacyPolicyClick = { onAction(HomeAction.OnPrivacyPolicyClick) },
            onTermsOfServiceClick = { onAction(HomeAction.OnTermsOfServiceClick) },
            onDeleteAccountClick = { onAction(HomeAction.OnDeleteAccountClick) },
            onSignOutClick = { onAction(HomeAction.OnSignOutClick) },
            onConvertToNormalUserClick = { onAction(HomeAction.OnConvertToNormalUserClick) }
        )
    }
}

@Composable
private fun InAppReviewHandler(
    shouldLaunch: Boolean,
    onConsumeReview: () -> Unit
) {
    val context = LocalContext.current

    LaunchedEffect(shouldLaunch) {
        if (shouldLaunch) {
            val activity = context as? androidx.activity.ComponentActivity
            if (activity != null) {
                // Create review manager and launch review
                val reviewManager = com.google.android.play.core.review.ReviewManagerFactory.create(context)
                val request = reviewManager.requestReviewFlow()

                request.addOnCompleteListener { requestTask ->
                    if (requestTask.isSuccessful) {
                        val reviewInfo = requestTask.result
                        val flow = reviewManager.launchReviewFlow(activity, reviewInfo)
                        flow.addOnCompleteListener { _ ->
                            // Review flow completed
                        }
                    }
                }
            }
            onConsumeReview()
        }
    }
}

@PreviewLightDark
@Composable
fun HomePreview() {
    val topicItems = listOf(
        ExploreTopicItemUi(
            title = UiText.StringResource(R.string.anatomy_title),
            topic = "Anatomy",
            description = R.string.anatomy_description,
            icon = R.drawable.ic_outline_help_24
        ),
        ExploreTopicItemUi(
            title = UiText.StringResource(R.string.gynecology_title),
            topic = "Gynecology",
            description = R.string.gynecology_description,
            icon = R.drawable.ic_outline_help_24
        )
    )

    MedicineAITheme {
        HomeScreen(
            state = HomeState(
                topicItems = topicItems,
            ),
            onAction = {}
        )
    }
}