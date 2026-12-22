package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Organic ink shapes share one reusable path. Only draw reads the frame clock.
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaces.backgroundBase)
            .drawWithCache {
                val ink = surfaces.textPrimary
                val patch = Path()
                val inkColor = ink.copy(alpha = if (surfaces.isLight) 0.23f else 0.13f)
                onDrawBehind {
                    val phi = vibeController.phaseRad.floatValue
                    val pulse = vibeController.pulse.floatValue
                    val w = size.width
                    val h = size.height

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
                        val baseR = size.minDimension * (0.20f + 0.052f * (index % 3))
                        val rx = baseR * (1f + 0.24f * kotlin.math.sin(phaseX * 1.6f + index))
                        val ry = baseR * (0.62f + 0.20f * kotlin.math.cos(phaseY * 1.4f + index)) *
                            (1f + pulse * 0.05f)
                        drawPath(
                            path = patch.movingComicPatch(cx, cy, rx, ry, phaseX + phaseY),
                            color = inkColor
                        )
                    }
                }
            }
    ) {
        content()
    }
}

private fun Path.movingComicPatch(cx: Float, cy: Float, rx: Float, ry: Float, phase: Float): Path {
    val a = 1f + 0.16f * kotlin.math.sin(phase)
    val b = 1f + 0.14f * kotlin.math.cos(phase * 1.27f)
    return apply {
        reset()
        moveTo(cx - rx, cy + 0.02f * ry)
        cubicTo(cx - rx * 1.22f, cy - ry * 0.78f * a, cx - rx * 0.35f, cy - ry * 1.30f * b, cx + 0.03f * rx, cy - ry)
        cubicTo(cx + rx * 0.80f, cy - ry * 1.12f * b, cx + rx * 1.28f, cy - ry * 0.25f, cx + rx, cy + ry * 0.12f)
        cubicTo(cx + rx * 1.08f, cy + ry * 0.90f * a, cx + rx * 0.24f, cy + ry * 1.24f * b, cx - 0.12f * rx, cy + ry)
        cubicTo(cx - rx * 0.95f, cy + ry * 0.86f * b, cx - rx * 1.20f, cy + ry * 0.30f, cx - rx, cy + 0.02f * ry)
        close()
    }
}
