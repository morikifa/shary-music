package com.example.sharedmusic.design.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

// Контроллер фоновой анимации «комиксной бумаги».
// Значения читаются ТОЛЬКО в фазе отрисовки (drawWithCache/drawBehind),
// поэтому экран не пересобирается ни на одном кадре.
@Stable
class SharyVibeController {
    val phaseRad = mutableFloatStateOf(0.85f)
    val pulse = mutableFloatStateOf(0f)
}

// Запускает плавный цикл фона без рекомпозиций экранов.
// В фоне (свёрнутое приложение / погасший экран) анимация полностью останавливается.
@Composable
fun rememberSharyVibeController(
    isPlaying: Boolean,
    reactionTrigger: Int,
    motionMultiplier: Float = 1f
): SharyVibeController {
    val controller = remember { SharyVibeController() }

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
        var lastDrawNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastDrawNanos == 0L) {
                    lastDrawNanos = frameNanos
                } else if (frameNanos - lastDrawNanos >= vibeFrameIntervalNanos) {
                    val delta = ((frameNanos - lastDrawNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                    controller.phaseRad.floatValue += delta * speed
                    lastDrawNanos = frameNanos
                }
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
