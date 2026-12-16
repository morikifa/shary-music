package com.example.sharedmusic.design.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val TWO_PI = (2.0 * Math.PI).toFloat()

// Контроллер фоновой анимации «комиксной бумаги».
// Значения читаются ТОЛЬКО в фазе отрисовки (drawWithCache/drawBehind),
// поэтому экран не пересобирается ни на одном кадре.
@Stable
class SharyVibeController {
    val phaseRad = mutableFloatStateOf(0.85f)
    val shimmerPhaseRad = mutableFloatStateOf(0.40f)
    val waveIntensity = mutableFloatStateOf(0.78f)
    val baseBrightness = mutableFloatStateOf(0.80f)
    val pulse = mutableFloatStateOf(0f)
}

// Размеры корневого контейнера без вызова рекомпозиции
class SharyRootBoundsHolder {
    var widthPx: Float = 0f
    var heightPx: Float = 0f
}

val LocalSharyVibeController = compositionLocalOf { SharyVibeController() }
val LocalSharyRootBounds = compositionLocalOf { SharyRootBoundsHolder() }

// Запускает плавный цикл фона без рекомпозиций экранов.
// В фоне (свёрнутое приложение / погасший экран) анимация полностью останавливается.
@Composable
fun rememberSharyVibeController(
    isPlaying: Boolean,
    reactionTrigger: Int,
    motionMultiplier: Float = 1f
): SharyVibeController {
    val controller = remember { SharyVibeController() }

    LaunchedEffect(isPlaying, motionMultiplier) {
        val m = motionMultiplier.coerceIn(0f, 1.8f)
        val startIntensity = controller.waveIntensity.floatValue
        val targetIntensity = if (m <= 0.01f) 0.35f else (if (isPlaying) 1.28f else 0.78f) * (0.45f + 0.55f * m)
        val startBrightness = controller.baseBrightness.floatValue
        val targetBrightness = if (m <= 0.01f) 0.45f else (if (isPlaying) 1.06f else 0.80f) * (0.55f + 0.45f * m)

        val anim = Animatable(0f)
        anim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
        ) {
            val t = value
            controller.waveIntensity.floatValue = startIntensity + (targetIntensity - startIntensity) * t
            controller.baseBrightness.floatValue = startBrightness + (targetBrightness - startBrightness) * t
        }
    }

    // Оптимизация под слабые устройства: фоновая бумага перерисовывается не чаще нужного
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val vibeFrameIntervalNanos = remember(context) { frameIntervalForDevice(context) }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isScreenVisible by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isScreenVisible = true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> isScreenVisible = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(isPlaying, motionMultiplier, isScreenVisible) {
        if (motionMultiplier <= 0.01f || !isScreenVisible) return@LaunchedEffect
        val speed = (if (isPlaying) 0.92f else 0.28f) * motionMultiplier
        var lastFrameNanos = 0L
        var lastDrawNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    if (frameNanos - lastDrawNanos >= vibeFrameIntervalNanos || lastDrawNanos == 0L) {
                        lastDrawNanos = frameNanos
                        controller.phaseRad.floatValue =
                            (controller.phaseRad.floatValue + deltaSec * speed) % TWO_PI
                        controller.shimmerPhaseRad.floatValue =
                            (controller.shimmerPhaseRad.floatValue + deltaSec * 0.22f * motionMultiplier) % TWO_PI
                    }
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    LaunchedEffect(reactionTrigger) {
        if (reactionTrigger > 0) {
            val pulseAnim = Animatable(controller.pulse.floatValue)
            pulseAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing)
            ) {
                controller.pulse.floatValue = value
            }
            pulseAnim.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            ) {
                controller.pulse.floatValue = value
            }
        }
    }

    return controller
}

// Интервал обновления фоновой сцены под текущее устройство (слабые чипы — реже кадры)
private fun frameIntervalForDevice(context: android.content.Context): Long {
    val activityManager = context.getSystemService(android.content.Context.ACTIVITY_SERVICE)
        as? android.app.ActivityManager
    val isLowRam = activityManager?.isLowRamDevice == true
    val cores = Runtime.getRuntime().availableProcessors()
    val sdk = android.os.Build.VERSION.SDK_INT
    val nanosAt30 = 33_000_000L
    val nanosAt45 = 22_000_000L
    return when {
        isLowRam || cores <= 4 || sdk < android.os.Build.VERSION_CODES.S -> nanosAt30
        cores <= 6 -> nanosAt45
        else -> 16_000_000L
    }
}
