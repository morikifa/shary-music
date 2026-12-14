package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyThemeTokens

// ============================================================================
// Область 1 (из 4): Фон «комиксной бумаги» позади всех панелей.
// Монохромные полутоновые точки, крупные концентрические волны-штрихи
// и мягкое «дыхание» при воспроизведении. Всё рисуется в фазе draw:
// ноль рекомпозиций и только один Canvas на весь экран.
// ============================================================================
@Composable
fun SharyBackgroundArea(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    reactionTrigger: Int = 0,
    motionMultiplier: Float = 1f,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces
    val vibeController = rememberSharyVibeController(
        isPlaying = isPlaying,
        reactionTrigger = reactionTrigger,
        motionMultiplier = motionMultiplier
    )
    val rootBounds = remember { SharyRootBoundsHolder() }

    CompositionLocalProvider(
        LocalSharyVibeController provides vibeController,
        LocalSharyRootBounds provides rootBounds
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onSizeChanged {
                    rootBounds.widthPx = it.width.toFloat()
                    rootBounds.heightPx = it.height.toFloat()
                }
                .background(surfaces.backgroundBase)
                .drawWithCache {
                    val ink = surfaces.textPrimary
                    val step = 20.dp.toPx()
                    val dotRadius = 1.5.dp.toPx()
                    onDrawBehind {
                        val phi = vibeController.phaseRad.floatValue
                        val pulse = vibeController.pulse.floatValue
                        val w = size.width
                        val h = size.height

                        // Полутоновые точки и большие подвижные «пятна» вместо колец.
                        drawHalftoneDots(
                            color = ink.copy(alpha = 0.055f),
                            stepPx = step,
                            dotRadius = dotRadius,
                            offset = phi * step * 0.35f
                        )
                        val patchColors = listOf(
                            surfaces.vibeMidSilk.copy(alpha = 0.32f),
                            surfaces.vibeRayGlow.copy(alpha = 0.26f),
                            surfaces.vibeDeepAura.copy(alpha = 0.20f)
                        )
                        for (index in 0..2) {
                            val phase = phi * (0.26f + index * 0.045f) + index * 2.1f
                            val cx = w * (0.20f + index * 0.30f) + w * 0.12f * kotlin.math.sin(phase)
                            val cy = h * (0.18f + index * 0.28f) + h * 0.10f * kotlin.math.cos(phase * 0.72f)
                            val rx = w * (0.19f + 0.025f * kotlin.math.sin(phase * 1.3f))
                            val ry = h * (0.105f + 0.018f * kotlin.math.cos(phase * 1.1f)) * (1f + pulse * 0.04f)
                            drawPath(
                                path = movingComicPatch(cx, cy, rx, ry, phase),
                                color = patchColors[index]
                            )
                        }
                    }
                }
        ) {
            content()
        }
    }
}

// Цвет полутоновых точек под конкретную тему (для компонентов, которым нужен свой фон)
@Composable
internal fun sharyHalftoneInk(): Color {
    val surfaces = SharyThemeTokens.surfaces
    return surfaces.textPrimary
}


private fun movingComicPatch(cx: Float, cy: Float, rx: Float, ry: Float, phase: Float): Path {
    val a = 1f + 0.16f * kotlin.math.sin(phase)
    val b = 1f + 0.14f * kotlin.math.cos(phase * 1.27f)
    return Path().apply {
        moveTo(cx - rx, cy + 0.02f * ry)
        cubicTo(cx - rx * 1.22f, cy - ry * 0.78f * a, cx - rx * 0.35f, cy - ry * 1.30f * b, cx + 0.03f * rx, cy - ry)
        cubicTo(cx + rx * 0.80f, cy - ry * 1.12f * b, cx + rx * 1.28f, cy - ry * 0.25f, cx + rx, cy + ry * 0.12f)
        cubicTo(cx + rx * 1.08f, cy + ry * 0.90f * a, cx + rx * 0.24f, cy + ry * 1.24f * b, cx - 0.12f * rx, cy + ry)
        cubicTo(cx - rx * 0.95f, cy + ry * 0.86f * b, cx - rx * 1.20f, cy + ry * 0.30f, cx - rx, cy + 0.02f * ry)
        close()
    }
}
