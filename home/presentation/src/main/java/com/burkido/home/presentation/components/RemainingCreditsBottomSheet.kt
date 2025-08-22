package com.burkido.home.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.home.presentation.extension.logBottomSheetDisplayed
import com.burkido.home.presentation.extension.logRemainingCreditsView
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.components.MedicineAIOutlinedActionButton
import com.burkido.presentation.designsystem.theme.MedicineAILogo
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.core.analytics.LocalAnalyticsHelper
import com.medicineai.home.presentation.R

@Composable
fun RemainingCreditsBottomSheet(
    isPremium: Boolean,
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit,
    onWatchAdClick: () -> Unit
) {
    val logger = LocalAnalyticsHelper.current

    if (isExpanded) {
        logger.logBottomSheetDisplayed("remaining_credits_sheet")
        logger.logRemainingCreditsView(if (isPremium) -1 else 0)

        MedicineAIBottomModalSheet(
            onDismissRequest = onDismiss,
            skipPartiallyExpanded = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    imageVector = MedicineAILogo,
                    contentDescription = stringResource(R.string.app_logo_cd),
                    modifier = Modifier.size(100.dp)
                )
                if (!isPremium) {
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    Text(
                        text = stringResource(R.string.remaining_credits_info),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    Text(
                        text = stringResource(R.string.upgrade_to_pro),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    MedicineAIActionButton(
                        text = stringResource(R.string.upgrade),
                        isLoading = false,
                        onClick = onUpgradeClick
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    MedicineAIOutlinedActionButton(
                        text = stringResource(R.string.watch_ad_to_earn_credit),
                        isLoading = false,
                        onClick = onWatchAdClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        text = "You have a premium membership",
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = MaterialTheme.spacing.medium)
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun RemainingCreditsBottomSheetPreview() {
    MedicineAITheme {
        RemainingCreditsBottomSheet(
            isPremium = false,
            isExpanded = true,
            onDismiss = {},
            onUpgradeClick = {},
            onWatchAdClick = {}
        )
    }
}