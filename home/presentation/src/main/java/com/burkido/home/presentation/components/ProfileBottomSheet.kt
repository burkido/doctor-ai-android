package com.burkido.home.presentation.components

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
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
    val context = LocalContext.current
    var isLanguageOptionExpanded by remember { mutableStateOf(false) }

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
                        text = stringResource(R.string.pro),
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
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Text(
                        text = stringResource(R.string.app_language),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    Text(
                        text = stringResource(R.string.language_info_msg),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    // TODO: Get language name from app settings and update icon
                    SettingItem(
                        languageName = "English",
                        icon = BoltIcon,
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_LOCALE_SETTINGS)
                            val uri = Uri.fromParts("package", context.packageName, null)
                            intent.data = uri
                            startActivity(context, intent, null)
                        }
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                }
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.smedium))
                SettingsList(
                    settings = listOf(
                        stringResource(R.string.redeem_code) to BoltIcon,
                        stringResource(R.string.user_id) to BoltIcon,
                    ),
                    onClick = {}
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
                SettingsList(
                    settings = listOf(
                        stringResource(R.string.notifications) to BoltIcon,
                        stringResource(R.string.help) to BoltIcon,
                        stringResource(R.string.rate_us) to BoltIcon,
                        stringResource(R.string.privacy_policy) to BoltIcon,
                        stringResource(R.string.terms_of_service) to BoltIcon
                    ),
                    onClick = {}
                )
            }
        }
    }

    if (isLanguageOptionExpanded) {
        LanguageOptionBottomSheet(
            onDismiss = { isLanguageOptionExpanded = false }
        )
    }
}

@Composable
fun LanguageOptionBottomSheet(onDismiss: () -> Unit) {
    MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "stringResource(R.string.select_language)",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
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