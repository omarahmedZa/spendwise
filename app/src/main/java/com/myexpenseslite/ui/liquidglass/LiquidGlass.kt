package com.myexpenseslite.ui.liquidglass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.myexpenseslite.ui.performance.GlassQuality
import com.myexpenseslite.ui.theme.ThemePalette
import kotlin.math.roundToInt

/**
 * Backdrop capture for the floating glass navigation bar.
 *
 * The content panel records only the strip that sits behind the bar into [layer]. The bar then
 * draws that strip through an AGSL [RuntimeShader] which frosts it, bends it near the rim and
 * applies the palette tint. Keeping the capture bar-sized means one small texture per frame
 * instead of a full-screen layer.
 */
@Stable
class LiquidGlassBackdropState internal constructor(
    internal val layer: GraphicsLayer,
    internal val composedLayer: GraphicsLayer,
) {
    var sourceBounds by mutableStateOf(Rect.Zero)
    var barBounds by mutableStateOf(Rect.Zero)
    internal var lastCaptureNanos: Long = 0L
    internal var captureVersion: Long = 0L
    internal var lastComposedVersion: Long = -1L
    internal var lastComposedKey: String? = null
}

@Composable
fun rememberLiquidGlassBackdrop(): LiquidGlassBackdropState {
    val layer = rememberGraphicsLayer()
    val composedLayer = rememberGraphicsLayer()
    return remember(layer, composedLayer) { LiquidGlassBackdropState(layer, composedLayer) }
}

/**
 * Put this on the content panel that the floating bar overlaps. The panel draws normally, and the
 * slice behind the bar is recorded into a small layer for the glass shader.
 */
fun Modifier.liquidGlassSource(
    state: LiquidGlassBackdropState?,
    qualityState: State<GlassQuality>,
): Modifier {
    if (state == null) return this
    return this
        .onGloballyPositioned { state.sourceBounds = it.boundsInRoot() }
        .drawWithContent {
            // Read quality in the draw phase. If it were read during composition, every quality
            // tier change would recompose the whole scrolling page.
            val quality = qualityState.value
            // MINIMAL means "static tinted glass": skip the per-frame capture, blur and shader
            // entirely. On high-refresh displays, capture the backdrop at most 60 times a second
            // so a 120 Hz scroll does not double the glass GPU cost.
            if (quality == GlassQuality.MINIMAL) {
                drawContent()
                return@drawWithContent
            }
            val source = state.sourceBounds
            val bar = state.barBounds
            val captureScale = quality.captureScale
            val now = System.nanoTime()
            val captureDue = now - state.lastCaptureNanos >= 16_000_000L
            if (
                captureDue &&
                bar.width >= 1f && bar.height >= 1f && source.width >= 1f && source.height >= 1f
            ) {
                val stripSize = IntSize(
                    width = (bar.width * captureScale).roundToInt(),
                    height = (bar.height * captureScale).roundToInt(),
                )
                // GraphicsLayer.record(size, block) is a DrawScope member that retargets this
                // node's canvas into the layer, so drawContent() lands in the strip.
                state.layer.record(stripSize) {
                    scale(captureScale, captureScale, pivot = Offset.Zero) {
                        translate(
                            left = source.left - bar.left,
                            top = source.top - bar.top,
                        ) {
                            this@drawWithContent.drawContent()
                        }
                    }
                }
                state.lastCaptureNanos = now
                state.captureVersion++
            }
            drawContent()
        }
}

/**
 * Draws the captured backdrop through the liquid glass shader, or the frosted Tier A chrome when
 * the runtime shader is unavailable or effects are reduced.
 */
fun Modifier.liquidGlassBarBackground(
    backdrop: LiquidGlassBackdropState?,
    renderer: LiquidGlassRenderer,
    palette: ThemePalette,
    dark: Boolean,
    reduceEffects: Boolean,
    highContrast: Boolean,
    clear: Boolean,
    radiusPx: Float,
    quality: GlassQuality = GlassQuality.FULL,
): Modifier = this
    .onGloballyPositioned { backdrop?.barBounds = it.boundsInRoot() }
    .drawBehind {
        val glassLayer = backdrop?.layer
        val captureScale = quality.captureScale
        val effect = if (
            backdrop != null &&
            glassLayer != null &&
            !reduceEffects &&
            quality != GlassQuality.MINIMAL &&
            glassLayer.size.width > 0f &&
            glassLayer.size.height > 0f
        ) {
            renderer.createEffect(
                widthPx = (size.width * captureScale).roundToInt(),
                heightPx = (size.height * captureScale).roundToInt(),
                palette = palette,
                dark = dark,
                highContrast = highContrast,
                clear = clear,
                radiusPx = radiusPx * captureScale,
            )
        } else {
            null
        }

        if (effect != null && glassLayer != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val composed = backdrop.composedLayer
            val drawn = runCatching {
                val blurPx = radiusPx * if (clear) 0.09f else 0.28f
                val scaledBlur = blurPx * captureScale * quality.blurScale
                glassLayer.renderEffect = RenderEffect.createBlurEffect(
                    scaledBlur,
                    scaledBlur,
                    android.graphics.Shader.TileMode.CLAMP,
                ).asComposeRenderEffect()
                val barSize = IntSize(
                    (size.width * captureScale).roundToInt(),
                    (size.height * captureScale).roundToInt(),
                )
                val composedKey = "$barSize:${quality.name}:$clear:$dark:$highContrast:" +
                    "${palette.name}:$radiusPx"
                if (
                    backdrop.lastComposedVersion != backdrop.captureVersion ||
                    backdrop.lastComposedKey != composedKey
                ) {
                    composed.record(barSize) {
                        drawLayer(glassLayer)
                    }
                    backdrop.lastComposedVersion = backdrop.captureVersion
                    backdrop.lastComposedKey = composedKey
                }
                composed.topLeft = IntOffset.Zero
                composed.renderEffect = effect.asComposeRenderEffect()
                scale(1f / captureScale, 1f / captureScale, pivot = Offset.Zero) {
                    drawLayer(composed)
                }
            }.isSuccess
            if (drawn) return@drawBehind
        }

        val fillAlpha = when {
            highContrast -> 0.96f
            reduceEffects -> 0.94f
            quality == GlassQuality.MINIMAL -> 0.92f
            else -> 0.82f
        }
        val fill = if (dark) {
            Color(0xFF1E1E22).copy(alpha = fillAlpha)
        } else {
            Color.White.copy(alpha = fillAlpha)
        }
        drawRoundRect(color = fill, cornerRadius = CornerRadius(radiusPx))
        drawRoundRect(
            color = palette.darkPrimary.copy(alpha = if (dark) 0.08f else 0.06f),
            cornerRadius = CornerRadius(radiusPx),
        )
        drawLine(
            color = Color.White.copy(alpha = if (dark) 0.45f else 0.8f),
            start = Offset(radiusPx, 1f),
            end = Offset(size.width - radiusPx, 1f),
            strokeWidth = 1.dp.toPx(),
        )
        drawLine(
            color = Color.Black.copy(alpha = if (dark) 0.35f else 0.08f),
            start = Offset(radiusPx, size.height - 1f),
            end = Offset(size.width - radiusPx, size.height - 1f),
            strokeWidth = 1.dp.toPx(),
        )
    }

/** Builds the AGSL refraction effect. Returns null below API 33. */
class LiquidGlassRenderer {
    private var shader: RuntimeShader? = null
    private var cachedKey: String? = null
    private var cachedEffect: RenderEffect? = null

    fun createEffect(
        widthPx: Int,
        heightPx: Int,
        palette: ThemePalette,
        dark: Boolean,
        highContrast: Boolean,
        clear: Boolean,
        radiusPx: Float,
    ): RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
        if (widthPx <= 0 || heightPx <= 0) return null
        val key = "$widthPx:$heightPx:${palette.name}:$dark:$highContrast:$clear:$radiusPx"
        cachedEffect?.takeIf { key == cachedKey }?.let { return it }
        return try {
            createApi33Effect(widthPx, heightPx, palette, dark, highContrast, clear, radiusPx)
                .also {
                    cachedKey = key
                    cachedEffect = it
                }
        } catch (t: Throwable) {
            android.util.Log.w("LiquidGlass", "Runtime shader unavailable; using Tier A chrome", t)
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun createApi33Effect(
        widthPx: Int,
        heightPx: Int,
        palette: ThemePalette,
        dark: Boolean,
        highContrast: Boolean,
        clear: Boolean,
        radiusPx: Float,
    ): RenderEffect {
        val shader = shader ?: RuntimeShader(SHADER).also { shader = it }
        val primary = palette.darkPrimary
        val fill = if (dark) Color(0xFF14171A) else Color.White
        shader.setFloatUniform("size", widthPx.toFloat(), heightPx.toFloat())
        shader.setFloatUniform("radius", radiusPx)
        shader.setFloatUniform("lensWidth", radiusPx * 0.62f)
        shader.setFloatUniform("refraction", radiusPx * if (clear) 0.24f else 0.16f)
        shader.setFloatUniform("saturation", if (highContrast) 1f else 1.30f)
        shader.setFloatUniform("tintColor", primary.red, primary.green, primary.blue)
        shader.setFloatUniform("tintAmount", if (highContrast) 0.04f else if (clear) 0.06f else 0.10f)
        shader.setFloatUniform("fillColor", fill.red, fill.green, fill.blue)
        shader.setFloatUniform("fillAmount", when {
            highContrast -> if (dark) 0.55f else 0.50f
            clear -> if (dark) 0.10f else 0.14f
            else -> if (dark) 0.24f else 0.20f
        })
        shader.setFloatUniform("rimColor", 1f, 1f, 1f)
        shader.setFloatUniform("rimStrength", if (dark) 0.50f else 0.80f)
        shader.setFloatUniform("edgeShade", if (dark) 0.88f else 0.985f)
        return RenderEffect.createRuntimeShaderEffect(shader, "content")
    }

    private companion object {
        const val SHADER = """
            uniform shader content;
            uniform float2 size;
            uniform float radius;
            uniform float lensWidth;
            uniform float refraction;
            uniform float saturation;
            uniform float3 tintColor;
            uniform float tintAmount;
            uniform float3 fillColor;
            uniform float fillAmount;
            uniform float3 rimColor;
            uniform float rimStrength;
            uniform float edgeShade;

            half4 main(float2 coord) {
                float2 halfSize = size * 0.5;
                float2 p = coord - halfSize;
                float2 q = abs(p) - (halfSize - float2(radius, radius));
                float dist = length(max(q, float2(0.0, 0.0))) + min(max(q.x, q.y), 0.0) - radius;
                float inside = -dist;
                float topness = 1.0 - clamp(coord.y / max(size.y, 1.0), 0.0, 1.0);

                // Bend the (already frosted) backdrop towards the rim, like light entering glass.
                float lens = 1.0 - smoothstep(0.0, lensWidth, inside);
                float2 n = normalize(p + float2(0.0001, 0.0001));
                float2 s = clamp(coord + n * lens * lens * refraction, float2(0.0, 0.0), size);

                float4 src = content.eval(s);
                // Input shaders are premultiplied; undo it so a translucent panel
                // samples at its real luminance instead of turning grey.
                float3 c = src.rgb / max(src.a, 0.001);
                float luma = dot(c, float3(0.2126, 0.7152, 0.0722));
                c = mix(float3(luma, luma, luma), c, saturation);
                float depth = smoothstep(0.0, lensWidth * 1.3, inside);
                c *= mix(edgeShade, 1.0, depth);
                c = mix(c, tintColor, tintAmount);
                c = mix(c, fillColor, fillAmount);

                float rim = 1.0 - smoothstep(0.0, 2.6, abs(inside));
                float rimWeight = mix(0.30, 1.0, topness);
                c = mix(c, rimColor, rim * rimStrength * rimWeight);

                float sheen = 1.0 - smoothstep(0.0, 0.30, coord.y / max(size.y, 1.0));
                c += sheen * 0.05;

                return half4(half3(clamp(c, 0.0, 1.0)), 1.0);
            }
        """
    }
}
