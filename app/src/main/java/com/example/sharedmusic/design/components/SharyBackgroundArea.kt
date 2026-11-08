package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 1 (из 4): Задний план с полноэкранной векторной анимацией позади ВСЕХ объектов (включая все 3 серые области)
@Composable
fun SharyBackgroundArea(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    reactionTrigger: Int = 0,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces
    val vibeState = rememberSharyVibeAnimationState(
        isPlaying = isPlaying,
        reactionTrigger = reactionTrigger
    )
    var rootSize by remember { mutableStateOf(IntSize.Zero) }

    CompositionLocalProvider(
        LocalSharyVibeState provides vibeState,
        LocalSharyRootSize provides rootSize
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .onSizeChanged { rootSize = it }
                .background(surfaces.backgroundBase)
        ) {
            // Анимация идёт на весь экран позади всех 3 серых областей и всех кнопок
            SharyVibeBackground(
                state = vibeState,
                modifier = Modifier.fillMaxSize()
            )

            content()
        }
    }
}
