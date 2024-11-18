package com.burkido.home.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R

@Composable
fun RemainingCreditsBottomSheet(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // TODO: replace with logo
                Image(
                    painter = painterResource(id = com.medicineai.core.presentation.designsystem.R.drawable.ic_outline_bolt_24),
                    contentDescription = stringResource(R.string.app_logo_cd),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    text = stringResource(R.string.remaining_credits_info),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    text = stringResource(R.string.upgrade_to_pro),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                MedicineAIActionButton(
                    text = stringResource(R.string.upgrade),
                    isLoading = false,
                    onClick = onUpgradeClick
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
fun RemainingCreditsBottomSheetPreview() {
    MedicineAITheme {
        RemainingCreditsBottomSheet(
            isExpanded = true,
            onDismiss = {},
            onUpgradeClick = {}
        )
    }
}