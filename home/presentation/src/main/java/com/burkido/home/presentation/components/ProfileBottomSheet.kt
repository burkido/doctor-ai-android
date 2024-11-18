package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R

@Composable
fun ProfileBottomSheet(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    isProAccount: Boolean,
    creditCount: Int
) {
    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) { closeBottomSheet ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
            ) {
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                // Account Type
                if (isProAccount) {
                    Text(
                        text = "PRO",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer.copy(0.2f),
                                MaterialTheme.shapes.extraLarge
                            )
                            .padding(
                                vertical = MaterialTheme.spacing.medium,
                                horizontal = MaterialTheme.spacing.large
                            )
                    ) {
                        Text(
                            text = "FREE",
                            color = MaterialTheme.colorScheme.primary.copy(0.6f),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Text(
                            text = "$creditCount ${stringResource(id = R.string.credits)}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
                // TODO: Update icon with custom profile icon
                Icon(
                    imageVector = BoltIcon,
                    contentDescription = "Profile Icon",
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(MaterialTheme.spacing.medium)
                        .size(48.dp)
                )
                Text(
                    text = "App Language",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))
                Text(
                    text = "This update will just change the interface of the application. You can still talk any language you want to DoctorAI",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))
                SettingItem(
                    languageName = "English",
                    icon = BoltIcon,
                    onClick = {}
                )
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))

            }
        }
    }
}



@Preview
@Composable
private fun ProfileBottomSheetPreview() {
    MedicineAITheme {
        ProfileBottomSheet(
            isExpanded = true,
            onDismiss = {},
            isProAccount = false,
            creditCount = 10
        )
    }
}