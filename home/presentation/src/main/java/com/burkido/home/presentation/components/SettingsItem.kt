package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun SettingItem(
    languageName: String,
    icon: ImageVector? = null,
    isList: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isList) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.tertiaryContainer,
                shape = if (isList) RoundedCornerShape(0.dp) else MaterialTheme.shapes.large
            )
            .clickable(onClick = onClick)
            .padding(MaterialTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.let {
            Icon(
                imageVector = it,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(end = MaterialTheme.spacing.small)
            )
        }
        Text(
            text = languageName,
            color = MaterialTheme.colorScheme.onTertiaryContainer,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        if (!isList) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.padding(start = MaterialTheme.spacing.small)
            )
        }
    }
}

@Composable
fun SettingsList(
    settings: List<Pair<String, ImageVector?>>,
    onClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.large
            )
            .clip(MaterialTheme.shapes.large)
    ) {
        settings.forEachIndexed { index, (languageName, icon) ->
            SettingItem(
                languageName = languageName,
                icon = icon,
                onClick = { onClick(languageName) },
                isList = true
            )
            if (index < settings.size - 1) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.medium),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SettingItemPreview() {
    MedicineAITheme {
        SettingItem(
            languageName = "English",
            icon = BoltIcon,
            onClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsListPreview() {
    MedicineAITheme {
        SettingsList(
            settings = listOf(
                "English" to BoltIcon,
                "Spanish" to BoltIcon,
                "French" to BoltIcon
            ),
            onClick = {}
        )
    }
}