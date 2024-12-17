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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.components.background.solarFlareShaderBackground
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R

@Composable
fun UserRelatedTopBar(
    onRemainingCreditClick: () -> Unit,
    onInviteFriendClick: () -> Unit,
    onProfileClick: () -> Unit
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
                RemainingCredit("100", onClick = onRemainingCreditClick)
                Spacer(modifier = Modifier.weight(1f))
                InviteFriend(onClick = onInviteFriendClick)
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))
                Profile(onClick = onProfileClick)
            }
        }
    }
}

@Composable
private fun RemainingCredit(
    remainingCredit: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small
            )
            .padding(MaterialTheme.spacing.extraSmall)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = BoltIcon,
            contentDescription = "Remaining Credit",
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = remainingCredit,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun InviteFriend(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small
            )
            .padding(MaterialTheme.spacing.extraSmall)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = BoltIcon,
            contentDescription = "Invite Friend",
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = stringResource(R.string.invite),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun Profile(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = MaterialTheme.shapes.small
            )
            .padding(MaterialTheme.spacing.extraSmall)
            .clickable(onClick = onClick)
    ) {
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Profile",
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@PreviewLightDark
@Composable
private fun UserRelatedTopBarPreview() {
    MedicineAITheme {
        UserRelatedTopBar(
            onRemainingCreditClick = {},
            onInviteFriendClick = {},
            onProfileClick = {}
        )
    }
}
