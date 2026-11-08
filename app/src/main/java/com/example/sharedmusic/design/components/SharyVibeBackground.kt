package com.example.sharedmusic.design.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val WAVE_LAYER_COUNT = 5
private const val WAVE_SAMPLE_POINTS = 64
private const val TWO_PI = (2.0 * PI).toFloat()

// Зацикленная векторная анимация шёлковых волн (в духе «Моей волны» Яндекс Музыки)
// на заднем плане позади 1-й (верхней) и 2-й (средней) полупрозрачных областей:
// - постоянно плавно проигрывается (медленно на паузе, быстрее и интенсивнее при воспроизведении);
// - реагирует лёгкой вспышкой и увеличением при старте/паузе, перемотке и добавлении в избранное
@Composable
fun SharyVibeBackground(
    isPlaying: Boolean,
    reactionTrigger: Int,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces

    // Плавный переход скорости, размаха изгибов и базовой яркости между паузой и проигрыванием
    val angularSpeed by animateFloatAsState(
        targetValue = if (isPlaying) 0.92f else 0.28f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vibeSpeed"
    )
    val waveIntensity by animateFloatAsState(
        targetValue = if (isPlaying) 1.24f else 0.72f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vibeIntensity"
    )
    val baseBrightness by animateFloatAsState(
        targetValue = if (isPlaying) 1.0f else 0.74f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vibeBrightness"
    )

    val currentSpeedState by rememberUpdatedState(angularSpeed)

    // Непрерывная фаза [0..2π): при смене скорости волны плавно ускоряются без рывка кадра
    var phaseRad by remember { mutableFloatStateOf(0.85f) }

    LaunchedEffect(Unit) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                        .coerceIn(0f, 0.05f)
                    phaseRad = (phaseRad + deltaSec * currentSpeedState) % TWO_PI
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    // Импульс реакции (0 -> 1 -> 0) на действия пользователя: вспышка и лёгкое увеличение масштаба
    val reactionPulse = remember { Animatable(0f) }
    LaunchedEffect(reactionTrigger) {
        if (reactionTrigger > 0) {
            reactionPulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 130, easing = FastOutSlowInEasing)
            )
            reactionPulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }
    }

    val pulse = reactionPulse.value
    val pulseScale = 1f + 0.13f * pulse
    val flashBoost = 0.26f * pulse

    // Переиспользуемые буферы точек и Path, чтобы не создавать мусор в памяти при 60 кадрах/с
    val auraPaths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val veilPaths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val crestPaths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val xs = remember { FloatArray(WAVE_SAMPLE_POINTS) }
    val ys = remember { FloatArray(WAVE_SAMPLE_POINTS) }

    Box(modifier = modifier.fillMaxSize()) {
        // Слой 1: Глубокое бархатное свечение волн (сильное векторное размытие 34.dp)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 34.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        ) {
            val centerX = size.width * 0.50f
            val centerY = size.height * 0.41f
            val baseRx = size.width * 0.46f * pulseScale
            val baseRy = size.height * 0.33f * pulseScale

            for (layer in 0 until WAVE_LAYER_COUNT) {
                buildOrganicWavePath(
                    outPath = auraPaths[layer],
                    xs = xs,
                    ys = ys,
                    layerIndex = layer,
                    phase = phaseRad,
                    intensity = waveIntensity,
                    centerX = centerX,
                    centerY = centerY,
                    baseRx = baseRx,
                    baseRy = baseRy
                )

                val layerWeight = 1f - layer * 0.11f
                val outerAuraAlpha = ((0.14f * baseBrightness + flashBoost * 0.45f) * layerWeight)
                    .coerceIn(0f, 0.55f)
                val midAuraAlpha = ((0.16f * baseBrightness + flashBoost * 0.55f) * layerWeight)
                    .coerceIn(0f, 0.62f)
                val coreAuraAlpha = ((0.18f * baseBrightness + flashBoost * 0.65f) * layerWeight)
                    .coerceIn(0f, 0.70f)

                drawPath(
                    path = auraPaths[layer],
                    color = surfaces.vibeDeepAura.copy(alpha = outerAuraAlpha),
                    style = Stroke(
                        width = (36f - layer * 3.2f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = auraPaths[layer],
                    color = surfaces.vibeDeepAura.copy(alpha = midAuraAlpha),
                    style = Stroke(
                        width = (20f - layer * 1.8f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = auraPaths[layer],
                    color = surfaces.vibeMidSilk.copy(alpha = coreAuraAlpha),
                    style = Stroke(
                        width = (10f - layer * 0.9f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Слой 2: Мягкая шёлковая дымка вдоль складок волн (среднее размытие 5.dp)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 5.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        ) {
            val centerX = size.width * 0.50f
            val centerY = size.height * 0.41f
            val baseRx = size.width * 0.46f * pulseScale
            val baseRy = size.height * 0.33f * pulseScale

            for (layer in 0 until WAVE_LAYER_COUNT) {
                buildOrganicWavePath(
                    outPath = veilPaths[layer],
                    xs = xs,
                    ys = ys,
                    layerIndex = layer,
                    phase = phaseRad,
                    intensity = waveIntensity,
                    centerX = centerX,
                    centerY = centerY,
                    baseRx = baseRx,
                    baseRy = baseRy
                )

                val veilAlpha = ((0.24f * baseBrightness + flashBoost * 0.75f) * (1f - layer * 0.10f))
                    .coerceIn(0f, 0.70f)

                drawPath(
                    path = veilPaths[layer],
                    color = surfaces.vibeMidSilk.copy(alpha = veilAlpha),
                    style = Stroke(
                        width = 4.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Слой 3: Тонкие светящиеся шёлковые гребни волн (чёткие каустические нити как на 3-м фото)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width * 0.50f
            val centerY = size.height * 0.41f
            val baseRx = size.width * 0.46f * pulseScale
            val baseRy = size.height * 0.33f * pulseScale

            for (layer in 0 until WAVE_LAYER_COUNT) {
                buildOrganicWavePath(
                    outPath = crestPaths[layer],
                    xs = xs,
                    ys = ys,
                    layerIndex = layer,
                    phase = phaseRad,
                    intensity = waveIntensity,
                    centerX = centerX,
                    centerY = centerY,
                    baseRx = baseRx,
                    baseRy = baseRy
                )

                val crestAlpha = ((0.30f * baseBrightness + flashBoost * 0.90f) * (1f - layer * 0.11f))
                    .coerceIn(0f, 0.78f)

                drawPath(
                    path = crestPaths[layer],
                    color = surfaces.vibeBrightCrest.copy(alpha = crestAlpha),
                    style = Stroke(
                        width = (1.6f - layer * 0.12f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

// Строит идеально гладкий замкнутый органический контур (сплайн Катмулла–Рома -> кубические кривые Безье)
// с целыми гармониками фазы, чтобы цикл [0..2π) замыкался абсолютно бесшовно
private fun buildOrganicWavePath(
    outPath: Path,
    xs: FloatArray,
    ys: FloatArray,
    layerIndex: Int,
    phase: Float,
    intensity: Float,
    centerX: Float,
    centerY: Float,
    baseRx: Float,
    baseRy: Float
) {
    outPath.rewind()

    val offset = layerIndex * 1.18f
    val layerScale = 0.50f + layerIndex * 0.145f
    val driftX = centerX + baseRx * 0.08f * sin(phase + offset)
    val driftY = centerY + baseRy * 0.06f * cos(phase - offset * 0.7f)

    for (i in 0 until WAVE_SAMPLE_POINTS) {
        val theta = TWO_PI * i / WAVE_SAMPLE_POINTS
        val waveModulation = 1f + intensity * (
            0.14f * sin(2f * theta + phase + offset) +
                0.11f * cos(3f * theta - 2f * phase + 1.7f * offset) +
                0.07f * sin(5f * theta + 3f * phase - 0.9f * offset) +
                0.05f * cos(4f * theta + phase + 2.3f * offset)
            )

        val twistedTheta = theta + 0.18f * intensity * sin(phase + theta + offset)
        xs[i] = driftX + baseRx * layerScale * waveModulation * cos(twistedTheta)
        ys[i] = driftY + baseRy * layerScale * waveModulation * sin(twistedTheta)
    }

    outPath.moveTo(xs[0], ys[0])
    for (i in 0 until WAVE_SAMPLE_POINTS) {
        val prev = (i - 1 + WAVE_SAMPLE_POINTS) % WAVE_SAMPLE_POINTS
        val curr = i
        val next = (i + 1) % WAVE_SAMPLE_POINTS
        val next2 = (i + 2) % WAVE_SAMPLE_POINTS

        val cp1x = xs[curr] + (xs[next] - xs[prev]) / 6f
        val cp1y = ys[curr] + (ys[next] - ys[prev]) / 6f
        val cp2x = xs[next] - (xs[next2] - xs[curr]) / 6f
        val cp2y = ys[next] - (ys[next2] - ys[curr]) / 6f

        outPath.cubicTo(cp1x, cp1y, cp2x, cp2y, xs[next], ys[next])
    }
    outPath.close()
}
