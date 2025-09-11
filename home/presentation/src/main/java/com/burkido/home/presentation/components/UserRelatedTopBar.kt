package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.home.presentation.components.icons.BoltIcon
import com.burkido.home.presentation.components.icons.DiamondIcon
import com.burkido.home.presentation.components.icons.PersonIcon
import com.burkido.home.presentation.model.rememberReferralActionUiModel
import com.burkido.presentation.designsystem.components.background.solarFlareShaderBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.LoadingContainer
import com.medicineai.home.presentation.R

@Composable
fun UserRelatedTopBar(
    isLoading: Boolean,
    isPremium: Boolean,
    isAnonymous: Boolean,
    remainingCredit: String,
    onRemainingCreditClick: () -> Unit,
    onInviteFriendClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(125.dp)
            .solarFlareShaderBackground(
                baseColor = MaterialTheme.colorScheme.primary,
                backgroundColor = MaterialTheme.colorScheme.surface
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(MaterialTheme.spacing.medium)
        ) {
            Row {
                RemainingCredit(
                    isLoading = isLoading,
                    isPremium = isPremium,
                    remainingCredit = remainingCredit,
                    onClick = onRemainingCreditClick
                )
                Spacer(modifier = Modifier.weight(1f))
                ReferralActionButton(isPremium = isPremium, isAnonymous = isAnonymous, onInviteFriendClick = onInviteFriendClick, onRegisterClick = onRegisterClick)
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))
                Profile(onClick = onProfileClick)
            }
        }
    }
}

@Composable
private fun RemainingCredit(
    isLoading: Boolean,
    isPremium: Boolean,
    remainingCredit: String,
    onClick: () -> Unit
) {
    LoadingContainer(
        isLoading = isLoading,
        backgroundModifier = Modifier.background(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(MaterialTheme.spacing.extraSmall),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isPremium) {
                Text(
                    text = stringResource(R.string.premium),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                Icon(
                    imageVector = DiamondIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Icon(
                    imageVector = BoltIcon,
                    contentDescription = "Remaining Credit",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = remainingCredit,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun ReferralActionButton(
    isPremium: Boolean,
    isAnonymous: Boolean,
    onInviteFriendClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    val uiModel = rememberReferralActionUiModel(isPremium, isAnonymous) ?: return
    val onClick = if (isPremium || !isAnonymous) onInviteFriendClick else onRegisterClick

    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(MaterialTheme.spacing.extraSmall),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = uiModel.icon,
            contentDescription = uiModel.contentDescription,
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
        Text(
            text = stringResource(uiModel.textRes),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}


@Composable
private fun Profile(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(MaterialTheme.spacing.extraSmall)
    ) {
        Icon(
            imageVector = PersonIcon,
            contentDescription = stringResource(R.string.cd_profile),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@PreviewLightDark
@Composable
private fun UserRelatedTopBarPreview() {
    MedicineAITheme {
        UserRelatedTopBar(
            isLoading = false,
            isPremium = true,
            isAnonymous = false,
            remainingCredit = "10",
            onRemainingCreditClick = {},
            onInviteFriendClick = {},
            onProfileClick = {},
            onRegisterClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun UserRelatedTopBarLoadingPreview() {
    MedicineAITheme {
        UserRelatedTopBar(
            isLoading = true,
            isPremium = true,
            isAnonymous = false,
            remainingCredit = "10",
            onRemainingCreditClick = {},
            onInviteFriendClick = {},
            onProfileClick = {},
            onRegisterClick = {}
        )
    }
}