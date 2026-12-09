package dev.lelonio.square.ui.fx

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Aurora
// ---------------------------------------------------------------------------

val AuroraDefaultColors = listOf(Color(0xFF5227FF), Color(0xFF7CFF67), Color(0xFF5227FF))

private const val AURORA_BODY = """
uniform float2 iResolution;
uniform float iTime;
uniform float3 c0;
uniform float3 c1;
uniform float3 c2;
uniform float amplitude;
uniform float blend;
uniform float intensity;

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / iResolution;
    float top = 1.0 - uv.y;

    float3 ramp = uv.x < 0.5
        ? mix(c0, c1, uv.x * 2.0)
        : mix(c1, c2, (uv.x - 0.5) * 2.0);

    float height = fxNoise(float2(uv.x * 2.0 + iTime * 0.1, iTime * 0.25)) * 0.5 * amplitude;
    height = exp(height);
    height = top * 2.0 - height + 0.2;
    float lit = 0.6 * height;

    float mid = 0.2;
    float alpha = smoothstep(mid - blend * 0.5, mid + blend * 0.5, lit);
    float3 col = lit * ramp * intensity;
    alpha = clamp(alpha * intensity, 0.0, 1.0);
    return half4(half3(col * alpha), half(alpha));
}
"""

private val AURORA_AGSL = SNOISE_AGSL + AURORA_BODY

/** Soft northern-lights curtain hanging from the top edge. */
@Composable
fun AuroraBackground(
    modifier: Modifier = Modifier,
    colors: List<Color> = AuroraDefaultColors,
    amplitude: Float = 1f,
    blend: Float = 0.5f,
    speed: Float = 1f,
    intensity: Float = 1f,
    pulse: () -> Float = { 0f },
    content: @Composable BoxScope.() -> Unit = {},
) {
    val time = rememberFxTime(speed)
    val stops = remember(colors) { colors.threeStops() }
    Box(
        modifier.fxShader(
            agsl = AURORA_AGSL,
            time = time,
            fallback = { t -> auroraFallback(stops, t, intensity * (1f + pulse() * 0.6f)) },
        ) {
            rgb("c0", stops[0])
            rgb("c1", stops[1])
            rgb("c2", stops[2])
            float("amplitude", amplitude + pulse() * 0.8f)
            float("blend", blend)
            float("intensity", intensity)
        },
        content = content,
    )
}

private fun DrawScope.auroraFallback(stops: List<Color>, t: Float, strength: Float) {
    val w = size.width
    val h = size.height
    stops.forEachIndexed { i, colour ->
        val phase = t * (0.18f + 0.07f * i) + i * 2.1f
        val centre = Offset(w * (0.5f + 0.38f * sin(phase)), h * (0.10f + 0.10f * cos(phase * 1.3f)))
        val radius = w * 0.8f
        drawCircle(
            brush = Brush.radialGradient(
                listOf(colour.copy(alpha = (0.5f * strength).coerceIn(0f, 1f)), Color.Transparent),
                center = centre,
                radius = radius,
            ),
            radius = radius,
            center = centre,
        )
    }
}

internal fun List<Color>.threeStops(): List<Color> = when {
    isEmpty() -> AuroraDefaultColors
    size == 1 -> listOf(this[0], this[0], this[0])
    size == 2 -> listOf(this[0], this[1], this[0])
    else -> listOf(first(), this[size / 2], last())
}

// ---------------------------------------------------------------------------
// Silk
// ---------------------------------------------------------------------------

private const val SILK_AGSL = """
uniform float2 iResolution;
uniform float iTime;
uniform float3 tint;
uniform float speed;
uniform float scale;
uniform float grain;
uniform float rotation;

float fxRand(float2 p) {
    p = fract(p * float2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float2 fxRotate(float2 uv, float a) {
    float s = sin(a);
    float c = cos(a);
    return float2(c * uv.x + s * uv.y, -s * uv.x + c * uv.y);
}

half4 main(float2 fragCoord) {
    float2 uv = fragCoord / iResolution;
    uv.x = (uv.x - 0.5) * (iResolution.x / iResolution.y) + 0.5;
    float2 tex = fxRotate(uv, rotation) * scale;
    float t = speed * iTime;
    tex.y += 0.03 * sin(8.0 * tex.x - t);
    float pattern = 0.6 + 0.4 * sin(
        5.0 * (tex.x + tex.y + cos(3.0 * tex.x + 5.0 * tex.y) + 0.02 * t)
        + sin(20.0 * (tex.x + tex.y - 0.1 * t))
    );
    float3 col = tint * pattern - fxRand(fragCoord) / 15.0 * grain;
    return half4(half3(clamp(col, 0.0, 1.0)), 1.0);
}
"""

/** Slow, fabric-like ripples in one colour. */
@Composable
fun SilkBackground(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF7B7481),
    speed: Float = 5f,
    scale: Float = 1f,
    grain: Float = 1.2f,
    rotation: Float = 0f,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val time = rememberFxTime(speed = 0.2f)
    Box(
        modifier.fxShader(
            agsl = SILK_AGSL,
            time = time,
            fallback = { t -> silkFallback(color, t) },
        ) {
            rgb("tint", color)
            float("speed", speed)
            float("scale", scale)
            float("grain", grain)
            float("rotation", rotation)
        },
        content = content,
    )
}

private fun DrawScope.silkFallback(base: Color, t: Float) {
    val dark = Color(base.red * 0.45f, base.green * 0.45f, base.blue * 0.45f)
    val shift = (sin(t * 0.8f) * 0.5f + 0.5f) * size.width
    drawRect(
        Brush.linearGradient(
            listOf(dark, base, dark),
            start = Offset(shift - size.width, 0f),
            end = Offset(shift, size.height),
        ),
    )
}

// ---------------------------------------------------------------------------
// Orb
// ---------------------------------------------------------------------------

private const val ORB_BODY = """
uniform float2 iResolution;
uniform float iTime;
uniform float level;
uniform float3 cA;
uniform float3 cB;
uniform float3 cC;

half4 main(float2 fragCoord) {
    float2 p = (fragCoord - 0.5 * iResolution) / (0.5 * min(iResolution.x, iResolution.y));
    float r = length(p);
    float ang = atan(p.y, p.x);

    float wobble = fxNoise(float2(cos(ang), sin(ang)) * 1.3 + iTime * 0.35);
    float radius = 0.62 + 0.06 * wobble * (0.6 + level) + 0.05 * level;
    float d = r - radius;

    float body = 1.0 - smoothstep(-0.012, 0.02, d);
    float glow = exp(-max(d, 0.0) * 6.0) * (0.30 + 0.55 * level);

    float s1 = fxNoise(p * 1.6 + float2(iTime * 0.20, -iTime * 0.15));
    float s2 = fxNoise(p * 2.4 - float2(iTime * 0.12, iTime * 0.18));
    float3 col = mix(cA, cB, 0.5 + 0.5 * s1);
    col = mix(col, cC, smoothstep(0.0, 1.0, 0.5 + 0.5 * s2) * 0.7);

    float k = clamp(r / radius, 0.0, 1.0);
    float z = sqrt(max(0.0, 1.0 - k * k));
    col = col * (pow(z, 0.8) * 0.65 + 0.35) + cC * pow(1.0 - z, 3.0) * 0.5;

    float a = max(body, glow);
    float3 outc = col * body + cB * glow * (1.0 - body);
    return half4(half3(outc), half(a));
}
"""

private val ORB_AGSL = SNOISE_AGSL + ORB_BODY

/** A glowing sphere that can respond to playback level. */
@Composable
fun Orb(
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(Color(0xFF9C43FE), Color(0xFF4CC2E9), Color(0xFF101499)),
    speed: Float = 1f,
    level: () -> Float = { 0f },
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val time = rememberFxTime(speed)
    val stops = remember(colors) { colors.threeStops() }
    Box(
        modifier.fxShader(
            agsl = ORB_AGSL,
            time = time,
            fallback = { t -> orbFallback(stops, t, level()) },
        ) {
            rgb("cA", stops[0])
            rgb("cB", stops[1])
            rgb("cC", stops[2])
            float("level", level().coerceIn(0f, 1f))
        },
        contentAlignment = contentAlignment,
        content = content,
    )
}

private fun DrawScope.orbFallback(stops: List<Color>, t: Float, level: Float) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val base = min(size.width, size.height) / 2f
    val radius = base * (0.62f + 0.04f * sin(t * 1.4f) + 0.06f * level)
    drawCircle(
        Brush.radialGradient(
            listOf(stops[1].copy(alpha = 0.35f + 0.4f * level), Color.Transparent),
            center = center,
            radius = base,
        ),
        radius = base,
        center = center,
    )
    drawCircle(
        Brush.radialGradient(
            listOf(stops[0], stops[1], stops[2]),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.3f),
            radius = radius * 1.25f,
        ),
        radius = radius,
        center = center,
    )
}
