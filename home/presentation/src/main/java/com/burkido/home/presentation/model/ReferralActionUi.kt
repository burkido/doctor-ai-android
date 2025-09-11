package com.burkido.home.presentation.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.burkido.home.presentation.components.icons.DiamondShineIconFilled
import com.burkido.home.presentation.components.icons.InviteIcon
import com.medicineai.home.presentation.R

data class ReferralActionUi(
    val icon: ImageVector,
    val textRes: Int,
    val contentDescription: String,
)

// Premium and Anonymous -> Do not show anything
// Premium and Not Anonymous -> Invite Friend
// Not Premium and Anonymous -> Join, get free credits
// Not Premium and Not Anonymous -> Invite Friend

@Composable
fun rememberReferralActionUiModel(
    isPremium: Boolean,
    isAnonymous: Boolean
): ReferralActionUi? {
    return when {
        isPremium && isAnonymous -> null // Don't show anything
        isPremium -> ReferralActionUi(
            icon = InviteIcon,
            textRes = R.string.invite,
            contentDescription = stringResource(R.string.cd_invite_friend)
        )
        isAnonymous -> ReferralActionUi(
            icon = DiamondShineIconFilled,
            textRes = R.string.join_get_free_credits,
            contentDescription = stringResource(R.string.cd_join_get_free_credits)
        )
        else -> ReferralActionUi(
            icon = InviteIcon,
            textRes = R.string.invite,
            contentDescription = stringResource(R.string.cd_invite_friend)
        )
    }
}
