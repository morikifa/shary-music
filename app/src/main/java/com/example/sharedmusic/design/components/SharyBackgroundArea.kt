package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sharedmusic.design.theme.SharyDimens
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 1 (из 4): Задний план с зацикленной векторной анимацией волн позади 1-й (верхней) и 2-й (средней) областей
@Composable
fun SharyBackgroundArea(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    reactionTrigger: Int = 0,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaces.backgroundBase)
    ) {
        // Векторная анимация располагается на заднем плане позади 1-й (верхней) и 2-й (средней) областей
        SharyVibeBackground(
            isPlaying = isPlaying,
            reactionTrigger = reactionTrigger,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = SharyDimens.BottomAreaBarHeight + SharyDimens.ScreenOuterMargin)
        )

        content()
    }
}
