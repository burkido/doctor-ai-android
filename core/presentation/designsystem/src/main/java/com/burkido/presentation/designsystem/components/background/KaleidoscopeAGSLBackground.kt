package com.burkido.presentation.designsystem.components.background

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.withInfiniteAnimationFrameMillis
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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

@Composable
fun Modifier.kaleidoscopeBackground(
    primaryColor: Color,
    secondaryColor: Color,
): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        this.then(KaleidoscopeBackgroundElement(primaryColor, secondaryColor))
    } else {
        this.then(
            Modifier.simpleGradient(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.background
            )
        )
    }

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private data class KaleidoscopeBackgroundElement(
    val primaryColor: Color,
    val secondaryColor: Color,
) : ModifierNodeElement<KaleidoscopeBackgroundNode>() {
    override fun create() = KaleidoscopeBackgroundNode(primaryColor, secondaryColor)
    override fun update(node: KaleidoscopeBackgroundNode) {
        node.updateColors(primaryColor, secondaryColor)
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private class KaleidoscopeBackgroundNode(
    primaryColor: Color,
    secondaryColor: Color,
) : DrawModifierNode, Modifier.Node() {
    private val shader = RuntimeShader(SHADER)
    private val shaderBrush = ShaderBrush(shader)
    private val time = mutableFloatStateOf(0f)

    init {
        updateColors(primaryColor, secondaryColor)
    }

    fun updateColors(primaryColor: Color, secondaryColor: Color) {
        shader.setColorUniform(
            "primaryColor",
            android.graphics.Color.valueOf(
                primaryColor.red,
                primaryColor.green,
                primaryColor.blue,
                primaryColor.alpha
            )
        )
        shader.setColorUniform(
            "secondaryColor",
            android.graphics.Color.valueOf(
                secondaryColor.red,
                secondaryColor.green,
                secondaryColor.blue,
                secondaryColor.alpha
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
fun KaleidoscopePreview() {
    MedicineAITheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .kaleidoscopeBackground(
                    primaryColor = Color.Cyan,
                    secondaryColor = Color.Magenta
                )
        )
    }
}

@Language("AGSL")
private val SHADER = """
    uniform float2 resolution;
    uniform float time;
    layout(color) uniform half4 primaryColor;
    layout(color) uniform half4 secondaryColor;

    const float PI = 3.14159;

    float2 rotate(float2 p, float a) {
        float s = sin(a);
        float c = cos(a);
        return float2(c * p.x - s * p.y, s * p.x + c * p.y);
    }

    float4 main(in float2 fragCoord) {
        float2 uv = (fragCoord - 0.5 * resolution) / resolution.y;
        uv = rotate(uv, time * 0.5);
        uv = abs(mod(uv, 2.0) - 1.0);
        
        float d = length(uv - 0.5);
        
        float pattern = sin(10.0 * (uv.x + uv.y + time)) * 0.5 + 0.5;
        
        float4 color = mix(primaryColor, secondaryColor, pattern);
        color.rgb *= smoothstep(0.7, 0.5, d);
        
        return clamp(color, 0.0, 1.0);
    }
""".trimIndent()