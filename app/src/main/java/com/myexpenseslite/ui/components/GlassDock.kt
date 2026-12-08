package com.myexpenseslite.ui.components

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.myexpenseslite.ui.liquidglass.LiquidGlassBackdropState
import com.myexpenseslite.ui.liquidglass.LiquidGlassRenderer
import com.myexpenseslite.ui.liquidglass.liquidGlassBarBackground
import com.myexpenseslite.ui.performance.GlassQuality
import com.myexpenseslite.ui.theme.ThemePalette
import kotlin.math.roundToInt

data class DockTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

/** Maps a pointer x to the nearest tab, accounting for RTL. */
fun nearestTabIndex(
    widthPx: Float,
    tabCount: Int,
    xPx: Float,
    rtl: Boolean = false,
): Int {
    if (tabCount <= 0 || widthPx <= 0f) return 0
    val clamped = xPx.coerceIn(0f, widthPx)
    val effective = if (rtl) widthPx - clamped else clamped
    return (effective / (widthPx / tabCount)).toInt().coerceIn(0, tabCount - 1)
}

/** Visual centre of a tab, accounting for RTL. */
fun tabCenterX(
    widthPx: Float,
    tabCount: Int,
    index: Int,
    rtl: Boolean = false,
): Float {
    if (tabCount <= 0) return 0f
    val center = widthPx * (index + 0.5f) / tabCount
    return if (rtl) widthPx - center else center
}

/**
 * Clear chromatic dock with one large glass lens and a dock-height resting ball.
 *
 * While pressed, the lens is a full 104dp circle that follows the finger and refracts the dock's
 * own recorded content. On release the lens fades and the 64dp resting ball springs to the
 * nearest tab. The ball is drawn outside the capsule's clip so it stays a complete circle even at
 * the end tabs.
 */
@Composable
fun GlassDock(
    tabs: List<DockTab>,
    selectedRoute: String?,
    onSelect: (DockTab) -> Unit,
    backdrop: LiquidGlassBackdropState,
    palette: ThemePalette,
    dark: Boolean,
    reduceEffects: Boolean,
    highContrast: Boolean,
    quality: GlassQuality,
    modifier: Modifier = Modifier,
) {
    if (tabs.isEmpty()) return
    val density = LocalDensity.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val capsuleHeight = 64.dp
    val containerHeight = 120.dp
    val lensSize = 104.dp
    val lensSizePx = with(density) { lensSize.toPx() }
    val lensTopPx = with(density) { ((containerHeight - lensSize) / 2).toPx() }
    val capsuleTopPx = with(density) { ((containerHeight - capsuleHeight) / 2).toPx() }
    val sampleTopPx = capsuleTopPx - lensTopPx
    val restingBallSize = 64.dp
    val restingBallPx = with(density) { restingBallSize.toPx() }
    val shape = RoundedCornerShape(32.dp)
    val selectedIndex = tabs.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)

    val dockLayer = rememberGraphicsLayer()
    val lensLayer = rememberGraphicsLayer()
    val lensRenderer = remember { DockLensRenderer() }
    val glassRenderer = remember { LiquidGlassRenderer() }
    var lensX by remember { mutableFloatStateOf(0f) }
    var ballX by remember { mutableFloatStateOf(0f) }
    var nearestIndex by remember { mutableIntStateOf(selectedIndex) }
    var dragging by remember { mutableStateOf(false) }
    var ballInitialized by remember { mutableStateOf(false) }

    val fringe = Brush.horizontalGradient(
        listOf(
            Color(0x33FF6B9A),
            Color(0x44FFFFFF),
            Color(0x3340C4FF),
            Color(0x44FFFFFF),
            Color(0x33FF6B9A),
        ),
    )
    val border = if (highContrast) {
        BorderStroke(2.dp, if (dark) Color.White else Color(0xFF3F4945))
    } else {
        BorderStroke(1.dp, fringe)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight)
            .padding(horizontal = 12.dp),
    ) {
        val measuredWidth = with(density) { maxWidth.toPx() }
        LaunchedEffect(measuredWidth, selectedIndex, dragging) {
            if (!dragging && measuredWidth > 0f) {
                nearestIndex = selectedIndex
                val target = tabCenterX(measuredWidth, tabs.size, selectedIndex, rtl)
                if (!ballInitialized) {
                    ballX = target
                    ballInitialized = true
                } else if (reduceEffects) {
                    ballX = target
                } else {
                    animate(
                        initialValue = ballX,
                        targetValue = target,
                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 460f),
                    ) { value, _ -> ballX = value }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(capsuleHeight)
                .drawWithContent {
                    if (dragging) {
                        // The dock layer is only needed by the lens. Recording it while idle or
                        // scrolling doubles the layer work for no visible benefit.
                        dockLayer.record(IntSize(size.width.roundToInt(), size.height.roundToInt())) {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(dockLayer)
                    } else {
                        drawContent()
                    }
                },
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(shape)
                    .liquidGlassBarBackground(
                        backdrop = backdrop,
                        renderer = glassRenderer,
                        palette = palette,
                        dark = dark,
                        reduceEffects = reduceEffects,
                        highContrast = highContrast,
                        clear = true,
                        radiusPx = with(density) { 32.dp.toPx() },
                        quality = quality,
                    )
                    .border(border.width, border.brush, shape),
            )
            if (!dragging && ballInitialized) {
                RestingBall(
                    dark = dark,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (ballX - restingBallPx / 2f).roundToInt(),
                                y = 0,
                            )
                        }
                        .size(restingBallSize),
                )
            }
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEachIndexed { index, tab ->
                    val active = index == nearestIndex
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .selectable(
                                selected = tab.route == selectedRoute,
                                onClick = { onSelect(tab) },
                                role = Role.Tab,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            )
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null,
                            tint = if (dark) Color.White else Color(0xFF17211D),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontSize = 11.sp,
                            letterSpacing = 0.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (active) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(tabs.size) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val width = size.width.toFloat()
                            dragging = true
                            lensX = down.position.x.coerceIn(0f, width)
                            nearestIndex = nearestTabIndex(width, tabs.size, lensX, rtl)
                            down.consume()
                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes
                                        .firstOrNull { it.id == down.id }
                                        ?: break
                                    val x = change.position.x.coerceIn(0f, width)
                                    lensX = x
                                    nearestIndex = nearestTabIndex(width, tabs.size, x, rtl)
                                    val pressed = change.pressed
                                    change.consume()
                                    if (!pressed) break
                                }
                            } finally {
                                dragging = false
                            }
                            ballX = lensX
                            onSelect(tabs[nearestIndex])
                        }
                    },
            )
        }

        if (!reduceEffects) {
            AnimatedVisibility(
                visible = dragging,
                enter = fadeIn(tween(90)),
                exit = fadeOut(tween(90)),
            ) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (lensX - lensSizePx / 2f).roundToInt(),
                                y = lensTopPx.roundToInt(),
                            )
                        }
                        .size(lensSize)
                        .clip(CircleShape)
                        .drawWithContent {
                            val effect = lensRenderer.createEffect(lensSizePx.roundToInt(), dark)
                            val lensLeftPx = lensX - lensSizePx / 2f
                            if (effect == null) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.20f),
                                    radius = size.minDimension / 2f,
                                    style = Stroke(width = 2.dp.toPx()),
                                )
                                return@drawWithContent
                            }
                            lensLayer.record(IntSize(size.width.roundToInt(), size.height.roundToInt())) {
                                translate(left = -lensLeftPx, top = sampleTopPx) {
                                    drawLayer(dockLayer)
                                }
                            }
                            lensLayer.renderEffect = effect.asComposeRenderEffect()
                            drawLayer(lensLayer)
                        },
                )
            }
        }
    }
}

@Composable
private fun RestingBall(
    dark: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (dark) 0.18f else 0.55f),
                        MaterialTheme.colorScheme.primary.copy(alpha = if (dark) 0.10f else 0.08f),
                        Color.Transparent,
                    ),
                ),
                shape = CircleShape,
            )
            .border(
                width = 1.dp,
                color = if (dark) {
                    Color.White.copy(alpha = 0.32f)
                } else {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
                },
                shape = CircleShape,
            ),
    )
}

/** Builds the chromatic lens effect. Returns null below API 33. */
class DockLensRenderer {
    private var shader: RuntimeShader? = null

    fun createEffect(sizePx: Int, dark: Boolean): RenderEffect? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || sizePx <= 0) return null
        return try {
            createApi33Effect(sizePx, dark)
        } catch (_: Throwable) {
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun createApi33Effect(sizePx: Int, dark: Boolean): RenderEffect {
        val shader = shader ?: RuntimeShader(LENS_SHADER).also { shader = it }
        shader.setFloatUniform("size", sizePx.toFloat(), sizePx.toFloat())
        shader.setFloatUniform("chromatic", if (dark) 0.022f else 0.016f)
        shader.setFloatUniform("rimTint", 1f, 1f, 1f)
        return RenderEffect.createRuntimeShaderEffect(shader, "content")
    }

    private companion object {
        const val LENS_SHADER = """
            uniform shader content;
            uniform float2 size;
            uniform float chromatic;
            uniform float3 rimTint;

            half4 main(float2 coord) {
                float2 c = size * 0.5;
                float2 p = coord - c;
                float r = length(p);
                float radius = size.x * 0.5;
                float2 dir = p / max(r, 0.001);
                float zone = smoothstep(radius, radius * 0.30, r);
                float bend = zone * zone * radius * 0.04;
                float2 magnified = c + p * (1.0 - 0.055 * zone);
                float2 base = clamp(magnified - dir * bend, float2(0.0), size);
                float2 red = clamp(magnified - dir * bend * (1.0 + chromatic), float2(0.0), size);
                float2 blue = clamp(magnified - dir * bend * (1.0 - chromatic), float2(0.0), size);

                float4 srcR = content.eval(red);
                float4 srcG = content.eval(base);
                float4 srcB = content.eval(blue);
                float3 rgb = float3(srcR.r, srcG.g, srcB.b);

                float rim = smoothstep(radius * 0.955, radius, r);
                float angle = atan(p.y, p.x);
                float3 fringe = 0.5 + 0.5 * cos(angle + float3(0.0, 2.094, 4.188));
                rgb = mix(rgb, fringe * rimTint, rim * 0.35);
                float alpha = max(srcG.a, rim * 0.80);
                return half4(half3(rgb + fringe * rim * 0.10), alpha);
            }
        """
    }
}
