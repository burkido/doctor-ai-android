package com.burkido.chat.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.presentation.designsystem.components.background.solarFlareShaderBackground
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing

@Composable
fun ChatTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .solarFlareShaderBackground(
                baseColor = MaterialTheme.colorScheme.primaryContainer,
                backgroundColor = MaterialTheme.colorScheme.surfaceContainer
            )
            .height(100.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier.padding(MaterialTheme.spacing.medium),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = "DoctorAI - Anatomy",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(MaterialTheme.spacing.medium)
        )
        // TODO: Handle click event for displaying choices
        Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = "More",
            modifier = Modifier
                .padding(MaterialTheme.spacing.medium)
                .clickable { },
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@PreviewLightDark
@Composable
fun ChatTopBarPreview() {
    MedicineAITheme {
        ChatTopBar(onBackClick = {})
    }
}
