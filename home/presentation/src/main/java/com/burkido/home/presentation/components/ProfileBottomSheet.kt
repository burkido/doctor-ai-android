package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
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
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacing.medium)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(R.string.profile),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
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
                                MaterialTheme.colorScheme.tertiaryContainer,
                                MaterialTheme.shapes.extraLarge
                            )
                            .padding(
                                vertical = MaterialTheme.spacing.medium,
                                horizontal = MaterialTheme.spacing.large
                            )
                    ) {
                        // TODO: Update FREE text after connecting API
                        Text(
                            text = "FREE",
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(0.6f),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        Text(
                            text = "$creditCount ${stringResource(id = R.string.credits)}",
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
                // TODO: Update icon with custom profile icon
                Icon(
                    imageVector = BoltIcon,
                    contentDescription = stringResource(R.string.profile_icon_cd),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(MaterialTheme.spacing.medium)
                        .size(48.dp)
                )
                Text(
                    text = stringResource(R.string.app_language),
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    text = "This update will just change the interface of the application. You can still talk any language you want to DoctorAI",
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                // TODO: Get language name from app settings and update icon
                SettingItem(
                    languageName = "English",
                    icon = BoltIcon,
                    onClick = {}
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))
                SettingsList(
                    settings = listOf(
                        "Redeem Code" to BoltIcon,
                        "User Id" to BoltIcon,
                    ),
                    onClick = {}
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
                SettingsList(
                    settings = listOf(
                        "Notifications" to BoltIcon,
                        "Help" to BoltIcon,
                        "Rate Us" to BoltIcon,
                        "Privacy Policy" to BoltIcon,
                        "Terms of Service" to BoltIcon
                    ),
                    onClick = {}
                )
            }
        }
    }
}



@PreviewLightDark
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