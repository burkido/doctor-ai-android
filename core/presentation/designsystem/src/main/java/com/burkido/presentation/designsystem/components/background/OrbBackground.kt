package com.burkido.presentation.designsystem.components.background

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.tooling.preview.Preview
import com.burkido.presentation.designsystem.theme.MedicineAITheme
import kotlinx.coroutines.launch
import org.intellij.lang.annotations.Language

/**
 * Background modifier that displays a custom shader for Android T and above and a linear gradient
 * for older versions of Android
 */
@Composable
fun Modifier.orbShaderBackground(
    baseColor: Color,
    backgroundColor: Color,
): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.then(OrbShaderBackgroundElement(baseColor, backgroundColor))
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "infiniteTransition")
        val animatedPrimaryColor by infiniteTransition.animateColor(
            initialValue = MaterialTheme.colorScheme.primary,
            targetValue = MaterialTheme.colorScheme.secondary,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "PrimaryColorAnimation"
        )

        val animatedPrimaryContainerColor by infiniteTransition.animateColor(
            initialValue = MaterialTheme.colorScheme.primaryContainer,
            targetValue = MaterialTheme.colorScheme.secondaryContainer,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "PrimaryContainerColorAnimation"
        )

        val animatedBackgroundColor by infiniteTransition.animateColor(
            initialValue = MaterialTheme.colorScheme.background,
            targetValue = MaterialTheme.colorScheme.surface,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 5_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ), label = "BackgroundColorAnimation"
        )

        this.then(
            Modifier.simpleGradient(
                animatedPrimaryColor,
                animatedPrimaryContainerColor,
                animatedBackgroundColor
            )
        )
    }


@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class OrbShaderBackgroundElement(
    val baseColor: Color,
    val backgroundColor: Color,
) :
    ModifierNodeElement<OrbShaderBackgroundNode>() {
    override fun create() = OrbShaderBackgroundNode(baseColor, backgroundColor)
    override fun update(node: OrbShaderBackgroundNode) {
        node.updateColors(baseColor, backgroundColor)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class OrbShaderBackgroundNode(
    baseColor: Color,
    backgroundColor: Color,
) : DrawModifierNode, Modifier.Node() {
    private val shader = RuntimeShader(SHADER)
    private val shaderBrush = ShaderBrush(shader)
    private val time = mutableFloatStateOf(0f)

    init {
        updateColors(baseColor, backgroundColor)
    }

    fun updateColors(baseColor: Color, backgroundColor: Color) {
        shader.setColorUniform(
            "baseColor",
            android.graphics.Color.valueOf(
                baseColor.red,
                baseColor.green,
                baseColor.blue,
                baseColor.alpha
            )
        )
        shader.setColorUniform(
            "backgroundColor",
            android.graphics.Color.valueOf(
                backgroundColor.red,
                backgroundColor.green,
                backgroundColor.blue,
                backgroundColor.alpha
            )
        )
    }

    override fun ContentDrawScope.draw() {
        shader.setFloatUniform("resolution", size.width, size.height)
        shader.setFloatUniform("time", time.floatValue)

        drawRect(shaderBrush)
        drawContent()
    }

    override fun onAttach() {
        coroutineScope.launch {
            while (isAttached) {
                withInfiniteAnimationFrameMillis {
                    time.floatValue = it / 1000f
                }
            }
        }
    }
}

@Preview
@Composable
private fun SolarFlareBackgroundPreview() {
    MedicineAITheme {
        Box(
            modifier =
            Modifier
                .fillMaxSize()
                .solarFlareShaderBackground(
                    baseColor = MaterialTheme.colorScheme.primary,
                    backgroundColor = MaterialTheme.colorScheme.primaryContainer
                )
        )
    }
}

@Language("AGSL")
private val SHADER = """
    uniform float2 resolution;
    uniform float time;
    layout(color) uniform half4 baseColor;
    layout(color) uniform half4 backgroundColor;
    layout(color) uniform half4 color1;
    layout(color) uniform half4 color2;
    layout(color) uniform half4 color3;

    const float PI = 3.14159265359;
    const float SPEED = 0.5;
    const float WAVE_INTENSITY = 0.1;
    const float GLOW_INTENSITY = 0.5;

    float wave(float x, float phase) {
        return sin(x * 2.0 * PI + phase);
    }

    float4 main(in float2 fragCoord) {
        float2 uv = fragCoord / resolution.xy;
        uv = uv * 2.0 - 1.0;
        uv.x *= resolution.x / resolution.y;

        float phase = time * SPEED;
        float wavePattern = wave(uv.x, phase) * wave(uv.y, phase) * WAVE_INTENSITY;

        float dist = length(uv);
        float glow = exp(-dist * GLOW_INTENSITY);

        float3 color = mix(color1.rgb, color2.rgb, wavePattern) * glow + color3.rgb * (1.0 - glow);

        return float4(color, 1.0);
    }
""".trimIndent()