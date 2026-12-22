package com.example.sharedmusic.design.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.sharedmusic.R
import com.example.sharedmusic.design.components.SharyBackgroundArea
import com.example.sharedmusic.design.components.SharyLogoMark
import com.example.sharedmusic.design.theme.LightMilkBlackSurfacePalette
import com.example.sharedmusic.design.theme.LocalSharySurfacePalette
import com.example.sharedmusic.design.theme.SharyTheme
import com.example.sharedmusic.localization.Strings
import com.example.sharedmusic.logic.settings.SharyThemeMode

// Pairs follow the upper and lower contours from opposite tips to the middle of the S.
// Indices are in SharyLogoMark's drawing order, grouped by column.
private val waveStep = intArrayOf(
    0, 8, 1, 7, 2, 6, 9, 3, 5, 10, 4, 4, 9, 5, 3, 6, 2, 7, 1, 8, 0
)

private const val STEP_MS = 80
private const val GROW_MS = 320
private const val REVEAL_MS = 10 * STEP_MS + GROW_MS
private const val FADE_START_MS = REVEAL_MS + 160
private const val DURATION_MS = FADE_START_MS + 260

internal fun launchBarGrowth(index: Int, elapsedMs: Float): Float {
    val t = ((elapsedMs - waveStep[index] * STEP_MS) / GROW_MS).coerceIn(0f, 1f)
    // The first two dots continue the system splash. Each bar stretches and settles.
    val remaining = 1f - t
    return 1f - remaining * remaining * (1f - 2.3f * t)
}

@Composable
internal fun SharyLaunchHost(
    isFreshLaunch: Boolean,
    themeMode: SharyThemeMode,
    motionMultiplier: Float,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(isFreshLaunch) }
    SharyTheme(themeMode = themeMode, forceLightSystemBars = visible) {
        Box(Modifier.fillMaxSize()) {
            // Keep navigation and audio initialization alive throughout the transition.
            Box(if (visible) Modifier.clearAndSetSemantics {} else Modifier) { content() }
            if (visible) {
                LaunchIntro(motionMultiplier, onFinish = { visible = false })
            }
        }
    }
}

@Composable
private fun LaunchIntro(motionMultiplier: Float, onFinish: () -> Unit) {
    val clock = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        clock.animateTo(DURATION_MS.toFloat(), tween(DURATION_MS, easing = LinearEasing))
        onFinish()
    }

    val paper = LightMilkBlackSurfacePalette
    val name = Strings.text(R.string.app_name)
    Box(
        modifier = Modifier.fillMaxSize()
            .graphicsLayer {
                val fade = ((clock.value - FADE_START_MS) / (DURATION_MS - FADE_START_MS)).coerceIn(0f, 1f)
                alpha = 1f - FastOutSlowInEasing.transform(fade)
            }
            .background(paper.backgroundBase)
            .semantics { contentDescription = name }
            .clickable(
                interactionSource = null,
                indication = null,
                onClickLabel = Strings.text(R.string.skip_intro),
                onClick = onFinish
            ),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalSharySurfacePalette provides paper) {
            SharyBackgroundArea(
                modifier = Modifier.graphicsLayer {
                    alpha = FastOutSlowInEasing.transform((clock.value / 420f).coerceAtMost(1f))
                },
                motionMultiplier = motionMultiplier * 2.5f
            )
        }
        SharyLogoMark(
            primaryColor = paper.logoPrimaryBar,
            secondaryColor = paper.logoSecondaryBar,
            modifier = Modifier.size(160.dp),
            barGrowth = { index -> launchBarGrowth(index, clock.value) }
        )
    }
}
