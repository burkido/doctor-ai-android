package com.burkido.home.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.components.MedicineAIActionButton
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.theme.MedicineAILogo
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R

@Composable
fun FreeMembershipBottomSheet(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit,
) {
    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
            ) {
                FreeMembershipContent(onUpgradeClick = onUpgradeClick)
            }
        }
    }
}

@Composable
private fun FreeMembershipContent(
    onUpgradeClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = MedicineAILogo,
            contentDescription = null,
            modifier = Modifier.size(100.dp)
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
        Text(
            text = stringResource(R.string.free_account_description),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacing.xxxlarge))
        MedicineAIActionButton(
            text = stringResource(id = R.string.upgrade),
            isLoading = false,
            enabled = true,
            onClick = onUpgradeClick
        )
    }
}

@Preview
@Composable
private fun FreeMembershipContentPreview() {
    MedicineAITheme {
        FreeMembershipContent(
            onUpgradeClick = {}
        )
    }
}