package com.burkido.inbox.presentation

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.burkido.inbox.presentation.components.AllContent
import com.burkido.inbox.presentation.components.CallNativeAd
import com.burkido.inbox.presentation.components.FavoritesContent
import com.burkido.inbox.presentation.components.ScrollableChatTabRow
import com.burkido.inbox.presentation.components.TopBar
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import timber.log.Timber

@Composable
fun InboxRoute(
    onNewChatClick: () -> Unit,
    onChatClick: (Long, String, String) -> Unit,
    viewModel: InboxViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state.navigateToNewChat,
        condition = { it },
        onEvent = onNewChatClick,
        onClear = { viewModel.onAction(InboxAction.OnConsumeNavigateToNewChat) }
    )

    HandleOneTimeEvent(
        state = state.navigateToChat,
        condition = { it },
        onEvent = {
            onChatClick(
                state.clickedInboxId,
                state.clickedInboxTitle,
                state.clickedInboxTitle
            )
        },
        onClear = { viewModel.onAction(InboxAction.OnConsumeNavigateToChat) }
    )

    InboxScreen(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
private fun InboxScreen(
    state: InboxState,
    onAction: (InboxAction) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopBar(onNewChatClick = { onAction(InboxAction.OnNewChatClick) })
        ScrollableChatTabRow(
            allContent = {
                AllContent(
                    items = state.items,
                    onFavoriteClick = { id -> onAction(InboxAction.OnFavoriteClick(id)) },
                    onChatClick = { id, title -> onAction(InboxAction.OnChatClick(id, title)) }
                )
            },
            favoritesContent = {
                FavoritesContent(
                    items = state.items,
                    onFavoriteClick = { id -> onAction(InboxAction.OnFavoriteClick(id)) },
                    onChatClick = { id, title -> onAction(InboxAction.OnChatClick(id, title)) }
                )
            }
        )
    }
}

@PreviewLightDark
@Composable
fun InboxPreview() {
    MedicineAITheme {
        InboxScreen(
            state = InboxState(),
            onAction = {}
        )
    }
}