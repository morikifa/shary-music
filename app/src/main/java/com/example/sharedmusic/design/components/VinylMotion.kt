package com.example.sharedmusic.design.components

import com.example.sharedmusic.logic.player.seekRotation
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Animate an additive delta, so playback can continue advancing on the same frames. */
internal class VinylMotion(private val scope: CoroutineScope) {
    val degrees = mutableFloatStateOf(0f)
    private var seek: Job? = null

    fun interrupt() {
        seek?.cancel()
        seek = null
    }

    fun tap(from: Float, to: Float) {
        interrupt()
        val delta = seekRotation(from, to)
        seek = scope.launch {
            var applied = 0f
            animate(0f, delta, animationSpec = tween(230)) { value, _ ->
                degrees.floatValue += value - applied
                applied = value
            }
        }
    }
}

@Composable
internal fun rememberVinylMotion(songKey: String): VinylMotion {
    val scope = rememberCoroutineScope()
    val motion = remember(songKey) { VinylMotion(scope) }
    androidx.compose.runtime.DisposableEffect(motion) {
        onDispose { motion.interrupt() }
    }
    return motion
}
