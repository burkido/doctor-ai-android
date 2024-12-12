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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.burkido.onboarding.presentation.components.HexagonalButton
import com.burkido.onboarding.presentation.components.OnboardingPage
import com.burkido.onboarding.presentation.model.ImageSource
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import com.burkido.presentation.designsystem.theme.spacing
import com.burkido.presentation.ui.HandleOneTimeEvent
import com.burkido.presentation.ui.HandleOneTimeEventContent
import kotlinx.coroutines.launch

@Composable
fun OnboardingRoute(
    onOnboardingCompleted: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HandleOneTimeEvent(
        state = state,
        condition = { it.navigateToLogin },
        onEvent = onOnboardingCompleted,
        onClear = { } // do not need reset because this page will be cleared from backstack
    )

    OnboardingScreen(onAction = viewModel::onAction)
}

@Composable
private fun OnboardingScreen(
    onAction: (OnboardingAction) -> Unit,
) {
    val pages = listOf(
        OnboardingPage.FirstScreen,
        OnboardingPage.SecondScreen,
        OnboardingPage.ThirdScreen,
        OnboardingPage.FourthScreen,
    )

    val pagerState = rememberPagerState(
        initialPage = 0,
        initialPageOffsetFraction = 0f
    ) { pages.size }

    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val screenHeightInDp = configuration.screenHeightDp.dp
    val isSmallDevice = screenHeightInDp < SMALL_DEVICE_MAXIMUM_HEIGHT_IN_DP
    val buttonSize = if (isSmallDevice) 60.dp else 80.dp

    Box(
        modifier = Modifier
            .background(Color(0xFF054140))
            .fillMaxSize()
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            val halfCircleRadius = size.width / 1.5f
            drawCircle(
                color = Color(0xFF226A4C), // Light shade for the half-circle
                radius = halfCircleRadius,
                center = Offset(size.width / 2, size.height / 1.8f)
            )
        }
        HorizontalPager(
            state = pagerState,
            verticalAlignment = Alignment.Top,
        ) { position ->
            PagerScreen(
                onBoardingPage = pages[position],
                pagerState = pagerState
            )
        }
        HexagonalButton(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = MaterialTheme.spacing.xlarge),
            iconSize = buttonSize,
            onClick = {
                if (pagerState.currentPage < pages.size - 1) {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                } else {
                    onAction(OnboardingAction.OnOnboardingCompleted)
                }
            }
        )
    }
}

@Composable
private fun PagerScreen(
    onBoardingPage: OnboardingPage,
    pagerState: PagerState
) {
    val configuration = LocalConfiguration.current
    val screenHeightInDp = configuration.screenHeightDp.dp
    val isSmallDevice = screenHeightInDp < SMALL_DEVICE_MAXIMUM_HEIGHT_IN_DP

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = MaterialTheme.spacing.xxlarge),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OnboardingImageHandler(
            imageSource = onBoardingPage.image,
            isSmallDevice = isSmallDevice
        )
        HorizontalPagerIndicator(
            pagerState = pagerState,
            indicatorModifier = Modifier
                .padding(top = MaterialTheme.spacing.medium)
                .padding(MaterialTheme.spacing.extraSmall)
                .height(MaterialTheme.spacing.small)
                .clip(CircleShape),
            animateIndicator = true,
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .then(if (isSmallDevice) Modifier else Modifier.padding(bottom = 128.dp)),
            verticalArrangement = if (isSmallDevice) Arrangement.Top else Arrangement.Center
        ) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacing.medium),
                text = stringResource(id = onBoardingPage.title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                color = Color(0xFFFFFFFF)
            )
            if (isSmallDevice.not()) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacing.medium),
                    text = stringResource(id = onBoardingPage.description),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = Color(0xFFFFFFFF)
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
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        repeat(pagerState.pageCount) { index ->
            val color =
                if (pagerState.currentPage == index) Color(0xFF226A4C)
                else Color(0xFF003824)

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
            .background(if (isSelected) color else Color(0xFF003824))
    )
}

@Composable
private fun OnboardingImageHandler(
    imageSource: ImageSource,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    isSmallDevice: Boolean
) {
    when (imageSource) {
        is ImageSource.Drawable -> {
            Image(
                modifier = modifier.fillMaxWidth(),
                painter = painterResource(id = imageSource.resId),
                contentDescription = contentDescription,
                contentScale = contentScale
            )
        }

        is ImageSource.Raw -> {
            val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(imageSource.resId))
            LottieAnimation(
                composition = composition,
                iterations = LottieConstants.IterateForever,
                modifier = modifier
                    .fillMaxWidth()
                    .then(if (isSmallDevice) Modifier else Modifier.heightIn(min = LOTTIE_ANIMATION_HEIGHT_IN_DP))
            )
        }
    }
}

// Arrange the HorizontalPagerIndicator with other onboarding screens. It aligns them in a row.
private val LOTTIE_ANIMATION_HEIGHT_IN_DP = 360.dp

// The maximum height of a small device in dp
private val SMALL_DEVICE_MAXIMUM_HEIGHT_IN_DP = 650.dp

@PreviewLightDark
@Composable
private fun OnboardingScreenPreview() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}

@Preview(name = "Small Device", device = "spec:width=480px,height=800px,dpi=240")
@Composable
private fun OnboardingScreenPreviewSmallDevice() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}

@Preview(name = "Mid Device", device = "id:pixel_xl")
@Composable
private fun OnboardingScreenPreviewMidDevice() {
    MedicineAITheme {
        OnboardingScreen(
            onAction = {}
        )
    }
}