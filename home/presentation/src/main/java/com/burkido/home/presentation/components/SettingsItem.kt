package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.theme.BoltIcon
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun SettingItem(
    itemName: String,
    icon: ImageVector,
    isList: Boolean = false,
    optionalText: String? = null,
    onClick: () -> Unit,
    endIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowForward
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isList) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.tertiaryContainer,
                shape = if (isList) RoundedCornerShape(0.dp) else MaterialTheme.shapes.large
            )
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(MaterialTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.padding(end = MaterialTheme.spacing.small)
        )
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = itemName,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            optionalText?.let {
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.extraSmall))
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Icon(
            imageVector = endIcon,
            contentDescription = null,
            modifier = Modifier.padding(start = MaterialTheme.spacing.small)
        )
    }
}

@Composable
fun SettingsList(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = MaterialTheme.shapes.large
            )
            .clip(MaterialTheme.shapes.large)
    ) {
        content()
    }
}


@PreviewLightDark
@Composable
private fun SettingItemPreview() {
    MedicineAITheme {
        SettingItem(
            itemName = "English",
            icon = BoltIcon,
            onClick = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun SettingsListPreview() {
    MedicineAITheme {
        SettingsList {
            SettingItem(
                itemName = "English",
                icon = BoltIcon,
                onClick = {}
            )
            HorizontalDivider()
            SettingItem(
                itemName = "Spanish",
                icon = BoltIcon,
                onClick = {}
            )
            HorizontalDivider()
            SettingItem(
                itemName = "French",
                icon = BoltIcon,
                onClick = {}
            )
        }
    }
}