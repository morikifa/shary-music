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

                        // Полутоновые точки и большие подвижные «пятна» (как у долматинца):
                        // движутся в РАЗНЫХ направлениях, отскакивают от краёв и меняют форму.
                        // Видны сквозь панели, так как интерфейс полупрозрачен на 10–15%.
                        drawHalftoneDots(
                            color = ink.copy(alpha = 0.055f),
                            stepPx = step,
                            dotRadius = dotRadius,
                            offset = phi * step * 0.35f
                        )
                        val patchColors = listOf(
                            surfaces.vibeMidSilk.copy(alpha = 0.32f),
                            surfaces.vibeRayGlow.copy(alpha = 0.26f),
                            surfaces.vibeDeepAura.copy(alpha = 0.22f),
                            surfaces.vibeMidSilk.copy(alpha = 0.20f),
                            surfaces.vibeRayGlow.copy(alpha = 0.18f),
                            surfaces.vibeBrightCrest.copy(alpha = 0.10f),
                            surfaces.vibeDeepAura.copy(alpha = 0.16f)
                        )
                        for (index in 0..6) {
                            // У каждого пятна своя скорость и фаза по X и Y:
                            // синусы дают естественный «отскок» от краёв экрана в обе стороны
                            val speedX = 0.15f + (index % 3) * 0.065f
                            val speedY = 0.10f + (index % 4) * 0.05f
                            val phaseX = phi * speedX + index * 1.37f
                            val phaseY = phi * speedY + index * 2.11f
                            val cx = w * (0.5f + 0.44f * kotlin.math.sin(phaseX))
                            val cy = h * (0.5f + 0.44f * kotlin.math.sin(phaseY))
                            // Форма «сплющивается» и вытягивается по ходу движения — пятна живые
                            val baseR = w * (0.15f + 0.045f * (index % 3))
                            val rx = baseR * (1f + 0.24f * kotlin.math.sin(phaseX * 1.6f + index))
                            val ry = baseR * (0.62f + 0.20f * kotlin.math.cos(phaseY * 1.4f + index)) *
                                (1f + pulse * 0.05f)
                            drawPath(
                                path = movingComicPatch(cx, cy, rx, ry, phaseX + phaseY),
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
