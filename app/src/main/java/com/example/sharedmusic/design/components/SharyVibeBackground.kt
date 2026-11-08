package com.example.sharedmusic.design.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.design.theme.SharySurfacePalette
import com.example.sharedmusic.design.theme.SharyThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin

private const val WAVE_LAYER_COUNT = 7
private const val WAVE_SAMPLE_POINTS = 64
private const val RAY_COUNT = 12
private const val TWO_PI = (2.0 * PI).toFloat()

// Общее состояние живой векторной сцены, передаваемое и на задний фон, и внутрь 3 матовых областей с blur
@Immutable
data class SharyVibeAnimationState(
    val phaseRad: Float = 0.85f,
    val shimmerPhaseRad: Float = 0.40f,
    val waveIntensity: Float = 0.78f,
    val baseBrightness: Float = 0.80f,
    val pulse: Float = 0f
)

val LocalSharyVibeState = compositionLocalOf { SharyVibeAnimationState() }
val LocalSharyRootSize = compositionLocalOf { IntSize.Zero }

// Создаёт единый бесконечный цикл анимации волн, размытий и лучей
@Composable
fun rememberSharyVibeAnimationState(
    isPlaying: Boolean,
    reactionTrigger: Int
): SharyVibeAnimationState {
    val angularSpeed by animateFloatAsState(
        targetValue = if (isPlaying) 0.94f else 0.28f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vibeSpeed"
    )
    val waveIntensity by animateFloatAsState(
        targetValue = if (isPlaying) 1.32f else 0.78f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vibeIntensity"
    )
    val baseBrightness by animateFloatAsState(
        targetValue = if (isPlaying) 1.08f else 0.80f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "vibeBrightness"
    )

    val currentSpeedState by rememberUpdatedState(angularSpeed)

    var phaseRad by remember { mutableFloatStateOf(0.85f) }
    var shimmerPhaseRad by remember { mutableFloatStateOf(0.40f) }

    LaunchedEffect(Unit) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                        .coerceIn(0f, 0.05f)
                    phaseRad = (phaseRad + deltaSec * currentSpeedState) % TWO_PI
                    shimmerPhaseRad = (shimmerPhaseRad + deltaSec * 0.22f) % TWO_PI
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    val reactionPulse = remember { Animatable(0f) }
    LaunchedEffect(reactionTrigger) {
        if (reactionTrigger > 0) {
            reactionPulse.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 135, easing = FastOutSlowInEasing)
            )
            reactionPulse.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
            )
        }
    }

    return SharyVibeAnimationState(
        phaseRad = phaseRad,
        shimmerPhaseRad = shimmerPhaseRad,
        waveIntensity = waveIntensity,
        baseBrightness = baseBrightness,
        pulse = reactionPulse.value
    )
}

// Полноэкранная векторная сцена в стиле «Моей волны» Яндекс Музыки:
// крупные объёмные размытия, расходящиеся световые лучи и многослойные волны за всеми 3 областями
@Composable
fun SharyVibeBackground(
    state: SharyVibeAnimationState,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces

    val auraPaths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val veilPaths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val crestPaths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val rayPath = remember { Path() }
    val xs = remember { FloatArray(WAVE_SAMPLE_POINTS) }
    val ys = remember { FloatArray(WAVE_SAMPLE_POINTS) }

    Box(modifier = modifier.fillMaxSize()) {
        // Слой 1: Крупные объёмные облака размытия, лучи света и мягкие шлейфы на весь экран
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 40.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        ) {
            drawVibeVolumetricCloudsAndRays(
                state = state,
                surfaces = surfaces,
                sceneWidth = size.width,
                sceneHeight = size.height,
                rayPath = rayPath,
                extraDiffused = false
            )
            drawVibeWaveLayerPass(
                state = state,
                surfaces = surfaces,
                sceneWidth = size.width,
                sceneHeight = size.height,
                paths = auraPaths,
                xs = xs,
                ys = ys,
                passMode = VibePassMode.DEEP_BLUR
            )
        }

        // Слой 2: Средняя светящаяся шёлковая дымка и мягкие лучи (blur 9.dp)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(radius = 9.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
        ) {
            drawVibeWaveLayerPass(
                state = state,
                surfaces = surfaces,
                sceneWidth = size.width,
                sceneHeight = size.height,
                paths = veilPaths,
                xs = xs,
                ys = ys,
                passMode = VibePassMode.SILK_VEIL
            )
        }

        // Слой 3: Тонкие каустические нити вдоль гребней волн
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawVibeWaveLayerPass(
                state = state,
                surfaces = surfaces,
                sceneWidth = size.width,
                sceneHeight = size.height,
                paths = crestPaths,
                xs = xs,
                ys = ys,
                passMode = VibePassMode.CRISP_CREST
            )
        }
    }
}

// Проекция этой же анимации ВНУТРИ каждой из 3 серых областей с усиленным blur (делает волны и лучи мутнее и размытее)
@Composable
fun SharyFrostedPanelBackdrop(
    state: SharyVibeAnimationState,
    rootSize: IntSize,
    panelOffsetInRoot: Offset,
    modifier: Modifier = Modifier
) {
    val surfaces = SharyThemeTokens.surfaces
    val paths = remember { Array(WAVE_LAYER_COUNT) { Path() } }
    val rayPath = remember { Path() }
    val xs = remember { FloatArray(WAVE_SAMPLE_POINTS) }
    val ys = remember { FloatArray(WAVE_SAMPLE_POINTS) }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .blur(
                radius = com.example.sharedmusic.design.theme.SharyDimens.PanelBackdropBlurRadius,
                edgeTreatment = BlurredEdgeTreatment.Unbounded
            )
    ) {
        // Сначала закрываем чёткие линии под панелью базовым фоном, затем рисуем сильно размытую копию сцены в тех же координатах
        drawRect(color = surfaces.backgroundBase.copy(alpha = 0.82f))

        val fullW = if (rootSize.width > 0) rootSize.width.toFloat() else size.width
        val fullH = if (rootSize.height > 0) rootSize.height.toFloat() else size.height

        withTransform({
            translate(left = -panelOffsetInRoot.x, top = -panelOffsetInRoot.y)
        }) {
            drawVibeVolumetricCloudsAndRays(
                state = state,
                surfaces = surfaces,
                sceneWidth = fullW,
                sceneHeight = fullH,
                rayPath = rayPath,
                extraDiffused = true
            )
            drawVibeWaveLayerPass(
                state = state,
                surfaces = surfaces,
                sceneWidth = fullW,
                sceneHeight = fullH,
                paths = paths,
                xs = xs,
                ys = ys,
                passMode = VibePassMode.FROSTED_PANEL
            )
        }
    }
}

private enum class VibePassMode {
    DEEP_BLUR,
    SILK_VEIL,
    CRISP_CREST,
    FROSTED_PANEL
}

// Отрисовка крупных объёмных пятен свечения и вращающихся световых лучей
private fun DrawScope.drawVibeVolumetricCloudsAndRays(
    state: SharyVibeAnimationState,
    surfaces: SharySurfacePalette,
    sceneWidth: Float,
    sceneHeight: Float,
    rayPath: Path,
    extraDiffused: Boolean
) {
    val maxDim = max(sceneWidth, sceneHeight).coerceAtLeast(1f)
    val pulseScale = 1f + 0.16f * state.pulse
    val flash = 0.28f * state.pulse
    val phi = state.phaseRad

    val coreX = sceneWidth * (0.50f + 0.08f * sin(phi))
    val coreY = sceneHeight * (0.46f + 0.07f * cos(phi * 0.8f))

    // 4 больших плазменных облака размытия от самого верха (за 1-й панелью) до самого низа (за 3-й панелью)
    val cloudCenters = arrayOf(
        Offset(coreX, coreY),
        Offset(
            sceneWidth * (0.26f + 0.14f * cos(phi + 0.8f)),
            sceneHeight * (0.20f + 0.10f * sin(phi))
        ),
        Offset(
            sceneWidth * (0.76f + 0.12f * sin(phi + 1.9f)),
            sceneHeight * (0.58f + 0.12f * cos(phi))
        ),
        Offset(
            sceneWidth * (0.46f + 0.15f * sin(phi * 2f)),
            sceneHeight * (0.86f + 0.06f * cos(phi))
        )
    )

    for (i in cloudCenters.indices) {
        val c = cloudCenters[i]
        val cloudRadius = maxDim * (if (i == 0) 0.62f else 0.46f) * pulseScale
        val peakAlpha = ((if (i == 0) 0.56f else 0.40f) * state.baseBrightness + flash)
            .coerceIn(0f, 0.90f)
        val innerColor = if (i % 2 == 0) surfaces.vibeDeepNebula else surfaces.vibeDeepAura

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    innerColor.copy(alpha = peakAlpha),
                    surfaces.vibeMidSilk.copy(alpha = peakAlpha * 0.42f),
                    Color.Transparent
                ),
                center = c,
                radius = cloudRadius
            ),
            radius = cloudRadius,
            center = c
        )
    }

    // Расходящиеся световые лучи (веерные пучки света как в Яндекс Музыке)
    val rayBaseAlpha = ((if (extraDiffused) 0.24f else 0.20f) * state.baseBrightness + flash * 0.75f)
        .coerceIn(0f, 0.65f)

    for (r in 0 until RAY_COUNT) {
        val baseAngle = (TWO_PI * r / RAY_COUNT) +
            0.35f * sin(phi + r * 0.7f) +
            phi * (if (r % 2 == 0) 1f else -1f)
        val halfSpread = (0.09f + 0.04f * sin(2f * phi + r)) * (if (extraDiffused) 1.5f else 1f)
        val rayLen = maxDim * (0.52f + 0.22f * sin(phi * 2f + r * 1.3f)) * pulseScale

        val endMidX = coreX + rayLen * cos(baseAngle)
        val endMidY = coreY + rayLen * sin(baseAngle)
        val endLeftX = coreX + rayLen * cos(baseAngle - halfSpread)
        val endLeftY = coreY + rayLen * sin(baseAngle - halfSpread)
        val endRightX = coreX + rayLen * cos(baseAngle + halfSpread)
        val endRightY = coreY + rayLen * sin(baseAngle + halfSpread)

        rayPath.rewind()
        rayPath.moveTo(coreX, coreY)
        rayPath.lineTo(endLeftX, endLeftY)
        rayPath.lineTo(endRightX, endRightY)
        rayPath.close()

        val dist = max(1f, rayLen)
        drawPath(
            path = rayPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    surfaces.vibeRayGlow.copy(alpha = rayBaseAlpha),
                    surfaces.vibeMidSilk.copy(alpha = rayBaseAlpha * 0.45f),
                    Color.Transparent
                ),
                start = Offset(coreX, coreY),
                end = Offset(
                    coreX + (endMidX - coreX) * (dist / rayLen),
                    coreY + (endMidY - coreY) * (dist / rayLen)
                )
            )
        )
    }
}

// Отрисовка многослойных органических волн на всю высоту и ширину экрана
private fun DrawScope.drawVibeWaveLayerPass(
    state: SharyVibeAnimationState,
    surfaces: SharySurfacePalette,
    sceneWidth: Float,
    sceneHeight: Float,
    paths: Array<Path>,
    xs: FloatArray,
    ys: FloatArray,
    passMode: VibePassMode
) {
    val pulseScale = 1f + 0.14f * state.pulse
    val flashBoost = 0.28f * state.pulse

    // Масштаб покрывает весь экран (включая верхнюю 1-ю, среднюю 2-ю и нижнюю 3-ю серые области)
    val centerX = sceneWidth * 0.50f
    val centerY = sceneHeight * 0.49f
    val baseRx = sceneWidth * 0.60f * pulseScale
    val baseRy = sceneHeight * 0.47f * pulseScale

    for (layer in 0 until WAVE_LAYER_COUNT) {
        buildOrganicWavePath(
            outPath = paths[layer],
            xs = xs,
            ys = ys,
            layerIndex = layer,
            phase = state.phaseRad,
            intensity = state.waveIntensity,
            centerX = centerX,
            centerY = centerY,
            baseRx = baseRx,
            baseRy = baseRy
        )

        val layerWeight = 1f - layer * 0.09f

        when (passMode) {
            VibePassMode.DEEP_BLUR -> {
                val outerAlpha = ((0.18f * state.baseBrightness + flashBoost * 0.50f) * layerWeight)
                    .coerceIn(0f, 0.65f)
                val coreAlpha = ((0.22f * state.baseBrightness + flashBoost * 0.65f) * layerWeight)
                    .coerceIn(0f, 0.74f)

                drawPath(
                    path = paths[layer],
                    color = surfaces.vibeDeepAura.copy(alpha = outerAlpha),
                    style = Stroke(
                        width = (48f - layer * 3.8f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = paths[layer],
                    color = surfaces.vibeMidSilk.copy(alpha = coreAlpha),
                    style = Stroke(
                        width = (20f - layer * 1.5f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            VibePassMode.SILK_VEIL -> {
                val veilAlpha = ((0.24f * state.baseBrightness + flashBoost * 0.75f) * layerWeight)
                    .coerceIn(0f, 0.72f)
                drawPath(
                    path = paths[layer],
                    color = surfaces.vibeMidSilk.copy(alpha = veilAlpha),
                    style = Stroke(
                        width = 6.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            VibePassMode.CRISP_CREST -> {
                val crestAlpha = ((0.28f * state.baseBrightness + flashBoost * 0.88f) * layerWeight)
                    .coerceIn(0f, 0.78f)
                drawPath(
                    path = paths[layer],
                    color = surfaces.vibeBrightCrest.copy(alpha = crestAlpha),
                    style = Stroke(
                        width = (1.6f - layer * 0.10f).coerceAtLeast(0.8f).dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            VibePassMode.FROSTED_PANEL -> {
                // Широкие мутные мазки внутри матовых панелей (работают и с RenderEffect blur, и на старых Android)
                val frostedOuter = ((0.22f * state.baseBrightness + flashBoost * 0.55f) * layerWeight)
                    .coerceIn(0f, 0.68f)
                val frostedInner = ((0.18f * state.baseBrightness + flashBoost * 0.55f) * layerWeight)
                    .coerceIn(0f, 0.60f)

                drawPath(
                    path = paths[layer],
                    color = surfaces.vibeDeepAura.copy(alpha = frostedOuter),
                    style = Stroke(
                        width = 44.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
                drawPath(
                    path = paths[layer],
                    color = surfaces.vibeMidSilk.copy(alpha = frostedInner),
                    style = Stroke(
                        width = 22.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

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

    val offset = layerIndex * 1.05f
    val layerScale = 0.36f + layerIndex * 0.135f
    val driftX = centerX + baseRx * 0.09f * sin(phase + offset)
    val driftY = centerY + baseRy * 0.07f * cos(phase - offset * 0.7f)

    for (i in 0 until WAVE_SAMPLE_POINTS) {
        val theta = TWO_PI * i / WAVE_SAMPLE_POINTS
        val waveModulation = 1f + intensity * (
            0.15f * sin(2f * theta + phase + offset) +
                0.12f * cos(3f * theta - 2f * phase + 1.7f * offset) +
                0.08f * sin(5f * theta + 3f * phase - 0.9f * offset) +
                0.05f * cos(4f * theta + phase + 2.3f * offset)
            )

        val twistedTheta = theta + 0.19f * intensity * sin(phase + theta + offset)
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
