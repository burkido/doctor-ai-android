package com.burkido.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.burkido.home.presentation.model.ExploreTopicItemUi
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.medicineai.home.presentation.R
import com.medicineai.core.presentation.designsystem.R as DesignSystemR

@Composable
fun ExploreTopics(
    modifier: Modifier = Modifier,
    items: List<ExploreTopicItemUi>,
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
                ExploreTopicItem(item, onClick = { onClick(item.title) })
            }
        }
    }
}

@Composable
fun ExploreTopicItem(
    item: ExploreTopicItemUi,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(MaterialTheme.spacing.medium)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable { onClick() }
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(id = item.icon),
            contentDescription = item.title,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(top = MaterialTheme.spacing.small)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = item.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(top = MaterialTheme.spacing.extraSmall)
                .align(Alignment.CenterHorizontally)
        )
    }
}

@PreviewLightDark
@Composable
fun ExploreTopicsPreview() {
    val sampleItems = listOf(
        ExploreTopicItemUi(
            icon = DesignSystemR.drawable.ic_outline_bolt_24,
            "Title 1",
            "Description 1",
            "namespace"
        ),
        ExploreTopicItemUi(
            icon = DesignSystemR.drawable.ic_outline_bolt_24,
            "Title 2",
            "Description 2",
            "namespace"
        ),
        ExploreTopicItemUi(
            icon = DesignSystemR.drawable.ic_outline_bolt_24,
            "Title 3",
            "Description 3",
            "namespace"
        ),
    )
    MedicineAITheme {
        ExploreTopics(
            items = sampleItems,
            onClick = {}
        )
    }
}