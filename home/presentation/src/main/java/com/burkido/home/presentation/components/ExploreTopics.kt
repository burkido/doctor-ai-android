package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.LoadingContainer
import com.medicineai.home.presentation.R

@Composable
fun ExploreTopics(
    modifier: Modifier = Modifier,
    items: List<ExploreTopicItemUi>,
    isLoading: Boolean,
    onClick: (String) -> Unit
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.explore),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = MaterialTheme.spacing.small)
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 128.dp),
        ) {
            items(items) { item ->
                ExploreTopicItem(item, isLoading, onClick = { onClick(item.title) })
            }
        }
    }
}

@Composable
fun ExploreTopicItem(
    item: ExploreTopicItemUi,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    LoadingContainer(
        isLoading = isLoading,
        loadingPrimaryColor = MaterialTheme.colorScheme.surface,
        loadingContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .padding(MaterialTheme.spacing.small)
            .clip(MaterialTheme.shapes.medium)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable { onClick() }
                .padding(MaterialTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(id = item.icon),
                contentDescription = item.title,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))
            
            Text(
                text = item.title,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
            
            Text(
                text = stringResource(item.description),
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f), // Takes remaining space
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@PreviewLightDark
@Composable
fun ExploreTopicsPreview() {
    val sampleItems = listOf(
        ExploreTopicItemUi(
            title = "Biochemistry",
            topic = "Biochemistry",
            description = R.string.biochemistry_description,
            icon = R.drawable.ic_outline_bolt_24
        ),
        ExploreTopicItemUi(
            title = "Neurology",
            topic = "Neurology",
            description = R.string.neurology_description,
            icon = R.drawable.ic_outline_bolt_24
        ),
        ExploreTopicItemUi(
            title = "Pathology",
            topic = "Pathology",
            description = R.string.pathology_description,
            icon = R.drawable.ic_outline_bolt_24
        )
    )
    MedicineAITheme {
        ExploreTopics(
            items = sampleItems,
            isLoading = false,
            onClick = {}
        )
    }
}