package dev.lelonio.square.ui.fx

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import dev.lelonio.square.ui.glass.backdrop.asComposeShader
import dev.lelonio.square.ui.glass.backdrop.isRuntimeShaderSupported
import kotlin.math.exp

/** Small smooth value-noise helper shared by the AGSL effects below. */
internal const val SNOISE_AGSL = """
float fxHash(float2 p) {
    return fract(sin(dot(p, float2(127.1, 311.7))) * 43758.5453);
}

float fxNoise(float2 p) {
    float2 cell = floor(p);
    float2 local = fract(p);
    local = local * local * (3.0 - 2.0 * local);
    float a = fxHash(cell);
    float b = fxHash(cell + float2(1.0, 0.0));
    float c = fxHash(cell + float2(0.0, 1.0));
    float d = fxHash(cell + float2(1.0, 1.0));
    return mix(mix(a, b, local.x), mix(c, d, local.x), local.y);
}
"""

/**
 * Frame-based shader time. State is read from the draw phase by [fxShader],
 * so the animation invalidates drawing without recomposing the surrounding UI.
 */
@Composable
internal fun rememberFxTime(speed: Float = 1f): State<Float> {
    val time = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(speed) {
        if (speed <= 0f) return@LaunchedEffect
        var previous = 0L
        while (true) {
            withFrameNanos { now ->
                if (previous != 0L) {
                    val delta = ((now - previous) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    time.floatValue += delta * speed
                }
                previous = now
            }
        }
    }
    return time
}

/** A lightly smoothed 0..1 playback level for the orb visualiser. */
@Composable
fun rememberBeatPulse(): State<Float> {
    val pulse = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var previous = 0L
        var value = 0f
        while (true) {
            withFrameNanos { now ->
                val dt = if (previous == 0L) 0f else ((now - previous) / 1_000_000_000f).coerceIn(0f, 0.05f)
                previous = now
                val target = dev.lelonio.square.playback.AudioLevel.now().coerceIn(0f, 1f)
                val response = if (target > value) 0.08f else 0.32f
                if (dt > 0f) value += (target - value) * (1f - exp(-dt / response))
                pulse.floatValue = value
            }
        }
    }
    return pulse
}

/**
 * Draw an AGSL shader behind composable content, with a Canvas fallback on
 * Android versions before 13 or if the device rejects the shader source.
 */
internal fun Modifier.fxShader(
    agsl: String,
    time: State<Float>,
    fallback: DrawScope.(Float) -> Unit,
    uniforms: FxUniforms.() -> Unit,
): Modifier = drawWithCache {
    val shader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isRuntimeShaderSupported()) {
        runCatching { dev.lelonio.square.ui.glass.backdrop.RuntimeShader(agsl) }.getOrNull()
    } else {
        null
    }

    if (shader == null) {
        onDrawBehind { fallback(time.value) }
    } else {
        val brush = ShaderBrush(shader.asComposeShader())
        onDrawBehind {
            shader.setFloatUniform("iResolution", size.width, size.height)
            shader.setFloatUniform("iTime", time.value)
            FxUniforms(shader).uniforms()
            drawRect(brush)
        }
    }
}

/** Narrow uniform writer so component code stays short and type-safe. */
internal class FxUniforms(private val shader: dev.lelonio.square.ui.glass.backdrop.RuntimeShader) {
    fun float(name: String, value: Float) = shader.setFloatUniform(name, value)
    fun rgb(name: String, color: Color) = shader.setFloatUniform(name, color.red, color.green, color.blue)
}
