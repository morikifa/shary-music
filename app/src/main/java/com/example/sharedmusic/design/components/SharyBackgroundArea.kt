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
import androidx.compose.ui.graphics.drawscope.Stroke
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
                    val dotColor = ink.copy(alpha = 0.07f)
                    val ringColor = ink.copy(alpha = 0.10f)
                    val step = 20.dp.toPx()
                    val dotRadius = 1.5.dp.toPx()
                    val ringStroke = 2.dp.toPx()
                    onDrawBehind {
                        val phi = vibeController.phaseRad.floatValue
                        val pulse = vibeController.pulse.floatValue
                        val w = size.width
                        val h = size.height

                        // 1. Полутоновые точки бумаги
                        drawHalftoneDots(
                            color = dotColor,
                            stepPx = step,
                            dotRadius = dotRadius,
                            offset = phi * step * 0.6f
                        )

                        // 2. Концентрические волны-штрихи от центра экрана
                        val cx = w * 0.5f + w * 0.05f * kotlin.math.sin(phi)
                        val cy = h * 0.46f + h * 0.04f * kotlin.math.cos(phi * 0.8f)
                        val maxR = kotlin.math.max(w, h) * 0.72f
                        val breath = 1f + 0.06f * pulse
                        for (i in 0 until 5) {
                            val r = maxR * (0.28f + i * 0.16f) * breath * (1f + 0.015f * kotlin.math.sin(phi * 1.4f + i))
                            drawCircle(
                                color = ringColor,
                                radius = r,
                                center = Offset(cx, cy),
                                style = Stroke(width = ringStroke)
                            )
                        }

                        // 3. Короткие комикс-лучи в углах
                        drawComicBurst(
                            center = Offset(w * 0.08f, h * 0.12f),
                            radius = 46.dp.toPx(),
                            rays = 7,
                            color = ink.copy(alpha = 0.08f),
                            strokeWidth = 2.dp.toPx()
                        )
                        drawComicBurst(
                            center = Offset(w * 0.94f, h * 0.82f),
                            radius = 54.dp.toPx(),
                            rays = 9,
                            color = ink.copy(alpha = 0.07f),
                            strokeWidth = 2.dp.toPx()
                        )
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
