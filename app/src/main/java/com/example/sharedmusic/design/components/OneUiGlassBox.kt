package com.example.sharedmusic.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.example.sharedmusic.design.theme.SharyDimens

// Базовый полупрозрачный контейнер без градиентов и без непрозрачной теневой подложки:
// использует честный альфа-канал (fillColor) и тонкую плоскую обводку (borderColor)
@Composable
fun OneUiGlassBox(
    shape: Shape,
    fillColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(SharyDimens.PanelInnerPadding),
    content: @Composable BoxScope.() -> Unit = {}
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(fillColor)
            .border(
                width = SharyDimens.GlassBorderWidth,
                color = borderColor,
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
            content = content
        )
    }
}
