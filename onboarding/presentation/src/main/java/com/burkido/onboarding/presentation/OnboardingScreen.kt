package com.burkido.onboarding.presentation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.burkido.onboarding.presentation.components.HexagonalButton
import com.burkido.onboarding.presentation.components.OnboardingPage
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import kotlinx.coroutines.launch

@Composable
fun OnboardingRoute() {
    OnboardingScreen(
        onOnboardingCompleted = {}
    )
}

@Composable
private fun OnboardingScreen(
    onOnboardingCompleted: () -> Unit
) {
    val pages = listOf(
        OnboardingPage.FirstScreen,
        OnboardingPage.SecondScreen,
        OnboardingPage.ThirdScreen
    )

    val pagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f
    ) { pages.size }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondary)
            .fillMaxSize()
    ) {
        HorizontalPager(
            state = pagerState,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.weight(1f)
        ) { position ->
            PagerScreen(
                onBoardingPage = pages[position],
                pagerState = pagerState,
                onNextClick = {
                    if (position < pages.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(position + 1)
                        }
                    } else {
                        onOnboardingCompleted()
                    }
                }
            )
        }
    }
}

@Composable
private fun PagerScreen(
    onBoardingPage: OnboardingPage,
    pagerState: PagerState,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacing.xlarge),
    ) {
        Image(
            modifier = Modifier.fillMaxWidth(),
            painter = painterResource(id = onBoardingPage.image),
            contentDescription = "Onboarding Image",
            alignment = Alignment.Center,
            contentScale = ContentScale.Crop
        )
        HorizontalPagerIndicator(
            pagerState = pagerState,
            indicatorModifier = Modifier
                .padding(MaterialTheme.spacing.extraSmall)
                .height(MaterialTheme.spacing.small)
                .clip(CircleShape),
            animateIndicator = true,
        )
        Box(
            modifier = Modifier.fillMaxSize(),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                val halfCircleRadius = size.width / 1.2f
                drawCircle(
                    color = Color(0xFF226A4C), // Light shade for the half-circle
                    radius = halfCircleRadius,
                    center = Offset(size.width / 2, size.height / 1.2f)
                )
            }
            Column(
                modifier = Modifier.padding(top = 100.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacing.medium),
                    text = stringResource(id = onBoardingPage.title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    text = stringResource(id = onBoardingPage.description),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                HexagonalButton(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    onClick = onNextClick
                )
            }
        }
    }
}

@Composable
private fun HorizontalPagerIndicator(
    modifier: Modifier = Modifier,
    pagerState: PagerState,
    indicatorModifier: Modifier = Modifier,
    animateIndicator: Boolean,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacing.medium),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(pagerState.pageCount) { index ->
            val color =
                if (pagerState.currentPage == index) MaterialTheme.colorScheme.inversePrimary
                else MaterialTheme.colorScheme.onPrimary

            Indicator(
                isSelected = index == pagerState.currentPage,
                color = color,
                modifier = indicatorModifier,
                animate = animateIndicator
            )
        }
    }
}

@Composable
private fun Indicator(
    modifier: Modifier,
    isSelected: Boolean,
    animate: Boolean = true,
    color: Color,
) {
    val width = animateDpAsState(
        targetValue = if (isSelected && animate) 30.dp else 10.dp,
        label = "indicatorWidth",
    )
    Box(
        modifier = modifier
            .width(width.value)
            .background(if (isSelected) color else MaterialTheme.colorScheme.onPrimary)
    )
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
    MedicineAITheme {
        OnboardingScreen(
            onOnboardingCompleted = {}
        )
    }
}