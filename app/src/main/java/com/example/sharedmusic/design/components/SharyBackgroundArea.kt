package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.sharedmusic.design.theme.SharyThemeTokens

// Область 1 (из 4): Ровный задний фон экрана без градиентов
@Composable
fun SharyBackgroundArea(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val surfaces = SharyThemeTokens.surfaces

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaces.backgroundBase),
        content = content
    )
}
