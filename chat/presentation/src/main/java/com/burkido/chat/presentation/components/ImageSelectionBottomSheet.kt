package com.burkido.chat.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.chat.presentation.components.CameraIcon
import com.burkido.chat.presentation.components.GalleryIcon
import com.burkido.presentation.designsystem.components.MedicineAIBottomModalSheet
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.chat.presentation.R

@Composable
fun ImageSelectionBottomSheet(
    isExpanded: Boolean,
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    if (isExpanded) {
        MedicineAIBottomModalSheet(onDismissRequest = onDismiss) {
            ImageSelectionContent(
                onCameraClick = {
                    onCameraClick()
                    onDismiss()
                },
                onGalleryClick = {
                    onGalleryClick()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun ImageSelectionContent(
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacing.medium),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.select_image_source),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

        Text(
            text = stringResource(R.string.select_image_source_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)
        ) {
            ImageSourceOption(
                modifier = Modifier.weight(1f),
                icon = {
                    Icon(
                        imageVector = CameraIcon,
                        contentDescription = stringResource(R.string.camera),
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = stringResource(R.string.camera),
                description = stringResource(R.string.take_photo),
                onClick = onCameraClick
            )

            ImageSourceOption(
                modifier = Modifier.weight(1f),
                icon = {
                    Icon(
                        imageVector = GalleryIcon,
                        contentDescription = stringResource(R.string.gallery),
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = stringResource(R.string.gallery),
                description = stringResource(R.string.choose_photo),
                onClick = onGalleryClick
            )
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
    }
}

@Composable
private fun ImageSourceOption(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            icon()

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun ImageSelectionBottomSheetPreview() {
    MedicineAITheme {
        ImageSelectionBottomSheet(
            isExpanded = true,
            onDismiss = {},
            onCameraClick = {},
            onGalleryClick = {}
        )
    }
}
